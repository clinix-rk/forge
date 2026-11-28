package com.clinix.forge.patients.dto;

import com.clinix.forge.patients.entity.Gender;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/**
 * Patient transfer object representing the payload to create a new patient entry.
 *
 * <p>Carries user-submitted details required for onboarding a patient into the system. Instances of
 * this record are expected to pass validation prior to processing.
 *
 * @param doctorId          the id of the doctor treating the patient; required field, must be a strict
 *                          positive integer
 * @param name              the name of the patient; required field, must be at least 3 - 50 characters long
 * @param dateOfBirth       date of birth of the patient; required field, past dates allowed only; used
 *                          for age calculations
 * @param gender            gender of the patient; required field, must have value of {@link Gender}
 * @param email             the email address provided by the patient; must follow a proper email format
 *                          if provided
 * @param address           the residential address of the patient
 * @param city              the city, patient is living in
 * @param pincode           postal code for their address; must be a 6-digit number if provided
 * @param referredBy        person referenced the patient to the clinic
 * @param phoneNumbers      phone numbers of the patient
 * @param medicalConditions medical conditions of the patient
 * @param drugAllergies     any drug allergies to keep in mind for patient
 */
@Schema(description = "Data transfer object for new patient.")
public record CreatePatientRequest(
        @NotNull(message = "Doctor ID is required")
        @Positive(message = "Doctor ID must be a positive number")
        @Schema(description = "Id of the treating doctor", example = "A")
        Long doctorId,

        @NotBlank(message = "Patient name cannot be blank")
        @Size(min = 3, max = 50, message = "Name must not exceed 50 characters")
        @Schema(description = "Name of the patient", example = "John Doe")
        String name,

        @Past(message = "Date of birth must be a past date")
        @Schema(description = "Date of the birth of the patient")
        LocalDate dateOfBirth,

        @Schema(description = "Gender of the patient", example = "MALE")
        Gender gender,

        @Email(message = "Invalid email format")
        @Size(max = 100, message = "Email must not exceed 100 characters")
        @Schema(
                description = "Email address provided by the patient",
                example = "someone@example.com")
        String email,

        @Schema(description = "Residential address of the patient")
        String address,

        @Size(max = 50, message = "City name must not exceed 50 characters")
        @Schema(description = "City name, where the patient is residing")
        String city,

        @Pattern(regexp = "^[a-zA-Z0-9-]+$", message = "Pincode must be in Indian pincode format")
        @Schema(description = "Pincode of the user's residence.")
        String pincode,

        @Size(max = 50, message = "Referred by text must not exceed 50 characters")
        @Schema(description = "Person who referred the patient to the clinic")
        String referredBy,

        @NotNull(message = "Phone numbers list cannot be null")
        @Size(min = 1, max = 2, message = "A patient must have between 1 and 2 phone numbers")
        @Schema(description = "List of phone numbers provided by the patient")
        List<@Valid PhoneNumberRequest> phoneNumbers,

        @Schema(description = "Medical conditions of the patient")
        Set<String> medicalConditions,

        @Schema(description = "Drug allergies of the patient")
        Set<String> drugAllergies
) {

}
