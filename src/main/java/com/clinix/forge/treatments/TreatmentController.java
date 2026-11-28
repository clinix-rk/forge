package com.clinix.forge.treatments;

import com.clinix.forge.core.payload.ClinixApiResponse;
import com.clinix.forge.core.payload.PaginationMetadata;
import com.clinix.forge.treatments.dto.CreateTreatmentRequest;
import com.clinix.forge.treatments.dto.TreatmentResponse;
import com.clinix.forge.treatments.dto.UpdateTreatmentRequest;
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
@RequestMapping("/patients/{patientId}/treatments")
@RequiredArgsConstructor
@Tag(name = "Treatment Management", description = "Endpoints for managing patient treatments and categories")
public class TreatmentController {

    private final TreatmentService treatmentService;

    @PostMapping
    @Operation(summary = "Create a treatment", description = "Creates a new patient treatment record.")
    public ResponseEntity<ClinixApiResponse<TreatmentResponse>> createTreatment(
            @PathVariable Long patientId,
            @RequestBody @Valid CreateTreatmentRequest request
    ) {
        TreatmentResponse response = treatmentService.createTreatment(request);
        return ClinixApiResponse.success(HttpStatus.CREATED, response, "Treatment added");
    }

    @GetMapping
    @Operation(summary = "Get treatments (Paginated)", description = "Retrieves a paginated list of all treatments.")
    public ResponseEntity<ClinixApiResponse<List<TreatmentResponse>>> getAllTreatments(
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Page number must be greater than or equal to 0.") int pageNo,
            @RequestParam(defaultValue = "10") @Min(value = 5, message = "Page size must be at least 5.") @Max(value = 1000, message = "Page size must be less than or equal to 1000.") int pageSize,
            @PathVariable Long patientId
    ) {
        Page<TreatmentResponse> response = treatmentService.getAllTreatments(patientId, pageNo, pageSize);
        return ClinixApiResponse.paginated(
                HttpStatus.OK,
                response.getContent(),
                PaginationMetadata.of(response),
                "Treatments fetched"
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get treatment by ID", description = "Retrieves a treatment's details by ID.")
    public ResponseEntity<ClinixApiResponse<TreatmentResponse>> getTreatmentById(
            @PathVariable Long patientId,
            @PathVariable Long id
    ) {
        TreatmentResponse response = treatmentService.getTreatmentById(id);
        return ClinixApiResponse.success(HttpStatus.OK, response, "Treatment details fetched");
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update treatment by ID", description = "Updates an existing treatment record.")
    public ResponseEntity<ClinixApiResponse<TreatmentResponse>> updateTreatmentById(
            @PathVariable Long patientId,
            @PathVariable Long id,
            @RequestBody @Valid UpdateTreatmentRequest request
    ) {
        TreatmentResponse response = treatmentService.updateTreatmentById(id, request);
        return ClinixApiResponse.success(HttpStatus.OK, response, "Treatment updated");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete treatment by ID", description = "Deletes a treatment record based on ID.")
    public ResponseEntity<Void> deleteTreatmentById(
            @PathVariable Long patientId,
            @PathVariable Long id
    ) {
        treatmentService.deleteTreatmentById(id);
        return ResponseEntity.noContent().build();
    }
}
