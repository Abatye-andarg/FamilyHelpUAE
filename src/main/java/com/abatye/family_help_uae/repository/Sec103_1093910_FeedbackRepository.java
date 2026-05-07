package com.abatye.family_help_uae.repository;

import com.abatye.family_help_uae.model.Sec103_1093910_Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface Sec103_1093910_FeedbackRepository extends JpaRepository<Sec103_1093910_Feedback, Long> {

    List<Sec103_1093910_Feedback> findByHelpTaskId(Long helpTaskId);

    List<Sec103_1093910_Feedback> findByTargetFamilyId(Long targetFamilyId);

    List<Sec103_1093910_Feedback> findByReviewerFamilyId(Long reviewerFamilyId);

    void deleteByReviewerFamilyIdOrTargetFamilyId(Long reviewerId, Long targetId);

    // Reflects the UQ constraint: one review per reviewer per task
    Optional<Sec103_1093910_Feedback> findByHelpTaskIdAndReviewerFamilyId(Long helpTaskId, Long reviewerFamilyId);

    boolean existsByHelpTaskIdAndReviewerFamilyId(Long helpTaskId, Long reviewerFamilyId);
}
