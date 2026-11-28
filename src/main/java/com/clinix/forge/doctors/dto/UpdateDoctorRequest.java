package com.clinix.forge.doctors.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request payload for partially updating a doctor's details.
 *
 * <p>Null fields indicate that the corresponding property should remain unchanged.
 *
 * @param name updated doctor's name; null means unchanged
 */
@Schema(description = "Request payload for updating an existing doctor's information")
public record UpdateDoctorRequest(

        @Size(min = 2, max = 100,
                message = "Doctor name must be between 2 and 100 characters")
        @Pattern(regexp = "(?s).*\\S.*",
                message = "Doctor name can not contain only whitespace")
        @Schema(description = "Updated name of the doctor", example = "Dr. John Doe")
        String name
) {

}
