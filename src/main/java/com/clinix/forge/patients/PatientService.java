package com.clinix.forge.patients;

import com.clinix.forge.core.exception.ResourceNotFoundException;
import com.clinix.forge.doctors.Doctor;
import com.clinix.forge.doctors.DoctorRepository;
import com.clinix.forge.patients.dto.CreatePatientRequest;
import com.clinix.forge.patients.dto.PatientResponse;
import com.clinix.forge.patients.dto.PhoneNumberRequest;
import com.clinix.forge.patients.dto.UpdatePatientRequest;
import com.clinix.forge.patients.entity.DrugAllergy;
import com.clinix.forge.patients.entity.MedicalCondition;
import com.clinix.forge.patients.entity.Patient;
import com.clinix.forge.patients.entity.PhoneNumber;
import com.clinix.forge.patients.repositories.DrugAllergyRepository;
import com.clinix.forge.patients.repositories.MedicalConditionRepository;
import com.clinix.forge.patients.repositories.PatientRepository;
import com.clinix.forge.storage.FileMetadata;
import com.clinix.forge.storage.service.FileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Business logic for the patient management
 */
@Slf4j
@Service
@Validated
@RequiredArgsConstructor
public class PatientService {

    /**
     * Patient repository for dealing with the database operations of patients table
     */
    private final PatientRepository patientRepository;

    /**
     * Doctor repository for dealing with the database operations of doctors table
     */
    private final DoctorRepository doctorRepository;

    /**
     * Medical Conditions repository for dealing with the database operations of medical conditions
     * table
     */
    private final MedicalConditionRepository medicalConditionRepository;

    /**
     * Drug allergies repository for dealing with the database operations of drug allergies table
     */
    private final DrugAllergyRepository drugAllergyRepository;

    /**
     * Patient mapper to map internal entity objects to DTOs
     */
    private final PatientMapper patientMapper;

    /**
     * Service used to store files on the file system
     */
    private final FileService fileService;

    /**
     * Creates a patient record and assigns a case number using the doctor's case number prefix and
     * the next available serial number.
     *
     * @param request the patient data to persist
     * @return Patient the response presenting the created patient
     * @throws ResourceNotFoundException if the associated doctor does not exist
     */
    @Transactional
    public PatientResponse createPatient(CreatePatientRequest request) {
        Doctor doctor =
                doctorRepository
                        .findByIdForUpdate(request.doctorId())
                        .orElseThrow(
                                () -> {
                                    log.warn(
                                            "Doctor not found during patient creation: doctorId={}",
                                            request.doctorId());
                                    return new ResourceNotFoundException(
                                            "Doctor not found: doctorId=" + request.doctorId());
                                });

        Integer lastSerial = patientRepository.findLastSerialByDoctorId(doctor.getId()).orElse(0);
        Integer newSerial = lastSerial + 1;

        String caseNo = PatientUtility.generateCaseNo(doctor.getCaseNoPrefix().charAt(0), newSerial);
        log.trace(
                "Generated new case number for patient: doctorId={} serial={} caseNo={}",
                doctor.getId(),
                newSerial,
                caseNo);

        Patient patient = patientMapper.toEntity(request);
        patient.assignDoctorAndGenerateNewCase(doctor, newSerial);

        Set<MedicalCondition> persistedMedicalConditions = findOrCreateMedicalConditions(request.medicalConditions());
        Set<DrugAllergy> persistedDrugAllergies = findOrCreateDrugAllergies(request.drugAllergies());

        persistedMedicalConditions.forEach(patient::addMedicalCondition);
        persistedDrugAllergies.forEach(patient::addDrugAllergy);

        request.phoneNumbers().stream()
                .map(patientMapper::toPhoneEntity)
                .forEach(patient::addPhoneNumber);

        Patient saved = patientRepository.save(patient);
        log.info(
                "Patient record created: patientId={}, doctorId={}, caseNo={}",
                saved.getId(),
                doctor.getId(),
                saved.getCaseNo());

        return patientMapper.toResponse(saved);
    }

    /**
     * Get a paginated and filtered list of patients based on search parameters.
     *
     * @param term     Search term to filter
     * @param pageable Paging requirements
     * @return Paginated list of patient responses
     */
    @Transactional(readOnly = true)
    public Page<PatientResponse> searchPatients(String term, Pageable pageable) {
        Specification<Patient> specification =
                PatientSpecifications.hasName(term)
                        .or(PatientSpecifications.hasCaseNo(term))
                        .or(PatientSpecifications.hasPhoneNo(term));

        if (term != null && !term.isBlank()) {
            try {
                int serial = Integer.parseInt(term.trim());
                specification = specification.or(PatientSpecifications.hasSerial(serial));
            } catch (NumberFormatException ignored) {
                // The search term is not a valid integer.
            }
        }

        return patientRepository.findAll(specification, pageable).map(patientMapper::toResponse);
    }

    /**
     * Get patient by providing database ID.
     *
     * @param id Patient ID
     * @return Patient response
     */
    @Transactional(readOnly = true)
    public PatientResponse getPatientById(Long id) {
        Patient patient =
                patientRepository
                        .findById(id)
                        .orElseThrow(
                                () -> {
                                    log.warn("Patient not found: patientId={}", id);

                                    return new ResourceNotFoundException(
                                            "Patient not found: patientId=" + id);
                                });

        return patientMapper.toResponse(patient);
    }

    /**
     * Update patient record by ID.
     *
     * @param id      The patient ID to update
     * @param request Update request data
     * @return Updated patient response
     */
    @Transactional
    public PatientResponse updatePatientById(Long id, UpdatePatientRequest request) {
        log.info("Updating patient with ID: {}", id);
        Patient patient =
                patientRepository
                        .findById(id)
                        .orElseThrow(
                                () -> {
                                    log.warn("Patient not found for update: patientId={}", id);
                                    return new ResourceNotFoundException(
                                            "Patient not found: patientId=" + id);
                                });

        patientMapper.updateEntity(request, patient);

        if (request.medicalConditions() != null) {
            Set<MedicalCondition> requested = findOrCreateMedicalConditions(request.medicalConditions());
            Set<MedicalCondition> existing = new HashSet<>(patient.getMedicalConditions());

            Set<MedicalCondition> toRemove = new HashSet<>(existing);
            toRemove.removeAll(requested);

            Set<MedicalCondition> toAdd = new HashSet<>(requested);
            toAdd.removeAll(existing);

            toRemove.forEach(patient::removeMedicalCondition);
            toAdd.forEach(patient::addMedicalCondition);
        }

        if (request.drugAllergies() != null) {
            Set<DrugAllergy> requested = findOrCreateDrugAllergies(request.drugAllergies());
            Set<DrugAllergy> existing = new HashSet<>(patient.getDrugAllergies());

            Set<DrugAllergy> toRemove = new HashSet<>(existing);
            toRemove.removeAll(requested);

            Set<DrugAllergy> toAdd = new HashSet<>(requested);
            toAdd.removeAll(existing);

            toRemove.forEach(patient::removeDrugAllergy);
            toAdd.forEach(patient::addDrugAllergy);
        }

        if (request.phoneNumbers() != null) {
            Set<PhoneNumber> updatedPhones = new HashSet<>();

            for (PhoneNumberRequest phoneRequest : request.phoneNumbers()) {
                PhoneNumber phone = patient.getPhoneNumbers().stream()
                        .filter(existing -> existing.getType() == phoneRequest.type())
                        .findFirst()
                        .orElseGet(() -> patientMapper.toPhoneEntity(phoneRequest));

                phone.setPhoneNumber(phoneRequest.phoneNumber());
                updatedPhones.add(phone);
            }

            Set<PhoneNumber> existingPhones = new HashSet<>(patient.getPhoneNumbers());

            existingPhones.removeAll(updatedPhones);
            existingPhones.forEach(patient::unlinkPhoneNumber);

            updatedPhones.stream()
                    .filter(phone -> phone.getPatient() == null)
                    .forEach(patient::addPhoneNumber);
        }

        Patient updatedPatient = patientRepository.save(patient);
        log.info("Updated patient: patientId={}", updatedPatient.getId());

        return patientMapper.toResponse(updatedPatient);
    }

    /**
     * Delete patient record by ID.
     *
     * @param patientId The patient ID to delete
     */
    @Transactional
    public void deletePatientById(Long patientId) {
        log.info("Deleting patient with ID: {}", patientId);

        if (!patientRepository.existsById(patientId)) {
            log.warn("Patient not found for delete: patientId={}", patientId);
            throw new ResourceNotFoundException("Patient not found: patientId=" + patientId);
        }

        patientRepository.deleteById(patientId);
        log.info("Patient deleted: patientId={}", patientId);
    }

    /**
     * Get all the medical conditions stored in the database as a list
     *
     * @return list of all stored medical conditions
     */
    @Transactional(readOnly = true)
    public List<String> getAllMedicalConditions() {
        return medicalConditionRepository.findAll().stream()
                .map(MedicalCondition::getName)
                .sorted()
                .toList();
    }

    /**
     * Get all the drug allergies stored in the database as a list
     *
     * @return list of all stored drug allergies
     */
    @Transactional(readOnly = true)
    public List<String> getAllDrugAllergies() {
        return drugAllergyRepository.findAll().stream()
                .map(DrugAllergy::getName)
                .sorted()
                .toList();
    }

    /**
     * Finds medical conditions stored in DB for the given names else creates
     *
     * @param conditionNames names of medical conditions to find/create
     * @return found medical condition entities
     */
    private Set<MedicalCondition> findOrCreateMedicalConditions(Set<String> conditionNames) {
        if (conditionNames == null || conditionNames.isEmpty()) {
            return new HashSet<>();
        }

        return conditionNames.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(name -> !name.isBlank())
                .map(
                        name ->
                                medicalConditionRepository
                                        .findByNameIgnoreCase(name)
                                        .orElseGet(
                                                () ->
                                                        medicalConditionRepository.save(
                                                                MedicalCondition.builder()
                                                                        .name(name)
                                                                        .build())))
                .collect(Collectors.toSet());
    }

    /**
     * Finds drug allergies stored in DB for the given names else creates
     *
     * @param allergyNames names of drug allergies to find/create
     * @return found drug allergies entities
     */
    private Set<DrugAllergy> findOrCreateDrugAllergies(Set<String> allergyNames) {
        if (allergyNames == null || allergyNames.isEmpty()) {
            return new HashSet<>();
        }

        return allergyNames.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(name -> !name.isBlank())
                .map(
                        name ->
                                drugAllergyRepository
                                        .findByNameIgnoreCase(name)
                                        .orElseGet(
                                                () ->
                                                        drugAllergyRepository.save(
                                                                DrugAllergy.builder()
                                                                        .name(name)
                                                                        .build())))
                .collect(Collectors.toSet());
    }

    public FileMetadata uploadPatientFile(MultipartFile file, long id) throws IOException {
        Patient patient =
                patientRepository
                        .findById(id)
                        .orElseThrow(
                                () -> {
                                    return new ResourceNotFoundException(
                                            "Patient not found: patientId=" + id);
                                });

        String caseNo = patient.getCaseNo();

        FileMetadata metadata = fileService.uploadFile(file, caseNo);

        patient.setPatientFileId(metadata.getId());
        patientRepository.save(patient);

        return metadata;
    }

    public FileMetadata getFileMetadata(long id) {
        Patient patient =
                patientRepository
                        .findById(id)
                        .orElseThrow(
                                () -> new ResourceNotFoundException(
                                        "Patient not found: patientId=" + id));

        return fileService.getFileMetadata(patient.getPatientFileId());
    }


    public Resource getFileResource(long id) throws IOException {
        Patient patient =
                patientRepository
                        .findById(id)
                        .orElseThrow(
                                () -> new ResourceNotFoundException(
                                        "Patient not found: patientId=" + id));

        return fileService.getFileResource(patient.getPatientFileId());
    }


    public void deletePatientFile(long id) throws IOException {
        Patient patient =
                patientRepository
                        .findById(id)
                        .orElseThrow(
                                () -> new ResourceNotFoundException(
                                        "Patient not found: patientId=" + id));

        fileService.deleteFile(patient.getPatientFileId());
    }
}
