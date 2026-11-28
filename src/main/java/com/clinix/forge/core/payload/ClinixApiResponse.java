package com.clinix.forge.core.payload;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Objects;

/**
 * Defines the standard response format for the Clinix API.
 *
 * @param success  whether the request completed successfully
 * @param status   the HTTP status code
 * @param message  a human-readable response message
 * @param data     the response payload, when present
 * @param errors   the errors associated with a failed request
 * @param metadata metadata associated with the response
 * @param <T>      the type of the response payload
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClinixApiResponse<T>(
        @Schema(description = "boolean value denoting the success state", example = "true")
        boolean success,
        @Schema(description = "HTTP status code", example = "200") int status,
        @Schema(description = "Human-readable message") String message,
        @Schema(description = "Response payload") T data,
        @Schema(description = "Errors associated with the request") List<ApiError> errors,
        @Schema(description = "Response metadata") ResponseMetadata metadata) {

    private static final String SUCCESS_MESSAGE = "Request completed successfully";

    private static final String VALIDATION_MESSAGE =
            "Validation failed for the fields given in the list";

    /**
     * Validates the invariants of the API response.
     *
     * @throws IllegalArgumentException if the response fields are inconsistent
     * @throws NullPointerException     if required fields are null
     */
    public ClinixApiResponse {
        HttpStatusCode httpStatusCode = HttpStatusCode.valueOf(status);

        Objects.requireNonNull(metadata, "metadata must not be null");

        if (httpStatusCode.is2xxSuccessful()) {
            if (!success) {
                throw new IllegalArgumentException("A 2xx response must have success set to true");
            }

            if (errors != null && !errors.isEmpty()) {
                throw new IllegalArgumentException("A successful response must not contain errors");
            }

            if (status == HttpStatus.NO_CONTENT.value()) {
                throw new IllegalArgumentException(
                        "A NO_CONTENT response must not use the API response envelope");
            }
        } else if (httpStatusCode.is4xxClientError() || httpStatusCode.is5xxServerError()) {

            if (success) {
                throw new IllegalArgumentException(
                        "A 4xx or 5xx response must have success set to false");
            }

            if (data != null) {
                throw new IllegalArgumentException("An error response must not contain data");
            }

            if (errors == null || errors.isEmpty()) {
                throw new IllegalArgumentException(
                        "An error response must contain at least one error");
            }

            errors = List.copyOf(errors);
        } else {
            throw new IllegalArgumentException("Only 2xx, 4xx, and 5xx status codes are supported");
        }
    }

    /**
     * Creates an HTTP response containing a Clinix API response.
     *
     * @param success  whether the request succeeded
     * @param status   the HTTP status
     * @param message  the response message
     * @param data     the response payload
     * @param errors   the response errors
     * @param metadata the response metadata
     * @param <T>      the response payload type
     * @return the constructed HTTP response
     */
    private static <T> ResponseEntity<ClinixApiResponse<T>> create(
            boolean success,
            HttpStatus status,
            String message,
            T data,
            List<ApiError> errors,
            ResponseMetadata metadata) {

        int statusCode = status.value();

        ClinixApiResponse<T> response =
                new ClinixApiResponse<>(success, statusCode, message, data, errors, metadata);

        return ResponseEntity.status(status).body(response);
    }

    /**
     * Creates a successful response with default metadata.
     *
     * @param status  a 2xx HTTP status
     * @param data    the response payload
     * @param message the response message, or null to use the default
     * @param <T>     the response payload type
     * @return the constructed HTTP response
     */
    public static <T> ResponseEntity<ClinixApiResponse<T>> success(
            HttpStatus status, T data, String message) {

        requireSuccessfulStatus(status);

        if (status == HttpStatus.NO_CONTENT && data != null) {
            throw new IllegalArgumentException(
                    "Response data must be null for a NO_CONTENT response");
        }

        return create(true, status, defaultMessage(message), data, null, ResponseMetadata.create());
    }

    /**
     * Creates a successful response with pagination metadata.
     *
     * @param status     a 2xx HTTP status
     * @param data       the response payload
     * @param pagination the pagination metadata
     * @param message    the response message, or null to use the default
     * @param <T>        the response payload type
     * @return the constructed HTTP response
     */
    public static <T> ResponseEntity<ClinixApiResponse<T>> paginated(
            HttpStatus status, T data, PaginationMetadata pagination, String message) {

        requireSuccessfulStatus(status);
        Objects.requireNonNull(pagination, "pagination must not be null");

        return create(
                true,
                status,
                defaultMessage(message),
                data,
                null,
                ResponseMetadata.paginated(pagination));
    }

    /**
     * Creates a validation failure response.
     *
     * @param errors the validation errors
     * @return the constructed HTTP response
     */
    public static ResponseEntity<ClinixApiResponse<Void>> validationError(List<ApiError> errors) {

        Objects.requireNonNull(errors, "errors must not be null");

        if (errors.isEmpty()) {
            throw new IllegalArgumentException("Validation errors must not be empty");
        }

        return create(
                false,
                HttpStatus.BAD_REQUEST,
                VALIDATION_MESSAGE,
                null,
                errors,
                ResponseMetadata.create());
    }

    /**
     * Factory method to return error response
     *
     * @param status  http status code
     * @param code    error code
     * @param message human-readable message
     * @return Response object wrapped in {@link ResponseEntity}
     */
    public static ResponseEntity<ClinixApiResponse<Void>> error(
            HttpStatus status, String code, String message) {

        Objects.requireNonNull(status, "status must not be null");
        requireErrorStatus(status);
        requireNonBlank(code, "code");
        requireNonBlank(message, "message");

        return create(
                false,
                status,
                message,
                null,
                List.of(new ApiError(code, message)),
                ResponseMetadata.create());
    }

    /**
     * Returns the default success message if given message is {@code null} or blank
     *
     * @param message message value to resolve
     * @return resolved message
     */
    private static String defaultMessage(String message) {
        return (message == null || message.isBlank()) ? SUCCESS_MESSAGE : message;
    }

    /**
     * Enforces requirement of a success status code
     *
     * @param status status code to validate
     * @throws IllegalArgumentException if status code is not of class 2xx
     */
    private static void requireSuccessfulStatus(HttpStatus status) throws IllegalArgumentException {
        if (!status.is2xxSuccessful()) {
            throw new IllegalArgumentException("Expected a 2xx success status");
        }
    }

    /**
     * Enforces requirement of an error status code
     *
     * @param status status code to validate
     * @throws IllegalArgumentException if status code is not of class 4xx or 5xx
     */
    private static void requireErrorStatus(HttpStatus status) throws IllegalArgumentException {
        if (!status.is4xxClientError() && !status.is5xxServerError()) {
            throw new IllegalArgumentException("Expected a 4xx or a 5xx status code");
        }
    }

    /**
     * Enforces requirement of a value on the given string
     *
     * @param value value of the field being checked
     * @param name  name of the field being checked
     * @throws IllegalArgumentException if value is null or blank
     */
    private static void requireNonBlank(String value, String name) throws IllegalArgumentException {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be null or blank");
        }
    }
}
