package com.abatye.family_help_uae.service;

import com.abatye.family_help_uae.model.HelpRequest;

import java.util.List;
import java.util.Optional;

public interface HelpRequestService {

    HelpRequest save(HelpRequest helpRequest);

    Optional<HelpRequest> findById(Long id);

    List<HelpRequest> findAll();

    List<HelpRequest> findByFamilyId(Long familyId);

    List<HelpRequest> findByCategoryId(Long categoryId);

    List<HelpRequest> findByStatus(String status);

    List<HelpRequest> findByUrgency(String urgency);

    List<HelpRequest> findByFamilyIdAndStatus(Long familyId, String status);

    HelpRequest update(Long id, HelpRequest helpRequest);

    void deleteById(Long id);
}
