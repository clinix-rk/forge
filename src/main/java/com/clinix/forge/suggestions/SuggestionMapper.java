package com.clinix.forge.suggestions;

import com.clinix.forge.suggestions.dto.CreateSuggestionRequest;
import com.clinix.forge.suggestions.dto.SuggestionResponse;
import com.clinix.forge.suggestions.dto.UpdateSuggestionRequest;
import com.clinix.forge.suggestions.entity.Suggestion;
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
public interface SuggestionMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "patient", ignore = true)
    @Mapping(target = "suggestionFileId", ignore = true)
    Suggestion toEntity(CreateSuggestionRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "patient", ignore = true)
    @Mapping(target = "suggestionFileId", ignore = true)
    void updateEntityFromRequest(UpdateSuggestionRequest request, @MappingTarget Suggestion entity);

    @Mapping(target = "patientId", source = "patient.id")
    SuggestionResponse toResponse(Suggestion entity);
}
