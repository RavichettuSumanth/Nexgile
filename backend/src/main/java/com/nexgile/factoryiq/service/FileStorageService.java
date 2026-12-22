package com.nexgile.factoryiq.service;

import com.nexgile.factoryiq.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/** Stores uploaded files on disk under app.upload-dir with a random name (the original name is kept in the DB). */
@Service
public class FileStorageService {
    private final Path root;

    public FileStorageService(@Value("${app.upload-dir:uploads}") String dir) {
        this.root = Path.of(dir).toAbsolutePath().normalize();
    }

    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) throw ApiException.badRequest("Please choose a file");
        try {
            Files.createDirectories(root);
            String original = file.getOriginalFilename() == null ? "file" : file.getOriginalFilename();
            String ext = original.contains(".") ? original.substring(original.lastIndexOf('.')).replaceAll("[^A-Za-z0-9.]", "") : "";
            String stored = UUID.randomUUID() + ext;
            file.transferTo(root.resolve(stored));
            return stored;
        } catch (IOException e) {
            throw new ApiException(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR, "Could not save the file");
        }
    }

    /** @return file bytes, or null when no file was ever uploaded (seed data) */
    public byte[] read(String storedName) {
        if (storedName == null) return null;
        try {
            Path p = root.resolve(storedName).normalize();
            if (!p.startsWith(root) || !Files.exists(p)) return null;
            return Files.readAllBytes(p);
        } catch (IOException e) {
            return null;
        }
    }
}
