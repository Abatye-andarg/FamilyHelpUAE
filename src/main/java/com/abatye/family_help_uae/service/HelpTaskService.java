package com.abatye.family_help_uae.service;

import com.abatye.family_help_uae.model.HelpTask;

import java.util.List;
import java.util.Optional;

public interface HelpTaskService {

    HelpTask save(HelpTask helpTask);

    Optional<HelpTask> findById(Long id);

    List<HelpTask> findAll();

    List<HelpTask> findByRequesterFamilyId(Long requesterFamilyId);

    List<HelpTask> findByHelperFamilyId(Long helperFamilyId);

    List<HelpTask> findByStatus(String status);

    List<HelpTask> findByHelpRequestId(Long helpRequestId);

    List<HelpTask> findByHelpOfferId(Long helpOfferId);

    HelpTask update(Long id, HelpTask helpTask);

    void deleteById(Long id);
}
