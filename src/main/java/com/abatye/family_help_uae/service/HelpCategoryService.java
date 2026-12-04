package com.abatye.family_help_uae.service;

import com.abatye.family_help_uae.model.HelpCategory;

import java.util.List;
import java.util.Optional;

public interface HelpCategoryService {

    HelpCategory save(HelpCategory category);

    Optional<HelpCategory> findById(Long id);

    Optional<HelpCategory> findByName(String name);

    List<HelpCategory> findAll();

    HelpCategory update(Long id, HelpCategory category);

    void deleteById(Long id);

    boolean existsByName(String name);
}
