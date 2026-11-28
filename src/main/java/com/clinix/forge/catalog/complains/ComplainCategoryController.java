package com.clinix.forge.catalog.complains;

import com.clinix.forge.catalog.complains.dto.ComplainCategoryResponse;
import com.clinix.forge.catalog.complains.dto.CreateComplainCategoryRequest;
import com.clinix.forge.catalog.complains.dto.UpdateComplainCategoryRequest;
import com.clinix.forge.core.payload.ClinixApiResponse;
import com.clinix.forge.core.payload.PaginationMetadata;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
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
@RequestMapping("/catalog/categories/complains")
@RequiredArgsConstructor
@Tag(
        name = "Complain Category Management",
        description = "Endpoints to manage complain categories"
)
public class ComplainCategoryController {

    private final ComplainCategoryService complainCategoryService;

    @PostMapping
    @Operation(
            summary = "Create a new complain category",
            description = "Adds a new complain category to the system."
    )
    public ResponseEntity<ClinixApiResponse<ComplainCategoryResponse>> createComplainCategory(
            @RequestBody
            @Valid
            CreateComplainCategoryRequest request
    ) {
        ComplainCategoryResponse response = complainCategoryService.createComplainCategory(request);
        return ClinixApiResponse.success(HttpStatus.CREATED, response, "Complain category added");
    }

    @GetMapping
    @Operation(
            summary = "Get all complain categories",
            description = "Retrieves all the complain categories."
    )
    public ResponseEntity<ClinixApiResponse<List<ComplainCategoryResponse>>> getAllComplainCategories(
            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "Page number must be greater than or equal to 0.")
            int pageNo,

            @RequestParam(defaultValue = "10")
            @Min(value = 5, message = "Page size must be at least 5.")
            @Max(value = 1000, message = "Page size must be less than or equal to 1000.")
            int pageSize
    ) {
        Page<ComplainCategoryResponse> response = complainCategoryService.getPaginatedComplainCategories(pageNo, pageSize);
        return ClinixApiResponse.paginated(
                HttpStatus.OK,
                response.getContent(),
                PaginationMetadata.of(response),
                "Complain categories fetched"
        );
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get all sub-categories",
            description = "Sends back a list of complain categories under the requested category."
    )
    public ResponseEntity<ClinixApiResponse<List<ComplainCategoryResponse>>> getallSubCategoriesForId(
            @RequestParam(defaultValue = "1")
            @Min(value = 1, message = "Page number must be greater than or equal to 1.")
            int pageNo,

            @RequestParam(defaultValue = "10")
            @Min(value = 5, message = "Page size must be at least 5.")
            @Max(value = 1000, message = "Page size must be less than or equal to 1000.")
            int pageSize
    ) {
        Page<ComplainCategoryResponse> response = complainCategoryService.getPaginatedComplainCategories(pageNo, pageSize);
        return ClinixApiResponse.paginated(
                HttpStatus.OK,
                response.getContent(),
                PaginationMetadata.of(response),
                "Complain sub-categories fetched"
        );
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Update Complain Category",
            description = "Updates an existing complain category."
    )
    public ResponseEntity<ClinixApiResponse<ComplainCategoryResponse>> updateComplainCategory(
            @PathVariable(name = "id", required = true)
            Long id,

            @RequestBody
            @Valid
            UpdateComplainCategoryRequest request
    ) {
        ComplainCategoryResponse response = complainCategoryService.updateComplainCategoryById(id, request);
        return ClinixApiResponse.success(HttpStatus.OK, response, "Complain category updated");
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Delete a complain category",
            description = "Deletes a complain category record from database"
    )
    public ResponseEntity<Void> deleteComplainCategory(
            @PathVariable(required = true)
            Long id
    ) {
        complainCategoryService.deleteComplainCategoryById(id);
        return ResponseEntity.noContent().build();
    }
}
