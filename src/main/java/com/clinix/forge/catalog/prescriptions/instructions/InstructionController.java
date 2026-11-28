package com.clinix.forge.catalog.prescriptions.instructions;

import com.clinix.forge.catalog.prescriptions.instructions.dto.CreateInstructionRequest;
import com.clinix.forge.catalog.prescriptions.instructions.dto.InstructionResponse;
import com.clinix.forge.catalog.prescriptions.instructions.dto.UpdateInstructionRequest;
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
@RequestMapping("/catalog/instructions")
@RequiredArgsConstructor
@Tag(name = "Instruction catalog management", description = "Endpoints for managing drug instructions")
public class InstructionController {

    private final InstructionService instructionService;

    @PostMapping
    @Operation(summary = "Add a drug instruction pattern", description = "Creates a new drug dosage pattern.")
    public ResponseEntity<ClinixApiResponse<InstructionResponse>> createDrugInstruction(
            @RequestBody @Valid CreateInstructionRequest request
    ) {
        InstructionResponse response = instructionService.createDrugInstruction(request);
        return ClinixApiResponse.success(HttpStatus.CREATED, response, "Drug instruction added");
    }

    @GetMapping
    @Operation(summary = "Get drug instructions (Paginated)", description = "Retrieves a paginated list of all drug dosage patterns.")
    public ResponseEntity<ClinixApiResponse<List<InstructionResponse>>> getAllDrugInstructions(
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Page number must be greater than or equal to 0.") int pageNo,
            @RequestParam(defaultValue = "10") @Min(value = 5, message = "Page size must be at least 5.") @Max(value = 1000, message = "Page size must be less than or equal to 1000.") int pageSize
    ) {
        Page<InstructionResponse> response = instructionService.getAllDrugInstructions(pageNo, pageSize);


        return ClinixApiResponse.paginated(
                HttpStatus.OK,
                response.getContent(),
                PaginationMetadata.of(response),
                "");
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update drug instruction by ID", description = "Updates an existing drug dosage pattern details.")
    public ResponseEntity<ClinixApiResponse<InstructionResponse>> updateDrugInstructionById(
            @PathVariable Long id,
            @RequestBody @Valid UpdateInstructionRequest request
    ) {
        InstructionResponse response = instructionService.updateDrugInstructionById(id, request);
        return ClinixApiResponse.success(HttpStatus.OK, response, "Drug instruction updated");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete drug instruction by ID", description = "Deletes a drug dosage pattern based on ID.")
    public ResponseEntity<Void> deleteDrugInstructionById(@PathVariable Long id) {
        instructionService.deleteDrugInstructionById(id);
        return ResponseEntity.noContent().build();
    }
}
