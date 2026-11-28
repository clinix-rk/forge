package com.clinix.forge.payments;

import com.clinix.forge.core.payload.ClinixApiResponse;
import com.clinix.forge.core.payload.PaginationMetadata;
import com.clinix.forge.core.pdf.PdfResponseUtil;
import com.clinix.forge.payments.dto.CreatePaymentRequest;
import com.clinix.forge.payments.dto.PaymentResponse;
import com.clinix.forge.payments.dto.UpdatePaymentRequest;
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
@RequestMapping("/patients/{patientId}/payments")
@RequiredArgsConstructor
@Tag(name = "Payments Management", description = "Endpoints for managing receipts and payments")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    @Operation(summary = "Add a payment", description = "Adds a new payment record to related to a patient")
    public ResponseEntity<ClinixApiResponse<PaymentResponse>> createPayment(
            @PathVariable
            Long patientId,

            @RequestBody
            @Valid
            CreatePaymentRequest request
    ) {
        PaymentResponse response = paymentService.createPayment(patientId, request);
        return ClinixApiResponse.success(HttpStatus.CREATED, response, "Payment added");
    }

    @GetMapping
    @Operation(summary = "Get payments (Paginated)", description = "Retrieves a paginated list of all payments.")
    public ResponseEntity<ClinixApiResponse<List<PaymentResponse>>> getAllPayments(
            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "Page number cannot be smaller than 0")
            int pageNo,

            @RequestParam(defaultValue = "10")
            @Min(value = 5, message = "Page number size can not be smaller than 5")
            @Max(value = 1000, message = "Page size must be less than or equal to 1000.")
            int pageSize,

            @PathVariable
            Long patientId
    ) {
        Page<PaymentResponse> response = paymentService.getAllPayments(patientId, pageNo, pageSize);
        return ClinixApiResponse.paginated(
                HttpStatus.OK,
                response.getContent(),
                PaginationMetadata.of(response),
                "Payments fetched"
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get payment information using the payment id", description = "Returns payment details for payment with given id")
    public ResponseEntity<ClinixApiResponse<PaymentResponse>> getPaymentById(
            @PathVariable
            Long patientId,

            @PathVariable
            Long paymentId
    ) {
        PaymentResponse response = paymentService.getPaymentById(patientId, paymentId);
        return ClinixApiResponse.success(HttpStatus.OK, response, "Payment details fetched");
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update payment by ID", description = "Updates an existing payment details.")
    public ResponseEntity<ClinixApiResponse<PaymentResponse>> updatePaymentById(
            @PathVariable
            Long id,

            @PathVariable
            Long patientId,

            @RequestBody
            @Valid
            UpdatePaymentRequest request
    ) {
        PaymentResponse response = paymentService.updatePaymentById(patientId, id, request);
        return ClinixApiResponse.success(HttpStatus.OK, response, "Payment updated");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete payment by ID", description = "Deletes a payment record based on ID.")
    public ResponseEntity<Void> deletePaymentById(
            @PathVariable Long id,
            @PathVariable Long patientId
    ) {
        paymentService.deletePaymentById(patientId, id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/pdf")
    @Operation(summary = "Get receipt of payment by Id", description = "Generates PDF for a single receipt entry.")
    public ResponseEntity<byte[]> getSingleReceiptPdf(
            @PathVariable Long patientId,
            @PathVariable Long id
    ) {
        byte[] pdf = paymentService.generateSinglePaymentReceipt(patientId, id);

        return PdfResponseUtil.inline(pdf, "prescription.pdf");
    }
}
