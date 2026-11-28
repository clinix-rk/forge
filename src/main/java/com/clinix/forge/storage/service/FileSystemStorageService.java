package com.clinix.forge.storage.service;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.UUID;

@Service
public class FileSystemStorageService {

    private final FileStorageProperties properties;
    private final Path rootPath;

    public FileSystemStorageService(FileStorageProperties fileStorageProperties) {
        this.properties = fileStorageProperties;
        this.rootPath = Paths.get(properties.basePath()).toAbsolutePath().normalize();
    }

    public String store(InputStream inputStream, String originalName, String directory) throws IOException {
        Path fileDirectory = rootPath.resolve(directory).normalize();

        if (!fileDirectory.startsWith(rootPath)) {
            throw new SecurityException("Access Denied");
        }

        Files.createDirectories(fileDirectory);

        String extension = getFileExtension(originalName);
        String storedName = UUID.randomUUID() + (extension.isEmpty() ? "" : "." + extension);
        Path filePath = fileDirectory.resolve(storedName);

        try (OutputStream outputStream = Files.newOutputStream(filePath, StandardOpenOption.CREATE_NEW)) {
            StreamUtils.copy(inputStream, outputStream);
        }

        return rootPath.relativize(filePath).toString();
    }

    public Resource loadAsResource(String storedPath) throws IOException {
        Path filePath = rootPath.resolve(storedPath).normalize().toAbsolutePath();

        if (!filePath.startsWith(rootPath)) {
            throw new SecurityException("Access Denied");
        }

        if (!Files.exists(filePath)) {
            throw new FileNotFoundException("File not found");
        }

        return new UrlResource(filePath.toUri());
    }

    private String getFileExtension(String fileName) {
        int lastDot = fileName.lastIndexOf('.');

        return lastDot == -1 ? "" : fileName.substring(lastDot + 1);
    }

    public void deleteFile(String storedPath) throws IOException {
        Path filePath = rootPath.resolve(storedPath).normalize().toAbsolutePath();
        Path normalizedRootPath = rootPath.normalize().toAbsolutePath();

        if (!filePath.startsWith(normalizedRootPath)) {
            throw new SecurityException("Access Denied");
        }

        if (!Files.exists(filePath)) {
            throw new FileNotFoundException("File not found");
        }

        Files.deleteIfExists(filePath);
    }
}
