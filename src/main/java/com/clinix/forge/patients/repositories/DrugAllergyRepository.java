package com.clinix.forge.patients.repositories;

import com.clinix.forge.patients.entity.DrugAllergy;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repository for managing {@link DrugAllergy} entities
 */
public interface DrugAllergyRepository extends JpaRepository<DrugAllergy, Long> {

    /**
     * Finds a drug allergy with the given name case insensitively
     *
     * @param name name of the drug allergy
     * @return the drug allergy entity
     */
    Optional<DrugAllergy> findByNameIgnoreCase(String name);
}
