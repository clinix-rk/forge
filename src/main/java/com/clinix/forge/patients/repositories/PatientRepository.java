package com.clinix.forge.patients.repositories;

import com.clinix.forge.patients.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/**
 * Repository for managing {@link Patient} entities
 */
public interface PatientRepository
        extends JpaRepository<Patient, Long>, JpaSpecificationExecutor<Patient> {

    /**
     * Finds the last serial number for a given doctor
     *
     * @param doctorId the doctorId to find the last serial for
     * @return the last serial number given to the patient with doctorId
     */
    @Query("""
            SELECT p.serial
            FROM Patient p
            WHERE p.doctor.id = :doctorId
            ORDER BY p.serial
            DESC LIMIT 1
            """)
    Optional<Integer> findLastSerialByDoctorId(@Param("doctorId") Long doctorId);
}
