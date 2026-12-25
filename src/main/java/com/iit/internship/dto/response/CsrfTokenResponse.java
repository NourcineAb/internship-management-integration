package com.iit.internship.dto.response;

/**
 * Raw CSRF token for the SPA bootstrap call.
 *
 * <p>The same value is written to the readable {@code XSRF-TOKEN} cookie. The
 * client may echo it through the {@code X-XSRF-TOKEN} header on unsafe methods.
 * The token is not an authentication credential and never replaces the session.
 */
public record CsrfTokenResponse(String token, String headerName) {
}
