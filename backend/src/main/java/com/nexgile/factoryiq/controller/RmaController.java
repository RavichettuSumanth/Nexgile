package com.nexgile.factoryiq.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.nexgile.factoryiq.dto.ApiResponse;
import com.nexgile.factoryiq.entity.RepairCase;
import com.nexgile.factoryiq.entity.Rma;
import com.nexgile.factoryiq.exception.ApiException;
import com.nexgile.factoryiq.repository.RepairCaseRepository;
import com.nexgile.factoryiq.repository.RmaRepository;
import com.nexgile.factoryiq.security.AppUser;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * RMA workflow: REQUESTED -> APPROVED (label issued) -> IN_TRANSIT -> RECEIVED (triage routing)
 * -> IN_REPAIR (repair case opened) -> TESTING -> SHIPPED_BACK -> CLOSED.
 * Customers raise and follow RMAs (self service); only staff move them along.
 */
@RestController
@RequestMapping("/api/rma")
public class RmaController extends CrudController<Rma> {
    public static final List<String> FLOW = List.of("REQUESTED", "APPROVED", "IN_TRANSIT", "RECEIVED", "IN_REPAIR", "TESTING", "SHIPPED_BACK", "CLOSED");
    private final RepairCaseRepository repairs;

    public RmaController(RmaRepository repo, CrudSupport support, RepairCaseRepository repairs) {
        super(repo, Rma.class, support);
        this.repairs = repairs;
    }

    @Override
    protected void beforeSave(Rma r, AppUser user) {
        if (r.getId() == null) {
            if (r.getRmaNumber() == null || r.getRmaNumber().isBlank())
                r.setRmaNumber("RMA-" + LocalDate.now().getYear() + "-" + ThreadLocalRandom.current().nextInt(1000, 10000));
            if (r.getRequestedDate() == null) r.setRequestedDate(LocalDate.now());
            if (user.external()) r.setStatus("REQUESTED");           // customers cannot skip the approval step
        }
    }

    @Override
    @PutMapping("/{id}")
    public ApiResponse<Rma> update(@PathVariable Long id, @RequestBody JsonNode body, @AuthenticationPrincipal AppUser user) {
        if (user.external()) throw ApiException.forbidden("RMAs are updated by the service team");
        return super.update(id, body, user);
    }

    @PostMapping("/{id}/advance")
    public ApiResponse<Rma> advance(@PathVariable Long id, @AuthenticationPrincipal AppUser user) {
        if (user.external()) throw ApiException.forbidden("Only the service team can advance an RMA");
        Rma r = service.get(user, id);
        int i = FLOW.indexOf(r.getStatus());
        if (i < 0 || i == FLOW.size() - 1) throw ApiException.conflict("RMA is already " + r.getStatus());
        String next = FLOW.get(i + 1);
        ObjectNode changes = JsonNodeFactory.instance.objectNode().put("status", next);
        switch (next) {
            case "APPROVED" -> changes.put("labelCode", "LBL-" + r.getRmaNumber());
            case "RECEIVED" -> changes.put("triageRoute", "WARRANTY".equalsIgnoreCase(r.getReasonCode()) ? "Warranty desk"
                    : "DOA".equalsIgnoreCase(r.getReasonCode()) ? "Quality engineering" : "Repair bay");
            case "SHIPPED_BACK" -> changes.put("outboundTracking", "OUT-" + r.getRmaNumber());
            default -> {
            }
        }
        if ("IN_REPAIR".equals(next) && repairs.count((root, q, cb) -> cb.equal(root.get("rmaId"), r.getId())) == 0) {
            RepairCase rc = new RepairCase();
            rc.setRmaId(r.getId());
            rc.setCustomerId(r.getCustomerId());
            repairs.save(rc);
        }
        return ApiResponse.ok("RMA moved to " + next, service.update(user, id, changes, null));
    }
}
