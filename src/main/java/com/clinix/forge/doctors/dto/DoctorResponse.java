package com.clinix.forge.doctors.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

/**
 * Response representation of a doctor.
 *
 * @param id           unique database identifier
 * @param name         doctor's full name
 * @param caseNoPrefix doctor's unique case number prefix
 * @param createdAt    timestamp when the doctor was created
 * @param updatedAt    timestamp when the doctor was last updated
 */
@Schema(description = "Doctor's information")
public record DoctorResponse(

        @Schema(description = "Unique database identifier", example = "1")
        Long id,

        @Schema(description = "Doctor's full name", example = "Dr. John Doe")
        String name,

        @Schema(
                description = "Upper case number prefix",
                example = "J"
        )
        String caseNoPrefix,

        @Schema(description = "Creation timestamp")
        Instant createdAt,

        @Schema(description = "Last modification timestamp")
        Instant updatedAt
) {

}
