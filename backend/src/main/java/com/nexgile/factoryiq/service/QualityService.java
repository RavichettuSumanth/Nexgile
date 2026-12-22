package com.nexgile.factoryiq.service;

import com.nexgile.factoryiq.entity.*;
import com.nexgile.factoryiq.repository.*;
import com.nexgile.factoryiq.security.AppUser;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static com.nexgile.factoryiq.service.Stats.*;

/** Quality overview, certification expiry tracking and SPC (control charts, Cp/Cpk, out-of-control points). */
@Service
public class QualityService {
    private final NcrRepository ncrs;
    private final CapaRepository capas;
    private final CertificationRepository certs;
    private final AuditRepository audits;
    private final AuditFindingRepository findings;
    private final SpcMeasurementRepository spc;
    private final CalibrationRecordRepository calibrations;

    public QualityService(NcrRepository ncrs, CapaRepository capas, CertificationRepository certs, AuditRepository audits,
                          AuditFindingRepository findings, SpcMeasurementRepository spc, CalibrationRecordRepository calibrations) {
        this.ncrs = ncrs;
        this.capas = capas;
        this.certs = certs;
        this.audits = audits;
        this.findings = findings;
        this.spc = spc;
        this.calibrations = calibrations;
    }

    public Map<String, Object> overview(AppUser u) {
        LocalDate today = LocalDate.now();
        List<Ncr> nc = Specs.visible(ncrs, u);
        List<Capa> cp = Specs.visible(capas, u);
        List<Audit> au = Specs.visible(audits, u);
        List<AuditFinding> fi = Specs.visible(findings, u);
        List<Map<String, Object>> expiring = certs.findAll().stream().filter(c -> c.getExpiryDate() != null)
                .sorted(Comparator.comparing(Certification::getExpiryDate))
                .map(c -> map("id", c.getId(), "name", c.getName(), "standard", c.getStandard(), "expiryDate", c.getExpiryDate().toString(),
                        "daysLeft", ChronoUnit.DAYS.between(today, c.getExpiryDate()), "status", c.getStatus()))
                .filter(m -> (Long) m.get("daysLeft") <= 180).toList();
        long overdueCapa = cp.stream().filter(c -> c.getDueDate() != null && c.getDueDate().isBefore(today)
                && !"CLOSED".equals(c.getStatus()) && !"VERIFIED".equals(c.getStatus())).count();
        long calDue = calibrations.findAll().stream().filter(c -> c.getDueDate() != null && c.getDueDate().isBefore(today.plusDays(30))).count();
        return map("kpis", map(
                        "openNcr", nc.stream().filter(n -> !"CLOSED".equals(n.getStatus())).count(),
                        "openCapa", cp.stream().filter(c -> !"CLOSED".equals(c.getStatus()) && !"VERIFIED".equals(c.getStatus())).count(),
                        "overdueCapa", overdueCapa,
                        "escapedDefects", nc.stream().filter(n -> Boolean.TRUE.equals(n.getEscaped())).count(),
                        "openFindings", fi.stream().filter(f -> !"CLOSED".equals(f.getStatus())).count(),
                        "upcomingAudits", au.stream().filter(a -> "SCHEDULED".equals(a.getStatus())).count(),
                        "calibrationsDue30d", calDue),
                "ncrBySeverity", countBy(nc, Ncr::getSeverity),
                "ncrByStatus", countBy(nc, Ncr::getStatus),
                "capaByStatus", countBy(cp, Capa::getStatus),
                "expiringCertifications", expiring);
    }

    public List<String> characteristics(AppUser u) {
        return Specs.visible(spc, u).stream().map(SpcMeasurement::getCharacteristic).distinct().sorted().toList();
    }

    /**
     * Individuals (I) control chart. Sigma is estimated from the average moving range (MRbar / 1.128), the usual
     * "within" estimate; Cp/Cpk use that sigma and the spec limits stored with the measurements.
     */
    public Map<String, Object> spc(AppUser u, String characteristic, Long projectId) {
        List<SpcMeasurement> data = Specs.visible(spc, u).stream()
                .filter(m -> m.getCharacteristic().equals(characteristic) && (projectId == null || projectId.equals(m.getProjectId())))
                .sorted(Comparator.comparing((SpcMeasurement m) -> m.getSubgroupNo() == null ? 0 : m.getSubgroupNo()).thenComparing(BaseEntity::getId)).toList();
        if (data.size() < 2) return map("characteristic", characteristic, "points", List.of(), "message", "At least 2 measurements are needed");
        double[] x = data.stream().mapToDouble(m -> m.getMeasuredValue().doubleValue()).toArray();
        double mean = Arrays.stream(x).average().orElse(0);
        double mrBar = 0;
        for (int i = 1; i < x.length; i++) mrBar += Math.abs(x[i] - x[i - 1]);
        mrBar /= (x.length - 1);
        double sigma = mrBar / 1.128;
        double ucl = mean + 3 * sigma, lcl = mean - 3 * sigma;
        BigDecimal usl = data.stream().map(SpcMeasurement::getUsl).filter(Objects::nonNull).findFirst().orElse(null);
        BigDecimal lsl = data.stream().map(SpcMeasurement::getLsl).filter(Objects::nonNull).findFirst().orElse(null);
        List<Map<String, Object>> points = new ArrayList<>();
        int ooc = 0;
        for (int i = 0; i < x.length; i++) {
            boolean out = sigma > 0 && (x[i] > ucl || x[i] < lcl);
            boolean outSpec = (usl != null && x[i] > usl.doubleValue()) || (lsl != null && x[i] < lsl.doubleValue());
            if (out) ooc++;
            points.add(map("n", i + 1, "value", x[i], "outOfControl", out, "outOfSpec", outSpec));
        }
        Double cp = null, cpk = null;
        if (usl != null && lsl != null && sigma > 0) {
            cp = round((usl.doubleValue() - lsl.doubleValue()) / (6 * sigma), 2);
            cpk = round(Math.min((usl.doubleValue() - mean) / (3 * sigma), (mean - lsl.doubleValue()) / (3 * sigma)), 2);
        }
        String alert = ooc > 0 ? "Out-of-control signal: investigate special causes"
                : (cpk != null && cpk < 1.33 ? "Process capability below 1.33" : "In control");
        return map("characteristic", characteristic, "n", x.length, "mean", round(mean, 4), "sigma", round(sigma, 4),
                "ucl", round(ucl, 4), "lcl", round(lcl, 4), "usl", usl, "lsl", lsl, "cp", cp, "cpk", cpk,
                "outOfControlCount", ooc, "alert", alert, "points", points);
    }
}
