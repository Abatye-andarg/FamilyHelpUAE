package com.abatye.family_help_uae.repository;

import com.abatye.family_help_uae.model.Reputation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReputationRepository extends JpaRepository<Reputation, Long> {

    Optional<Reputation> findByFamilyId(Long familyId);

    void deleteByFamilyId(Long familyId);

    boolean existsByFamilyId(Long familyId);
}
