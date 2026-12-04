package com.abatye.family_help_uae.service;

import com.abatye.family_help_uae.model.HelpOffer;

import java.util.List;
import java.util.Optional;

public interface HelpOfferService {

    HelpOffer save(HelpOffer helpOffer);

    Optional<HelpOffer> findById(Long id);

    List<HelpOffer> findAll();

    List<HelpOffer> findByFamilyId(Long familyId);

    List<HelpOffer> findByCategoryId(Long categoryId);

    List<HelpOffer> findByStatus(String status);

    List<HelpOffer> findByFamilyIdAndStatus(Long familyId, String status);

    HelpOffer update(Long id, HelpOffer helpOffer);

    void deleteById(Long id);
}
