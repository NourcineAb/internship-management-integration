package com.iit.internship.security;

import java.io.IOException;
import java.io.Writer;
import java.util.HashMap;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.thymeleaf.context.WebExpressionContext;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.web.IWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import com.iit.internship.config.ValidatingCookieLocaleResolver;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Access-denied handling shared by the SSR pages and the JSON API.
 *
 * <ul>
 *   <li>{@code /api/**}: a normalized 403 JSON response, never an HTML error
 *       page and never a redirect.</li>
 *   <li>SSR page of an account that still has a temporary password: redirect
 *       to the password change page instead of a 403.</li>
 *   <li>Every other case: the localized 403 page is rendered directly into
 *       the response, so the status code is kept and no {@code /error}
 *       dispatch (and no {@code ModelAndView}) is involved.</li>
 * </ul>
 */
public class WebAccessDeniedHandler implements AccessDeniedHandler {

    private static final String ACCESS_DENIED = "Access denied";
    private static final String FORBIDDEN_TEMPLATE = "error/403";

    private final ApiSecurityErrorWriter errorWriter;
    private final SpringTemplateEngine templateEngine;
    private final ValidatingCookieLocaleResolver localeResolver;

    public WebAccessDeniedHandler(
            ApiSecurityErrorWriter errorWriter,
            SpringTemplateEngine templateEngine,
            ValidatingCookieLocaleResolver localeResolver) {
        this.errorWriter = errorWriter;
        this.templateEngine = templateEngine;
        this.localeResolver = localeResolver;
    }

    @Override
    public void handle(
            HttpServletRequest request, HttpServletResponse response, AccessDeniedException exception)
            throws IOException {
        if (ApiRequestMatcher.INSTANCE.matches(request)) {
            errorWriter.write(request, response, HttpStatus.FORBIDDEN, ACCESS_DENIED);
            return;
        }
        if (isWebPage(request) && hasTemporaryPassword()) {
            response.sendRedirect(request.getContextPath() + WebRoutes.PASSWORD_CHANGE);
            return;
        }
        renderForbiddenPage(request, response);
    }

    /**
     * Renders the 403 page in the request's locale (cookie, then session, then
     * French) and writes it directly to the response: the status stays 403 and
     * no forward to {@code /error} happens, which would turn the error into a
     * dispatched view with its own status handling.
     */
    private void renderForbiddenPage(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Locale locale = localeResolver.resolveLocale(request);
        JakartaServletWebApplication webApplication =
                JakartaServletWebApplication.buildApplication(request.getServletContext());
        IWebExchange exchange = webApplication.buildExchange(request, response, locale);
        WebExpressionContext context =
                new WebExpressionContext(templateEngine.getConfiguration(), exchange, locale, new HashMap<>());
        response.setStatus(403);
        response.setContentType("text/html;charset=UTF-8");
        try (Writer writer = response.getWriter()) {
            templateEngine.process(FORBIDDEN_TEMPLATE, context, writer);
        }
    }

    private static boolean isWebPage(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        return path.startsWith(WebRoutes.WEB_PREFIX) || "/".equals(path);
    }

    private static boolean hasTemporaryPassword() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null
                && authentication.getPrincipal() instanceof ApplicationUserPrincipal principal
                && principal.isMustChangePassword();
    }
}
