package com.clinix.forge.suggestions.entity;

import com.clinix.forge.core.entity.BaseEntity;
import com.clinix.forge.patients.entity.Patient;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * JPA entity representing suggestions proposed to patients.
 */
@Entity
@Table(name = "suggestions")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Suggestion extends BaseEntity {

    @Column(nullable = false)
    @Builder.Default
    private LocalDate date = LocalDate.now();

    @Column(name = "suggestion_file_id", nullable = false, unique = true)
    private Long suggestionFileId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;
}
