package com.clinix.forge.prescriptions;

import com.clinix.forge.core.payload.ClinixApiResponse;
import com.clinix.forge.core.payload.PaginationMetadata;
import com.clinix.forge.core.pdf.PdfResponseUtil;
import com.clinix.forge.prescriptions.dto.CreatePrescriptionRequest;
import com.clinix.forge.prescriptions.dto.PdfData;
import com.clinix.forge.prescriptions.dto.PrescriptionResponse;
import com.clinix.forge.prescriptions.dto.UpdatePrescriptionRequest;
import com.clinix.forge.prescriptions.types.PrescriptionPdfResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Nullable;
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
@RequestMapping("/patients/{patientId}/prescriptions")
@RequiredArgsConstructor
@Tag(name = "Prescription Management", description = "Endpoints for managing prescriptions, medicines, and drug dosages")
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    @PostMapping
    @Operation(summary = "Create a prescription", description = "Creates a new patient prescription.")
    public ResponseEntity<ClinixApiResponse<PrescriptionResponse>> createPrescription(
            @PathVariable Long patientId,
            @RequestBody @Valid CreatePrescriptionRequest request
    ) {
        PrescriptionResponse response = prescriptionService.createPrescription(patientId, request);
        return ClinixApiResponse.success(HttpStatus.CREATED, response, "Prescription added");
    }

    @GetMapping
    @Operation(summary = "Get prescriptions (Paginated)", description = "Retrieves a paginated list of all prescriptions.")
    public ResponseEntity<ClinixApiResponse<List<PrescriptionResponse>>> getAllPrescriptions(
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Page number must be greater than or equal to 0.") int pageNo,
            @RequestParam(defaultValue = "10") @Min(value = 5, message = "Page size must be at least 5.") @Max(value = 1000, message = "Page size must be less than or equal to 1000.") int pageSize,
            @PathVariable(required = false) Long patientId
    ) {
        Page<PrescriptionResponse> response = prescriptionService.getAllPrescriptions(patientId, pageNo, pageSize);
        return ClinixApiResponse.paginated(
                HttpStatus.OK,
                response.getContent(),
                PaginationMetadata.of(response),
                "Prescriptions fetched"
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get prescription by ID", description = "Retrieves a prescription's details by ID.")
    public ResponseEntity<ClinixApiResponse<PrescriptionResponse>> getPrescriptionById(
            @PathVariable Long patientId,
            @PathVariable Long id
    ) {
        PrescriptionResponse response = prescriptionService.getPrescriptionById(patientId, id);
        return ClinixApiResponse.success(HttpStatus.OK, response, "Prescription details fetched");
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update prescription by ID", description = "Updates an existing prescription record.")
    public ResponseEntity<ClinixApiResponse<PrescriptionResponse>> updatePrescriptionById(
            @PathVariable Long id,
            @RequestBody @Valid UpdatePrescriptionRequest request
    ) {
        PrescriptionResponse response = prescriptionService.updatePrescriptionById(id, request);
        return ClinixApiResponse.success(HttpStatus.OK, response, "Prescription updated");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete prescription by ID", description = "Deletes a prescription record based on ID.")
    public ResponseEntity<Void> deletePrescriptionById(@PathVariable Long id) {
        prescriptionService.deletePrescriptionById(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/pdf")
    @Operation(
            summary = "Generate Prescription Print-Fill PDF",
            description = "Generates a content-only PDF for printing on the pre-printed Aditya Dental Clinic letterhead pad. The physical paper provides the header, watermark, footer, and QR code."
    )
    public ResponseEntity<byte[]> getPrescriptionPdf(
            @PathVariable Long id,
            @Nullable @RequestBody PdfData data) {

        PrescriptionPdfResponse pdfResponse = prescriptionService.generatePrescriptionPdf(id, data);

        return PdfResponseUtil.inline(pdfResponse.pdf(), pdfResponse.name());
    }

    private boolean isDataRequired(String referralType) {
        return "extended".equalsIgnoreCase(referralType) || "standard".equalsIgnoreCase(referralType);
    }
}
