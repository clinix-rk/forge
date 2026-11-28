package com.clinix.forge.storage.service;

import com.clinix.forge.core.exception.ResourceNotFoundException;
import com.clinix.forge.storage.FileMetadata;
import com.clinix.forge.storage.FileMetadataRepository;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

@Service
public class FileService {

    private final FileStorageProperties properties;
    private final FileMetadataRepository repository;
    private final FileSystemStorageService storageService;


    public FileService(FileStorageProperties properties,
                       FileMetadataRepository repository,
                       FileSystemStorageService storageService) {
        this.properties = properties;
        this.repository = repository;
        this.storageService = storageService;
    }

    public FileMetadata uploadFile(MultipartFile file, String storageDirectory) throws IOException {
        validateFile(file);

        String storagePath;
        try (InputStream inputStream = file.getInputStream()) {
            storagePath = storageService.store(inputStream, file.getOriginalFilename(), storageDirectory);
        }

        FileMetadata metadata = new FileMetadata(
                file.getOriginalFilename(),
                storagePath,
                file.getContentType(),
                file.getSize()
        );

        return repository.save(metadata);
    }

    public FileMetadata getFileMetadata(long fileId) {
        return repository.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("File not found"));
    }

    public Resource getFileResource(long fileId) throws IOException {
        FileMetadata metadata = getFileMetadata(fileId);
        return storageService.loadAsResource(metadata.getStoredName());
    }

    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        String mimeType = file.getContentType();
        if (mimeType == null || !properties.allowedMimeTypes().contains(mimeType)) {
            throw new IllegalArgumentException("Invalid mime type");
        }
    }

    public void deleteFile(long fileId) throws IOException {
        FileMetadata metadata = getFileMetadata(fileId);
        repository.deleteById(fileId);
        storageService.deleteFile(metadata.getStoredName());
    }
}
