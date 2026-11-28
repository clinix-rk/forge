package com.clinix.forge.doctors;

import com.clinix.forge.core.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Represents a doctor registered in the Clinix system.
 *
 * <p>A doctor is a master-data entity used as the authoritative source
 * for doctor information and case number prefix generation.
 */
@Getter
@NoArgsConstructor
@Entity
@Table(name = "doctors")
public class Doctor extends BaseEntity {

    /**
     * Unique prefix used when generating patient case and receipt numbers.
     */
    @NotBlank
    @Pattern(regexp = "[A-Z]", message = "Case number prefix must be an uppercase letter")
    @Column(name = "case_no_prefix", nullable = false, length = 1, unique = true, updatable = false)
    private String caseNoPrefix;

    /**
     * Name of the doctor
     */
    @NotBlank
    @Size(min = 1, max = 100)
    @Column(nullable = false, length = 100)
    private String name;

    /**
     * Creates a doctor with the specified details.
     *
     * @param caseNoPrefix unique case number prefix
     * @param name         doctor's name
     */
    public Doctor(String caseNoPrefix, String name) {
        this.caseNoPrefix = caseNoPrefix;
        this.name = name;
    }

    /**
     * Updates the doctor's name.
     *
     * @param name new doctor's name
     */
    public void updateName(String name) {
        this.name = name;
    }
}
