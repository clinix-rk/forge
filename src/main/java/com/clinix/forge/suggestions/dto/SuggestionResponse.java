package com.clinix.forge.suggestions.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.time.LocalDate;

@Schema(description = "Represents details of a proposed suggestion in the system")
public record SuggestionResponse(
        @Schema(description = "Unique ID of the suggestion record", example = "1")
        Long id,

        @Schema(description = "Date when the suggestion was made")
        LocalDate date,

        @Schema(description = "Unique ID of the patient", example = "5")
        Long patientId,

        @Schema(description = "File id attached to the suggestion", example = "1")
        Long suggestionFileId,

        @Schema(description = "Timestamp when the suggestion record was created")
        Instant createdAt,

        @Schema(description = "Timestamp when the suggestion record was last updated")
        Instant updatedAt
) {

}
