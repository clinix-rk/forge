package com.clinix.forge.patients;

import com.clinix.forge.patients.dto.CreatePatientRequest;
import com.clinix.forge.patients.dto.PatientResponse;
import com.clinix.forge.patients.dto.PhoneNumberRequest;
import com.clinix.forge.patients.dto.UpdatePatientRequest;
import com.clinix.forge.patients.entity.DrugAllergy;
import com.clinix.forge.patients.entity.MedicalCondition;
import com.clinix.forge.patients.entity.Patient;
import com.clinix.forge.patients.entity.PhoneNumber;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

/**
 * Defines mappings between patient domain entities and data transfer objects.
 */
@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        builder = @org.mapstruct.Builder(disableBuilder = true)
)
public interface PatientMapper {

    /**
     * Creates a patient entity from the given creation request.
     *
     * @param request the patient creation request
     * @return the mapped patient entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "caseNo", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "medicalConditions", ignore = true)
    @Mapping(target = "drugAllergies", ignore = true)
    @Mapping(target = "doctor", ignore = true)
    @Mapping(target = "serial", ignore = true)
    @Mapping(target = "phoneNumbers", ignore = true)
    @Mapping(target = "patientFileId", ignore = true)
    Patient toEntity(CreatePatientRequest request);

    /**
     * Updates a patient entity with the values from the given update request.
     *
     * @param request the patient update request
     * @param entity  the patient entity to update
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "caseNo", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "medicalConditions", ignore = true)
    @Mapping(target = "drugAllergies", ignore = true)
    @Mapping(target = "doctor", ignore = true)
    @Mapping(target = "serial", ignore = true)
    @Mapping(target = "phoneNumbers", ignore = true)
    @Mapping(target = "patientFileId", ignore = true)
    void updateEntity(UpdatePatientRequest request, @MappingTarget Patient entity);

    /**
     * Creates a patient response from the given patient entity.
     *
     * @param entity the patient entity to map
     * @return the mapped patient response
     */
    PatientResponse toResponse(Patient entity);

    /**
     * Creates a phone number entity from the given request.
     *
     * @param request the phone number request
     * @return the mapped phone number entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "patient", ignore = true)
    PhoneNumber toPhoneEntity(PhoneNumberRequest request);

    /**
     * Extracts the name from the given medical condition entity
     *
     * @param condition the given medical condition entity
     * @return the name extracted from the medical condition entity
     */
    default String mapMedicalCondition(MedicalCondition condition) {
        return condition != null ? condition.getName() : null;
    }

    /**
     * Extracts the name from the given drug allergy entity
     *
     * @param allergy the given drug allergy entity
     * @return the name extracted from the drug allergy entity
     */
    default String mapDrugAllergy(DrugAllergy allergy) {
        return allergy != null ? allergy.getName() : null;
    }
}
