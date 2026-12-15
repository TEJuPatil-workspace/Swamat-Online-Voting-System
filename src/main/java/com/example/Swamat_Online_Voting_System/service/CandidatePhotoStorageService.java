
package com.example.Swamat_Online_Voting_System.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;

@Service
public class CandidatePhotoStorageService {

    private final Path uploadDirectory =
            Paths.get("uploads", "candidates").toAbsolutePath().normalize();

    private static final long MAX_FILE_SIZE = 2 * 1024 * 1024;

    private static final Set<String> ALLOWED_TYPES =
            Set.of("image/jpeg", "image/png", "image/webp");

    public String savePhoto(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please upload a candidate profile photo.");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("Photo size must not exceed 2 MB.");
        }

        if (!ALLOWED_TYPES.contains(file.getContentType())) {
            throw new IllegalArgumentException(
                    "Only JPG, PNG and WEBP images are allowed."
            );
        }

        try {
            Files.createDirectories(uploadDirectory);

            String extension;

            switch (file.getContentType()) {
                case "image/jpeg":
                    extension = ".jpg";
                    break;
                case "image/png":
                    extension = ".png";
                    break;
                case "image/webp":
                    extension = ".webp";
                    break;
                default:
                    throw new IllegalArgumentException("Invalid image format.");
            }

            String fileName = UUID.randomUUID() + extension;

            Path destination = uploadDirectory.resolve(fileName).normalize();

            if (!destination.startsWith(uploadDirectory)) {
                throw new IllegalArgumentException("Invalid file destination.");
            }

            Files.copy(file.getInputStream(), destination);

            return fileName;

        } catch (IOException exception) {
            throw new RuntimeException(
                    "Unable to save candidate profile photo.", exception
            );
        }
    }

    public void deletePhoto(String fileName) {

        if (fileName == null || fileName.isBlank()) {
            return;
        }

        try {
            Path photoPath = uploadDirectory.resolve(fileName).normalize();

            if (photoPath.startsWith(uploadDirectory)) {
                Files.deleteIfExists(photoPath);
            }

        } catch (IOException exception) {
            throw new RuntimeException("Unable to delete candidate photo.", exception);
        }
    }
}
