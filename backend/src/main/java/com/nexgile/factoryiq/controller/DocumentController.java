package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.dto.ApiResponse;
import com.nexgile.factoryiq.entity.*;
import com.nexgile.factoryiq.exception.ApiException;
import com.nexgile.factoryiq.repository.*;
import com.nexgile.factoryiq.security.AppUser;
import com.nexgile.factoryiq.service.CrudSupport;
import com.nexgile.factoryiq.service.CsvUtil;
import com.nexgile.factoryiq.service.FileStorageService;
import com.nexgile.factoryiq.service.NotificationService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Document library: upload, version history (revisions), download, baselines, approval requests
 * and bulk download bundles (audit pack, project evidence pack, release-ready set).
 */
@RestController
@RequestMapping("/api/documents")
public class DocumentController extends CrudController<Document> {
    private static final Set<String> EVIDENCE = Set.of("TEST_PLAN", "TEST_RESULT", "FAI", "PPAP", "PHOTO", "VIDEO", "SIGN_OFF");
    private static final Set<String> AUDIT = Set.of("CERTIFICATE", "PROCEDURE", "AUDIT_REPORT", "COMPLIANCE");

    private final DocumentRepository documents;
    private final RevisionRepository revisions;
    private final ApprovalRepository approvals;
    private final CertificationRepository certifications;
    private final FileStorageService files;
    private final NotificationService notifications;

    public DocumentController(DocumentRepository repo, CrudSupport support, RevisionRepository revisions,
                              ApprovalRepository approvals, CertificationRepository certifications,
                              FileStorageService files, NotificationService notifications) {
        super(repo, Document.class, support);
        this.documents = repo;
        this.revisions = revisions;
        this.approvals = approvals;
        this.certifications = certifications;
        this.files = files;
        this.notifications = notifications;
    }

    @PostMapping("/upload")
    @Transactional
    public ApiResponse<Document> upload(@RequestParam MultipartFile file, @RequestParam String title, @RequestParam String category,
                                        @RequestParam(required = false) Long projectId,
                                        @RequestParam(required = false) Long customerId,
                                        @RequestParam(defaultValue = "NONE") String viewerType,
                                        @AuthenticationPrincipal AppUser user) {
        Document d = new Document();
        d.setTitle(title);
        d.setCategory(category);
        d.setProjectId(projectId);
        d.setViewerType(viewerType);
        d.setCustomerId(user.external() ? user.customerId() : customerId);
        d.setFileName(file.getOriginalFilename());
        d.setStoredName(files.store(file));
        d.setContentType(file.getContentType());
        d.setSizeBytes(file.getSize());
        d.setUploadedBy(user.fullName());
        d = documents.save(d);
        addRevision(d, "1.0", "Initial upload", user);
        return ApiResponse.ok("Document uploaded", d);
    }

    /** Upload a new version: bumps the version number and appends a revision record. */
    @PostMapping("/{id}/new-version")
    @Transactional
    public ApiResponse<Document> newVersion(@PathVariable Long id, @RequestParam MultipartFile file,
                                            @RequestParam(defaultValue = "Updated document") String changeSummary,
                                            @AuthenticationPrincipal AppUser user) {
        Document d = service.get(user, id);
        if (Boolean.TRUE.equals(d.getBaseline())) throw ApiException.conflict("This document is baselined; request a change instead");
        d.setVersion(nextVersion(d.getVersion()));
        d.setFileName(file.getOriginalFilename());
        d.setStoredName(files.store(file));
        d.setContentType(file.getContentType());
        d.setSizeBytes(file.getSize());
        d.setUploadedBy(user.fullName());
        d.setStatus("DRAFT");
        d = documents.save(d);
        addRevision(d, d.getVersion(), changeSummary, user);
        notifications.push(d.getCustomerId(), "DOCUMENT", "Document updated: " + d.getTitle(),
                "Version " + d.getVersion() + " - " + changeSummary, "/collaboration");
        return ApiResponse.ok("New version " + d.getVersion(), d);
    }

    @PostMapping("/{id}/baseline")
    public ApiResponse<Document> baseline(@PathVariable Long id, @AuthenticationPrincipal AppUser user) {
        if (user.external()) throw ApiException.forbidden("Only staff can baseline documents");
        Document d = service.get(user, id);
        if (!"APPROVED".equals(d.getStatus())) throw ApiException.conflict("Only approved documents can be baselined");
        d.setBaseline(true);
        d.setStatus("BASELINE");
        documents.save(d);
        return ApiResponse.ok("Baselined", d);
    }

    @PostMapping("/{id}/request-approval")
    public ApiResponse<Approval> requestApproval(@PathVariable Long id, @AuthenticationPrincipal AppUser user) {
        Document d = service.get(user, id);
        d.setStatus("IN_REVIEW");
        documents.save(d);
        Approval a = new Approval();
        a.setCustomerId(d.getCustomerId());
        a.setEntityType("DOCUMENT");
        a.setEntityId(d.getId());
        a.setTitle("Approve " + d.getTitle() + " v" + d.getVersion());
        a.setRequestedBy(user.fullName());
        return ApiResponse.ok("Approval requested", approvals.save(a));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> download(@PathVariable Long id, @AuthenticationPrincipal AppUser user) {
        Document d = service.get(user, id);
        byte[] data = files.read(d.getStoredName());
        String name = d.getFileName() == null ? d.getTitle() + ".txt" : d.getFileName();
        MediaType type = MediaType.APPLICATION_OCTET_STREAM;
        if (data == null) {   // seeded record without a physical file: serve a clearly labelled sample
            data = ("SAMPLE DOCUMENT\nTitle: " + d.getTitle() + "\nCategory: " + d.getCategory() + "\nVersion: " + d.getVersion()
                    + "\nStatus: " + d.getStatus() + "\n\nThis is a seeded demo record - no file was uploaded for it.\n").getBytes(StandardCharsets.UTF_8);
            type = MediaType.TEXT_PLAIN;
            name = name.replaceAll("\\.[A-Za-z0-9]+$", "") + ".txt";
        } else if (d.getContentType() != null) type = MediaType.parseMediaType(d.getContentType());
        return ResponseEntity.ok().contentType(type)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(name).build().toString()).body(data);
    }

    /** scope = PROJECT_EVIDENCE | AUDIT | RELEASE ; optional projectId. Returns a ZIP with a manifest. */
    @GetMapping("/bundle")
    public ResponseEntity<byte[]> bundle(@RequestParam String scope, @RequestParam(required = false) Long projectId,
                                         @AuthenticationPrincipal AppUser user) throws IOException {
        Map<String, String> filter = new HashMap<>();
        if (projectId != null) filter.put("projectId", String.valueOf(projectId));
        List<Document> docs = service.listAll(user, null, filter).stream().filter(d -> switch (scope) {
            case "PROJECT_EVIDENCE" -> EVIDENCE.contains(d.getCategory());
            case "AUDIT" -> AUDIT.contains(d.getCategory());
            case "RELEASE" -> "APPROVED".equals(d.getStatus()) || "BASELINE".equals(d.getStatus());
            default -> throw ApiException.badRequest("scope must be PROJECT_EVIDENCE, AUDIT or RELEASE");
        }).toList();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(out)) {
            StringBuilder manifest = new StringBuilder(CsvUtil.row(List.of("id", "title", "category", "version", "status", "file", "includedInZip")));
            for (Document d : docs) {
                byte[] data = files.read(d.getStoredName());
                String entry = d.getId() + "_" + (d.getFileName() == null ? "document.txt" : d.getFileName().replaceAll("[^A-Za-z0-9._-]", "_"));
                if (data != null) {
                    zip.putNextEntry(new ZipEntry(entry));
                    zip.write(data);
                    zip.closeEntry();
                }
                manifest.append(CsvUtil.row(List.of(d.getId(), d.getTitle(), d.getCategory(), d.getVersion(), d.getStatus(),
                        d.getFileName() == null ? "" : d.getFileName(), data != null)));
            }
            zip.putNextEntry(new ZipEntry("manifest.csv"));
            zip.write(manifest.toString().getBytes(StandardCharsets.UTF_8));
            zip.closeEntry();
            if ("AUDIT".equals(scope)) {
                StringBuilder c = new StringBuilder(CsvUtil.row(List.of("name", "standard", "certificateNo", "issueDate", "expiryDate", "status")));
                for (Certification x : certifications.findAll())
                    c.append(CsvUtil.row(List.of(x.getName(), x.getStandard(), nz(x.getCertificateNo()), nz(x.getIssueDate()), nz(x.getExpiryDate()), x.getStatus())));
                zip.putNextEntry(new ZipEntry("certifications.csv"));
                zip.write(c.toString().getBytes(StandardCharsets.UTF_8));
                zip.closeEntry();
            }
        }
        return ResponseEntity.ok().contentType(MediaType.parseMediaType("application/zip"))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(scope.toLowerCase() + "-bundle.zip").build().toString())
                .body(out.toByteArray());
    }

    private void addRevision(Document d, String label, String summary, AppUser user) {
        Revision r = new Revision();
        r.setDocumentId(d.getId());
        r.setCustomerId(d.getCustomerId());
        r.setRevisionLabel(label);
        r.setChangeSummary(summary);
        r.setCreatedBy(user.fullName());
        r.setFileName(d.getFileName());
        r.setStoredName(d.getStoredName());
        revisions.save(r);
    }

    static String nextVersion(String v) {
        try {
            String[] p = v.split("\\.");
            return p[0] + "." + (Integer.parseInt(p[1]) + 1);
        } catch (Exception e) {
            return "1.1";
        }
    }

    private static Object nz(Object o) {
        return o == null ? "" : o;
    }

    @Override
    protected boolean externalCanUpdate() {
        return false;
    }
}
