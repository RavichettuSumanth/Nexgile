package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.dto.ApiResponse;
import com.nexgile.factoryiq.dto.PageResult;
import com.nexgile.factoryiq.entity.Notification;
import com.nexgile.factoryiq.exception.ApiException;
import com.nexgile.factoryiq.repository.NotificationRepository;
import com.nexgile.factoryiq.security.AppUser;
import com.nexgile.factoryiq.service.NotificationService;
import com.nexgile.factoryiq.service.Specs;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** Notification history with read/unread. Customer scope + "addressed to me or to everybody". */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationRepository repo;
    private final NotificationService service;

    public NotificationController(NotificationRepository repo, NotificationService service) {
        this.repo = repo;
        this.service = service;
    }

    private Specification<Notification> mine(AppUser u) {
        Specification<Notification> forMe = (r, q, cb) -> cb.or(cb.isNull(r.get("userId")), cb.equal(r.get("userId"), u.id()));
        return Specs.<Notification>scope(u).and(forMe);
    }

    @GetMapping
    public ApiResponse<PageResult<Notification>> list(@RequestParam(required = false) Boolean unread,
                                                      @RequestParam(required = false) String kind,
                                                      @RequestParam(required = false) String q,
                                                      @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable,
                                                      @AuthenticationPrincipal AppUser user) {
        Specification<Notification> spec = mine(user);
        if (Boolean.TRUE.equals(unread)) spec = spec.and((r, qq, cb) -> cb.isFalse(r.get("readFlag")));
        if (kind != null && !kind.isBlank()) spec = spec.and((r, qq, cb) -> cb.equal(r.get("kind"), kind));
        if (q != null && !q.isBlank()) spec = spec.and((r, qq, cb) -> cb.like(cb.lower(r.get("title")), "%" + q.toLowerCase() + "%"));
        return ApiResponse.ok(PageResult.of(repo.findAll(spec, pageable)));
    }

    @GetMapping("/unread-count")
    public ApiResponse<Map<String, Long>> unread(@AuthenticationPrincipal AppUser user) {
        long n = repo.count(mine(user).and((r, q, cb) -> cb.isFalse(r.get("readFlag"))));
        return ApiResponse.ok(Map.of("count", n));
    }

    @PutMapping("/{id}/read")
    public ApiResponse<Notification> markRead(@PathVariable Long id, @RequestParam(defaultValue = "true") boolean read,
                                              @AuthenticationPrincipal AppUser user) {
        Notification n = repo.findOne(mine(user).and((r, q, cb) -> cb.equal(r.get("id"), id))).orElseThrow(() -> ApiException.notFound("Notification"));
        n.setReadFlag(read);
        return ApiResponse.ok(repo.save(n));
    }

    @PostMapping("/read-all")
    public ApiResponse<Map<String, Integer>> readAll(@AuthenticationPrincipal AppUser user) {
        List<Notification> list = repo.findAll(mine(user).and((r, q, cb) -> cb.isFalse(r.get("readFlag"))));
        list.forEach(n -> n.setReadFlag(true));
        repo.saveAll(list);
        return ApiResponse.ok(Map.of("updated", list.size()));
    }

    /** Run the risk checks now (certification expiry, late POs/shipments, low stock). Staff only. */
    @PostMapping("/scan")
    public ApiResponse<Map<String, Integer>> scan(@AuthenticationPrincipal AppUser user) {
        if (user.external()) throw ApiException.forbidden("Only staff can run the risk scan");
        return ApiResponse.ok("Scan complete", Map.of("alertsChecked", service.scanRisks()));
    }
}
