package com.clinix.forge.patients;

import com.clinix.forge.core.payload.ClinixApiResponse;
import com.clinix.forge.core.payload.PaginationMetadata;
import com.clinix.forge.patients.dto.CreatePatientRequest;
import com.clinix.forge.patients.dto.PatientResponse;
import com.clinix.forge.patients.dto.UpdatePatientRequest;
import com.clinix.forge.storage.FileMetadata;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * Rest controller to manage incoming API calls to manage patient data
 *
 * @author Rut Koticha
 * @since 1
 */
@Validated
@RestController
@RequestMapping("/patients")
@RequiredArgsConstructor
@Tag(name = "Patient Management", description = "Endpoints to manage patient data")
public class PatientController {

    /**
     * Patient service implementation object to manage the patient data
     */
    private final PatientService patientService;

    /**
     * Request handler for HTTP POST requests to create a patient record
     *
     * @param request the patient data sent in request body
     * @return the created patient data wrapped in {@link ClinixApiResponse}
     */
    @PostMapping
    @Operation(
            summary = "Add a new patient",
            description = "Creates a new patient record and assigns a new case number")
    @ApiResponses(
            value = {
                    @ApiResponse(responseCode = "201", description = "Patient record created."),
                    @ApiResponse(responseCode = "400", description = "Invalid input data"),
                    @ApiResponse(responseCode = "404", description = "Associated doctor not found")
            })
    public ResponseEntity<ClinixApiResponse<PatientResponse>> create(
            @RequestBody @Valid CreatePatientRequest request) {
        PatientResponse patient = patientService.createPatient(request);

        return ClinixApiResponse.success(HttpStatus.CREATED, patient, "Patient added");
    }

    /**
     * Request handler for HTTP GET request to fetch a patient record given its id
     *
     * @param id the id of the patient to fetch the data for
     * @return the fetched patient data wrapped in {@link ClinixApiResponse}
     */
    @GetMapping("/{id}")
    @Operation(
            summary = "Get patient data by id",
            description = "Fetches patient data for given id")
    @ApiResponses(
            value = {
                    @ApiResponse(responseCode = "200", description = "Fetched patient record"),
                    @ApiResponse(responseCode = "404", description = "Patient not found")
            })
    public ResponseEntity<ClinixApiResponse<PatientResponse>> getById(@PathVariable Long id) {
        PatientResponse patient = patientService.getPatientById(id);

        return ClinixApiResponse.success(HttpStatus.OK, patient, "Patient details fetched");
    }

    /**
     * Request handler for HTTP GET request Search patients using a given search term
     *
     * @param term     term to search the database
     * @param pageable page requirements for the request
     * @return List of patients with pagination attributes
     */
    @GetMapping
    @Operation(
            summary = "Get paginated list of patients",
            description = "Retrieves a paginated list of patients.")
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Patient records retrieved successfully"),
                    @ApiResponse(responseCode = "400", description = "Invalid validation parameters")
            })
    public ResponseEntity<ClinixApiResponse<List<PatientResponse>>> getAll(
            @RequestParam(required = false) String term, @ParameterObject Pageable pageable) {

        Page<PatientResponse> patients = patientService.searchPatients(term, pageable);

        return ClinixApiResponse.paginated(
                HttpStatus.OK,
                patients.getContent(),
                PaginationMetadata.of(patients),
                "Patients found with given filters and values");
    }

    /**
     * Request handler for HTTP PUT request to update the patient given patientId
     *
     * @param patientId patientId of the patient to update
     * @param request   Updated data for the update request
     * @return Updated patient details
     */
    @PutMapping("/{patientId}")
    @Operation(
            summary = "Update patient giving patient id",
            description = "Updates details of an existing patient")
    @ApiResponses(
            value = {
                    @ApiResponse(responseCode = "200", description = "Patient details updated"),
                    @ApiResponse(responseCode = "400", description = "Invalid data for value update"),
                    @ApiResponse(responseCode = "404", description = "Patient not found")
            })
    public ResponseEntity<ClinixApiResponse<PatientResponse>> update(
            @PathVariable Long patientId, @RequestBody @Valid UpdatePatientRequest request) {
        PatientResponse updatedPatient = patientService.updatePatientById(patientId, request);

        return ClinixApiResponse.success(HttpStatus.OK, updatedPatient, "Patient details updated");
    }

    /**
     * Request handler for HTTP GET request to fetch medical conditions
     *
     * @return returns the medical conditions in a list
     */
    @GetMapping("/medical-conditions")
    @Operation(
            summary = "Fetch all medical conditions",
            description = "Fetch all the medical conditions stored in the database")
    @ApiResponses(
            value = {
                    @ApiResponse(responseCode = "200", description = "Medical conditions fetched")
            })
    public ResponseEntity<ClinixApiResponse<List<String>>> getAllMedicalConditions() {
        List<String> conditions = patientService.getAllMedicalConditions();
        return ClinixApiResponse.success(HttpStatus.OK, conditions, "Medical conditions fetched");
    }

    /**
     * Request handler for HTTP GET request to fetch drug allergies
     *
     * @return returns the drug allergies in a list
     */
    @GetMapping("/drug-allergies")
    @Operation(
            summary = "Fetch all drug allergies",
            description = "Fetch all the drug allergies stored in the database")
    @ApiResponses(
            value = {@ApiResponse(responseCode = "200", description = "Drug allergies fetched")})
    public ResponseEntity<ClinixApiResponse<List<String>>> getAllDrugAllergies() {
        List<String> allergies = patientService.getAllDrugAllergies();
        return ClinixApiResponse.success(HttpStatus.OK, allergies, "Drug allergies fetched");
    }

    /**
     * Request handler for HTTP DELETE request to delete a patient given patientId
     *
     * @param patientId id of the patient to delete
     * @return returns no content as response
     */
    @DeleteMapping("/{id}")
    @Operation(
            summary = "Delete patient by ID",
            description = "Deletes a patient record based on ID.")
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "204",
                            description = "Patient record deleted successfully"),
                    @ApiResponse(responseCode = "404", description = "Patient not found")
            })
    public ResponseEntity<Void> deleteById(@PathVariable Long patientId) {
        patientService.deletePatientById(patientId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{patientId}/upload")
    public ResponseEntity<ClinixApiResponse<FileMetadata>> uploadPatientFile(
            @PathVariable
            long patientId,

            @RequestParam(name = "file")
            MultipartFile file
    ) throws IOException {
        FileMetadata metadata = patientService.uploadPatientFile(file, patientId);

        return ClinixApiResponse.success(HttpStatus.OK,
                metadata,
                "File uploaded successfully");
    }

    @PostMapping("/{patientId}/download")
    public ResponseEntity<Resource> downloadPatientFile(
            @PathVariable
            long patientId
    ) throws IOException {
        FileMetadata metadata = patientService.getFileMetadata(patientId);
        Resource fileResource = patientService.getFileResource(patientId);

        return ResponseEntity
                .ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + fileResource.getFilename() + "\""
                )
                .contentType(MediaType.parseMediaType(metadata.getMimeType()))
                .contentLength(metadata.getSize())
                .body(fileResource);
    }


    @DeleteMapping("/{patientId}/delete-file")
    public ResponseEntity<Void> deletePatientFile(
            @PathVariable
            long patientId
    ) throws IOException {
        patientService.deletePatientFile(patientId);

        return ResponseEntity.noContent().build();
    }
}
