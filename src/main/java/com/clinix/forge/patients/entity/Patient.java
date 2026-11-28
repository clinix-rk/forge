package com.clinix.forge.patients.entity;

import com.clinix.forge.core.entity.BaseEntity;
import com.clinix.forge.doctors.Doctor;
import com.clinix.forge.patients.PatientUtility;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Database entity representing patients
 */
@Entity
@Table(
        name = "patients",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_doctor_serial",
                        columnNames = {"doctor_id", "serial"})
        })
@Getter
@NoArgsConstructor
public class Patient extends BaseEntity {

    /**
     * The phone numbers given by the patient
     *
     * <p>There must be at least one phone number set to the patient which
     * having the PRIMARY type</p>
     */
    @OneToMany(mappedBy = "patient", cascade = CascadeType.ALL, orphanRemoval = true)
    private final Set<PhoneNumber> phoneNumbers = new HashSet<>();

    /**
     * Any medical condition that the patient is having
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "patient_medical_conditions",
            joinColumns = @JoinColumn(name = "patient_id"),
            inverseJoinColumns = @JoinColumn(name = "condition_id"))
    private final Set<MedicalCondition> medicalConditions = new HashSet<>();

    /**
     * Any allergies to the drugs that the doctor needs to be informed
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "patient_drug_allergies",
            joinColumns = @JoinColumn(name = "patient_id"),
            inverseJoinColumns = @JoinColumn(name = "allergy_id"))
    private final Set<DrugAllergy> drugAllergies = new HashSet<>();

    /**
     * Case number of the patient
     *
     * <p>Format: {Doctor Character}{Serial}</p>
     */
    @Column(name = "case_no", nullable = false, unique = true, updatable = false)
    private String caseNo;

    /**
     * Serial of the case number
     */
    @Positive
    @Column(nullable = false)
    private Integer serial;

    /**
     * Name of the patient
     */
    @Setter
    @Column(length = 50, nullable = false)
    private String name;

    /**
     * Date of birth of the patient
     *
     * <p>used for age calculation</p>
     */
    @Setter
    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    /**
     * Gender of the patient
     */
    @Setter
    @Enumerated(value = EnumType.STRING)
    @Column(length = 20)
    private Gender gender;

    /**
     * Email address provided by the patient for contact
     */
    @Setter
    @Column(length = 100)
    private String email;

    /**
     * Residential address provided by the patient
     */
    @Setter
    @Column
    private String address;

    /**
     * City the patient is living in
     */
    @Setter
    @Column(length = 50)
    private String city;

    /**
     * Pincode of the patient's residential address
     */
    @Setter
    @Column(length = 10)
    private String pincode;

    /**
     * The doctor who is treating the patient
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    /**
     * The person who referred the patient to the clinic
     */
    @Setter
    @Column(name = "referred_by", length = 50)
    private String referredBy;

    @Setter
    @Column(name = "patient_file_id", unique = true)
    private Long patientFileId;

// Operations related to the patients and the doctors

    /**
     * Assigns a doctor and generates the patient's case number.
     *
     * <p>This operation can only be performed once.</p>
     *
     * @param doctor doctor responsible for the patient
     * @param serial positive serial number assigned by the doctor
     * @throws NullPointerException     if {@code doctor} is null
     * @throws IllegalArgumentException if {@code serial} is not positive
     * @throws IllegalStateException    if a doctor has already been assigned
     */
    public void assignDoctorAndGenerateNewCase(Doctor doctor, Integer serial) {
        Objects.requireNonNull(doctor, "doctor must not be null");
        Objects.requireNonNull(serial, "serial must not be null");

        if (serial <= 0) {
            throw new IllegalArgumentException("serial must be positive");
        }

        if (this.doctor != null) {
            throw new IllegalStateException("doctor already assigned to the patient");
        }

        this.doctor = doctor;
        this.serial = serial;
        this.caseNo = PatientUtility.generateCaseNo(doctor.getCaseNoPrefix().charAt(0), serial);
    }

// No remove doctor because the doctor is never going to be removed once added

// Operations related to the patients and phone numbers

    /**
     * Adds phone number to the patient and creates bidirectional relation with the phone number table
     *
     * @param phone Phone number to link to the patient
     */
    public void addPhoneNumber(PhoneNumber phone) {
        Objects.requireNonNull(phone, "phone number must not be null");

        if (this.phoneNumbers.size() >= 2) {
            throw new IllegalStateException("Patient can not have more than two phone numbers");
        }

        phone.setPatient(this);
        this.phoneNumbers.add(phone);
    }

    /**
     * Gives a set of all phone numbers stored
     *
     * @return set of all stored phone numbers
     */
    public Set<PhoneNumber> getPhoneNumbers() {
        return Collections.unmodifiableSet(phoneNumbers);
    }

    /**
     * Removes the relation of the phone number from the patient
     *
     * @param phone the phone number to unlink from the patient
     */
    public void removePhoneNumber(PhoneNumber phone) {
        Objects.requireNonNull(phone, "phone number must not be null");

        if (!this.phoneNumbers.contains(phone)) {
            throw new IllegalArgumentException("Phone number doesn't belong to this patient");
        }

        if (this.phoneNumbers.size() == 1) {
            throw new IllegalStateException("Patient must have at least one phone number");
        }

        if (phone.getType() == PhoneType.PRIMARY) {
            PhoneNumber secondary = this.phoneNumbers.stream()
                    .filter(p -> p.getType() == PhoneType.SECONDARY)
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException(
                            "Can not remove primary phone number without a secondary phone number replacement"
                    ));

            secondary.setType(PhoneType.PRIMARY);
        }

        this.phoneNumbers.remove(phone);
        phone.setPatient(null);
    }

    /**
     * Removes a phone number from the patient's collection without changing
     * the type of the remaining phone numbers.
     *
     * @param phone the phone number to unlink
     * @throws NullPointerException     if phone is null
     * @throws IllegalArgumentException if the phone number does not belong to this patient
     */
    public void unlinkPhoneNumber(PhoneNumber phone) {
        Objects.requireNonNull(phone, "phone number must not be null");

        if (!this.phoneNumbers.remove(phone)) {
            throw new IllegalArgumentException(
                    "Phone number does not belong to this patient");
        }

        phone.setPatient(null);
    }

// Operations related to the patient and medical conditions

    /**
     * Links the given medical condition entity to the patient entity
     *
     * @param condition medical condition to link to the patient
     */
    public void addMedicalCondition(MedicalCondition condition) {
        Objects.requireNonNull(condition, "condition must not be null");
        this.medicalConditions.add(condition);
    }

    /**
     * Removes the link of the given medical condition from the patient if exists
     *
     * @param condition medical condition to unlink from the patient
     */
    public void removeMedicalCondition(MedicalCondition condition) {
        Objects.requireNonNull(condition, "condition must not be null");
        this.medicalConditions.remove(condition);
    }

// Operation related to the patient and drug allergies

    /**
     * Links the given drug allergy entity to the patient entity
     *
     * @param allergy drug allergy to link to the patient
     */
    public void addDrugAllergy(DrugAllergy allergy) {
        Objects.requireNonNull(allergy, "allergy must not be null");
        this.drugAllergies.add(allergy);
    }

    /**
     * Removes the link of the given drug allergy from the patient if exists
     *
     * @param allergy drug allergy to unlink from the patient
     */
    public void removeDrugAllergy(DrugAllergy allergy) {
        Objects.requireNonNull(allergy, "allergy must not be null");
        this.drugAllergies.remove(allergy);
    }
}
