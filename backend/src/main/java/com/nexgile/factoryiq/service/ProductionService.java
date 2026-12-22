package com.nexgile.factoryiq.service;

import com.nexgile.factoryiq.entity.*;
import com.nexgile.factoryiq.repository.*;
import com.nexgile.factoryiq.security.AppUser;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import static com.nexgile.factoryiq.service.Stats.*;

/** Multi-site production visibility: output vs plan, yield, rework, WIP, defects, capacity, transfers. */
@Service
public class ProductionService {
    private final ProductionRecordRepository records;
    private final InspectionResultRepository inspections;
    private final ProductionLineRepository lines;
    private final SiteRepository sites;
    private final WorkOrderRepository workOrders;
    private final SiteTransferRepository transfers;

    public ProductionService(ProductionRecordRepository records, InspectionResultRepository inspections,
                             ProductionLineRepository lines, SiteRepository sites, WorkOrderRepository workOrders,
                             SiteTransferRepository transfers) {
        this.records = records;
        this.inspections = inspections;
        this.lines = lines;
        this.sites = sites;
        this.workOrders = workOrders;
        this.transfers = transfers;
    }

    public Map<String, Object> overview(AppUser u, Long siteId) {
        List<ProductionRecord> all = Specs.visible(records, u);
        List<ProductionRecord> pr = all.stream().filter(r -> siteId == null || siteId.equals(r.getSiteId())).toList();
        List<InspectionResult> ir = Specs.visible(inspections, u).stream().filter(r -> siteId == null || siteId.equals(r.getSiteId())).toList();
        List<WorkOrder> wo = Specs.visible(workOrders, u).stream().filter(r -> siteId == null || siteId.equals(r.getSiteId())).toList();
        List<SiteTransfer> tr = Specs.visible(transfers, u).stream()
                .filter(t -> siteId == null || siteId.equals(t.getFromSiteId()) || siteId.equals(t.getToSiteId())).toList();
        List<Site> siteList = sites.findAll();
        Map<Long, String> siteNames = siteList.stream().collect(Collectors.toMap(Site::getId, Site::getName));
        List<ProductionLine> allLines = lines.findAll();

        int planned = pr.stream().mapToInt(r -> nz(r.getPlannedOutput())).sum();
        int actual = pr.stream().mapToInt(r -> nz(r.getActualOutput())).sum();
        int good = pr.stream().mapToInt(r -> nz(r.getGoodUnits())).sum();
        int rework = pr.stream().mapToInt(r -> nz(r.getReworkUnits())).sum();
        // WIP = snapshot of the latest recorded day
        Optional<LocalDate> last = pr.stream().map(ProductionRecord::getRecordDate).filter(Objects::nonNull).max(Comparator.naturalOrder());
        int wip = last.map(d -> pr.stream().filter(r -> d.equals(r.getRecordDate())).mapToInt(r -> nz(r.getWip())).sum()).orElse(0);

        Map<String, Object> kpis = map("planned", planned, "actual", actual, "outputVsPlanPct", pct(actual, planned),
                "yieldPct", pct(good, actual), "reworkPct", pct(rework, actual), "wip", wip, "workOrders", wo.size());

        Map<String, int[]> daily = new TreeMap<>(), shift = new TreeMap<>(), line = new TreeMap<>();
        for (ProductionRecord r : pr) {
            add(daily, r.getRecordDate() == null ? "?" : r.getRecordDate().toString(), r);
            add(shift, r.getShiftName() == null ? "?" : r.getShiftName(), r);
            add(line, r.getLineName() == null ? "?" : r.getLineName(), r);
        }

        // defect Pareto with cumulative %
        List<Map<String, Object>> pareto = new ArrayList<>(sumBy(ir, i -> i.getDefectMode() == null ? "Other" : i.getDefectMode(), i -> nz(i.getDefects())));
        pareto.sort((a, b) -> ((Integer) b.get("value")).compareTo((Integer) a.get("value")));
        int totalDefects = pareto.stream().mapToInt(m -> (Integer) m.get("value")).sum();
        int running = 0;
        for (Map<String, Object> m : pareto) {
            running += (Integer) m.get("value");
            m.put("cumulativePct", pct(running, totalDefects));
        }

        Map<String, int[]> method = new TreeMap<>();
        for (InspectionResult i : ir) {
            int[] a = method.computeIfAbsent(String.valueOf(i.getInspectionMethod()), k -> new int[2]);
            a[0] += nz(i.getInspected());
            a[1] += nz(i.getDefects());
        }

        List<ProductionLine> ls = allLines.stream().filter(l -> siteId == null || siteId.equals(l.getSiteId())).toList();
        int capacity = ls.stream().mapToInt(l -> nz(l.getCapacityPerShift())).sum();
        double util = ls.stream().mapToInt(l -> nz(l.getUtilization())).average().orElse(0);
        List<Map<String, Object>> lineDetail = new ArrayList<>();
        if (u.internal())      // line-level detail (constraints, changeovers) is internal only
            for (ProductionLine l : ls) lineDetail.add(map("id", l.getId(), "site", siteNames.get(l.getSiteId()), "name", l.getName(),
                    "capacityPerShift", l.getCapacityPerShift(), "utilization", l.getUtilization(), "status", l.getStatus(),
                    "constraint", l.getConstraintNote(), "changeoverMins", l.getLastChangeoverMins()));

        List<Map<String, Object>> siteCards = new ArrayList<>();
        for (Site s : siteList) {
            int a = 0, p = 0, g = 0;
            for (ProductionRecord r : all) {
                if (!s.getId().equals(r.getSiteId())) continue;
                a += nz(r.getActualOutput());
                p += nz(r.getPlannedOutput());
                g += nz(r.getGoodUnits());
            }
            double ut = allLines.stream().filter(l -> s.getId().equals(l.getSiteId())).mapToInt(l -> nz(l.getUtilization())).average().orElse(0);
            siteCards.add(map("id", s.getId(), "name", s.getName(), "city", s.getCity(), "status", s.getStatus(),
                    "actual", a, "planned", p, "yieldPct", pct(g, a), "utilization", round(ut, 0)));
        }

        return map("kpis", kpis,
                "daily", daily.entrySet().stream().map(e -> map("date", e.getKey(), "planned", e.getValue()[0], "actual", e.getValue()[1],
                        "yieldPct", pct(e.getValue()[2], e.getValue()[1]))).toList(),
                "byShift", shift.entrySet().stream().map(e -> map("name", e.getKey(), "planned", e.getValue()[0], "actual", e.getValue()[1],
                        "yieldPct", pct(e.getValue()[2], e.getValue()[1]), "rework", e.getValue()[3])).toList(),
                "byLine", line.entrySet().stream().map(e -> map("name", e.getKey(), "planned", e.getValue()[0], "actual", e.getValue()[1],
                        "yieldPct", pct(e.getValue()[2], e.getValue()[1]))).toList(),
                "pareto", pareto,
                "byMethod", method.entrySet().stream().map(e -> map("name", e.getKey(), "inspected", e.getValue()[0], "defects", e.getValue()[1],
                        "defectRatePct", pct(e.getValue()[1], e.getValue()[0]))).toList(),
                "capacity", map("totalPerShift", capacity, "avgUtilization", round(util, 0)),
                "lines", lineDetail,
                "sites", siteCards,
                "workOrderStatus", countBy(wo, WorkOrder::getStatus),
                "transfers", tr.stream().map(t -> map("id", t.getId(), "workOrderId", t.getWorkOrderId(),
                        "from", siteNames.get(t.getFromSiteId()), "to", siteNames.get(t.getToSiteId()), "status", t.getStatus(), "note", t.getNote())).toList());
    }

    /** [planned, actual, good, rework] */
    private void add(Map<String, int[]> m, String key, ProductionRecord r) {
        int[] a = m.computeIfAbsent(key, k -> new int[4]);
        a[0] += nz(r.getPlannedOutput());
        a[1] += nz(r.getActualOutput());
        a[2] += nz(r.getGoodUnits());
        a[3] += nz(r.getReworkUnits());
    }
}
