package com.clinix.forge.complains;

import com.clinix.forge.complains.dto.ComplainResponse;
import com.clinix.forge.complains.dto.CreateComplainRequest;
import com.clinix.forge.complains.dto.UpdateComplainRequest;
import com.clinix.forge.core.payload.ClinixApiResponse;
import com.clinix.forge.core.payload.PaginationMetadata;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequestMapping("/patients/{patientId}/complains")
@RequiredArgsConstructor
@Tag(name = "Complain Management", description = "Endpoints for managing patient complaints and categories")
public class ComplainController {

    private final ComplainService complainService;

    @PostMapping
    @Operation(summary = "Register a new complain", description = "Creates a new patient complain record.")
    public ResponseEntity<ClinixApiResponse<ComplainResponse>> createComplain(
            @PathVariable Long patientId,
            @RequestBody @Valid CreateComplainRequest request
    ) {
        ComplainResponse response = complainService.createComplain(patientId, request);
        return ClinixApiResponse.success(HttpStatus.CREATED, response, "Complain added");
    }

    @GetMapping
    @Operation(summary = "Get complains (Paginated)", description = "Retrieves a paginated list of all complains.")
    public ResponseEntity<ClinixApiResponse<List<ComplainResponse>>> getAllComplains(
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Page number must be greater than or equal to 0.") int pageNo,
            @RequestParam(defaultValue = "10") @Min(value = 5, message = "Page size must be at least 5.") @Max(value = 1000, message = "Page size must be less than or equal to 1000.") int pageSize,
            @PathVariable Long patientId
    ) {
        Page<ComplainResponse> response = complainService.getAllComplains(patientId, pageNo, pageSize);
        return ClinixApiResponse.paginated(
                HttpStatus.OK,
                response.getContent(),
                PaginationMetadata.of(response),
                "Complains fetched"
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get complain by ID", description = "Retrieves a complain's details by ID.")
    public ResponseEntity<ClinixApiResponse<ComplainResponse>> getComplainById(
            @PathVariable Long id,
            @PathVariable Long patientId
    ) {
        ComplainResponse response = complainService.getComplainById(patientId, id);
        return ClinixApiResponse.success(HttpStatus.OK, response, "Complain details fetched");
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update complain by ID", description = "Updates an existing complain record.")
    public ResponseEntity<ClinixApiResponse<ComplainResponse>> updateComplainById(
            @PathVariable Long patientId,
            @PathVariable Long id,
            @RequestBody @Valid UpdateComplainRequest request
    ) {
        ComplainResponse response = complainService.updateComplainById(patientId, id, request);
        return ClinixApiResponse.success(HttpStatus.OK, response, "Complain updated");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete complain by ID", description = "Deletes a complain record based on ID.")
    public ResponseEntity<Void> deleteComplainById(
            @PathVariable Long id,
            @PathVariable Long patientId
    ) {
        complainService.deleteComplainById(patientId, id);
        return ResponseEntity.noContent().build();
    }
}
