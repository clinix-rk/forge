package com.clinix.forge.catalog.prescriptions.instructions;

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
@Table(name = "medicine_instruction")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class InstructionEntity extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String instruction;

    @Builder.Default
    @OneToMany(mappedBy = "instruction", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<PrescriptionMedicineEntity> prescriptionMedicines = new HashSet<>();
}
