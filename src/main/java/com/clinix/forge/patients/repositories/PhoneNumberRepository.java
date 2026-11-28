package com.clinix.forge.patients.repositories;

import com.clinix.forge.patients.entity.PhoneNumber;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository for managing {@link PhoneNumber} entities
 */
public interface PhoneNumberRepository extends JpaRepository<PhoneNumber, Long> {

}
