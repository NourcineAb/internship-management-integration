package com.iit.internship.controller.web;

import java.util.Map;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import jakarta.servlet.http.HttpServletRequest;

import com.iit.internship.controller.web.support.UiFormat;
import com.iit.internship.security.ApplicationUserPrincipal;
import com.iit.internship.security.PublicUrlResolver;
import com.iit.internship.security.WebRoutes;
import com.iit.internship.entity.Role;

/**
 * Identity data for the shared layout (header, sidebar). Everything comes from
 * the server-side security context; nothing is read from the request.
 */
@ControllerAdvice(basePackages = "com.iit.internship.controller.web")
public class WebAdvice {

    private static final Map<Role, String> ROLE_KEYS = Map.of(
            Role.PEDAGOGICAL_ADMIN, "role.pedagogical-admin",
            Role.SUPERVISOR_TEACHER, "role.supervisor-teacher",
            Role.STUDENT, "role.student",
            Role.INDUSTRIAL_SUPERVISOR, "role.industrial-supervisor");

    private final UiFormat ui;
    private final MessageSource messages;
    private final PublicUrlResolver publicUrlResolver;

    public WebAdvice(UiFormat ui, MessageSource messages, PublicUrlResolver publicUrlResolver) {
        this.ui = ui;
        this.messages = messages;
        this.publicUrlResolver = publicUrlResolver;
    }

    @ModelAttribute("currentEmail")
    String currentEmail() {
        ApplicationUserPrincipal principal = principal();
        return principal == null ? null : principal.getEmail();
    }

    @ModelAttribute("currentRole")
    String currentRole() {
        ApplicationUserPrincipal principal = principal();
        return principal == null || principal.getRole() == null ? null : principal.getRole().name();
    }

    @ModelAttribute("currentRoleLabel")
    String currentRoleLabel() {
        ApplicationUserPrincipal principal = principal();
        if (principal == null || principal.getRole() == null) {
            return null;
        }
        String key = ROLE_KEYS.get(principal.getRole());
        return key == null
                ? ui.label(principal.getRole())
                : messages.getMessage(key, null, LocaleContextHolder.getLocale());
    }

    @ModelAttribute("homeUrl")
    String homeUrl() {
        ApplicationUserPrincipal principal = principal();
        return principal == null
                ? WebRoutes.LOGIN
                : publicUrlResolver.resolve(WebRoutes.landingFor(principal));
    }

    @ModelAttribute("mustChangePassword")
    boolean mustChangePassword() {
        ApplicationUserPrincipal principal = principal();
        return principal != null && principal.isMustChangePassword();
    }

    @ModelAttribute("currentRequestPath")
    String currentRequestPath(HttpServletRequest request) {
        return request.getRequestURI();
    }

    static ApplicationUserPrincipal principal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof ApplicationUserPrincipal principal) {
            return principal;
        }
        return null;
    }
}
