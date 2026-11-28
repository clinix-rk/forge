package com.clinix.forge.core.payload;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(
        @Schema(
                description = "Name of the affected request field, when applicable",
                example = "email",
                nullable = true
        )
        String field,

        @Schema(
                description = "Stable, machine-readable error code",
                example = "EMAIL_INVALID"
        )
        String code,

        @Schema(
                description = "Human-readable explanation of the error",
                example = "The email address is invalid."
        )
        String message
) {

    public ApiError(String code, String message) {
        this(null, code, message);
    }
}
