package com.clinix.forge.catalog.prescriptions.dosages;

import com.clinix.forge.core.entity.BaseEntity;
import com.clinix.forge.prescriptions.entity.PrescriptionMedicineEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

/**
 * Entity mapping representing predefined drug dosages.
 */
@Entity
@Table(name = "drug_dosages")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DosageEntity extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String dosage;

    @Builder.Default
    @OneToMany(mappedBy = "dosage", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<PrescriptionMedicineEntity> prescriptionMedicines = new HashSet<>();
}
