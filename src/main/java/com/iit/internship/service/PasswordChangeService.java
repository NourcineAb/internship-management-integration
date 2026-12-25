package com.iit.internship.service;

import java.nio.charset.StandardCharsets;
import java.util.NoSuchElementException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iit.internship.dto.request.PasswordChangeRequest;
import com.iit.internship.entity.User;
import com.iit.internship.repository.UserRepository;
import com.iit.internship.security.ApplicationUserPrincipal;
import com.iit.internship.security.CurrentUserProvider;

/**
 * Changes only the password of the account taken from the security context.
 * No client-supplied user id or role is accepted, and no credential value is
 * logged or returned.
 */
@Service
@Transactional(readOnly = true)
public class PasswordChangeService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserProvider currentUserProvider;

    public PasswordChangeService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            CurrentUserProvider currentUserProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional
    public void changeOwnPassword(PasswordChangeRequest request) {
        ApplicationUserPrincipal principal = currentUserProvider.requirePrincipalForPasswordChange();
        if (principal.getUserId() == null) {
            throw new AccessDeniedException("A fully identified authenticated user is required");
        }
        User user = userRepository.findById(principal.getUserId())
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        String currentPassword = request.getCurrentPassword();
        String newPassword = request.getNewPassword();

        // BCrypt silently truncates beyond 72 bytes; reject such values instead.
        boolean tooLong = newPassword != null
                && newPassword.getBytes(StandardCharsets.UTF_8).length > 72;
        boolean legacyHash = new ApplicationUserPrincipal(user).getCredentialState()
                != ApplicationUserPrincipal.CredentialState.MANAGED_BCRYPT;

        if (currentPassword == null || newPassword == null || tooLong || legacyHash
                || newPassword.equals(currentPassword)
                || !passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is invalid or the new password is unchanged");
        }

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setMustChangePassword(false);
        userRepository.saveAndFlush(user);

        // The refreshed principal removes the URL restriction for this session.
        currentUserProvider.refreshPrincipal(user);
    }
}
