package com.clinix.forge.prescriptions.entity;

import com.clinix.forge.catalog.medicines.MedicineEntity;
import com.clinix.forge.catalog.prescriptions.dosages.DosageEntity;
import com.clinix.forge.catalog.prescriptions.instructions.InstructionEntity;
import com.clinix.forge.core.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entity mapping that links medicines to prescriptions with a specific dosage and quantity.
 */
@Entity
@Table(
        name = "prescription_medicines",
        indexes = {
                @Index(name = "idx_presc_med", columnList = "prescription_id, medicine_id")
        },
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_prescription_medicine",
                        columnNames = {"prescription_id", "medicine_id"}
                )
        }
)
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PrescriptionMedicineEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "prescription_id", nullable = false)
    private PrescriptionEntity prescription;

    @Column(nullable = false, name = "serial_no")
    private Long serialNo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "medicine_id", nullable = false)
    private MedicineEntity medicine;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dosage_id")
    private DosageEntity dosage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "instruction_id")
    private InstructionEntity instruction;

    @Column(nullable = false)
    private Integer quantity;
}
