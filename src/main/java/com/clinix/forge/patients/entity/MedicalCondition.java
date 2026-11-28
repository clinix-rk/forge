package com.clinix.forge.patients.entity;

import com.clinix.forge.core.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

/**
 * Database entity representing medical conditions
 */
@Entity
@Table(name = "medical_conditions")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MedicalCondition extends BaseEntity {

    /**
     * Name of the medical condition
     */
    @Column(nullable = false, unique = true)
    private String name;

    /**
     * Patients having the medical conditions
     */
    @ManyToMany(mappedBy = "medicalConditions", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Patient> patients = new HashSet<>();
}
