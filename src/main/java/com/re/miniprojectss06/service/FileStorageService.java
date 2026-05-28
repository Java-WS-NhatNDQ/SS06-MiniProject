package com.re.miniprojectss06.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.UUID;

@Service
public class FileStorageService {

    @Value("${file.upload-dir:./uploads}")
    private String uploadDir;

    private Path uploadPath;

    @PostConstruct
    public void init() throws IOException {
        uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
    }

    public String storeFile(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        String original = StringUtils.cleanPath(file.getOriginalFilename());
        String ext = "";
        int idx = original.lastIndexOf('.');
        if (idx > 0) {
            ext = original.substring(idx).toLowerCase(Locale.ROOT);
        }

        String lower = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        if (!(lower.contains("png") || lower.contains("jpg") || lower.contains("jpeg"))) {
            throw new IllegalArgumentException("Only JPG/PNG images are allowed");
        }

        String filename = UUID.randomUUID().toString() + ext;
        Path target = uploadPath.resolve(filename);
        Files.copy(file.getInputStream(), target);
        return filename;
    }

    public boolean deleteFile(String filename) {
        if (filename == null || filename.isBlank()) return false;
        Path target = uploadPath.resolve(filename).normalize();
        try {
            return Files.deleteIfExists(target);
        } catch (IOException e) {
            return false;
        }
    }

    public Path getFilePath(String filename) {
        if (filename == null) return null;
        return uploadPath.resolve(filename).normalize();
    }
}


