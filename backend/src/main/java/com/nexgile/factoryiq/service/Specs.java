package com.nexgile.factoryiq.service;

import com.nexgile.factoryiq.entity.CustomerScoped;
import com.nexgile.factoryiq.entity.GlobalVisible;
import com.nexgile.factoryiq.security.AppUser;
import jakarta.persistence.Column;
import jakarta.persistence.criteria.Predicate;
import com.nexgile.factoryiq.repository.BaseRepository;
import org.springframework.data.jpa.domain.Specification;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Builds the dynamic WHERE clause: customer scope + text search + column filters. */
public final class Specs {
    private Specs() {
    }

    public static final Set<String> RESERVED = Set.of("page", "size", "sort", "q");

    /** Customer segregation. External users only see rows of their own customer; internal staff see everything. */
    public static <T> Specification<T> scope(AppUser user) {
        return (root, query, cb) -> {
            Class<?> type = root.getJavaType();
            if (user == null || user.internal() || !CustomerScoped.class.isAssignableFrom(type)) return cb.conjunction();
            if (user.customerId() == null) return cb.disjunction();      // external user without a customer sees nothing
            Predicate own = cb.equal(root.get("customerId"), user.customerId());
            return GlobalVisible.class.isAssignableFrom(type) ? cb.or(own, cb.isNull(root.get("customerId"))) : own;
        };
    }

    /** All rows the user may see (used by dashboards and analytics). */
    public static <T> List<T> visible(BaseRepository<T> repo, AppUser user) {
        return repo.findAll(Specs.<T>scope(user));
    }

    public static <T> Specification<T> build(Class<T> type, AppUser user, String q, Map<String, String> params) {
        Specification<T> spec = scope(user);
        if (q != null && !q.isBlank()) {
            List<String> fields = searchableFields(type);
            String like = "%" + q.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> {
                List<Predicate> ors = new ArrayList<>();
                for (String f : fields) ors.add(cb.like(cb.lower(root.get(f)), like));
                return ors.isEmpty() ? cb.conjunction() : cb.or(ors.toArray(new Predicate[0]));
            });
        }
        for (Map.Entry<String, String> e : params.entrySet()) {
            if (RESERVED.contains(e.getKey()) || e.getValue() == null || e.getValue().isBlank()) continue;
            Field f = findField(type, e.getKey());
            if (f == null) continue;
            List<Object> values = new ArrayList<>();
            for (String part : e.getValue().split(",")) values.add(convert(f.getType(), part.trim()));
            String name = e.getKey();
            spec = spec.and((root, query, cb) -> values.size() == 1 ? cb.equal(root.get(name), values.get(0)) : root.get(name).in(values));
        }
        return spec;
    }

    /** Short text columns (<= 255) are searched with LIKE; long text and hidden fields are skipped. */
    public static List<String> searchableFields(Class<?> type) {
        List<String> out = new ArrayList<>();
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                Column col = f.getAnnotation(Column.class);
                if (f.getType() == String.class && col != null && col.length() <= 255 && !f.getName().endsWith("Hash")
                        && !f.getName().equals("storedName")) out.add(f.getName());
            }
        }
        return out;
    }

    public static Field findField(Class<?> type, String name) {
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                return Modifier.isStatic(f.getModifiers()) ? null : f;
            } catch (NoSuchFieldException ignored) {
            }
        }
        return null;
    }

    private static Object convert(Class<?> t, String v) {
        if (t == Long.class) return Long.valueOf(v);
        if (t == Integer.class) return Integer.valueOf(v);
        if (t == Boolean.class) return Boolean.valueOf(v);
        if (t == BigDecimal.class) return new BigDecimal(v);
        if (t == LocalDate.class) return LocalDate.parse(v);
        return v;
    }
}
