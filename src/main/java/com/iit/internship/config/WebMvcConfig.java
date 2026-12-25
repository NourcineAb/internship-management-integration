package com.iit.internship.config;

import java.time.Duration;
import java.util.Locale;

import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.LocaleContextResolver;
import org.springframework.web.servlet.support.RequestContextUtils;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;

/**
 * SSR-only MVC settings with locale management.
 *
 * <p>The web UI supports French (default), English and Arabic. Locale is
 * resolved via the {@code IM_LANG} cookie (persisted across sessions),
 * mirrored in the HTTP session, and can be changed with the {@code lang}
 * request parameter. Only {@code fr}, {@code en}, {@code ar} are accepted;
 * anything else falls back to French. The cookie is (re)written on every
 * page load so the language choice is persisted.
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Bean
    public MessageSource messageSource() {
        ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
        // Single basename: the resolver derives the per-locale bundles
        // (messages_fr.properties, messages_en.properties, messages_ar.properties).
        messageSource.setBasenames("classpath:properties/messages");
        messageSource.setDefaultEncoding("UTF-8");
        messageSource.setDefaultLocale(Locale.FRENCH);
        return messageSource;
    }

    @Bean
    public ValidatingCookieLocaleResolver localeResolver() {
        ValidatingCookieLocaleResolver resolver = new ValidatingCookieLocaleResolver("IM_LANG");
        resolver.setCookieMaxAge(Duration.ofSeconds(365L * 24 * 60 * 60)); // 1 year
        resolver.setCookieHttpOnly(true);
        resolver.setCookieSecure(false); // set to true behind HTTPS proxy
        resolver.setCookiePath("/");
        return resolver;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Resolve the locale (cookie, then session, then French default), reject
        // unsupported values, and (re)write the cookie so the language persists
        // on every page load, including the public routes. The holder is also
        LocaleChangeInterceptor localeChangeInterceptor = new LocaleChangeInterceptor() {
            @Override
            public boolean preHandle(jakarta.servlet.http.HttpServletRequest request,
                    jakarta.servlet.http.HttpServletResponse response, Object handler)
                    throws jakarta.servlet.ServletException {
                boolean result = super.preHandle(request, response, handler);
                LocaleResolver resolver = RequestContextUtils.getLocaleResolver(request);
                String requestedLanguage = request.getParameter("lang");
                Locale locale;
                if (requestedLanguage != null && !requestedLanguage.isBlank()
                        && resolver instanceof ValidatingCookieLocaleResolver validatingResolver) {
                    // The incoming request cookie still holds the previous locale;
                    // use the accepted parameter for this dispatch instead.
                    locale = validatingResolver.normalize(Locale.forLanguageTag(requestedLanguage));
                    if (resolver instanceof LocaleContextResolver contextResolver) {
                        contextResolver.setLocaleContext(request, response,
                                new org.springframework.context.i18n.SimpleLocaleContext(locale));
                    } else {
                        resolver.setLocale(request, response, locale);
                    }
                } else {
                    locale = resolver.resolveLocale(request);
                    if (resolver instanceof LocaleContextResolver contextResolver) {
                        contextResolver.setLocaleContext(request, response,
                                new org.springframework.context.i18n.SimpleLocaleContext(locale));
                    } else {
                        resolver.setLocale(request, response, locale);
                    }
                }
                LocaleContextHolder.setLocale(locale);
                response.setLocale(locale);
                return result;
            }
        };
        localeChangeInterceptor.setParamName("lang");
        registry.addInterceptor(localeChangeInterceptor).addPathPatterns("/app/**", "/login", "/");
    }
}
