package com.nexgile.factoryiq.service;

import com.nexgile.factoryiq.entity.*;
import com.nexgile.factoryiq.repository.*;
import com.nexgile.factoryiq.security.AppUser;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import static com.nexgile.factoryiq.service.Stats.*;

/** Everything on the main dashboard is calculated from the database rows the user is allowed to see. */
@Service
public class DashboardService {
    private final ProgramRepository programs;
    private final ProjectRepository projects;
    private final WorkOrderRepository workOrders;
    private final NcrRepository ncrs;
    private final CapaRepository capas;
    private final InventoryItemRepository inventory;
    private final ShipmentRepository shipments;
    private final RmaRepository rmas;
    private final ApprovalRepository approvals;
    private final ProductionRecordRepository records;
    private final InspectionResultRepository inspections;
    private final StatusHistoryRepository history;

    public DashboardService(ProgramRepository programs, ProjectRepository projects, WorkOrderRepository workOrders,
                            NcrRepository ncrs, CapaRepository capas, InventoryItemRepository inventory,
                            ShipmentRepository shipments, RmaRepository rmas, ApprovalRepository approvals,
                            ProductionRecordRepository records, InspectionResultRepository inspections,
                            StatusHistoryRepository history) {
        this.programs = programs;
        this.projects = projects;
        this.workOrders = workOrders;
        this.ncrs = ncrs;
        this.capas = capas;
        this.inventory = inventory;
        this.shipments = shipments;
        this.rmas = rmas;
        this.approvals = approvals;
        this.records = records;
        this.inspections = inspections;
        this.history = history;
    }

    public Map<String, Object> summary(AppUser u) {
        List<Program> pg = Specs.visible(programs, u);
        List<Project> pj = Specs.visible(projects, u);
        List<WorkOrder> wo = Specs.visible(workOrders, u);
        List<Ncr> nc = Specs.visible(ncrs, u);
        List<Capa> cp = Specs.visible(capas, u);
        List<InventoryItem> inv = Specs.visible(inventory, u);
        List<Shipment> sh = Specs.visible(shipments, u);
        List<Rma> rm = Specs.visible(rmas, u);
        List<Approval> ap = Specs.visible(approvals, u);
        List<ProductionRecord> pr = Specs.visible(records, u);
        List<InspectionResult> ir = Specs.visible(inspections, u);

        long openNcr = nc.stream().filter(n -> !"CLOSED".equals(n.getStatus())).count();
        long openCapa = cp.stream().filter(c -> !"CLOSED".equals(c.getStatus()) && !"VERIFIED".equals(c.getStatus())).count();
        int planned = wo.stream().mapToInt(w -> nz(w.getQtyPlanned())).sum();
        int done = wo.stream().mapToInt(w -> nz(w.getQtyCompleted())).sum();
        int available = inv.stream().mapToInt(i -> nz(i.getOnHand()) - nz(i.getAllocated())).sum();

        Map<String, Object> kpis = map(
                "totalPrograms", pg.size(),
                "activeProjects", pj.stream().filter(p -> "ACTIVE".equals(p.getStatus())).count(),
                "productionCompletionPct", pct(done, planned),
                "totalWorkOrders", wo.size(),
                "qualityIssues", openNcr,
                "pendingNcrCapa", openNcr + openCapa,
                "inventoryAvailable", available,
                "activeShipments", sh.stream().filter(s -> !"DELIVERED".equals(s.getStatus()) && !"CANCELLED".equals(s.getStatus())).count(),
                "openRma", rm.stream().filter(r -> !"CLOSED".equals(r.getStatus()) && !"REJECTED".equals(r.getStatus())).count(),
                "pendingApprovals", ap.stream().filter(a -> "PENDING".equals(a.getStatus())).count());

        // output vs plan for the last 14 recorded days
        Map<LocalDate, int[]> byDay = new TreeMap<>();
        for (ProductionRecord r : pr) {
            if (r.getRecordDate() == null) continue;
            int[] a = byDay.computeIfAbsent(r.getRecordDate(), d -> new int[2]);
            a[0] += nz(r.getPlannedOutput());
            a[1] += nz(r.getActualOutput());
        }
        List<Map<String, Object>> outputVsPlan = byDay.entrySet().stream().skip(Math.max(0, byDay.size() - 14))
                .map(e -> map("date", e.getKey().toString(), "planned", e.getValue()[0], "actual", e.getValue()[1])).collect(Collectors.toList());

        List<Map<String, Object>> pareto = sumBy(ir, i -> i.getDefectMode() == null ? "Other" : i.getDefectMode(), i -> nz(i.getDefects()))
                .stream().sorted((a, b) -> ((Integer) b.get("value")).compareTo((Integer) a.get("value"))).limit(6).toList();

        List<Map<String, Object>> recent = history.findAll(Specs.<StatusHistory>scope(u),
                PageRequest.of(0, 8, Sort.by(Sort.Direction.DESC, "id"))).stream()
                .map(h -> map("when", h.getCreatedAt(), "text", h.getEntityType() + " #" + h.getEntityId() + ": "
                        + (h.getOldStatus() == null ? "" : h.getOldStatus() + " → ") + h.getNewStatus(), "by", h.getChangedBy())).toList();

        return map("kpis", kpis,
                "projectHealth", countBy(pj, Project::getHealth),
                "workOrderStatus", countBy(wo, WorkOrder::getStatus),
                "shipmentStatus", countBy(sh, Shipment::getStatus),
                "ncrBySeverity", countBy(nc.stream().filter(n -> !"CLOSED".equals(n.getStatus())).toList(), Ncr::getSeverity),
                "outputVsPlan", outputVsPlan,
                "defectPareto", pareto,
                "recentActivity", recent);
    }
}
