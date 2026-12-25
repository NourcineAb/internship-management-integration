package com.iit.internship.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.iit.internship.entity.Role;
import com.iit.internship.entity.User;

/**
 * Single source of the authenticated identity for service-layer code.
 *
 * <p>This class never accepts a user id or role supplied by a client: every
 * value comes from the {@link SecurityContextHolder}. Anonymous, unauthenticated
 * or foreign principal types are rejected.
 *
 * <p>An account whose {@code mustChangePassword} flag is still set is refused by
 * {@link #requirePrincipal()} (and therefore by {@link #requireUserId()} and
 * {@link #requireRole()}). Only the dedicated password-change exemption may
 * proceed before the flag is cleared.
 */
@Component
public class CurrentUserProvider {

    private static final String AUTHENTICATION_REQUIRED = "Authentication is required";
    private static final String PASSWORD_CHANGE_REQUIRED = "Password change is required";

    public ApplicationUserPrincipal requirePrincipal() {
        ApplicationUserPrincipal principal = authenticatedPrincipal();
        if (principal.isMustChangePassword()) {
            throw new AccessDeniedException(PASSWORD_CHANGE_REQUIRED);
        }
        return principal;
    }

    /**
     * Returns the authenticated principal for the password-change flow only.
     * Unlike {@link #requirePrincipal()}, an account with a still-temporary
     * password is accepted: clearing that flag is precisely the purpose of this
     * flow. Business services must never use this method.
     */
    public ApplicationUserPrincipal requirePrincipalForPasswordChange() {
        return authenticatedPrincipal();
    }

    private ApplicationUserPrincipal authenticatedPrincipal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new AccessDeniedException(AUTHENTICATION_REQUIRED);
        }
        Object principal = authentication.getPrincipal();
        if (!(principal instanceof ApplicationUserPrincipal applicationUser)) {
            throw new AccessDeniedException(AUTHENTICATION_REQUIRED);
        }
        return applicationUser;
    }

    public Long requireUserId() {
        return requirePrincipal().getUserId();
    }

    /**
     * Replaces the session principal with a fresh snapshot after a successful
     * password change, so the cleared {@code must_change_password} state takes
     * effect immediately without requiring a new login.
     */
    public void refreshPrincipal(User user) {
        ApplicationUserPrincipal refreshed = new ApplicationUserPrincipal(user);
        Authentication authentication = UsernamePasswordAuthenticationToken.authenticated(
                refreshed, null, refreshed.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    public Role requireRole(Role expected) {
        ApplicationUserPrincipal principal = requirePrincipal();
        if (expected == null || principal.getRole() != expected) {
            throw new AccessDeniedException("Insufficient role");
        }
        return principal.getRole();
    }
}
