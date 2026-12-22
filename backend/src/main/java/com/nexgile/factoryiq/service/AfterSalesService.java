package com.nexgile.factoryiq.service;

import com.nexgile.factoryiq.entity.*;
import com.nexgile.factoryiq.repository.*;
import com.nexgile.factoryiq.security.AppUser;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static com.nexgile.factoryiq.service.Stats.*;

/** After-sales KPIs: RMA pipeline, turnaround, warranty failure trends, spare parts and EOL notices. */
@Service
public class AfterSalesService {
    private final RmaRepository rmas;
    private final WarrantyClaimRepository claims;
    private final SparePartRepository parts;
    private final EolNoticeRepository eol;

    public AfterSalesService(RmaRepository rmas, WarrantyClaimRepository claims, SparePartRepository parts, EolNoticeRepository eol) {
        this.rmas = rmas;
        this.claims = claims;
        this.parts = parts;
        this.eol = eol;
    }

    public Map<String, Object> overview(AppUser u) {
        List<Rma> rm = Specs.visible(rmas, u);
        List<WarrantyClaim> wc = Specs.visible(claims, u);
        List<EolNotice> en = Specs.visible(eol, u);
        double turnaround = rm.stream().filter(r -> "CLOSED".equals(r.getStatus()) && r.getRequestedDate() != null && r.getUpdatedAt() != null)
                .mapToLong(r -> ChronoUnit.DAYS.between(r.getRequestedDate(), r.getUpdatedAt().toLocalDate())).average().orElse(0);
        BigDecimal claimed = wc.stream().map(c -> c.getAmount() == null ? BigDecimal.ZERO : c.getAmount()).reduce(BigDecimal.ZERO, BigDecimal::add);
        Map<String, Object> kpis = map("openRma", rm.stream().filter(r -> !"CLOSED".equals(r.getStatus()) && !"REJECTED".equals(r.getStatus())).count(),
                "avgTurnaroundDays", round(turnaround, 1), "warrantyClaims", wc.size(), "claimedAmount", claimed,
                "lowStockSpares", parts.findAll().stream().filter(p -> nz(p.getStockQty()) < 10).count(),
                "activeEolNotices", en.stream().filter(e -> !"CLOSED".equals(e.getStatus())).count());
        return map("kpis", kpis,
                "rmaByStatus", countBy(rm, Rma::getStatus),
                "rmaByReason", countBy(rm, Rma::getReasonCode),
                "failureModes", countBy(wc, WarrantyClaim::getFailureMode),
                "claimsByStatus", countBy(wc, WarrantyClaim::getStatus));
    }
}
