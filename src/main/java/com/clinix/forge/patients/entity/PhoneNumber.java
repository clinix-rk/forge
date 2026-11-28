package com.clinix.forge.patients.entity;

import com.clinix.forge.core.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Database entity to represent phone numbers
 */
@Entity
@Table(
        name = "phone_numbers",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_patient_phone_type",
                columnNames = {
                        "patient_id",
                        "type"
                }
        )
)
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PhoneNumber extends BaseEntity {

    /**
     * The phone number
     */
    @Column(name = "phone_number", length = 20, nullable = false)
    private String phoneNumber;

    /**
     * Type of the phone number
     */
    @Enumerated(value = EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PhoneType type;

    /**
     * Patient to which the phone number belongs to
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;
}
