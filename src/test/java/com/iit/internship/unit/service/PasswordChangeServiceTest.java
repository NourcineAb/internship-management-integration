package com.iit.internship.unit.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.iit.internship.dto.request.PasswordChangeRequest;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.User;
import com.iit.internship.repository.UserRepository;
import com.iit.internship.security.ApplicationUserPrincipal;
import com.iit.internship.security.CurrentUserProvider;
import com.iit.internship.service.PasswordChangeService;

class PasswordChangeServiceTest {

    private static final long USER_ID = 1L;
    private static final String OLD_PASSWORD = "old-password-1";
    private static final String NEW_PASSWORD = "new-password-1";

    private UserRepository userRepository;
    private BCryptPasswordEncoder passwordEncoder;
    private CurrentUserProvider currentUserProvider;
    private PasswordChangeService service;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = new BCryptPasswordEncoder();
        currentUserProvider = new CurrentUserProvider();
        service = new PasswordChangeService(userRepository, passwordEncoder, currentUserProvider);
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void temporaryPasswordUserCanChangeOwnPassword() {
        User user = temporaryUser();
        authenticateTemporarily(user);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));

        service.changeOwnPassword(new PasswordChangeRequest(OLD_PASSWORD, NEW_PASSWORD));

        verify(userRepository).saveAndFlush(user);
    }

    @Test
    void newPasswordIsEncodedAndMustChangePasswordIsCleared() {
        User user = temporaryUser();
        String previousHash = user.getPasswordHash();
        authenticateTemporarily(user);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));

        service.changeOwnPassword(new PasswordChangeRequest(OLD_PASSWORD, NEW_PASSWORD));

        assertThat(user.getPasswordHash()).isNotEqualTo(previousHash).isNotEqualTo(NEW_PASSWORD);
        assertThat(passwordEncoder.matches(NEW_PASSWORD, user.getPasswordHash())).isTrue();
        assertThat(user.isMustChangePassword()).isFalse();
    }

    @Test
    void wrongCurrentPasswordDoesNotModifyAccount() {
        User user = temporaryUser();
        String previousHash = user.getPasswordHash();
        authenticateTemporarily(user);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> service.changeOwnPassword(
                new PasswordChangeRequest("wrong-password", NEW_PASSWORD)))
                .isInstanceOf(IllegalArgumentException.class);

        verify(userRepository, never()).saveAndFlush(user);
        assertThat(user.getPasswordHash()).isEqualTo(previousHash);
        assertThat(user.isMustChangePassword()).isTrue();
    }

    @Test
    void invalidNewPasswordDoesNotModifyAccount() {
        User user = temporaryUser();
        String previousHash = user.getPasswordHash();
        authenticateTemporarily(user);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> service.changeOwnPassword(
                new PasswordChangeRequest(OLD_PASSWORD, OLD_PASSWORD)))
                .isInstanceOf(IllegalArgumentException.class);

        verify(userRepository, never()).saveAndFlush(user);
        assertThat(user.getPasswordHash()).isEqualTo(previousHash);
        assertThat(user.isMustChangePassword()).isTrue();
    }

    @Test
    void refreshPrincipalAllowsRequirePrincipalAfterChange() {
        User user = temporaryUser();
        authenticateTemporarily(user);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        assertThatThrownBy(currentUserProvider::requirePrincipal)
                .isInstanceOf(AccessDeniedException.class);

        service.changeOwnPassword(new PasswordChangeRequest(OLD_PASSWORD, NEW_PASSWORD));

        assertThat(currentUserProvider.requirePrincipal().getUserId()).isEqualTo(USER_ID);
        assertThat(currentUserProvider.requirePrincipal().isMustChangePassword()).isFalse();
    }

    private User temporaryUser() {
        User user = new User(
                "user@test.local",
                passwordEncoder.encode(OLD_PASSWORD),
                "First",
                "Last",
                Role.STUDENT);
        user.setId(USER_ID);
        user.setMustChangePassword(true);
        return user;
    }

    private void authenticateTemporarily(User user) {
        ApplicationUserPrincipal principal = new ApplicationUserPrincipal(user);
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(
                        principal, null, principal.getAuthorities()));
    }
}
