package com.clinix.forge.patients.entity;

/**
 * Represents the type of phone number associated with a patient.
 */
public enum PhoneType {

    /**
     * Represents the patient's primary phone number.
     *
     * <p>A primary phone number is required for every patient.
     */
    PRIMARY,

    /**
     * Represents the patient's secondary phone number
     */
    SECONDARY
}
