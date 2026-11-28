package com.clinix.forge.complains;

import com.clinix.forge.catalog.complains.ComplainCategoryEntity;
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
 * Entity mapping representing a patient complain.
 */
@Entity
@Table(name = "complains")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ComplainEntity extends BaseEntity {

    @Column(nullable = false)
    private LocalDate date;

    @Column(columnDefinition = "TEXT")
    private String details;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "complain_category_id", nullable = false)
    private ComplainCategoryEntity category;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;
}
