package com.abatye.family_help_uae.repository;

import com.abatye.family_help_uae.model.HelpOffer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HelpOfferRepository extends JpaRepository<HelpOffer, Long> {

    List<HelpOffer> findByFamilyId(Long familyId);

    List<HelpOffer> findByCategoryId(Long categoryId);

    List<HelpOffer> findByStatus(String status);

    List<HelpOffer> findByFamilyIdAndStatus(Long familyId, String status);

    void deleteByFamilyId(Long familyId);
}
