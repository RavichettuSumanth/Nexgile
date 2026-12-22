package com.nexgile.factoryiq.service;

import com.nexgile.factoryiq.entity.*;
import com.nexgile.factoryiq.repository.*;
import com.nexgile.factoryiq.security.AppUser;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

import static com.nexgile.factoryiq.service.Stats.*;

/** Executive dashboards and rule-based predictive insights (the "functional foundation": transparent rules, no ML). */
@Service
public class AnalyticsService {
    private final ProjectRepository projects;
    private final ShipmentRepository shipments;
    private final PurchaseOrderRepository pos;
    private final ProductionRecordRepository records;
    private final ProductionLineRepository lines;
    private final SiteRepository sites;
    private final NcrRepository ncrs;
    private final CapaRepository capas;
    private final WorkOrderRepository workOrders;
    private final InventoryItemRepository inventory;
    private final AfterSalesService afterSales;

    public AnalyticsService(ProjectRepository projects, ShipmentRepository shipments, PurchaseOrderRepository pos,
                            ProductionRecordRepository records, ProductionLineRepository lines, SiteRepository sites,
                            NcrRepository ncrs, CapaRepository capas, WorkOrderRepository workOrders,
                            InventoryItemRepository inventory, AfterSalesService afterSales) {
        this.projects = projects;
        this.shipments = shipments;
        this.pos = pos;
        this.records = records;
        this.lines = lines;
        this.sites = sites;
        this.ncrs = ncrs;
        this.capas = capas;
        this.workOrders = workOrders;
        this.inventory = inventory;
        this.afterSales = afterSales;
    }

    public Map<String, Object> executive(AppUser u) {
        List<Project> pj = Specs.visible(projects, u);
        List<Shipment> sh = Specs.visible(shipments, u);
        List<PurchaseOrder> po = Specs.visible(pos, u);
        List<ProductionRecord> pr = Specs.visible(records, u);
        List<Ncr> nc = Specs.visible(ncrs, u);

        long delivered = sh.stream().filter(s -> s.getDeliveredDate() != null && s.getEta() != null).count();
        long onTime = sh.stream().filter(s -> s.getDeliveredDate() != null && s.getEta() != null && !s.getDeliveredDate().isAfter(s.getEta())).count();
        long poDone = po.stream().filter(p -> p.getReceivedDate() != null && p.getPromisedDate() != null).count();
        long poOnTime = po.stream().filter(p -> p.getReceivedDate() != null && p.getPromisedDate() != null && !p.getReceivedDate().isAfter(p.getPromisedDate())).count();

        Map<String, int[]> byDay = new TreeMap<>();
        for (ProductionRecord r : pr) {
            if (r.getRecordDate() == null) continue;
            int[] a = byDay.computeIfAbsent(r.getRecordDate().toString(), k -> new int[2]);
            a[0] += nz(r.getActualOutput());
            a[1] += nz(r.getGoodUnits());
        }
        Map<String, Long> ncrByMonth = nc.stream().filter(n -> n.getDetectedDate() != null)
                .collect(Collectors.groupingBy(n -> n.getDetectedDate().toString().substring(0, 7), TreeMap::new, Collectors.counting()));

        Map<Long, String> siteNames = sites.findAll().stream().collect(Collectors.toMap(Site::getId, Site::getName));
        Map<Long, List<ProductionLine>> bySite = lines.findAll().stream().collect(Collectors.groupingBy(ProductionLine::getSiteId));
        List<Map<String, Object>> capacity = bySite.entrySet().stream().map(e -> map("name", siteNames.get(e.getKey()),
                "value", round(e.getValue().stream().mapToInt(l -> nz(l.getUtilization())).average().orElse(0), 0))).toList();

        return map("portfolioHealth", countBy(pj, Project::getHealth),
                "stageMix", countBy(pj, Project::getStage),
                "onTimeDeliveryPct", pct(onTime, delivered),
                "supplierOnTimePct", pct(poOnTime, poDone),
                "yieldTrend", byDay.entrySet().stream().map(e -> map("date", e.getKey(), "yieldPct", pct(e.getValue()[1], e.getValue()[0]))).toList(),
                "ncrTrend", ncrByMonth.entrySet().stream().map(e -> map("month", e.getKey(), "count", e.getValue())).toList(),
                "capacityUtilization", capacity,
                "service", afterSales.overview(u).get("kpis"),
                "programProgress", pj.stream().map(p -> map("name", p.getName(), "planned", nz(p.getPlannedProgress()), "actual", nz(p.getActualProgress()))).toList());
    }

    /** Transparent rules that flag delivery, quality and supply risks, most severe first. */
    public List<Map<String, Object>> insights(AppUser u) {
        LocalDate today = LocalDate.now();
        List<Map<String, Object>> out = new ArrayList<>();
        for (Project p : Specs.visible(projects, u)) {
            int gap = nz(p.getPlannedProgress()) - nz(p.getActualProgress());
            if ("RED".equals(p.getHealth()) || gap >= 15)
                out.add(insight("DELIVERY", "RED".equals(p.getHealth()) ? "HIGH" : "MEDIUM", "Delivery risk: " + p.getName(),
                        "Actual progress " + nz(p.getActualProgress()) + "% vs plan " + nz(p.getPlannedProgress()) + "% (" + gap + " pts behind)"
                                + (p.getDelayReason() == null ? "" : ". Reason: " + p.getDelayReason()), "/projects"));
        }
        for (WorkOrder w : Specs.visible(workOrders, u)) {
            if (w.getDueDate() == null || "COMPLETED".equals(w.getStatus()) || nz(w.getQtyPlanned()) == 0) continue;
            long days = ChronoUnit.DAYS.between(today, w.getDueDate());
            double done = pct(nz(w.getQtyCompleted()), nz(w.getQtyPlanned()));
            if (days <= 7 && done < 70)
                out.add(insight("DELIVERY", days < 0 ? "HIGH" : "MEDIUM", "Work order " + w.getWoNumber() + " may miss its due date",
                        done + "% complete, " + (days < 0 ? Math.abs(days) + " days overdue" : days + " days left"), "/production"));
        }
        // quality trend: last 3 recorded days versus the days before
        Map<LocalDate, int[]> byDay = new TreeMap<>();
        for (ProductionRecord r : Specs.visible(records, u)) {
            if (r.getRecordDate() == null) continue;
            int[] a = byDay.computeIfAbsent(r.getRecordDate(), k -> new int[2]);
            a[0] += nz(r.getActualOutput());
            a[1] += nz(r.getGoodUnits());
        }
        List<int[]> days = new ArrayList<>(byDay.values());
        if (days.size() >= 6) {
            int n = days.size();
            List<int[]> recentDays = days.subList(n - 3, n), earlier = days.subList(Math.max(0, n - 10), n - 3);
            double recent = pct(recentDays.stream().mapToInt(a -> a[1]).sum(), recentDays.stream().mapToInt(a -> a[0]).sum());
            double before = pct(earlier.stream().mapToInt(a -> a[1]).sum(), earlier.stream().mapToInt(a -> a[0]).sum());
            if (before - recent >= 2)
                out.add(insight("QUALITY", before - recent >= 5 ? "HIGH" : "MEDIUM", "Yield is trending down",
                        "Last 3 days " + recent + "% vs " + before + "% in the days before", "/production"));
        }
        long majors = Specs.visible(ncrs, u).stream().filter(n -> !"CLOSED".equals(n.getStatus()) && ("MAJOR".equals(n.getSeverity()) || "CRITICAL".equals(n.getSeverity()))).count();
        if (majors > 0) out.add(insight("QUALITY", "HIGH", majors + " open major/critical NCR(s)", "Review containment and root-cause status", "/quality"));
        long overdue = Specs.visible(capas, u).stream().filter(c -> c.getDueDate() != null && c.getDueDate().isBefore(today)
                && !"CLOSED".equals(c.getStatus()) && !"VERIFIED".equals(c.getStatus())).count();
        if (overdue > 0) out.add(insight("QUALITY", "MEDIUM", overdue + " CAPA action(s) overdue", "Corrective actions are past their due date", "/quality"));
        for (PurchaseOrder p : Specs.visible(pos, u))
            if (p.getReceivedDate() == null && p.getPromisedDate() != null && p.getPromisedDate().isBefore(today) && !"CANCELLED".equals(p.getStatus()))
                out.add(insight("SUPPLY", "MEDIUM", "Supply disruption: PO " + p.getPoNumber() + " is late", "Promised " + p.getPromisedDate() + ", part " + p.getPartNumber(), "/supply"));
        for (InventoryItem i : Specs.visible(inventory, u)) {
            int avail = nz(i.getOnHand()) - nz(i.getAllocated());
            if (nz(i.getMinQty()) > 0 && avail < nz(i.getMinQty()))
                out.add(insight("SUPPLY", "MEDIUM", "Low stock: " + i.getPartNumber(), "Available " + avail + " is below minimum " + i.getMinQty(), "/supply"));
            if ("EOL".equals(i.getLifecycle()) && i.getLastTimeBuyQty() == null)
                out.add(insight("SUPPLY", "MEDIUM", "EOL part without last-time-buy plan: " + i.getPartNumber(), "Plan an LTB quantity or a redesign", "/supply"));
        }
        for (Shipment s : Specs.visible(shipments, u))
            if ("EXCEPTION".equals(s.getStatus()) || "DELAYED".equals(s.getStatus()))
                out.add(insight("SUPPLY", "MEDIUM", "Shipment " + s.getShipmentNo() + " is " + s.getStatus().toLowerCase(),
                        s.getExceptionNote() == null ? "" : s.getExceptionNote(), "/supply"));
        out.sort(Comparator.comparingInt(m -> "HIGH".equals(m.get("severity")) ? 0 : "MEDIUM".equals(m.get("severity")) ? 1 : 2));
        return out;
    }

    private Map<String, Object> insight(String type, String severity, String title, String detail, String link) {
        return map("type", type, "severity", severity, "title", title, "detail", detail, "link", link);
    }
}
