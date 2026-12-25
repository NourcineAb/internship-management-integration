package com.iit.internship.security;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.RedirectStrategy;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.security.web.savedrequest.SavedRequest;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Post-login redirection.
 *
 * <ol>
 *   <li>An account with a temporary password is always sent to the password
 *       change page, and any saved request is discarded.</li>
 *   <li>Otherwise a saved request is honoured, as the default Spring handler does.</li>
 *   <li>Otherwise the user lands on the dashboard of their role.</li>
 * </ol>
 * The role is read from the authenticated principal, never from the request.
 */
public class RoleBasedAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private final RequestCache requestCache = new HttpSessionRequestCache();
    private final RedirectStrategy redirectStrategy = new DefaultRedirectStrategy();
    private final PublicUrlResolver publicUrlResolver;

    public RoleBasedAuthenticationSuccessHandler(PublicUrlResolver publicUrlResolver) {
        this.publicUrlResolver = publicUrlResolver;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request, HttpServletResponse response, Authentication authentication)
            throws IOException {
        ApplicationUserPrincipal principal = authentication != null
                && authentication.getPrincipal() instanceof ApplicationUserPrincipal applicationUser
                        ? applicationUser
                        : null;

        if (principal != null && principal.isMustChangePassword()) {
            requestCache.removeRequest(request, response);
            redirectStrategy.sendRedirect(request, response, WebRoutes.PASSWORD_CHANGE);
            return;
        }

        SavedRequest saved = requestCache.getRequest(request, response);
        if (saved != null) {
            requestCache.removeRequest(request, response);
            redirectStrategy.sendRedirect(
                    request, response, publicUrlResolver.resolve(saved.getRedirectUrl()));
            return;
        }
        redirectStrategy.sendRedirect(
                request, response, publicUrlResolver.resolve(WebRoutes.landingFor(principal)));
    }
}
