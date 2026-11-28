package com.clinix.forge.prescriptions.repositories;

import com.clinix.forge.prescriptions.entity.PrescriptionMedicineEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository interface for managing PrescriptionMedicineEntity objects.
 */
public interface PrescriptionMedicineRepository extends JpaRepository<PrescriptionMedicineEntity, Long> {

}
