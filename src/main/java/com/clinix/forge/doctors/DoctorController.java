package com.clinix.forge.doctors;

import com.clinix.forge.core.payload.ClinixApiResponse;
import com.clinix.forge.core.payload.PaginationMetadata;
import com.clinix.forge.doctors.dto.CreateDoctorRequest;
import com.clinix.forge.doctors.dto.DoctorResponse;
import com.clinix.forge.doctors.dto.UpdateDoctorRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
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

/**
 * REST controller for managing doctor records.
 * Provides endpoints for doing CRUD operations doctors.
 */
@Validated
@RestController
@RequestMapping("/doctors")
@RequiredArgsConstructor
@Tag(name = "Doctor management", description = "Endpoints to manage doctor records")
public class DoctorController {

    private final DoctorService doctorService;

    /**
     * Registers a new doctor record.
     *
     * @param request the data to create a new doctor
     * @return the created doctor details
     */
    @PostMapping
    @Operation(
            summary = "Register a new doctor",
            description = "Adds a new doctor with the given details to the system"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "New doctor added to the system"
            )
    })
    public ResponseEntity<ClinixApiResponse<DoctorResponse>> addDoctor(
            @RequestBody
            @Valid
            CreateDoctorRequest request
    ) {
        DoctorResponse doctor = doctorService.createDoctor(request);

        return ClinixApiResponse.success(HttpStatus.CREATED, doctor, "New doctor added to the system");
    }

    /**
     * Retrieves a doctor by their unique identifier.
     *
     * @param id the ID of the doctor to retrieve
     * @return the doctor details
     */
    @GetMapping("/{id}")
    @Operation(
            summary = "Fetch doctor details by id",
            description = "Fetches the details of the doctor by giving the doctor id"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Fetched doctor details"
            )
    })
    public ResponseEntity<ClinixApiResponse<DoctorResponse>> getDoctorById(
            @PathVariable Long id
    ) {
        DoctorResponse doctor = doctorService.getDoctorById(id);

        return ClinixApiResponse.success(HttpStatus.OK, doctor, "Fetched doctor details");
    }

    /**
     * Retrieves a paginated list of doctors.
     *
     * @param pageNo   the page number to retrieve (starts from 0)
     * @param pageSize the number of records per page
     * @return a paginated payload of doctor details
     */
    @GetMapping
    @Operation(
            summary = "Get a list of all doctors",
            description = "Returns a list of all doctor with proper pagination"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Fetched doctor list"
            )
    })
    public ResponseEntity<ClinixApiResponse<List<DoctorResponse>>> getDoctors(
            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "Page number must be greater than or equal to 0.")
            int pageNo,

            @RequestParam(defaultValue = "10")
            @Min(value = 5, message = "Page size must be at least 5.")
            @Max(value = 1000, message = "Page size must be less than or equal to 1000")
            int pageSize
    ) {
        PageRequest pageRequest = PageRequest.of(pageNo, pageSize);

        Page<DoctorResponse> doctors = doctorService.getPaginatedDoctors(pageRequest);

        return ClinixApiResponse.paginated(
                HttpStatus.OK,
                doctors.getContent(),
                PaginationMetadata.of(doctors),
                "Fetched doctors"
        );
    }

    /**
     * Updates an existing doctor's record by their ID.
     *
     * @param id  the ID of the doctor to update
     * @param dto the updated doctor details
     * @return the updated doctor details
     */
    @PutMapping("/{id}")
    @Operation(
            summary = "Update doctor by ID",
            description = "Updates the information of an existing doctor."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Doctor record updated successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Doctor not found"
            )
    })
    public ResponseEntity<ClinixApiResponse<DoctorResponse>> updateDoctorById(
            @PathVariable Long id,
            @RequestBody @Valid UpdateDoctorRequest dto
    ) {
        DoctorResponse updatedDoctor = doctorService.updateDoctorById(id, dto);

        return ClinixApiResponse.success(HttpStatus.OK, updatedDoctor, "Doctor record updated");
    }

    /**
     * Deletes a doctor's record from the system by their ID.
     *
     * @param id the ID of the doctor to delete
     * @return an empty response indicating success
     */
    @DeleteMapping("/{id}")
    @Operation(
            summary = "Delete doctor by ID",
            description = "Performs a deletion of a doctor record based on ID."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Doctor record deleted successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Doctor not found"
            )
    })
    public ResponseEntity<Void> deleteDoctorById(
            @PathVariable Long id
    ) {
        doctorService.deleteDoctorById(id);

        return ResponseEntity.noContent().build();
    }
}
