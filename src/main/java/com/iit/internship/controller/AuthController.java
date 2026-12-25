package com.iit.internship.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfLogoutHandler;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.iit.internship.dto.request.LoginRequest;
import com.iit.internship.dto.request.PasswordChangeRequest;
import com.iit.internship.dto.response.CsrfTokenResponse;
import com.iit.internship.dto.response.CurrentUserResponse;
import com.iit.internship.security.ApplicationUserPrincipal;
import com.iit.internship.security.CurrentUserProvider;
import com.iit.internship.service.PasswordChangeService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

/**
 * Authentication-related operations for the current user only.
 *
 * <p>Both clients share the same server-side session, BCrypt verification,
 * {@code ApplicationUserPrincipal} and role policies:
 *
 * <ul>
 *   <li>the SSR form posts to {@code /login} as before;</li>
 *   <li>the SPA uses {@code /api/auth/login} and {@code /api/auth/logout},
 *       with the CSRF header required by the same protection.</li>
 * </ul>
 *
 * <p>No JWT is issued and no credential value is echoed back.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final PasswordChangeService passwordChangeService;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final CsrfTokenRepository csrfTokenRepository;
    private final CurrentUserProvider currentUserProvider;
    private final LogoutHandler securityContextLogoutHandler = new SecurityContextLogoutHandler();
    private final LogoutHandler csrfLogoutHandler;

    public AuthController(
            PasswordChangeService passwordChangeService,
            AuthenticationManager authenticationManager,
            SecurityContextRepository securityContextRepository,
            CsrfTokenRepository csrfTokenRepository,
            CurrentUserProvider currentUserProvider) {
        this.passwordChangeService = passwordChangeService;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.csrfTokenRepository = csrfTokenRepository;
        this.currentUserProvider = currentUserProvider;
        this.csrfLogoutHandler = new CsrfLogoutHandler(csrfTokenRepository);
    }

    /**
     * Identity of the session account. A temporary password is deliberately
     * accepted here: the client needs this flag to redirect to the password
     * change flow before any business request.
     */
    @GetMapping("/me")
    public CurrentUserResponse me() {
        return toResponse(currentUserProvider.requirePrincipalForPasswordChange());
    }

    /**
     * Issues the CSRF cookie/token pair for an unauthenticated SPA bootstrap.
     * The token is also returned in the body so the client never has to parse
     * cookies itself; the cookie remains required for double-submit validation.
     */
    @GetMapping("/csrf")
    public CsrfTokenResponse csrf(HttpServletRequest request, HttpServletResponse response) {
        CsrfToken token = csrfTokenRepository.loadDeferredToken(request, response).get();
        return new CsrfTokenResponse(token.getToken(), token.getHeaderName());
    }

    /**
     * Authenticates with the same provider as the SSR form and stores the
     * resulting principal in the HTTP session. The session identifier is
     * changed on success to prevent session fixation.
     */
    @PostMapping("/login")
    public CurrentUserResponse login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(
                        request.getEmail(), request.getPassword()));

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);

        // A session must exist before its identifier can be rotated.
        httpRequest.getSession(true);
        httpRequest.changeSessionId();
        securityContextRepository.saveContext(context, httpRequest, httpResponse);

        return toResponse((ApplicationUserPrincipal) authentication.getPrincipal());
    }

    /** Invalidates the session and clears the CSRF cookie of the SPA. */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request, HttpServletResponse response) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        securityContextLogoutHandler.logout(request, response, authentication);
        csrfLogoutHandler.logout(request, response, authentication);
        return ResponseEntity.noContent().build();
    }

    /**
     * Changes the authenticated user's own password after verifying the
     * current one. Returns no body: nothing about credentials is echoed back.
     */
    @PostMapping("/change-password")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody PasswordChangeRequest request) {
        passwordChangeService.changeOwnPassword(request);
        return ResponseEntity.noContent().build();
    }

    private static CurrentUserResponse toResponse(ApplicationUserPrincipal principal) {
        return new CurrentUserResponse(
                principal.getUserId(),
                principal.getEmail(),
                principal.getFirstName(),
                principal.getLastName(),
                principal.getRole() == null ? null : principal.getRole().name(),
                principal.isMustChangePassword());
    }
}
