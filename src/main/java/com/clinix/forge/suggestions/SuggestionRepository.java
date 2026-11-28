package com.clinix.forge.suggestions;

import com.clinix.forge.suggestions.entity.Suggestion;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository interface for managing Suggestion objects.
 */
public interface SuggestionRepository extends JpaRepository<Suggestion, Long> {

    org.springframework.data.domain.Page<Suggestion> findByPatientId(Long patientId, org.springframework.data.domain.Pageable pageable);
}
