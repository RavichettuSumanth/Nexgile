package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.dto.ApiResponse;
import com.nexgile.factoryiq.entity.Attachment;
import com.nexgile.factoryiq.entity.CustomerScoped;
import com.nexgile.factoryiq.repository.AttachmentRepository;
import com.nexgile.factoryiq.security.AppUser;
import com.nexgile.factoryiq.service.CrudSupport;
import com.nexgile.factoryiq.service.FileStorageService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/** Files attached to any record (NCR photos, RMA pictures, thread attachments ...). */
@RestController
@RequestMapping("/api/attachments")
public class AttachmentController extends CrudController<Attachment> {
    private final AttachmentRepository repo;
    private final FileStorageService files;

    public AttachmentController(AttachmentRepository repo, CrudSupport support, FileStorageService files) {
        super(repo, Attachment.class, support);
        this.repo = repo;
        this.files = files;
    }

    @PostMapping("/upload")
    public ApiResponse<Attachment> upload(@RequestParam MultipartFile file, @RequestParam String ownerType,
                                          @RequestParam Long ownerId, @AuthenticationPrincipal AppUser user) {
        Attachment a = new Attachment();
        a.setOwnerType(ownerType);
        a.setOwnerId(ownerId);
        a.setFileName(file.getOriginalFilename() == null ? "file" : file.getOriginalFilename());
        a.setStoredName(files.store(file));
        a.setContentType(file.getContentType());
        a.setSizeBytes(file.getSize());
        a.setUploadedBy(user.fullName());
        if (user.external()) ((CustomerScoped) a).setCustomerId(user.customerId());
        return ApiResponse.ok("Uploaded", repo.save(a));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> download(@PathVariable Long id, @AuthenticationPrincipal AppUser user) {
        Attachment a = service.get(user, id);
        byte[] data = files.read(a.getStoredName());
        if (data == null) data = ("Sample attachment record: " + a.getFileName() + "\n(no file was uploaded for this seed record)").getBytes();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(a.getFileName()).build().toString())
                .contentType(a.getContentType() == null ? MediaType.APPLICATION_OCTET_STREAM : MediaType.parseMediaType(a.getContentType()))
                .body(data);
    }
}
