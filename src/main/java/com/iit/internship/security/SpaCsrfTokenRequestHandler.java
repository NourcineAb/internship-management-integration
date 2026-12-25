package com.iit.internship.security;

import java.util.function.Supplier;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.csrf.CsrfTokenRequestHandler;
import org.springframework.security.web.csrf.XorCsrfTokenRequestAttributeHandler;
import org.springframework.util.StringUtils;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * CSRF token resolution shared by the SSR pages and a same-origin SPA.
 *
 * <p>The token exposed as the {@code _csrf} request attribute is XOR-masked, so
 * Thymeleaf forms keep the BREACH protection they had with the framework
 * default. An SPA cannot use that masked value: it reads the readable
 * {@code XSRF-TOKEN} cookie and sends it back in the {@code X-XSRF-TOKEN}
 * header. When that header is present the raw token is therefore resolved,
 * while form submissions without the header are still unmasked the usual way.
 *
 * <p>CSRF protection itself is never disabled or bypassed: both paths validate
 * the same server-side token.
 */
public final class SpaCsrfTokenRequestHandler implements CsrfTokenRequestHandler {

    private final CsrfTokenRequestHandler plain = new CsrfTokenRequestAttributeHandler();
    private final CsrfTokenRequestHandler xor = new XorCsrfTokenRequestAttributeHandler();

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            Supplier<CsrfToken> deferredCsrfToken) {
        // SSR pages receive the masked token in the _csrf attribute.
        this.xor.handle(request, response, deferredCsrfToken);
    }

    @Override
    public String resolveCsrfTokenValue(HttpServletRequest request, CsrfToken csrfToken) {
        String headerValue = request.getHeader(csrfToken.getHeaderName());
        // SPA header: compare the raw cookie token. Form parameter: unmask the SSR token.
        return (StringUtils.hasText(headerValue) ? this.plain : this.xor)
                .resolveCsrfTokenValue(request, csrfToken);
    }
}
