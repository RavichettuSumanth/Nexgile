package com.nexgile.factoryiq.service;

import java.util.*;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;

/** Small helpers shared by the dashboard / analytics services. */
public final class Stats {
    private Stats() {
    }

    public static int nz(Integer v) {
        return v == null ? 0 : v;
    }

    /** [{name, value}] counts per key, ordered by key. */
    public static <T> List<Map<String, Object>> countBy(Collection<T> rows, Function<T, String> key) {
        Map<String, Long> m = rows.stream().collect(Collectors.groupingBy(r -> {
            String k = key.apply(r);
            return k == null || k.isBlank() ? "UNKNOWN" : k;
        }, TreeMap::new, Collectors.counting()));
        List<Map<String, Object>> out = new ArrayList<>();
        m.forEach((k, v) -> out.add(pair(k, v)));
        return out;
    }

    public static <T> List<Map<String, Object>> sumBy(Collection<T> rows, Function<T, String> key, ToIntFunction<T> value) {
        Map<String, Integer> m = new TreeMap<>();
        for (T r : rows) m.merge(key.apply(r) == null ? "UNKNOWN" : key.apply(r), value.applyAsInt(r), Integer::sum);
        List<Map<String, Object>> out = new ArrayList<>();
        m.forEach((k, v) -> out.add(pair(k, v)));
        return out;
    }

    public static Map<String, Object> pair(String name, Object value) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", name);
        m.put("value", value);
        return m;
    }

    public static double pct(double part, double whole) {
        return whole <= 0 ? 0 : Math.round(part * 1000.0 / whole) / 10.0;
    }

    public static double round(double v, int places) {
        double f = Math.pow(10, places);
        return Math.round(v * f) / f;
    }

    /** Ordered map from key/value pairs: map("a", 1, "b", 2). */
    public static Map<String, Object> map(Object... kv) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) m.put((String) kv[i], kv[i + 1]);
        return m;
    }
}
