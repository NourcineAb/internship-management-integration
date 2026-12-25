package com.iit.internship.unit.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Collection;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import com.iit.internship.entity.Role;
import com.iit.internship.entity.User;
import com.iit.internship.security.ApplicationUserPrincipal;
import com.iit.internship.security.CurrentUserProvider;

class CurrentUserProviderTest {

    private CurrentUserProvider provider;

    @BeforeEach
    void setUp() {
        provider = new CurrentUserProvider();
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void requirePrincipalReturnsNormalPrincipal() {
        ApplicationUserPrincipal principal = new ApplicationUserPrincipal(user(1, false));
        authenticate(principal);

        assertThat(provider.requirePrincipal()).isSameAs(principal);
    }

    @Test
    void requirePrincipalRejectsTemporaryPassword() {
        authenticate(new ApplicationUserPrincipal(user(2, true)));

        assertThatThrownBy(provider::requirePrincipal)
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("Password change is required");
    }

    @Test
    void requireUserIdRejectsTemporaryPassword() {
        authenticate(new ApplicationUserPrincipal(user(3, true)));

        assertThatThrownBy(provider::requireUserId)
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void requireRoleRejectsTemporaryPassword() {
        authenticate(new ApplicationUserPrincipal(user(4, true)));

        assertThatThrownBy(() -> provider.requireRole(Role.STUDENT))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void requirePrincipalForPasswordChangeAcceptsTemporaryPassword() {
        ApplicationUserPrincipal principal = new ApplicationUserPrincipal(user(5, true));
        authenticate(principal);

        assertThat(provider.requirePrincipalForPasswordChange()).isSameAs(principal);
    }

    @Test
    void requireMethodsRejectMissingAuthentication() {
        SecurityContextHolder.clearContext();

        assertThatThrownBy(provider::requirePrincipal)
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(provider::requirePrincipalForPasswordChange)
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void requireMethodsRejectAnonymousAuthentication() {
        SecurityContextHolder.getContext().setAuthentication(new AnonymousAuthenticationToken(
                "key", "anonymousUser", List.of(new SimpleGrantedAuthority("ROLE_ANONYMOUS"))));

        assertThatThrownBy(provider::requirePrincipal)
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(provider::requirePrincipalForPasswordChange)
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void requireMethodsRejectForeignPrincipalType() {
        authenticate("not-an-application-principal");

        assertThatThrownBy(provider::requirePrincipal)
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(provider::requirePrincipalForPasswordChange)
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void refreshPrincipalClearsTemporaryFlagForCurrentSession() {
        User user = user(6, true);
        authenticate(new ApplicationUserPrincipal(user));
        assertThatThrownBy(provider::requirePrincipal)
                .isInstanceOf(AccessDeniedException.class);

        user.setMustChangePassword(false);
        provider.refreshPrincipal(user);

        assertThat(provider.requirePrincipal().getUserId()).isEqualTo(6L);
        assertThat(provider.requirePrincipal().isMustChangePassword()).isFalse();
    }

    private User user(long id, boolean mustChangePassword) {
        User user = new User("user" + id + "@test.local", "hash", "First", "Last", Role.STUDENT);
        user.setId(id);
        user.setMustChangePassword(mustChangePassword);
        return user;
    }

    private void authenticate(Object principal) {
        Collection<? extends GrantedAuthority> authorities;
        if (principal instanceof ApplicationUserPrincipal applicationUser) {
            authorities = applicationUser.getAuthorities();
        } else {
            authorities = List.of();
        }
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(principal, null, authorities));
    }
}
