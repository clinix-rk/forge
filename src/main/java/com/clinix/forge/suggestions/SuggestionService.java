package com.clinix.forge.suggestions;

import com.clinix.forge.core.exception.ResourceNotFoundException;
import com.clinix.forge.patients.entity.Patient;
import com.clinix.forge.patients.repositories.PatientRepository;
import com.clinix.forge.storage.FileMetadata;
import com.clinix.forge.storage.service.FileService;
import com.clinix.forge.suggestions.dto.SuggestionResponse;
import com.clinix.forge.suggestions.entity.Suggestion;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;

@Service
@Validated
@RequiredArgsConstructor
public class SuggestionService {

    private final String DIRECTORY_NAME = "Suggestions";

    private final SuggestionRepository suggestionRepository;
    private final PatientRepository patientRepository;
    private final SuggestionMapper suggestionMapper;
    private final FileService fileService;

    @Transactional(rollbackFor = Exception.class)
    public SuggestionResponse createSuggestion(
            long patientId,
            MultipartFile file
    ) throws IOException {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with ID: " + patientId));

        Path filePath = Path.of(patient.getCaseNo(), DIRECTORY_NAME);
        FileMetadata metadata = fileService.uploadFile(file, filePath.toString());

        Suggestion entity = new Suggestion();
        entity.setSuggestionFileId(metadata.getId());
        entity.setPatient(patient);

        Suggestion savedSuggestion = suggestionRepository.save(entity);
        return suggestionMapper.toResponse(savedSuggestion);
    }

    @Transactional(readOnly = true)
    public Page<SuggestionResponse> getAllSuggestions(Long patientId, int pageNo, int pageSize) {
        PageRequest pageRequest = PageRequest.of(pageNo, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Suggestion> suggestionPage = (patientId != null)
                ? suggestionRepository.findByPatientId(patientId, pageRequest)
                : suggestionRepository.findAll(pageRequest);

        return suggestionPage.map(suggestionMapper::toResponse);
    }

    public FileMetadata getFileMetadata(long id) {
        Suggestion suggestion = suggestionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Suggestion not found with ID: " + id));

        return fileService.getFileMetadata(suggestion.getSuggestionFileId());
    }

    @Transactional(readOnly = true)
    public SuggestionResponse getSuggestionById(Long id) throws IOException {
        Suggestion suggestion = suggestionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Suggestion not found with ID: " + id));

        return suggestionMapper.toResponse(suggestion);
    }

    @Transactional(readOnly = true)
    public Resource getSuggestionResourceById(Long id) throws IOException {
        Suggestion suggestion = suggestionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Suggestion not found with ID: " + id));

        return fileService.getFileResource(suggestion.getSuggestionFileId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteSuggestionById(Long id) throws IOException {
        if (!suggestionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Suggestion not found with ID: " + id);
        }

        Suggestion suggestion = suggestionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Suggestion not found with ID: " + id));

        fileService.deleteFile(suggestion.getSuggestionFileId());

        suggestionRepository.deleteById(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public SuggestionResponse updateSuggestionDateById(long id, LocalDate date) {
        Suggestion suggestion = suggestionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Suggestion not found with ID: " + id));

        suggestion.setDate(date);

        Suggestion updatedSuggestion = suggestionRepository.save(suggestion);

        return suggestionMapper.toResponse(updatedSuggestion);
    }


    @Transactional(rollbackFor = Exception.class)
    public SuggestionResponse replaceSuggestionFileById(long id, MultipartFile file) throws IOException {
        Suggestion suggestion = suggestionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Suggestion not found with ID: " + id));

        long suggestionFileId = suggestion.getSuggestionFileId();
        fileService.deleteFile(suggestionFileId);

        Path storageDirectory = Path.of(suggestion.getPatient().getCaseNo(), DIRECTORY_NAME);
        FileMetadata metadata = fileService.uploadFile(file, storageDirectory.toString());

        suggestion.setSuggestionFileId(metadata.getId());

        Suggestion updatedSuggestion = suggestionRepository.save(suggestion);

        return suggestionMapper.toResponse(updatedSuggestion);
    }
}
