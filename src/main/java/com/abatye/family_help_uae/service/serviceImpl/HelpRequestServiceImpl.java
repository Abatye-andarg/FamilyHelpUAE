package com.abatye.family_help_uae.service.serviceImpl;

import com.abatye.family_help_uae.exception.InvalidOperationException;
import com.abatye.family_help_uae.exception.ResourceNotFoundException;
import com.abatye.family_help_uae.model.HelpRequest;
import com.abatye.family_help_uae.repository.HelpRequestRepository;
import com.abatye.family_help_uae.service.HelpRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service implementation for help request management.
 *
 * <p>Families use this to post what assistance they need from the community
 * (e.g., elder care, household help). Requests progress through states:
 * {@code OPEN → ACTIVE → COMPLETED / CANCELLED}.</p>
 *
 */
@Service
@RequiredArgsConstructor
@Transactional
public class HelpRequestServiceImpl implements HelpRequestService {

    private final HelpRequestRepository helpRequestRepository;

    @Override
    public HelpRequest save(HelpRequest helpRequest) {
        validateRequest(helpRequest);
        if (helpRequest.getStatus() == null || helpRequest.getStatus().isBlank()) {
            helpRequest.setStatus("OPEN");
        }
        if (helpRequest.getUrgency() == null || helpRequest.getUrgency().isBlank()) {
            helpRequest.setUrgency("NORMAL");
        }
        return helpRequestRepository.save(helpRequest);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<HelpRequest> findById(Long id) {
        return helpRequestRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HelpRequest> findAll() {
        return helpRequestRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<HelpRequest> findByFamilyId(Long familyId) {
        return helpRequestRepository.findByFamilyId(familyId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HelpRequest> findByCategoryId(Long categoryId) {
        return helpRequestRepository.findByCategoryId(categoryId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HelpRequest> findByStatus(String status) {
        return helpRequestRepository.findByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HelpRequest> findByUrgency(String urgency) {
        return helpRequestRepository.findByUrgency(urgency);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HelpRequest> findByFamilyIdAndStatus(Long familyId, String status) {
        return helpRequestRepository.findByFamilyIdAndStatus(familyId, status);
    }

    @Override
    public HelpRequest update(Long id, HelpRequest updated) {
        HelpRequest existing = helpRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Help request not found with id: " + id));

        // Only OPEN requests can be edited
        if (!"OPEN".equalsIgnoreCase(existing.getStatus())) {
            throw new InvalidOperationException(
                    "Only OPEN requests can be updated. Current status: " + existing.getStatus());
        }

        validateRequest(updated);
        existing.setTitle(updated.getTitle());
        existing.setDescription(updated.getDescription());
        existing.setUrgency(updated.getUrgency());
        existing.setCategory(updated.getCategory());
        existing.setStatus(updated.getStatus());

        return helpRequestRepository.save(existing);
    }

    @Override
    public void deleteById(Long id) {
        HelpRequest request = helpRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Help request not found with id: " + id));

        if ("ACTIVE".equalsIgnoreCase(request.getStatus())) {
            throw new InvalidOperationException("Cannot delete an ACTIVE help request.");
        }
        helpRequestRepository.delete(request);
    }

    // Private helpers

    private void validateRequest(HelpRequest request) {
        if (request.getTitle() == null || request.getTitle().isBlank()) {
            throw new IllegalArgumentException("Help request title must not be blank.");
        }
        if (request.getFamily() == null || request.getFamily().getId() == null) {
            throw new IllegalArgumentException("Help request must be associated with a family.");
        }
        if (request.getCategory() == null || request.getCategory().getId() == null) {
            throw new IllegalArgumentException("Help request must have a category.");
        }
        String urgency = request.getUrgency();
        if (urgency != null && !urgency.isBlank()
                && !List.of("LOW", "NORMAL", "HIGH", "URGENT").contains(urgency.toUpperCase())) {
            throw new IllegalArgumentException(
                    "Invalid urgency level: " + urgency + ". Allowed: LOW, NORMAL, HIGH, URGENT.");
        }
    }
}
