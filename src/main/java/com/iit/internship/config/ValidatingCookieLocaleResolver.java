package com.iit.internship.config;

import java.util.Locale;
import java.util.Set;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.context.i18n.LocaleContext;
import org.springframework.context.i18n.SimpleLocaleContext;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;
import org.springframework.web.util.WebUtils;

/**
 * A {@link CookieLocaleResolver} restricted to the languages the web UI
 * actually ships (French, English, Arabic).
 *
 * <p>Resolution order: the {@code IM_LANG} cookie, then the mirror kept in
 * the HTTP session, then the French default. Unrecognized values and locales
 * without a translation bundle are rejected and fall back to the default.
 * {@link #setLocale} persists the choice in both the cookie and the session,
 * so the language survives requests that do not carry the cookie.
 */
public class ValidatingCookieLocaleResolver extends CookieLocaleResolver {

    /** Languages with a translation bundle in {@code properties/messages_*}. */
    public static final Set<String> SUPPORTED_LOCALES = Set.of("fr", "en", "ar");

    /** Session attribute mirroring the cookie for requests without it. */
    public static final String LOCALE_SESSION_ATTRIBUTE = "IM_LANG";

    private static final String REQUEST_LOCALE_ATTRIBUTE =
            ValidatingCookieLocaleResolver.class.getName() + ".ACCEPTED_LOCALE";

    private final String cookieName;

    public ValidatingCookieLocaleResolver(String cookieName) {
        super(cookieName);
        this.cookieName = cookieName;
        setDefaultLocaleFunction(request -> Locale.FRENCH);
    }

    /** True when the locale has a translation bundle; matching is language-level. */
    public boolean isSupported(Locale locale) {
        return locale != null && SUPPORTED_LOCALES.contains(locale.getLanguage());
    }

    /** Normalizes a requested locale; unsupported values fall back to the French default. */
    public Locale normalize(Locale locale) {
        return isSupported(locale) ? locale : Locale.FRENCH;
    }

    /**
     * Resolves the locale for this request: cookie value, then session
     * mirror, then the French default. Never falls back to the client's
     * preferred locales ({@code request.getLocale()}).
     */
    @Override
    public Locale resolveLocale(HttpServletRequest request) {
        Object requestLocale = request.getAttribute(REQUEST_LOCALE_ATTRIBUTE);
        if (requestLocale instanceof Locale locale) {
            return normalize(locale);
        }

        String value = null;
        Cookie cookie = WebUtils.getCookie(request, cookieName);
        if (cookie != null) {
            value = cookie.getValue();
        }
        if (value == null || value.isBlank()) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                value = (String) session.getAttribute(LOCALE_SESSION_ATTRIBUTE);
            }
        }
        Locale locale = (value == null || value.isBlank()) ? null : parseLocaleValue(value);
        return normalize(locale);
    }

    /**
     * Used by the dispatcher before handler execution, so the
     * {@link org.springframework.context.i18n.LocaleContextHolder} holds a
     * deterministic locale even when no cookie or session value is present.
     */
    @Override
    public LocaleContext resolveLocaleContext(HttpServletRequest request) {
        Object requestLocale = request.getAttribute(REQUEST_LOCALE_ATTRIBUTE);
        if (requestLocale instanceof Locale locale) {
            return new SimpleLocaleContext(normalize(locale));
        }
        return new SimpleLocaleContext(resolveLocale(request));
    }

    @Override
    public void setLocaleContext(HttpServletRequest request, HttpServletResponse response, LocaleContext localeContext) {
        if (localeContext != null && localeContext.getLocale() != null) {
            Locale locale = normalize(localeContext.getLocale());
            request.setAttribute(REQUEST_LOCALE_ATTRIBUTE, locale);
            request.getSession(true).setAttribute(LOCALE_SESSION_ATTRIBUTE, locale.toString());
            super.setLocaleContext(request, response, new SimpleLocaleContext(locale));
            return;
        }
        request.removeAttribute(REQUEST_LOCALE_ATTRIBUTE);
        super.setLocaleContext(request, response, localeContext);
    }

    @Override
    public void setLocale(HttpServletRequest request, HttpServletResponse response, Locale locale) {
        locale = normalize(locale);
        request.setAttribute(REQUEST_LOCALE_ATTRIBUTE, locale);
        request.getSession(true).setAttribute(LOCALE_SESSION_ATTRIBUTE, locale.toString());
        super.setLocaleContext(request, response, new SimpleLocaleContext(locale));
    }
}
