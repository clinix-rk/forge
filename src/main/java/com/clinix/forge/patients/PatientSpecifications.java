package com.clinix.forge.patients;

import com.clinix.forge.patients.entity.Patient;
import com.clinix.forge.patients.entity.Patient_;
import com.clinix.forge.patients.entity.PhoneNumber;
import com.clinix.forge.patients.entity.PhoneNumber_;
import jakarta.persistence.criteria.Join;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

/**
 * Provides reusable JPA specifications for filtering patient entities.
 */
public final class PatientSpecifications {

    private PatientSpecifications() {
        // Restrict instantiation
    }

    /**
     * Creates a specification for case-insensitive partial matching of patient names.
     *
     * <p>Returns an unrestricted specification when the given name is null or blank.
     *
     * @param name the name to search for
     * @return a specification for filtering patients by name
     */
    public static Specification<Patient> hasName(String name) {
        return (root, query, criteriaBuilder) -> {
            if (name == null || name.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            String pattern = "%"
                    + name.trim().toLowerCase(Locale.ROOT)
                    + "%";

            return criteriaBuilder.like(
                    criteriaBuilder.lower(root.get(Patient_.name)),
                    pattern
            );
        };
    }

    /**
     * Creates a specification for exact matching of patient phone numbers.
     *
     * <p>Returns an unrestricted specification when the given phone number is null or blank.
     *
     * @param phoneNo the phone number to search for
     * @return a specification for filtering patients by phone number
     */
    public static Specification<Patient> hasPhoneNo(String phoneNo) {
        return (root, query, criteriaBuilder) -> {
            if (phoneNo == null || phoneNo.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            Join<Patient, PhoneNumber> phoneJoin = root.join(Patient_.phoneNumbers);

            query.distinct(true);

            return criteriaBuilder.equal(
                    phoneJoin.get(PhoneNumber_.phoneNumber),
                    phoneNo.trim()
            );
        };
    }

    /**
     * Creates a specification for exact matching of patient case numbers.
     *
     * <p>Returns an unrestricted specification when the given case number is null or blank.
     *
     * @param caseNo the case number to search for
     * @return a specification for filtering patients by case number
     */
    public static Specification<Patient> hasCaseNo(String caseNo) {
        return (root, query, criteriaBuilder) -> {
            if (caseNo == null || caseNo.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.equal(
                    root.get(Patient_.caseNo),
                    caseNo.trim()
            );
        };
    }

    /**
     * Creates a specification for exact matching of patient serial numbers.
     *
     * <p>Returns an unrestricted specification when the given serial number is null or blank.
     *
     * @param serial the serial number to search for
     * @return a specification for filtering patients by serial number
     */
    public static Specification<Patient> hasSerial(Integer serial) {
        return (root, query, criteriaBuilder) -> {
            if (serial == null) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.equal(
                    root.get(Patient_.serial),
                    serial
            );
        };
    }
}
