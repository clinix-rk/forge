package com.clinix.forge.treatments;

import com.clinix.forge.catalog.treatments.TreatmentCategoryEntity;
import com.clinix.forge.core.entity.BaseEntity;
import com.clinix.forge.patients.entity.Patient;
import com.clinix.forge.payments.entity.PaymentEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Entity mapping representing a patient treatment.
 */
@Entity
@Table(name = "treatments")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TreatmentEntity extends BaseEntity {

    @Column(columnDefinition = "TEXT")
    private String details;

    @Column(nullable = false)
    private LocalDate date;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "treatment_category_id", nullable = false)
    private TreatmentCategoryEntity category;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @OneToOne(mappedBy = "treatment", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private PaymentEntity payment;
}
