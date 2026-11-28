package com.clinix.forge.patients.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Database entity representing drug allergies
 */
@Entity
@Table(name = "drug_allergies")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DrugAllergy {

    /**
     * id of the drug allergy
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Name of the drug allergy
     */
    @Column(nullable = false, unique = true)
    private String name;
}
