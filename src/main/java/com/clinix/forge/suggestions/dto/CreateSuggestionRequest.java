package com.clinix.forge.suggestions.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@Schema(description = "Request payload for proposing a new suggestion to a patient")
public record CreateSuggestionRequest(
        @NotNull(message = "Date is required")
        @Schema(description = "Date when the suggestion was made")
        LocalDate date
) {

}
