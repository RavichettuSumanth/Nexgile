package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.dto.ApiResponse;
import com.nexgile.factoryiq.entity.SavedReport;
import com.nexgile.factoryiq.exception.ApiException;
import com.nexgile.factoryiq.repository.SavedReportRepository;
import com.nexgile.factoryiq.security.AppUser;
import com.nexgile.factoryiq.service.ReportService;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Self-service reporting: CSV export, CSV import, saved reports, schedules and shareable links. */
@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final ReportService reports;
    private final SavedReportRepository saved;

    public ReportController(ReportService reports, SavedReportRepository saved) {
        this.reports = reports;
        this.saved = saved;
    }

    @GetMapping("/resources")
    public ApiResponse<List<String>> resources() {
        return ApiResponse.ok(reports.resources());
    }

    /** Preview rows as JSON (used by the report builder table). Any entity field is accepted as a filter. */
    @GetMapping("/data")
    public ApiResponse<List<Map<String, Object>>> data(@RequestParam String resource, @RequestParam Map<String, String> params,
                                                       @AuthenticationPrincipal AppUser user) {
        return ApiResponse.ok(reports.rows(resource, user, params, 500));
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> export(@RequestParam String resource, @RequestParam Map<String, String> params,
                                         @AuthenticationPrincipal AppUser user) {
        byte[] body = reports.csv(resource, user, params).getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(resource + "-" + LocalDate.now() + ".csv").build().toString()).body(body);
    }

    @PostMapping("/import")
    public ApiResponse<Map<String, Object>> importCsv(@RequestParam String resource, @RequestParam MultipartFile file,
                                                      @AuthenticationPrincipal AppUser user) throws IOException {
        return ApiResponse.ok("Import finished", reports.importCsv(resource, user, new String(file.getBytes(), StandardCharsets.UTF_8)));
    }

    // ---- saved reports (per user)
    @GetMapping("/saved")
    public ApiResponse<List<SavedReport>> mine(@AuthenticationPrincipal AppUser user) {
        return ApiResponse.ok(saved.findAll((r, q, cb) -> cb.equal(r.get("userId"), user.id())));
    }

    @PostMapping("/saved")
    public ApiResponse<SavedReport> save(@Valid @RequestBody SavedReport body, @AuthenticationPrincipal AppUser user) {
        body.setId(null);
        body.setUserId(user.id());
        body.setShareToken(null);
        return ApiResponse.ok("Report saved", saved.save(body));
    }

    @PostMapping("/saved/{id}/share")
    public ApiResponse<Map<String, String>> share(@PathVariable Long id, @AuthenticationPrincipal AppUser user) {
        SavedReport r = own(id, user);
        if (r.getShareToken() == null) r.setShareToken(UUID.randomUUID().toString());
        saved.save(r);
        return ApiResponse.ok(Map.of("token", r.getShareToken(), "path", "/shared/" + r.getShareToken()));
    }

    @PutMapping("/saved/{id}/schedule")
    public ApiResponse<SavedReport> schedule(@PathVariable Long id, @RequestParam String type, @AuthenticationPrincipal AppUser user) {
        if (!List.of("NONE", "DAILY", "WEEKLY").contains(type)) throw ApiException.badRequest("type must be NONE, DAILY or WEEKLY");
        SavedReport r = own(id, user);
        r.setScheduleType(type);
        return ApiResponse.ok(saved.save(r));
    }

    @GetMapping("/saved/{id}/run")
    public ApiResponse<List<Map<String, Object>>> run(@PathVariable Long id, @AuthenticationPrincipal AppUser user) {
        SavedReport r = own(id, user);
        return ApiResponse.ok(reports.rows(r.getResource(), user, reports.filters(r), 500));
    }

    @DeleteMapping("/saved/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id, @AuthenticationPrincipal AppUser user) {
        saved.delete(own(id, user));
        return ApiResponse.ok("Deleted", null);
    }

    /** Public (no login) - the share token is the secret. */
    @GetMapping("/shared/{token}")
    public ApiResponse<Map<String, Object>> shared(@PathVariable String token) {
        return ApiResponse.ok(reports.shared(token));
    }

    private SavedReport own(Long id, AppUser user) {
        return saved.findById(id).filter(r -> r.getUserId().equals(user.id())).orElseThrow(() -> ApiException.notFound("Report"));
    }
}
