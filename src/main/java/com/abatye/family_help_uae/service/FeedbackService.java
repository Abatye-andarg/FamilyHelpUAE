package com.abatye.family_help_uae.service;

import com.abatye.family_help_uae.model.Feedback;

import java.util.List;
import java.util.Optional;

public interface FeedbackService {

    Feedback save(Feedback feedback);

    Optional<Feedback> findById(Long id);

    List<Feedback> findAll();

    List<Feedback> findByHelpTaskId(Long helpTaskId);

    List<Feedback> findByTargetFamilyId(Long targetFamilyId);

    List<Feedback> findByReviewerFamilyId(Long reviewerFamilyId);

    Optional<Feedback> findByHelpTaskIdAndReviewerFamilyId(Long helpTaskId, Long reviewerFamilyId);

    boolean existsByHelpTaskIdAndReviewerFamilyId(Long helpTaskId, Long reviewerFamilyId);

    Feedback update(Long id, Feedback feedback);

    void deleteById(Long id);
}
