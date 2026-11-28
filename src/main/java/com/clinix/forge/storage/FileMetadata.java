package com.clinix.forge.storage;

import com.clinix.forge.core.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@Entity(name = "file_metadata")
public class FileMetadata extends BaseEntity {

    @Column(name = "original_name", length = 100)
    private String originalName;

    @Column(name = "stored_name", length = 100)
    private String storedName;

    @Column(name = "mime_type", length = 50)
    private String mimeType;

    @Column(name = "size")
    private long size;

    public FileMetadata(String originalName, String storedName, String mimeType, long size) {
        this.originalName = originalName;
        this.storedName = storedName;
        this.mimeType = mimeType;
        this.size = size;
    }
}
