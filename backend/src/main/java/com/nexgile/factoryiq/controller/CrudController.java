package com.nexgile.factoryiq.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.nexgile.factoryiq.dto.ApiResponse;
import com.nexgile.factoryiq.dto.PageResult;
import com.nexgile.factoryiq.entity.BaseEntity;
import com.nexgile.factoryiq.exception.ApiException;
import com.nexgile.factoryiq.repository.BaseRepository;
import com.nexgile.factoryiq.security.AppUser;
import com.nexgile.factoryiq.service.CrudService;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.util.ClassUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.function.BiConsumer;

/**
 * Base REST controller: GET list/one, POST, PUT, DELETE for one entity.
 * Subclasses only declare their URL (@RequestMapping) and can add extra endpoints or hooks.
 * List query parameters: page, size, sort=field,asc|desc, q=free text, and any entity field as an exact filter
 * (status=OPEN, projectId=3, status=OPEN,CLOSED).
 */
public abstract class CrudController<T extends BaseEntity> {
    protected final CrudService<T> service;

    protected CrudController(BaseRepository<T> repository, Class<T> type, CrudSupport support) {
        this.service = new CrudService<>(repository, type, support);
        var mapping = AnnotatedElementUtils.findMergedAnnotation(ClassUtils.getUserClass(getClass()), RequestMapping.class);
        if (mapping != null && mapping.value().length > 0) support.register(mapping.value()[0].replace("/api/", ""), service);
    }

    /** Override and return true for tables that are written only by the system (e.g. status history). */
    protected boolean readOnly() {
        return false;
    }

    /** Customer-side users may create rows here (self service)? Override to false where only staff may create. */
    protected boolean externalCanCreate() {
        return true;
    }

    /** Customer-side users may edit existing rows here? Workflow fields (status, approvals) must not be self-editable. */
    protected boolean externalCanUpdate() {
        return true;
    }

    /** Optional hook run right before an entity is saved (set defaults, generate numbers ...). */
    protected void beforeSave(T entity, AppUser user) {
    }

    @GetMapping
    public ApiResponse<PageResult<T>> list(@RequestParam Map<String, String> params,
                                           @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable,
                                           @AuthenticationPrincipal AppUser user) {
        return ApiResponse.ok(PageResult.of(service.list(user, params.get("q"), params, pageable)));
    }

    @GetMapping("/{id}")
    public ApiResponse<T> get(@PathVariable Long id, @AuthenticationPrincipal AppUser user) {
        return ApiResponse.ok(service.get(user, id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<T> create(@RequestBody JsonNode body, @AuthenticationPrincipal AppUser user) {
        assertWritable();
        if (user.external() && !externalCanCreate()) throw ApiException.forbidden("Only staff can create this record");
        BiConsumer<T, AppUser> hook = this::beforeSave;
        return ApiResponse.ok("Created", service.create(user, body, hook));
    }

    @PutMapping("/{id}")
    public ApiResponse<T> update(@PathVariable Long id, @RequestBody JsonNode body, @AuthenticationPrincipal AppUser user) {
        assertWritable();
        if (user.external() && !externalCanUpdate()) throw ApiException.forbidden("Only staff can change this record");
        BiConsumer<T, AppUser> hook = this::beforeSave;
        return ApiResponse.ok("Updated", service.update(user, id, body, hook));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id, @AuthenticationPrincipal AppUser user) {
        assertWritable();
        service.delete(user, id);
        return ApiResponse.ok("Deleted", null);
    }

    private void assertWritable() {
        if (readOnly()) throw new ApiException(HttpStatus.METHOD_NOT_ALLOWED, "This resource is read-only");
    }
}
