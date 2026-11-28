package com.clinix.forge.catalog.prescriptions.dosages;

import com.clinix.forge.catalog.prescriptions.dosages.dto.CreateDrugDosageRequest;
import com.clinix.forge.catalog.prescriptions.dosages.dto.DrugDosageResponse;
import com.clinix.forge.catalog.prescriptions.dosages.dto.UpdateDrugDosageRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        builder = @org.mapstruct.Builder(disableBuilder = true)
)
public interface DosageMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "prescriptionMedicines", ignore = true)
    DosageEntity toDosageEntity(CreateDrugDosageRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "prescriptionMedicines", ignore = true)
    void updateDosageFromRequest(UpdateDrugDosageRequest request, @MappingTarget DosageEntity entity);

    DrugDosageResponse toDosageResponse(DosageEntity entity);
}
