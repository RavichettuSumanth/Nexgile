package com.nexgile.factoryiq.service;

import com.nexgile.factoryiq.entity.*;
import com.nexgile.factoryiq.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Event-triggered notifications:
 *  - on save: major NCRs, shipment exceptions, ECO changes, red projects, delayed milestones / work orders
 *  - on schedule (scan): certification expiry, late purchase orders, late shipments, stock below minimum
 * Duplicate unread alerts are suppressed.
 */
@Service
public class NotificationService {
    private final NotificationRepository repo;
    private final CertificationRepository certs;
    private final PurchaseOrderRepository pos;
    private final ShipmentRepository shipments;
    private final InventoryItemRepository inventory;

    public NotificationService(NotificationRepository repo, CertificationRepository certs, PurchaseOrderRepository pos,
                               ShipmentRepository shipments, InventoryItemRepository inventory) {
        this.repo = repo;
        this.certs = certs;
        this.pos = pos;
        this.shipments = shipments;
        this.inventory = inventory;
    }

    public void onSaved(BaseEntity e, boolean isNew) {
        switch (e) {
            case Ncr n when isNew && ("MAJOR".equals(n.getSeverity()) || "CRITICAL".equals(n.getSeverity())) ->
                    push(n.getCustomerId(), "QUALITY", "Quality issue: " + n.getTitle(),
                            n.getNcrNumber() + " raised with severity " + n.getSeverity(), "/quality");
            case Shipment s when "EXCEPTION".equals(s.getStatus()) || "DELAYED".equals(s.getStatus())
                    || (s.getExceptionNote() != null && !s.getExceptionNote().isBlank()) ->
                    push(s.getCustomerId(), "SHIPMENT", "Shipment exception: " + s.getShipmentNo(),
                            s.getExceptionNote() == null ? "Shipment is " + s.getStatus() : s.getExceptionNote(), "/supply");
            case Eco c ->
                    push(c.getCustomerId(), "ECO", "ECO change: " + c.getEcoNumber() + " (" + c.getStatus() + ")",
                            c.getTitle(), "/projects");
            case Project p when "RED".equals(p.getHealth()) ->
                    push(p.getCustomerId(), "DELAY", "Project at risk: " + p.getName(),
                            p.getDelayReason() == null ? "Health turned RED" : p.getDelayReason(), "/projects");
            case Milestone m when "DELAYED".equals(m.getStatus()) ->
                    push(m.getCustomerId(), "DELAY", "Milestone delayed: " + m.getName(),
                            m.getDelayReason() == null ? "Milestone is behind plan" : m.getDelayReason(), "/projects");
            case WorkOrder w when "DELAYED".equals(w.getStatus()) ->
                    push(w.getCustomerId(), "DELAY", "Work order delayed: " + w.getWoNumber(), "Production is behind plan", "/production");
            default -> {
            }
        }
    }

    public void push(Long customerId, String kind, String title, String message, String link) {
        if (repo.existsByTitleAndCustomerIdAndReadFlagFalse(title, customerId)) return;
        Notification n = new Notification();
        n.setCustomerId(customerId);
        n.setKind(kind);
        n.setTitle(title);
        n.setMessage(message);
        n.setLink(link);
        repo.save(n);
    }

    /** Periodic risk scan. Returns the number of checks that raised an alert (for the manual "scan now" button). */
    @Transactional
    public int scanRisks() {
        LocalDate today = LocalDate.now();
        int raised = 0;
        for (Certification c : certs.findAll()) {
            if (c.getExpiryDate() == null) continue;
            long days = ChronoUnit.DAYS.between(today, c.getExpiryDate());
            if (days < 0) {
                c.setStatus("EXPIRED");
                push(null, "CERTIFICATION", "Certification expired: " + c.getName(), "Expired on " + c.getExpiryDate(), "/quality");
                raised++;
            } else if (days <= 90) {
                c.setStatus("EXPIRING");
                push(null, "CERTIFICATION", "Certification expiring: " + c.getName(), "Expires in " + days + " days (" + c.getExpiryDate() + ")", "/quality");
                raised++;
            }
        }
        for (PurchaseOrder po : pos.findAll()) {
            if (po.getReceivedDate() == null && po.getPromisedDate() != null && po.getPromisedDate().isBefore(today)
                    && !"CANCELLED".equals(po.getStatus()) && !"CLOSED".equals(po.getStatus())) {
                push(po.getCustomerId(), "DELAY", "Delivery delay: PO " + po.getPoNumber(),
                        "Promised " + po.getPromisedDate() + " and not yet received", "/supply");
                raised++;
            }
        }
        for (Shipment s : shipments.findAll()) {
            if (s.getDeliveredDate() == null && s.getEta() != null && s.getEta().isBefore(today)
                    && !"DELIVERED".equals(s.getStatus())) {
                push(s.getCustomerId(), "SHIPMENT", "Shipment past ETA: " + s.getShipmentNo(),
                        "ETA was " + s.getEta() + ", status " + s.getStatus(), "/supply");
                raised++;
            }
        }
        for (InventoryItem i : inventory.findAll()) {
            int available = nz(i.getOnHand()) - nz(i.getAllocated());
            if (nz(i.getMinQty()) > 0 && available < nz(i.getMinQty())) {
                push(i.getCustomerId(), "SUPPLY", "Low stock: " + i.getPartNumber(),
                        "Available " + available + " is below minimum " + i.getMinQty(), "/supply");
                raised++;
            }
        }
        return raised;
    }

    private static int nz(Integer v) {
        return v == null ? 0 : v;
    }
}
