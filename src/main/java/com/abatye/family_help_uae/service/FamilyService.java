package com.abatye.family_help_uae.service;

import com.abatye.family_help_uae.model.Family;

import java.util.List;
import java.util.Optional;

public interface FamilyService {

    Family save(Family family);

    Optional<Family> findById(Long id);

    Optional<Family> findByEmail(String email);

    List<Family> findAll();

    Family update(Long id, Family family);

    void deleteById(Long id);

    boolean existsByEmail(String email);
}
