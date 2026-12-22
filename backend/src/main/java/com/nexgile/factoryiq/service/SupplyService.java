package com.nexgile.factoryiq.service;

import com.nexgile.factoryiq.entity.*;
import com.nexgile.factoryiq.repository.*;
import com.nexgile.factoryiq.security.AppUser;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

import static com.nexgile.factoryiq.service.Stats.*;

/** Supply chain overview: PO status, supplier scorecards, stock position, logistics, obsolescence, forecast accuracy. */
@Service
public class SupplyService {
    private final PurchaseOrderRepository pos;
    private final SupplierRepository suppliers;
    private final InventoryItemRepository inventory;
    private final ShipmentRepository shipments;
    private final ForecastRepository forecasts;

    public SupplyService(PurchaseOrderRepository pos, SupplierRepository suppliers, InventoryItemRepository inventory,
                         ShipmentRepository shipments, ForecastRepository forecasts) {
        this.pos = pos;
        this.suppliers = suppliers;
        this.inventory = inventory;
        this.shipments = shipments;
        this.forecasts = forecasts;
    }

    public Map<String, Object> overview(AppUser u) {
        LocalDate today = LocalDate.now();
        List<PurchaseOrder> po = Specs.visible(pos, u);
        List<InventoryItem> inv = Specs.visible(inventory, u);
        List<Shipment> sh = Specs.visible(shipments, u);
        List<Forecast> fc = Specs.visible(forecasts, u);

        long late = po.stream().filter(p -> p.getReceivedDate() == null && p.getPromisedDate() != null && p.getPromisedDate().isBefore(today)
                && !"CANCELLED".equals(p.getStatus())).count();
        int onHand = inv.stream().mapToInt(i -> nz(i.getOnHand())).sum();
        int allocated = inv.stream().mapToInt(i -> nz(i.getAllocated())).sum();
        int consignment = inv.stream().mapToInt(i -> nz(i.getConsignmentQty())).sum();

        // lead-time trend: average lead days per order month
        Map<String, double[]> trend = new TreeMap<>();
        for (PurchaseOrder p : po) {
            if (p.getOrderDate() == null || p.getLeadTimeDays() == null) continue;
            double[] a = trend.computeIfAbsent(p.getOrderDate().toString().substring(0, 7), k -> new double[2]);
            a[0] += p.getLeadTimeDays();
            a[1]++;
        }
        List<Map<String, Object>> belowMin = inv.stream().filter(i -> nz(i.getMinQty()) > 0 && nz(i.getOnHand()) - nz(i.getAllocated()) < nz(i.getMinQty()))
                .map(i -> map("id", i.getId(), "partNumber", i.getPartNumber(), "available", nz(i.getOnHand()) - nz(i.getAllocated()), "min", i.getMinQty())).toList();

        List<Map<String, Object>> accuracy = new ArrayList<>();
        double accSum = 0;
        int accN = 0;
        for (Forecast f : fc) {
            if (f.getActualQty() == null || f.getActualQty() == 0) continue;
            double a = Math.max(0, 100 - Math.abs(f.getActualQty() - nz(f.getForecastQty())) * 100.0 / f.getActualQty());
            accSum += a;
            accN++;
            accuracy.add(map("partNumber", f.getPartNumber(), "period", f.getForecastPeriod(), "forecast", f.getForecastQty(),
                    "mrp", f.getMrpQty(), "committed", f.getCommittedQty(), "actual", f.getActualQty(), "accuracyPct", round(a, 1)));
        }

        Map<String, Object> kpis = map("openPos", po.stream().filter(p -> !"RECEIVED".equals(p.getStatus()) && !"CANCELLED".equals(p.getStatus()) && !"CLOSED".equals(p.getStatus())).count(),
                "latePos", late, "suppliers", suppliers.count(),
                "avgLeadDays", round(po.stream().filter(p -> p.getLeadTimeDays() != null).mapToInt(PurchaseOrder::getLeadTimeDays).average().orElse(0), 1),
                "activeShipments", sh.stream().filter(s -> !"DELIVERED".equals(s.getStatus())).count(),
                "shipmentExceptions", sh.stream().filter(s -> "EXCEPTION".equals(s.getStatus()) || "DELAYED".equals(s.getStatus())).count(),
                "forecastAccuracyPct", accN == 0 ? null : round(accSum / accN, 1));

        return map("kpis", kpis,
                "poStatus", countBy(po, PurchaseOrder::getStatus),
                "incomingInspection", countBy(po, PurchaseOrder::getIncomingInspection),
                "leadTimeTrend", trend.entrySet().stream().map(e -> map("month", e.getKey(), "avgDays", round(e.getValue()[0] / e.getValue()[1], 1))).toList(),
                "supplierScorecards", suppliers.findAll().stream().map(s -> map("id", s.getId(), "name", s.getName(), "rating", s.getRating(),
                        "onTimePct", s.getOnTimePct(), "qualityPct", s.getQualityPct(), "avgLeadDays", s.getAvgLeadDays(), "status", s.getStatus())).toList(),
                "stock", map("global", onHand, "allocated", allocated, "available", onHand - allocated, "consignment", consignment),
                "belowMinimum", belowMin,
                "lifecycle", countBy(inv, InventoryItem::getLifecycle),
                "shipmentStatus", countBy(sh, Shipment::getStatus),
                "forecastAccuracy", accuracy);
    }
}
