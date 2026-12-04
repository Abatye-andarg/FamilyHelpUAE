package com.abatye.family_help_uae.service.serviceImpl;

import com.abatye.family_help_uae.exception.InvalidOperationException;
import com.abatye.family_help_uae.exception.ResourceNotFoundException;
import com.abatye.family_help_uae.model.Feedback;
import com.abatye.family_help_uae.repository.FeedbackRepository;
import com.abatye.family_help_uae.service.FeedbackService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service implementation for feedback and trust submission.
 *
 * <h3>Business rules enforced:</h3>
 * <ul>
 *   <li>Rating must be between 1 and 5 (inclusive).</li>
 *   <li>A reviewer can submit only one feedback entry per task (UQ constraint).</li>
 *   <li>A reviewer cannot review themselves (reviewer ≠ target).</li>
 *   <li>After saving, the target family's reputation is automatically recalculated.</li>
 * </ul>
 *
 */
@Service
@RequiredArgsConstructor
@Transactional
public class FeedbackServiceImpl implements FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final ReputationServiceImpl reputationService;

    @Override
    public Feedback save(Feedback feedback) {
        validateFeedback(feedback);

        // Enforce unique-per-reviewer-per-task (mirrors DB UQ constraint)
        if (feedbackRepository.existsByHelpTaskIdAndReviewerFamilyId(
                feedback.getHelpTask().getId(),
                feedback.getReviewerFamily().getId())) {
            throw new InvalidOperationException(
                    "Reviewer family " + feedback.getReviewerFamily().getId()
                            + " has already submitted feedback for task " + feedback.getHelpTask().getId());
        }

        Feedback saved = feedbackRepository.save(feedback);

        // Automatically update the target family's trust score
        reputationService.recalculate(feedback.getTargetFamily().getId());

        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Feedback> findById(Long id) {
        return feedbackRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Feedback> findAll() {
        return feedbackRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Feedback> findByHelpTaskId(Long helpTaskId) {
        return feedbackRepository.findByHelpTaskId(helpTaskId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Feedback> findByTargetFamilyId(Long targetFamilyId) {
        return feedbackRepository.findByTargetFamilyId(targetFamilyId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Feedback> findByReviewerFamilyId(Long reviewerFamilyId) {
        return feedbackRepository.findByReviewerFamilyId(reviewerFamilyId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Feedback> findByHelpTaskIdAndReviewerFamilyId(
            Long helpTaskId, Long reviewerFamilyId) {
        return feedbackRepository.findByHelpTaskIdAndReviewerFamilyId(helpTaskId, reviewerFamilyId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByHelpTaskIdAndReviewerFamilyId(Long helpTaskId, Long reviewerFamilyId) {
        return feedbackRepository.existsByHelpTaskIdAndReviewerFamilyId(helpTaskId, reviewerFamilyId);
    }

    @Override
    public Feedback update(Long id, Feedback updated) {
        Feedback existing = feedbackRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found with id: " + id));

        // Only the rating and comment are editable after submission
        if (updated.getRating() < 1 || updated.getRating() > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5.");
        }

        existing.setRating(updated.getRating());
        existing.setComment(updated.getComment());

        Feedback saved = feedbackRepository.save(existing);

        // Recalculate reputation after edit
        reputationService.recalculate(existing.getTargetFamily().getId());

        return saved;
    }

    @Override
    public void deleteById(Long id) {
        Feedback feedback = feedbackRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found with id: " + id));
        Long targetFamilyId = feedback.getTargetFamily().getId();

        feedbackRepository.delete(feedback);

        // Recalculate reputation after removal
        reputationService.recalculate(targetFamilyId);
    }

    // Private helpers

    private void validateFeedback(Feedback feedback) {
        if (feedback.getRating() == null || feedback.getRating() < 1 || feedback.getRating() > 5) {
            throw new IllegalArgumentException("Rating must be an integer between 1 and 5.");
        }
        if (feedback.getHelpTask() == null || feedback.getHelpTask().getId() == null) {
            throw new IllegalArgumentException("Feedback must be associated with a help task.");
        }
        if (feedback.getReviewerFamily() == null || feedback.getReviewerFamily().getId() == null) {
            throw new IllegalArgumentException("Feedback must have a reviewer family.");
        }
        if (feedback.getTargetFamily() == null || feedback.getTargetFamily().getId() == null) {
            throw new IllegalArgumentException("Feedback must have a target family.");
        }
        // A family cannot review itself
        if (feedback.getReviewerFamily().getId().equals(feedback.getTargetFamily().getId())) {
            throw new IllegalArgumentException("A family cannot submit feedback about itself.");
        }
    }
}
