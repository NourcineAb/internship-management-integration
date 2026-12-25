package com.iit.internship.security;

import java.io.IOException;
import java.util.function.Supplier;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.DeferredCsrfToken;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Forces the deferred CSRF token to load before the response can be committed.
 *
 * <p>SSR pages render the masked {@code _csrf} token inside the HTML. When the
 * {@code XSRF-TOKEN} cookie is missing, the token is generated and saved to the
 * response only when the template first reads it. On pages whose layout is
 * larger than the servlet response buffer, headers are already committed at
 * that point, so the new cookie is silently dropped and the next form POST
 * fails CSRF validation. Loading the deferred token at the start of the request
 * writes the cookie while headers are still open. CSRF verification itself is
 * unchanged.
 */
public final class CsrfCookieFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        Object attribute = request.getAttribute(DeferredCsrfToken.class.getName());
        if (attribute instanceof DeferredCsrfToken deferredCsrfToken) {
            Supplier<CsrfToken> csrfToken = deferredCsrfToken::get;
            csrfToken.get();
        }
        filterChain.doFilter(request, response);
    }
}
