package com.abatye.family_help_uae.repository;

import com.abatye.family_help_uae.model.HelpRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HelpRequestRepository extends JpaRepository<HelpRequest, Long> {

    List<HelpRequest> findByFamilyId(Long familyId);

    List<HelpRequest> findByCategoryId(Long categoryId);

    List<HelpRequest> findByStatus(String status);

    List<HelpRequest> findByUrgency(String urgency);

    List<HelpRequest> findByFamilyIdAndStatus(Long familyId, String status);

    void deleteByFamilyId(Long familyId);
}
