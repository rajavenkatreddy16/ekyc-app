package com.csc.ekyc.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path baseDir;
    private final Path documentsDir;
    private final Path selfiesDir;

    public FileStorageService(@Value("${file.storage.base-dir}") String baseDir,
                              @Value("${file.storage.documents-dir}") String documentsDir,
                              @Value("${file.storage.selfies-dir}") String selfiesDir) throws IOException {
        this.baseDir = Paths.get(baseDir).toAbsolutePath().normalize();
        this.documentsDir = Paths.get(documentsDir).toAbsolutePath().normalize();
        this.selfiesDir = Paths.get(selfiesDir).toAbsolutePath().normalize();

        Files.createDirectories(this.baseDir);
        Files.createDirectories(this.documentsDir);
        Files.createDirectories(this.selfiesDir);
    }

    public String storeDocument(MultipartFile file, String verificationId, String side) throws IOException {
        String filename = StringUtils.cleanPath(file.getOriginalFilename());
        String ext = "";
        int idx = filename.lastIndexOf('.');
        if (idx > 0) ext = filename.substring(idx);
        String stored = verificationId + "-" + side + "-" + UUID.randomUUID() + ext;
        Path target = this.documentsDir.resolve(stored);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        return target.toString();
    }

    public String storeSelfie(MultipartFile file, String verificationId) throws IOException {
        String filename = StringUtils.cleanPath(file.getOriginalFilename());
        String ext = "";
        int idx = filename.lastIndexOf('.');
        if (idx > 0) ext = filename.substring(idx);
        String stored = verificationId + "-selfie-" + UUID.randomUUID() + ext;
        Path target = this.selfiesDir.resolve(stored);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        return target.toString();
    }
}
