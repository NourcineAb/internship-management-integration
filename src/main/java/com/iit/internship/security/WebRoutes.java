package com.iit.internship.security;

import com.iit.internship.entity.Role;

/**
 * Central place for the SSR entry points, so that the security configuration,
 * the authentication handlers and the web controllers never disagree about
 * where a given account must land.
 */
public final class WebRoutes {

    public static final String LOGIN = "/login";
    public static final String PASSWORD_CHANGE = "/app/account/password";
    public static final String UNAVAILABLE = "/app/account/unavailable";
    public static final String WEB_PREFIX = "/app/";

    private WebRoutes() {
    }

    /** Dashboard of a role. The industrial supervisor has no SSR space. */
    public static String homeFor(Role role) {
        if (role == null) {
            return UNAVAILABLE;
        }
        return switch (role) {
            case PEDAGOGICAL_ADMIN -> "/app/admin";
            case SUPERVISOR_TEACHER -> "/csr/teacher";
            case STUDENT -> "/csr/student";
            case INDUSTRIAL_SUPERVISOR -> UNAVAILABLE;
        };
    }

    /** Where an authenticated principal must go: a temporary password always comes first. */
    public static String landingFor(ApplicationUserPrincipal principal) {
        if (principal == null) {
            return LOGIN;
        }
        if (principal.isMustChangePassword()) {
            return PASSWORD_CHANGE;
        }
        return homeFor(principal.getRole());
    }
}
