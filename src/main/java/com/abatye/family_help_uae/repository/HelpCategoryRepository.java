package com.abatye.family_help_uae.repository;

import com.abatye.family_help_uae.model.HelpCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface HelpCategoryRepository extends JpaRepository<HelpCategory, Long> {

    Optional<HelpCategory> findByName(String name);

    boolean existsByName(String name);
}
