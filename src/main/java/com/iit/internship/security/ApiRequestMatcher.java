package com.iit.internship.security;

import org.springframework.security.web.util.matcher.RequestMatcher;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Matches every JSON API request served under {@code /api}.
 *
 * <p>The comparison uses the path relative to the servlet context so the
 * matcher keeps working if the application is deployed under a context path.
 * It is shared by the JSON entry point, the access-denied handler and the
 * request cache so the three never disagree on what an API request is.
 */
public final class ApiRequestMatcher implements RequestMatcher {

    private static final String API_ROOT = "/api";
    private static final String API_PREFIX = "/api/";

    public static final ApiRequestMatcher INSTANCE = new ApiRequestMatcher();

    private ApiRequestMatcher() {
    }

    @Override
    public boolean matches(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        return API_ROOT.equals(path) || path.startsWith(API_PREFIX);
    }
}
