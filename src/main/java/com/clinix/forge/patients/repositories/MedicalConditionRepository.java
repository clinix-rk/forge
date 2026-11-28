package com.clinix.forge.patients.repositories;

import com.clinix.forge.patients.entity.MedicalCondition;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repository for managing {@link MedicalCondition} entities
 */
public interface MedicalConditionRepository extends JpaRepository<MedicalCondition, Long> {

    /**
     * Finds a medical condition with the given name case insensitively
     *
     * @param name name of the medical condition
     * @return the medical condition entity
     */
    Optional<MedicalCondition> findByNameIgnoreCase(String name);
}
