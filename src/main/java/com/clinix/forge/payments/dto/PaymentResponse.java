package com.clinix.forge.payments.dto;

import com.clinix.forge.payments.entity.PaymentMethod;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.time.LocalDate;

@Schema(description = "Represents payment transaction details in the system")
public record PaymentResponse(
        @Schema(description = "Unique ID of the payment", example = "1")
        Long id,

        @Schema(description = "Receipt number for the payment for the reference of the clinic", example = "Y/2026-2027/0001")
        String receiptNo,

        @Schema(description = "Unique ID of the associated treatment", example = "3")
        Long treatmentId,

        @Schema(description = "Detail provided in the associated treatment", example = "Treatment details")
        String treatmentDetail,

        @Schema(description = "Treatment details shown on the receipt / Form 3C", example = "Root canal therapy")
        String treatmentDetails,

        @Schema(description = "Date of the treatment for which receipt was generated", example = "2000-01-01")
        LocalDate date,

        @Schema(description = "The amount paid", example = "1500.00")
        Double amount,

        @Schema(description = "Payment method used (CASH, ONLINE, CHEQUE)")
        PaymentMethod method,

        @Schema(description = "Transaction reference or check number", example = "TXN987654321")
        String reference,

        @Schema(description = "Date the payment was received", example = "2026-06-12")
        LocalDate receivedDate,

        @Schema(description = "Timestamp when the payment record was created")
        Instant createdAt,

        @Schema(description = "Timestamp when the payment record was last updated")
        Instant updatedAt
) {

}
