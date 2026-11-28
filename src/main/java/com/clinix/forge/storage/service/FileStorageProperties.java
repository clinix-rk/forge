package com.clinix.forge.storage.service;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@ConfigurationProperties(prefix = "app.storage.file")
public record FileStorageProperties(
        String basePath,
        Set<String> allowedMimeTypes
) {

    public FileStorageProperties() {
        this("./Uploads", Set.of(
                "application/pdf"
        ));
    }
}
