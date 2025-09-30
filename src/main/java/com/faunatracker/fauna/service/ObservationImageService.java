package com.faunatracker.fauna.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
@Service
public class ObservationImageService {

    private final Path root = Paths.get("uploads");

    public ObservationImageService() throws IOException {
        if (!Files.exists(root)) {
            Files.createDirectory(root);
        }
    
    }
    public String storeImage(MultipartFile file) throws IOException {
        String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path filePath = root.resolve(filename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        return filePath.toString(); // Returns the path where the image is saved
    }
}