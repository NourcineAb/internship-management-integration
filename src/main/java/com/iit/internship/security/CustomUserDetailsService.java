package com.iit.internship.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iit.internship.repository.UserRepository;

/**
 * Loads authentication data from PostgreSQL through {@link UserRepository}.
 *
 * <p>No password, hash or email is logged. Disabled accounts are deliberately
 * not filtered out of the query: {@link ApplicationUserPrincipal#isEnabled()}
 * carries that state to the authentication provider.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private static final String GENERIC_FAILURE = "Invalid email or password";

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        if (userRepository == null) {
            throw new IllegalArgumentException("UserRepository is required");
        }
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        if (email == null || email.isBlank()) {
            throw new UsernameNotFoundException(GENERIC_FAILURE);
        }
        return userRepository.findByEmail(email)
                .map(ApplicationUserPrincipal::new)
                .orElseThrow(() -> new UsernameNotFoundException(GENERIC_FAILURE));
    }
}
