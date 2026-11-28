package com.clinix.forge.doctors.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request payload for creating a doctor.
 *
 * @param name         doctor's full name
 * @param caseNoPrefix unique uppercase letter used for case and receipt number generation
 */
@Schema(description = "Data transfer object for creating a new doctor")
public record CreateDoctorRequest(

        @NotBlank(message = "Doctor name is required")
        @Size(min = 2, max = 100,
                message = "Doctor name must be between 2 and 100 characters")
        @Schema(description = "Full name of the doctor", example = "Dr. John Doe")
        String name,

        @NotBlank(message = "Case number prefix is required")
        @Pattern(regexp = "[A-Z]",
                message = "Case number prefix must be a single uppercase letter")
        @Schema(
                description = "Unique uppercase letter used for case and receipt numbers",
                example = "J"
        )
        String caseNoPrefix
) {

}
