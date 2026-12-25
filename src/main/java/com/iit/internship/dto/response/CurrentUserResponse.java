package com.iit.internship.dto.response;

/**
 * Identity of the authenticated account, as consumed by the SPA.
 *
 * <p>No credential, hash or session identifier is exposed. The role is the
 * persisted role name; {@code mustChangePassword} lets the client redirect to
 * the password change flow before any business screen.
 */
public record CurrentUserResponse(
        Long userId,
        String email,
        String firstName,
        String lastName,
        String role,
        boolean mustChangePassword) {
}
