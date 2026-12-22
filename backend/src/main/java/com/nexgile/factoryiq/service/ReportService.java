package com.nexgile.factoryiq.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.nexgile.factoryiq.entity.BaseEntity;
import com.nexgile.factoryiq.entity.SavedReport;
import com.nexgile.factoryiq.exception.ApiException;
import com.nexgile.factoryiq.repository.SavedReportRepository;
import com.nexgile.factoryiq.security.AppUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;

/** CSV export/import for any resource, saved/shared reports and scheduled exports. */
@Service
public class ReportService {
    private static final Logger log = LoggerFactory.getLogger(ReportService.class);
    private final CrudSupport support;
    private final ObjectMapper mapper;
    private final SavedReportRepository saved;
    private final UserDirectory users;
    private final Path exportDir;

    public ReportService(CrudSupport support, ObjectMapper mapper, SavedReportRepository saved, UserDirectory users,
                         @Value("${app.export-dir:exports}") String exportDir) {
        this.support = support;
        this.mapper = mapper;
        this.saved = saved;
        this.users = users;
        this.exportDir = Path.of(exportDir).toAbsolutePath();
    }

    private CrudService<?> resource(String name) {
        CrudService<?> s = support.service(name);
        if (s == null) throw ApiException.badRequest("Unknown resource '" + name + "'");
        return s;
    }

    public List<String> resources() {
        return support.services().keySet().stream().filter(k -> !k.equals("roles")).sorted().toList();
    }

    /** Rows (as maps, scoped to the user) for one resource - same data used for tables, CSV and shared links. */
    public List<Map<String, Object>> rows(String name, AppUser user, Map<String, String> filters, int limit) {
        List<? extends BaseEntity> all = resource(name).listAll(user, filters.get("q"), filters);
        List<Map<String, Object>> out = new ArrayList<>();
        for (BaseEntity e : all) {
            if (out.size() >= limit) break;
            out.add(mapper.convertValue(e, new TypeReference<LinkedHashMap<String, Object>>() {}));
        }
        return out;
    }

    public String csv(String name, AppUser user, Map<String, String> filters) {
        List<Map<String, Object>> rows = rows(name, user, filters, Integer.MAX_VALUE);
        if (rows.isEmpty()) return "\uFEFFno data\r\n";
        List<String> cols = new ArrayList<>(rows.get(0).keySet());
        StringBuilder sb = new StringBuilder("\uFEFF").append(CsvUtil.row(cols));   // BOM so Excel reads UTF-8
        for (Map<String, Object> r : rows) sb.append(CsvUtil.row(cols.stream().map(r::get).toList()));
        return sb.toString();
    }

    /** CSV import (header = field names). Returns counts and per-row errors; staff only. */
    public Map<String, Object> importCsv(String name, AppUser user, String text) {
        if (user.external()) throw ApiException.forbidden("Only staff can import data");
        CrudService<?> svc = resource(name);
        List<List<String>> rows = CsvUtil.parse(text);
        if (rows.size() < 2) throw ApiException.badRequest("The CSV needs a header row and at least one data row");
        List<String> header = rows.get(0).stream().map(String::trim).toList();
        int created = 0;
        List<String> errors = new ArrayList<>();
        for (int i = 1; i < rows.size(); i++) {
            ObjectNode node = mapper.createObjectNode();
            for (int c = 0; c < header.size() && c < rows.get(i).size(); c++) {
                String v = rows.get(i).get(c).trim();
                if (!v.isEmpty() && !header.get(c).isEmpty()) node.put(header.get(c), v);
            }
            try {
                svc.create(user, node, null);
                created++;
            } catch (Exception e) {
                errors.add("Row " + (i + 1) + ": " + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
            }
        }
        return Map.of("created", created, "failed", errors.size(), "errors", errors.stream().limit(20).toList());
    }

    public Map<String, String> filters(SavedReport r) {
        try {
            return r.getFiltersJson() == null || r.getFiltersJson().isBlank() ? new HashMap<>()
                    : mapper.readValue(r.getFiltersJson(), new TypeReference<HashMap<String, String>>() {});
        } catch (IOException e) {
            return new HashMap<>();
        }
    }

    /** Public read-only snapshot behind a share link; always limited to what the report owner may see. */
    public Map<String, Object> shared(String token) {
        SavedReport r = saved.findByShareToken(token).orElseThrow(() -> ApiException.notFound("Shared report"));
        AppUser owner = users.load(r.getUserId());
        if (owner == null) throw ApiException.notFound("Shared report");
        return Map.of("name", r.getName(), "resource", r.getResource(), "rows", rows(r.getResource(), owner, filters(r), 500));
    }

    public void runScheduledExports() {
        boolean monday = LocalDate.now().getDayOfWeek() == DayOfWeek.MONDAY;
        for (SavedReport r : saved.findAll()) {
            if (!("DAILY".equals(r.getScheduleType()) || ("WEEKLY".equals(r.getScheduleType()) && monday))) continue;
            AppUser owner = users.load(r.getUserId());
            if (owner == null) continue;
            try {
                Files.createDirectories(exportDir);
                Files.writeString(exportDir.resolve(r.getName().replaceAll("[^A-Za-z0-9_-]", "_") + "-" + LocalDate.now() + ".csv"),
                        csv(r.getResource(), owner, filters(r)), StandardCharsets.UTF_8);
            } catch (Exception e) {
                log.warn("Scheduled export '{}' failed: {}", r.getName(), e.getMessage());
            }
        }
    }
}
