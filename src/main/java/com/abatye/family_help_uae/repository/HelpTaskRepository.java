package com.abatye.family_help_uae.repository;

import com.abatye.family_help_uae.model.HelpTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HelpTaskRepository extends JpaRepository<HelpTask, Long> {

    List<HelpTask> findByRequesterFamilyId(Long requesterFamilyId);

    List<HelpTask> findByHelperFamilyId(Long helperFamilyId);

    void deleteByRequesterFamilyIdOrHelperFamilyId(Long requesterId, Long helperId);

    List<HelpTask> findByStatus(String status);

    List<HelpTask> findByHelpRequestId(Long helpRequestId);

    List<HelpTask> findByHelpOfferId(Long helpOfferId);
}
