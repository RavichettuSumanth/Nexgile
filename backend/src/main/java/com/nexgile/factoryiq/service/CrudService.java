package com.nexgile.factoryiq.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.nexgile.factoryiq.entity.BaseEntity;
import com.nexgile.factoryiq.entity.CustomerScoped;
import com.nexgile.factoryiq.entity.GlobalVisible;
import com.nexgile.factoryiq.entity.StatusTracked;
import com.nexgile.factoryiq.exception.ApiException;
import com.nexgile.factoryiq.repository.BaseRepository;
import com.nexgile.factoryiq.security.AppUser;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;

/**
 * Generic business layer used by every simple module (NCR, shipments, suppliers ...).
 * - list/get/create/update/delete
 * - customer segregation on every call
 * - bean validation on every save
 * - status changes are written to status_history, and notifications are raised
 */
public class CrudService<T extends BaseEntity> {
    private static final Set<String> PROTECTED = Set.of("id", "createdAt", "updatedAt");

    private final BaseRepository<T> repo;
    private final Class<T> type;
    private final CrudSupport s;

    public CrudService(BaseRepository<T> repo, Class<T> type, CrudSupport support) {
        this.repo = repo;
        this.type = type;
        this.s = support;
    }

    public Class<T> type() {
        return type;
    }

    public Page<T> list(AppUser user, String q, Map<String, String> params, Pageable pageable) {
        return repo.findAll(Specs.build(type, user, q, params), pageable);
    }

    /** Every visible row (used by exports, dashboards and search). */
    public List<T> listAll(AppUser user, String q, Map<String, String> params) {
        return repo.findAll(Specs.build(type, user, q, params));
    }

    public T get(AppUser user, Long id) {
        T e = repo.findById(id).orElseThrow(() -> ApiException.notFound(type.getSimpleName()));
        assertVisible(user, e);
        return e;
    }

    public T create(AppUser user, JsonNode body, BiConsumer<T, AppUser> beforeSave) {
        return s.tx.execute(status -> {
            T e = read(body, null, user);
            if (e instanceof CustomerScoped cs && user.external()) cs.setCustomerId(user.customerId());
            if (beforeSave != null) beforeSave.accept(e, user);
            validate(e);
            T saved = repo.save(e);
            s.afterSave(saved, null, true, user);
            return saved;
        });
    }

    public T update(AppUser user, Long id, JsonNode body, BiConsumer<T, AppUser> beforeSave) {
        return s.tx.execute(status -> {
            T e = get(user, id);
            String oldStatus = e instanceof StatusTracked st ? st.getStatus() : null;
            Long customerId = e instanceof CustomerScoped cs ? cs.getCustomerId() : null;
            read(body, e, user);
            // customer ownership can only be changed by internal staff
            if (e instanceof CustomerScoped cs && user.external()) cs.setCustomerId(customerId);
            if (beforeSave != null) beforeSave.accept(e, user);
            validate(e);
            T saved = repo.save(e);
            s.afterSave(saved, oldStatus, false, user);
            return saved;
        });
    }

    public void delete(AppUser user, Long id) {
        s.tx.executeWithoutResult(status -> repo.delete(get(user, id)));
    }

    // ---- helpers
    private T read(JsonNode body, T target, AppUser user) {
        if (body == null || !body.isObject()) throw ApiException.badRequest("Request body must be a JSON object");
        ObjectNode copy = body.deepCopy();
        PROTECTED.forEach(copy::remove);
        try {
            return target == null ? s.mapper.treeToValue(copy, type) : s.mapper.readerForUpdating(target).readValue(copy);
        } catch (JsonProcessingException ex) {
            throw ApiException.badRequest("Invalid data: " + ex.getOriginalMessage());
        } catch (java.io.IOException ex) {
            throw ApiException.badRequest("Invalid data: " + ex.getMessage());
        }
    }

    private void validate(T e) {
        Set<ConstraintViolation<T>> v = s.validator.validate(e);
        if (!v.isEmpty()) throw new ConstraintViolationException(v);
    }

    /** Hides rows of other customers (answers 404 so their existence is not revealed). */
    public void assertVisible(AppUser user, T e) {
        if (user == null || user.internal() || !(e instanceof CustomerScoped cs)) return;
        boolean own = user.customerId() != null && user.customerId().equals(cs.getCustomerId());
        boolean global = e instanceof GlobalVisible && cs.getCustomerId() == null;
        if (!own && !global) throw ApiException.notFound(type.getSimpleName());
    }
}
