package com.vetstore.service;

import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.models.BlobHttpHeaders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Set;
import java.util.UUID;

@Service
public class AzureBlobStorageService {

    private final BlobContainerClient blobContainerClient;

    @Autowired
    public AzureBlobStorageService(@Autowired(required = false) BlobContainerClient blobContainerClient) {
        this.blobContainerClient = blobContainerClient;
    }

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp"
    );

    public String uploadImage(MultipartFile file, String folder) {
        if (blobContainerClient == null) {
            throw new IllegalStateException("Azure Storage connection string chÆ°a Ä‘Æ°á»£c cáº¥u hÃ¬nh.");
        }

        validateImage(file);

        String extension = getExtension(file.getOriginalFilename());

        String blobName = folder + "/" + UUID.randomUUID() + extension;

        BlobClient blobClient = blobContainerClient.getBlobClient(blobName);

        try {
            blobClient.upload(
                    file.getInputStream(),
                    file.getSize(),
                    true
            );

            blobClient.setHttpHeaders(
                    new BlobHttpHeaders().setContentType(file.getContentType())
            );
        } catch (IOException e) {
            throw new IllegalArgumentException("KhÃ´ng thá»ƒ upload hÃ¬nh áº£nh");
        }

        return blobClient.getBlobUrl();
    }

    private void validateImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("HÃ¬nh áº£nh khÃ´ng Ä‘Æ°á»£c Ä‘á»ƒ trá»‘ng");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("HÃ¬nh áº£nh khÃ´ng Ä‘Æ°á»£c vÆ°á»£t quÃ¡ 5MB");
        }

        String contentType = file.getContentType();

        if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("Chá»‰ há»— trá»£ JPG, PNG hoáº·c WEBP");
        }
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }

        return filename.substring(filename.lastIndexOf('.')).toLowerCase();
    }
}

