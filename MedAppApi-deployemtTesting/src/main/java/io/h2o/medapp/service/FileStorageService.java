package io.h2o.medapp.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.UUID;

@Service
public class FileStorageService {

    @Value("${file.upload.directory}")
    private String uploadDirectory;

    @Value("${server.url}")
    private String serverUrl;

    /**
     * Save base64 image to file system
     * Returns the file path
     */
    public String saveImage(String base64Image) throws IOException {
        // Extract mime type and base64 data
        String mimeType = extractMimeType(base64Image);
        String extension = getExtensionFromMimeType(mimeType);
        String base64Data = extractBase64Data(base64Image);

        // Generate unique filename
        String filename = UUID.randomUUID().toString() + "." + extension;

        // Decode base64 to bytes
        byte[] imageBytes = Base64.getDecoder().decode(base64Data);

        // Create directory if not exists
        Path uploadPath = Paths.get(uploadDirectory);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Save file
        Path filePath = uploadPath.resolve(filename);
        Files.write(filePath, imageBytes);

        // Return relative path
        return uploadDirectory + "/" + filename;
    }

    /**
     * Delete image from file system
     */
    public void deleteImage(String imagePath) throws IOException {
        if (imagePath != null && !imagePath.isEmpty()) {
            String filename = imagePath.substring(imagePath.lastIndexOf("/") + 1);
            Path filePath = Paths.get(uploadDirectory, filename);
            Files.deleteIfExists(filePath);
        }
    }

    /**
     * Read image and convert to base64 for frontend
     */
    public String getImageAsBase64(String imagePath) throws IOException {
        if (imagePath == null || imagePath.isEmpty()) {
            return null;
        }

        String filename = imagePath.substring(imagePath.lastIndexOf("/") + 1);
        Path filePath = Paths.get(uploadDirectory, filename);

        if (!Files.exists(filePath)) {
            return null;
        }

        byte[] imageBytes = Files.readAllBytes(filePath);
        String extension = filename.substring(filename.lastIndexOf(".") + 1);
        String mimeType = getMimeTypeFromExtension(extension);

        String base64Data = Base64.getEncoder().encodeToString(imageBytes);
        return "data:" + mimeType + ";base64," + base64Data;
    }

    /**
     * Get full URL for image
     */
    public String getImageUrl(String imagePath) {
        if (imagePath == null || imagePath.isEmpty()) {
            return null;
        }
//        return serverUrl + imagePath;
        return imagePath;
//        return "file:///C:"+imagePath;
    }

    private String extractMimeType(String base64String) {
        if (base64String.startsWith("data:")) {
            int semicolonIndex = base64String.indexOf(";");
            if (semicolonIndex > 0) {
                return base64String.substring(5, semicolonIndex);
            }
        }
        return "image/jpeg";
    }

    private String extractBase64Data(String base64String) {
        if (base64String.contains(",")) {
            return base64String.split(",")[1];
        }
        return base64String;
    }

    private String getExtensionFromMimeType(String mimeType) {
        return switch (mimeType) {
            case "image/jpeg", "image/jpg" -> "jpg";
            case "image/png" -> "png";
            case "image/gif" -> "gif";
            case "image/webp" -> "webp";
            default -> "jpg";
        };
    }

    private String getMimeTypeFromExtension(String extension) {
        return switch (extension.toLowerCase()) {
            case "jpg", "jpeg" -> "image/jpeg";
            case "png" -> "image/png";
            case "gif" -> "image/gif";
            case "webp" -> "image/webp";
            default -> "image/jpeg";
        };
    }
}
