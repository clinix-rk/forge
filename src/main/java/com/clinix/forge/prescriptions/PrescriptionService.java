package com.clinix.forge.prescriptions;

import com.clinix.forge.catalog.medicines.MedicineEntity;
import com.clinix.forge.catalog.medicines.MedicineRepository;
import com.clinix.forge.catalog.prescriptions.dosages.DosageEntity;
import com.clinix.forge.catalog.prescriptions.dosages.DosageRepository;
import com.clinix.forge.catalog.prescriptions.instructions.InstructionEntity;
import com.clinix.forge.catalog.prescriptions.instructions.InstructionRepository;
import com.clinix.forge.core.exception.ResourceNotFoundException;
import com.clinix.forge.core.pdf.PdfGenerationService;
import com.clinix.forge.core.pdf.dto.PrescriptionMedicineItem;
import com.clinix.forge.core.pdf.dto.PrescriptionPdfData;
import com.clinix.forge.core.utils.TextFormatter;
import com.clinix.forge.patients.entity.Patient;
import com.clinix.forge.patients.repositories.PatientRepository;
import com.clinix.forge.prescriptions.dto.CreatePrescriptionRequest;
import com.clinix.forge.prescriptions.dto.PdfData;
import com.clinix.forge.prescriptions.dto.PrescriptionMedicineRequest;
import com.clinix.forge.prescriptions.dto.PrescriptionResponse;
import com.clinix.forge.prescriptions.dto.UpdatePrescriptionRequest;
import com.clinix.forge.prescriptions.entity.PrescriptionEntity;
import com.clinix.forge.prescriptions.entity.PrescriptionMedicineEntity;
import com.clinix.forge.prescriptions.repositories.PrescriptionRepository;
import com.clinix.forge.prescriptions.types.PrescriptionPdfResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.thymeleaf.context.Context;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@Validated
@RequiredArgsConstructor
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final PatientRepository patientRepository;
    private final MedicineRepository medicineRepository;
    private final DosageRepository dosageRepository;
    private final InstructionRepository instructionRepository;

    private final PdfGenerationService pdfGenerationService;
    private final PrescriptionMapper prescriptionMapper;

    /**
     * Builds a set of {@link PrescriptionMedicineEntity} objects from the given
     * medicine request items, resolving each medicine and dosage from their
     * respective catalog repositories.
     */
    private List<PrescriptionMedicineEntity> buildPrescriptionMedicines(
            List<PrescriptionMedicineRequest> medicines,
            PrescriptionEntity prescription) {

        List<PrescriptionMedicineEntity> result = new ArrayList<>();
        for (PrescriptionMedicineRequest item : medicines) {
            MedicineEntity medicine = medicineRepository.findById(item.medicineId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Medicine not found with ID: " + item.medicineId()));

            DosageEntity dosage = null;

            if (item.dosageId() != null) {
                dosage = dosageRepository.findById(item.dosageId())
                        .orElse(null);
            }

            InstructionEntity instruction = null;
            if (item.instructionId() != null) {
                instruction = instructionRepository.findById(item.instructionId())
                        .orElse(null);
            }

            PrescriptionMedicineEntity entity = prescriptionMapper
                    .toPrescriptionMedicineEntity(item);
            entity.setPrescription(prescription);
            entity.setMedicine(medicine);
            entity.setDosage(dosage);
            entity.setInstruction(instruction);
            result.add(entity);
        }
        return result;
    }

    private void updatePrescriptionMedicinesDifferential(
            PrescriptionEntity prescription,
            List<PrescriptionMedicineRequest> requestedMedicines) {

        // Build a map of requested medicines for fast lookup
        Map<Long, PrescriptionMedicineRequest> requestMap = requestedMedicines.stream()
                .collect(Collectors.toMap(PrescriptionMedicineRequest::medicineId, Function.identity()));

        // Remove medicines not in the request
        prescription.getPrescriptionMedicines().removeIf(existing ->
                !requestMap.containsKey(existing.getMedicine().getId())
        );

        // Update or add medicines
        for (PrescriptionMedicineRequest request : requestedMedicines) {
            Optional<PrescriptionMedicineEntity> existing = prescription.getPrescriptionMedicines().stream()
                    .filter(pm -> pm.getMedicine().getId().equals(request.medicineId()))
                    .findFirst();

            if (existing.isPresent()) {
                // Update existing entry
                PrescriptionMedicineEntity entity = existing.get();
                entity.setQuantity(request.quantity());
                updateMedicineRelations(entity, request);
            } else {
                // Add new medicine
                PrescriptionMedicineEntity newEntity = buildAndAddPrescriptionMedicine(prescription, request);
                prescription.getPrescriptionMedicines().add(newEntity);
            }
        }
    }

    private void updateMedicineRelations(
            PrescriptionMedicineEntity entity,
            PrescriptionMedicineRequest request) {

        // Only update dosage/instruction if provided
        if (request.dosageId() != null) {
            DosageEntity dosage = dosageRepository.findById(request.dosageId()).orElse(null);
            entity.setDosage(dosage);
        }
        if (request.instructionId() != null) {
            InstructionEntity instruction = instructionRepository.findById(request.instructionId()).orElse(null);
            entity.setInstruction(instruction);
        }
    }

    private PrescriptionMedicineEntity buildAndAddPrescriptionMedicine(
            PrescriptionEntity prescription,
            PrescriptionMedicineRequest request) {

        MedicineEntity medicine = medicineRepository.findById(request.medicineId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Medicine not found with ID: " + request.medicineId()));

        DosageEntity dosage = request.dosageId() != null
                ? dosageRepository.findById(request.dosageId()).orElse(null)
                : null;

        InstructionEntity instruction = request.instructionId() != null
                ? instructionRepository.findById(request.instructionId()).orElse(null)
                : null;

        PrescriptionMedicineEntity entity = prescriptionMapper.toPrescriptionMedicineEntity(request);
        entity.setPrescription(prescription);
        entity.setMedicine(medicine);
        entity.setDosage(dosage);
        entity.setInstruction(instruction);

        return entity;
    }

    @Transactional(rollbackFor = Exception.class)
    public PrescriptionResponse createPrescription(Long patientId, CreatePrescriptionRequest request) {
        log.info("Creating prescription for patient ID: {}", patientId);

        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with ID: " + patientId));

        PrescriptionEntity prescription = prescriptionMapper.toPrescriptionEntity(request);
        prescription.setPatient(patient);

        if (request.medicines() != null && !request.medicines().isEmpty()) {
            List<PrescriptionMedicineEntity> meds = buildPrescriptionMedicines(request.medicines(), prescription);
            prescription.setPrescriptionMedicines(new HashSet<>(meds));
        }

        PrescriptionEntity saved = prescriptionRepository.save(prescription);
        log.info("Prescription created with ID: {}", saved.getId());
        return prescriptionMapper.toPrescriptionResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<PrescriptionResponse> getAllPrescriptions(Long patientId, int pageNo, int pageSize) {
        log.debug("Fetching prescriptions - PatientId: {}, PageNo: {}, PageSize: {}", patientId, pageNo, pageSize);
        PageRequest pageRequest = PageRequest.of(pageNo, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));

        if (patientId == null) {
            throw new ResourceNotFoundException("Patient with id " + patientId + " not found.");
        }

        Page<PrescriptionEntity> page = prescriptionRepository.findByPatientId(patientId, pageRequest);

        return page.map(prescriptionMapper::toPrescriptionResponse);
    }

    @Transactional(readOnly = true)
    public PrescriptionResponse getPrescriptionById(Long patientId, Long id) {
        log.debug("Fetching prescription with ID: {}", id);
        PrescriptionEntity prescription = prescriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription not found with ID: " + id));
        return prescriptionMapper.toPrescriptionResponse(prescription);
    }

    @Transactional(rollbackFor = Exception.class)
    public PrescriptionResponse updatePrescriptionById(Long id, UpdatePrescriptionRequest request) {
        log.info("Updating prescription with ID: {}", id);
        PrescriptionEntity prescription = prescriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription not found with ID: " + id));

        prescriptionMapper.updatePrescriptionFromRequest(request, prescription);

        if (request.medicines() != null && !request.medicines().isEmpty()) {
            updatePrescriptionMedicinesDifferential(prescription, request.medicines());
        } else {
            prescription.getPrescriptionMedicines().clear();
        }

        PrescriptionEntity updated = prescriptionRepository.save(prescription);
        log.info("Prescription updated with ID: {}", updated.getId());
        return prescriptionMapper.toPrescriptionResponse(updated);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deletePrescriptionById(Long id) {
        log.info("Deleting prescription with ID: {}", id);
        if (!prescriptionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Prescription not found with ID: " + id);
        }
        prescriptionRepository.deleteById(id);
        log.info("Prescription deleted: {}", id);
    }

    private PrescriptionPdfData extractPrescriptionPdfData(PrescriptionEntity prescription,
                                                           Patient patient,
                                                           PdfData pdfData) {
        String patientName = patient.getName();
        String caseNo = patient.getCaseNo();
        String age = java.time.Period.between(patient.getDateOfBirth(), LocalDate.now()).getYears() + " yrs";
        String gender = TextFormatter.toTitleCase(patient.getGender().name());

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String dateStr = LocalDateTime.ofInstant(prescription.getCreatedAt(), ZoneId.systemDefault()).format(formatter);

        List<PrescriptionMedicineItem> medicines = prescription.getPrescriptionMedicines()
                .stream()
                .sorted(Comparator.comparing(
                        PrescriptionMedicineEntity::getSerialNo,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .map(pm -> {
                    String medicineName = pm.getMedicine() != null ? pm.getMedicine().getName() : "Unknown";
                    String dosage = pm.getDosage() != null ? pm.getDosage().getDosage() : "—";
                    String instruction = pm.getInstruction() != null ? pm.getInstruction().getInstruction() : "";
                    return new PrescriptionMedicineItem(medicineName, dosage, instruction, pm.getQuantity());
                })
                .toList();

        return new PrescriptionPdfData(
                caseNo,
                TextFormatter.toTitleCase(patientName),
                dateStr,
                age,
                gender,
                prescription.getDetails() != null ? prescription.getDetails() : "",
                medicines,
                TextFormatter.toTitleCase(pdfData.doctorName()),
                pdfData.treatmentDetail(),
                pdfData.medicalCondition()
        );
    }

    private boolean isNotBlank(String value) {
        return value != null && !value.isBlank();
    }

    @Transactional(readOnly = true)
    public PrescriptionPdfResponse generatePrescriptionPdf(Long id, PdfData pdfData) {
        log.info("Generating PDF for Prescription ID: {}", id);
        PrescriptionEntity prescription = prescriptionRepository.findByIdWithMedicines(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription not found with ID: " + id));

        Patient patient = Optional.ofNullable(prescription.getPatient())
                .orElseThrow(() -> new ResourceNotFoundException("No patient available for the prescription."));

        String doctorName = pdfData.doctorName();
        String treatmentDetail = pdfData.treatmentDetail();
        String medicalCondition = pdfData.medicalCondition();

        boolean includeReferral = isNotBlank(doctorName)
                || isNotBlank(treatmentDetail)
                || isNotBlank(medicalCondition);
        boolean includeMedicalCondition = isNotBlank(medicalCondition);

        Context context = new Context();
        context.setVariable("rx", extractPrescriptionPdfData(prescription, patient, pdfData));
        context.setVariable("includeReferral", includeReferral);
        context.setVariable("includeMedicalCondition", includeMedicalCondition);

        try {
            return new PrescriptionPdfResponse(
                    pdfGenerationService.generatePdf("pdf/prescription", context),
                    patient.getCaseNo() + "-prescription"
            );
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
