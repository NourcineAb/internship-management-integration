package com.iit.internship.security;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Anonymous {@code /api/**} requests receive a normalized 401 JSON response
 * instead of the SSR redirect to {@code /login}. Page requests never reach this
 * entry point: the delegating entry point sends them to the login page.
 */
public final class ApiAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private static final String AUTHENTICATION_REQUIRED = "Authentication required";

    private final ApiSecurityErrorWriter errorWriter;

    public ApiAuthenticationEntryPoint(ApiSecurityErrorWriter errorWriter) {
        this.errorWriter = errorWriter;
    }

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException)
            throws IOException, ServletException {
        errorWriter.write(request, response, HttpStatus.UNAUTHORIZED, AUTHENTICATION_REQUIRED);
    }
}
