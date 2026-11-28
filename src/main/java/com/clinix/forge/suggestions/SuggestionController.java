package com.clinix.forge.suggestions;

import com.clinix.forge.core.payload.ClinixApiResponse;
import com.clinix.forge.core.payload.PaginationMetadata;
import com.clinix.forge.storage.FileMetadata;
import com.clinix.forge.suggestions.dto.SuggestionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@Validated
@RestController
@RequestMapping("/patients/{patientId}/suggestions")
@RequiredArgsConstructor
@Tag(name = "Suggestion Management", description = "Endpoints for managing suggestions")
public class SuggestionController {

    private final SuggestionService suggestionService;

    @PostMapping
    @Operation(summary = "Create a suggestion", description = "Proposes a new suggestion to a patient.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Suggestion created successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input data"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Patient not found")
    })
    public ResponseEntity<ClinixApiResponse<SuggestionResponse>> createSuggestion(
            @NotNull(message = "Patient ID is required")
            @Positive(message = "Patient ID must be a positive number")
            @Schema(description = "Unique ID of the patient", example = "5")
            @PathVariable
            Long patientId,

            @RequestParam(name = "file")
            MultipartFile file
    ) throws IOException {
        SuggestionResponse response = suggestionService.createSuggestion(patientId, file);
        return ClinixApiResponse.success(HttpStatus.CREATED, response, "Suggestion added");
    }

    @GetMapping
    @Operation(summary = "Get suggestions (Paginated)", description = "Retrieves a paginated list of suggestions.")
    public ResponseEntity<ClinixApiResponse<List<SuggestionResponse>>> getAllSuggestions(
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Page number must be greater than or equal to 0.") int pageNo,
            @RequestParam(defaultValue = "10") @Min(value = 5, message = "Page size must be at least 5.") @Max(value = 1000, message = "Page size must be less than or equal to 1000.") int pageSize,
            @PathVariable Long patientId
    ) {
        Page<SuggestionResponse> suggestions = suggestionService.getAllSuggestions(patientId, pageNo, pageSize);
        return ClinixApiResponse.paginated(
                HttpStatus.OK,
                suggestions.getContent(),
                PaginationMetadata.of(suggestions),
                "Suggestions fetched"
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get suggestion by ID", description = "Retrieves a suggestion's details by database ID.")
    public ResponseEntity<ClinixApiResponse<SuggestionResponse>> getSuggestionById(
            @PathVariable Long patientId,
            @PathVariable Long id
    ) throws IOException {
        SuggestionResponse response = suggestionService.getSuggestionById(id);
        return ClinixApiResponse.success(
                HttpStatus.OK,
                response,
                "Suggestion Fetched"
        );
    }

    @GetMapping("/{id}/file")
    @Operation(summary = "Get suggestion by ID", description = "Retrieves a suggestion's details by database ID.")
    public ResponseEntity<Resource> getSuggestionFileById(
            @PathVariable Long patientId,
            @PathVariable Long id
    ) throws IOException {
        FileMetadata metadata = suggestionService.getFileMetadata(id);
        Resource resource = suggestionService.getSuggestionResourceById(id);

        return ResponseEntity
                .ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + resource.getFilename() + "\""
                )
                .contentType(MediaType.parseMediaType(metadata.getMimeType()))
                .contentLength(metadata.getSize())
                .body(resource);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete suggestion by ID", description = "Deletes a suggestion record based on ID.")
    public ResponseEntity<Void> deleteSuggestionById(
            @PathVariable Long patientId,
            @PathVariable Long id
    ) throws IOException {
        suggestionService.deleteSuggestionById(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/date")
    @Operation(summary = "Update date of a suggestion", description = "")
    public ResponseEntity<ClinixApiResponse<SuggestionResponse>> updateSuggestionDateById(
            @PathVariable
            Long patientId,
            @PathVariable
            Long id,

            @NotNull(message = "Date is required")
            @Schema(description = "Updated date when the suggestion was made")
            LocalDate date
    ) {
        SuggestionResponse updatedSuggestion = suggestionService.updateSuggestionDateById(id, date);

        return ClinixApiResponse.success(
                HttpStatus.OK,
                updatedSuggestion,
                ""
        );
    }

    @PatchMapping("/{id}/replace-file")
    @Operation(summary = "Replace the suggestion file with a new one", description = "")
    public ResponseEntity<ClinixApiResponse<SuggestionResponse>> replaceSuggestionFileById(
            @PathVariable
            Long patientId,

            @PathVariable
            Long id,

            @RequestParam(name = "file")
            MultipartFile file
    ) throws IOException {
        SuggestionResponse updatedSuggestion = suggestionService.replaceSuggestionFileById(id, file);

        return ClinixApiResponse.success(
                HttpStatus.OK,
                updatedSuggestion,
                ""
        );
    }
}
