package com.investment.trinity.service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageService {

    private final String uploadDir = "uploads/";

    public String storeFile(MultipartFile file, String type) {
        try {
            Files.createDirectories(Paths.get(uploadDir + type));

            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path path = Paths.get(uploadDir + type + "/" + fileName);

            Files.write(path, file.getBytes());

            return path.toString();
        } catch (Exception e) {
            throw new RuntimeException("File upload failed", e);
        }
    }
}
