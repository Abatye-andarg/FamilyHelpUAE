package com.abatye.family_help_uae.service.serviceImpl;

import com.abatye.family_help_uae.config.CacheConfig;
import com.abatye.family_help_uae.model.HelpCategory;
import com.abatye.family_help_uae.repository.HelpCategoryRepository;
import com.abatye.family_help_uae.service.HelpCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service implementation for help category management.
 *
 * <p>Categories are reference/lookup data (e.g., Tutoring, Transport, Childcare).
 * Category names must be unique across the platform.</p>
 *
 */
@Service
@RequiredArgsConstructor
@Transactional
public class HelpCategoryServiceImpl implements HelpCategoryService {

    private final HelpCategoryRepository helpCategoryRepository;

    @Override
    @CacheEvict(value = CacheConfig.CACHE_HELP_CATEGORIES, allEntries = true)
    public HelpCategory save(HelpCategory category) {
        if (helpCategoryRepository.existsByName(category.getName())) {
            throw new IllegalArgumentException(
                    "Category '" + category.getName() + "' already exists.");
        }
        return helpCategoryRepository.save(category);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<HelpCategory> findById(Long id) {
        return helpCategoryRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<HelpCategory> findByName(String name) {
        return helpCategoryRepository.findByName(name);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.CACHE_HELP_CATEGORIES, key = "'all'")
    public List<HelpCategory> findAll() {
        return helpCategoryRepository.findAll();
    }

    @Override
    @CacheEvict(value = CacheConfig.CACHE_HELP_CATEGORIES, allEntries = true)
    public HelpCategory update(Long id, HelpCategory updated) {
        HelpCategory existing = helpCategoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found with id: " + id));

        if (!existing.getName().equalsIgnoreCase(updated.getName())
                && helpCategoryRepository.existsByName(updated.getName())) {
            throw new IllegalArgumentException(
                    "Category name '" + updated.getName() + "' is already in use.");
        }

        existing.setName(updated.getName());
        return helpCategoryRepository.save(existing);
    }

    @Override
    @CacheEvict(value = CacheConfig.CACHE_HELP_CATEGORIES, allEntries = true)
    public void deleteById(Long id) {
        if (!helpCategoryRepository.existsById(id)) {
            throw new IllegalArgumentException("Category not found with id: " + id);
        }
        helpCategoryRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByName(String name) {
        return helpCategoryRepository.existsByName(name);
    }
}
