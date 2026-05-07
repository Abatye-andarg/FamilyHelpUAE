package com.abatye.family_help_uae.service.serviceImpl;

import com.abatye.family_help_uae.exception.Sec103_1093910_InvalidOperationException;
import com.abatye.family_help_uae.exception.Sec103_1093910_ResourceNotFoundException;
import com.abatye.family_help_uae.model.Sec103_1093910_Reputation;
import com.abatye.family_help_uae.repository.Sec103_1093910_FeedbackRepository;
import com.abatye.family_help_uae.repository.Sec103_1093910_HelpTaskRepository;
import com.abatye.family_help_uae.repository.Sec103_1093910_ReputationRepository;
import com.abatye.family_help_uae.repository.Sec103_1093910_FamilyRepository;
import com.abatye.family_help_uae.service.Sec103_1093910_ReputationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.List;
/**
 * Service implementation for the family trust and reputation system.
 *
 * <h3>Trust / Reputation Algorithm (Assignment Requirement §5):</h3>
 * <ul>
 *   <li><b>avg_rating</b>     – arithmetic mean of all feedback ratings for the family (1–5 scale).</li>
 *   <li><b>total_reviews</b>  – total number of feedback entries received.</li>
 *   <li><b>completed_tasks</b>– total help tasks where this family acted as the helper and the task is COMPLETED.</li>
 *   <li><b>reliability_score</b> – composite score computed as:
 *       {@code (avg_rating / 5) * 0.6  +  clamp(completed_tasks / 10, 0, 1) * 0.4},
 *       scaled to [0, 5], providing a transparent, abuse-resistant metric.</li>
 * </ul>
 *
 */
@Service
@RequiredArgsConstructor
@Transactional
public class Sec103_1093910_ReputationServiceImpl implements Sec103_1093910_ReputationService {

    private final Sec103_1093910_ReputationRepository reputationRepository;
    private final Sec103_1093910_FeedbackRepository feedbackRepository;
    private final Sec103_1093910_HelpTaskRepository helpTaskRepository;
    private final Sec103_1093910_FamilyRepository familyRepository;

    @Override
    public Sec103_1093910_Reputation save(Sec103_1093910_Reputation reputation) {
        if (reputationRepository.existsByFamilyId(reputation.getFamilyId())) {
            throw new Sec103_1093910_InvalidOperationException(
                    "Reputation record already exists for family id: " + reputation.getFamilyId());
        }
        return reputationRepository.save(reputation);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Sec103_1093910_Reputation> findByFamilyId(Long familyId) {
        return reputationRepository.findByFamilyId(familyId);
    }

    @Override
    public Sec103_1093910_Reputation update(Long familyId, Sec103_1093910_Reputation updated) {
        Sec103_1093910_Reputation existing = reputationRepository.findByFamilyId(familyId)
                .orElseThrow(() -> new Sec103_1093910_ResourceNotFoundException(
                        "Reputation record not found for family id: " + familyId));

        existing.setAvgRating(updated.getAvgRating());
        existing.setTotalReviews(updated.getTotalReviews());
        existing.setCompletedTasks(updated.getCompletedTasks());
        existing.setReliabilityScore(updated.getReliabilityScore());
        existing.setLastUpdated(LocalDateTime.now());

        return reputationRepository.save(existing);
    }

    @Override
    public void deleteByFamilyId(Long familyId) {
        Sec103_1093910_Reputation reputation = reputationRepository.findByFamilyId(familyId)
                .orElseThrow(() -> new Sec103_1093910_ResourceNotFoundException(
                        "Reputation record not found for family id: " + familyId));
        reputationRepository.delete(reputation);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByFamilyId(Long familyId) {
        return reputationRepository.existsByFamilyId(familyId);
    }

    /**
     * Recalculates and persists the reputation for a family based on their feedback
     * history and completed tasks. Called after every new feedback submission or
     * task completion event.
     *
     * <p>Formula (transparent, abuse-resistant):</p>
     * <pre>
     *   ratingWeight      = 0.6
     *   completionWeight  = 0.4
     *   normalizedRating  = avgRating / 5.0          (0..1)
     *   completionFactor  = min(completedTasks / 10.0, 1.0)  (caps at 10 tasks → 1.0)
     *   reliabilityScore  = (normalizedRating * ratingWeight + completionFactor * completionWeight) * 5.0
     * </pre>
     */
    public Sec103_1093910_Reputation recalculate(Long familyId) {
        // Aggregate feedback ratings for this family as the target
        List<com.abatye.family_help_uae.model.Sec103_1093910_Feedback> feedbackList =
                feedbackRepository.findByTargetFamilyId(familyId);

        int totalReviews = feedbackList.size();
        double avgRatingRaw = feedbackList.stream()
                .mapToInt(com.abatye.family_help_uae.model.Sec103_1093910_Feedback::getRating)
                .average()
                .orElse(0.0);

        // Count tasks where this family is the helper and status is COMPLETED
        long completedTasks = helpTaskRepository.findByHelperFamilyId(familyId).stream()
                .filter(t -> "COMPLETED".equalsIgnoreCase(t.getStatus()))
                .count();

        // Compute composite reliability score
        double normalizedRating = avgRatingRaw / 5.0;
        double completionFactor = Math.min(completedTasks / 10.0, 1.0);
        double rawScore = (normalizedRating * 0.6 + completionFactor * 0.4) * 5.0;

        BigDecimal avgRating = BigDecimal.valueOf(avgRatingRaw).setScale(2, RoundingMode.HALF_UP);
        BigDecimal reliabilityScore = BigDecimal.valueOf(rawScore).setScale(2, RoundingMode.HALF_UP);

        Sec103_1093910_Reputation reputation = reputationRepository.findByFamilyId(familyId)
                .orElseGet(() -> {
                    Sec103_1093910_Reputation r = new Sec103_1093910_Reputation();
                    com.abatye.family_help_uae.model.Sec103_1093910_Family family = 
                            familyRepository.findById(familyId).orElseThrow(() ->
                            new Sec103_1093910_ResourceNotFoundException("Family not found"));
                    r.setFamily(family);
                    return r;
                });

        reputation.setAvgRating(avgRating);
        reputation.setTotalReviews(totalReviews);
        reputation.setCompletedTasks((int) completedTasks);
        reputation.setReliabilityScore(reliabilityScore);
        reputation.setLastUpdated(LocalDateTime.now());

        return reputationRepository.save(reputation);
    }
}
