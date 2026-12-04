package com.abatye.family_help_uae.service;

import com.abatye.family_help_uae.model.Reputation;

import java.util.Optional;

public interface ReputationService {

    Reputation save(Reputation reputation);

    Optional<Reputation> findByFamilyId(Long familyId);

    Reputation update(Long familyId, Reputation reputation);

    void deleteByFamilyId(Long familyId);

    boolean existsByFamilyId(Long familyId);
}
