package com.clinix.forge.suggestions.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@Schema(description = "Request payload for updating an existing suggestion's details")
public record UpdateSuggestionRequest(
        @NotNull(message = "Date is required")
        @Schema(description = "Updated date when the suggestion was made")
        LocalDate date
) {

}
