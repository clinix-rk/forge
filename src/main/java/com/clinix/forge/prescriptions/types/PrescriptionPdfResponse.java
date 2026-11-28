package com.clinix.forge.prescriptions.types;

public record PrescriptionPdfResponse(
        byte[] pdf,
        String name
) {

}
