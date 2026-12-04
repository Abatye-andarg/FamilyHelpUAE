package com.abatye.family_help_uae.security.services;

import com.abatye.family_help_uae.model.Family;
import com.abatye.family_help_uae.repository.FamilyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service to load user-specific data from the database.
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final FamilyRepository familyRepository;

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Family family = familyRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Family not found with email: " + email));

        return UserDetailsImpl.build(family);
    }
}
