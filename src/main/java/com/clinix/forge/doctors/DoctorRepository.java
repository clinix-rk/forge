package com.clinix.forge.doctors;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing {@link Doctor}. Handles data access operations for
 * doctors.
 */
public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    /**
     * Checks if a doctor exists with the given case number prefix.
     *
     * @param caseNoPrefix the case number prefix to check for existence
     * @return true if a doctor with the specified prefix already exists false otherwise
     */
    boolean existsByCaseNoPrefix(String caseNoPrefix);

    /**
     * Case-insensitive search for doctors by name.
     *
     * @param name the name to search for
     * @return list of matching {@link Doctor} objects.
     */
    List<Doctor> findByNameContainingIgnoreCase(String name);

    /**
     * Finding doctor id and locking the row for future update to it
     *
     * @param id the id of the doctor
     * @return the doctor entity if found wrapped in {@link Optional}
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM Doctor d WHERE d.id = :id")
    Optional<Doctor> findByIdForUpdate(@Param("id") Long id);
}
