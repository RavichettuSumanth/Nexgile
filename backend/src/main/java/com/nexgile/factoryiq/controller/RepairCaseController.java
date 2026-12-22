package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.dto.ApiResponse;
import com.nexgile.factoryiq.entity.Approval;
import com.nexgile.factoryiq.entity.RepairCase;
import com.nexgile.factoryiq.exception.ApiException;
import com.nexgile.factoryiq.repository.ApprovalRepository;
import com.nexgile.factoryiq.repository.RepairCaseRepository;
import com.nexgile.factoryiq.security.AppUser;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

/** Repair visibility: diagnostics, quote + approval workflow, repair actions, final test, outbound tracking. */
@RestController
@RequestMapping("/api/repairs")
public class RepairCaseController extends CrudController<RepairCase> {
    private final RepairCaseRepository repairs;
    private final ApprovalRepository approvals;

    public RepairCaseController(RepairCaseRepository repo, CrudSupport support, ApprovalRepository approvals) {
        super(repo, RepairCase.class, support);
        this.repairs = repo;
        this.approvals = approvals;
    }

    /** Staff sends a quote to the customer; the customer approves or declines it from the Approvals tab. */
    @PostMapping("/{id}/request-quote")
    @Transactional
    public ApiResponse<RepairCase> requestQuote(@PathVariable Long id, @RequestBody Map<String, Object> body,
                                                @AuthenticationPrincipal AppUser user) {
        if (user.external()) throw ApiException.forbidden("Only the service team can issue quotes");
        RepairCase r = service.get(user, id);
        Object amount = body.get("amount");
        if (amount == null) throw ApiException.badRequest("amount is required");
        r.setQuoteAmount(new BigDecimal(String.valueOf(amount)));
        r.setQuoteStatus("PENDING");
        r.setStatus("AWAITING_APPROVAL");
        repairs.save(r);
        Approval a = new Approval();
        a.setCustomerId(r.getCustomerId());
        a.setEntityType("REPAIR_QUOTE");
        a.setEntityId(r.getId());
        a.setTitle("Repair quote " + r.getQuoteAmount() + " for case #" + r.getId());
        a.setRequestedBy(user.fullName());
        a.setApproverRole("CUSTOMER");
        approvals.save(a);
        return ApiResponse.ok("Quote sent for approval", r);
    }
}
