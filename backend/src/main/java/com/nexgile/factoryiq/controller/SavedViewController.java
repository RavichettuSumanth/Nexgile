package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.dto.ApiResponse;
import com.nexgile.factoryiq.entity.SavedView;
import com.nexgile.factoryiq.exception.ApiException;
import com.nexgile.factoryiq.repository.SavedViewRepository;
import com.nexgile.factoryiq.security.AppUser;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Saved filter views per user and page (scopeName e.g. "ncr", "projects") + dashboard widget layouts (scopeName "DASHBOARD"). */
@RestController
@RequestMapping("/api/saved-views")
public class SavedViewController {
    private final SavedViewRepository repo;

    public SavedViewController(SavedViewRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public ApiResponse<List<SavedView>> list(@RequestParam(required = false) String scope, @AuthenticationPrincipal AppUser user) {
        return ApiResponse.ok(repo.findAll((r, q, cb) -> scope == null
                ? cb.equal(r.get("userId"), user.id())
                : cb.and(cb.equal(r.get("userId"), user.id()), cb.equal(r.get("scopeName"), scope))));
    }

    @PostMapping
    public ApiResponse<SavedView> create(@Valid @RequestBody SavedView v, @AuthenticationPrincipal AppUser user) {
        v.setId(null);
        v.setUserId(user.id());
        return ApiResponse.ok("View saved", repo.save(v));
    }

    @PutMapping("/{id}")
    public ApiResponse<SavedView> update(@PathVariable Long id, @RequestBody SavedView body, @AuthenticationPrincipal AppUser user) {
        SavedView v = own(id, user);
        if (body.getName() != null) v.setName(body.getName());
        if (body.getFiltersJson() != null) v.setFiltersJson(body.getFiltersJson());
        return ApiResponse.ok(repo.save(v));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id, @AuthenticationPrincipal AppUser user) {
        repo.delete(own(id, user));
        return ApiResponse.ok("Deleted", null);
    }

    private SavedView own(Long id, AppUser user) {
        return repo.findById(id).filter(v -> v.getUserId().equals(user.id())).orElseThrow(() -> ApiException.notFound("View"));
    }
}
