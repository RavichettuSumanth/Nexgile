package com.nexgile.factoryiq.controller;

import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.nexgile.factoryiq.dto.ApiResponse;
import com.nexgile.factoryiq.dto.DecisionRequest;
import com.nexgile.factoryiq.entity.*;
import com.nexgile.factoryiq.exception.ApiException;
import com.nexgile.factoryiq.repository.*;
import com.nexgile.factoryiq.security.AppUser;
import com.nexgile.factoryiq.service.CrudSupport;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/** Approval workflow: documents, stage gates, ECOs and repair quotes are approved/rejected here. */
@RestController
@RequestMapping("/api/approvals")
public class ApprovalController extends CrudController<Approval> {
    private final DocumentRepository documents;
    private final StageGateRepository gates;
    private final EcoRepository ecos;
    private final RepairCaseRepository repairs;

    public ApprovalController(ApprovalRepository repo, CrudSupport support, DocumentRepository documents,
                              StageGateRepository gates, EcoRepository ecos, RepairCaseRepository repairs) {
        super(repo, Approval.class, support);
        this.documents = documents;
        this.gates = gates;
        this.ecos = ecos;
        this.repairs = repairs;
    }

    @PostMapping("/{id}/decide")
    @Transactional
    public ApiResponse<Approval> decide(@PathVariable Long id, @Valid @RequestBody DecisionRequest req,
                                        @AuthenticationPrincipal AppUser user) {
        Approval a = service.get(user, id);
        if (!"PENDING".equals(a.getStatus())) throw ApiException.conflict("This approval was already decided");
        if (a.getApproverRole() != null && !a.getApproverRole().equals(user.roleCode()) && !user.admin() && user.external())
            throw ApiException.forbidden("This approval is assigned to the " + a.getApproverRole() + " role");
        boolean ok = "APPROVED".equals(req.decision());
        if (a.getEntityId() != null) {
            switch (a.getEntityType()) {
                case "DOCUMENT" -> documents.findById(a.getEntityId()).ifPresent(d -> {
                    d.setStatus(ok ? "APPROVED" : "REJECTED");
                    documents.save(d);
                });
                case "STAGE_GATE" -> gates.findById(a.getEntityId()).ifPresent(g -> {
                    g.setStatus(ok ? "PASSED" : "FAILED");
                    gates.save(g);
                });
                case "ECO" -> ecos.findById(a.getEntityId()).ifPresent(e -> {
                    e.setStatus(ok ? "APPROVED" : "REJECTED");
                    ecos.save(e);
                });
                case "REPAIR_QUOTE" -> repairs.findById(a.getEntityId()).ifPresent(r -> {
                    r.setQuoteStatus(ok ? "APPROVED" : "DECLINED");
                    r.setStatus(ok ? "IN_REPAIR" : "CLOSED");
                    repairs.save(r);
                });
                default -> {
                }
            }
        }
        ObjectNode changes = JsonNodeFactory.instance.objectNode().put("status", req.decision())
                .put("decisionNote", req.note()).put("decidedBy", user.fullName())
                .put("decidedAt", LocalDateTime.now().toString());
        return ApiResponse.ok(ok ? "Approved" : "Rejected", service.update(user, id, changes, null));
    }

    @Override
    protected boolean externalCanUpdate() {
        return false;
    }

    @Override
    protected boolean externalCanCreate() {
        return false;
    }
}
