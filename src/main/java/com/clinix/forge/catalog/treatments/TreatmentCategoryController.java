package com.clinix.forge.catalog.treatments;

import com.clinix.forge.catalog.treatments.dto.CreateTreatmentCategoryRequest;
import com.clinix.forge.catalog.treatments.dto.TreatmentCategoryResponse;
import com.clinix.forge.catalog.treatments.dto.UpdateTreatmentCategoryRequest;
import com.clinix.forge.core.payload.ClinixApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequestMapping("/catalog/categories/treatments")
@RequiredArgsConstructor
@Tag(
        name = "Treatment Category Management",
        description = "Endpoints to manage the treatment category catalog"
)
public class TreatmentCategoryController {

    private final TreatmentCategoryService treatmentCategoryService;

    @PostMapping
    @Operation(
            summary = "Add treatment category",
            description = "Adds a new treatment category to the system"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Added treatment category")
    })
    public ResponseEntity<ClinixApiResponse<TreatmentCategoryResponse>> createTreatmentCategory(
            @Valid
            @NotNull(message = "Request body can not be null")
            @RequestBody
            CreateTreatmentCategoryRequest request
    ) {
        TreatmentCategoryResponse response = treatmentCategoryService.createTreatmentCategory(request);

        return ClinixApiResponse.success(HttpStatus.CREATED, response, "Added treatment category");
    }

    @GetMapping
    @Operation(
            summary = "Fetch all treatment categories",
            description = "Fetches all the treatment categories"
    )
    public ResponseEntity<ClinixApiResponse<List<TreatmentCategoryResponse>>> getAllTreatmentCategories(
            @RequestParam(value = "null", required = false)
            Long parentId
    ) {
        List<TreatmentCategoryResponse> categories = treatmentCategoryService.getAllTreatmentCategories(parentId);

        return ClinixApiResponse.success(HttpStatus.OK, categories, "Fetched treatment categories");
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Update treatment categories",
            description = "Updates an existing treatment category record"
    )
    public ResponseEntity<ClinixApiResponse<TreatmentCategoryResponse>> updateTreatmentCategoryById(
            @PathVariable
            Long id,

            @NotNull
            @Valid
            @RequestBody
            UpdateTreatmentCategoryRequest request
    ) {
        TreatmentCategoryResponse response = treatmentCategoryService.updateTreatmentCategoryById(id, request);

        return ClinixApiResponse.success(HttpStatus.OK, response, "Updated treatment category");
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Delete treatment categories",
            description = "Deletes an existing patient treatment record."
    )
    public ResponseEntity<Void> deleteTreatmentCategory(
            @PathVariable
            Long id
    ) {
        treatmentCategoryService.deleteTreatmentCategoryById(id);

        return ResponseEntity.noContent().build();
    }
}
