package com.iit.internship.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Resolves internal web paths to their public URL. By default the backend and
 * the CSR are served behind the same origin (the frontend Nginx proxy on
 * port 8081), so CSR paths stay relative under {@code /csr}. When the SSR
 * backend and the CSR run on different origins/ports, set
 * {@code app.public.csr-base-url} (env {@code APP_PUBLIC_CSR_BASE_URL}) to the
 * public CSR base, for example {@code http://localhost:8081/csr} or
 * {@code http://localhost:4200}.
 */
@Component
public class PublicUrlResolver {

    private final String csrBaseUrl;

    public PublicUrlResolver(@Value("${app.public.csr-base-url:/csr}") String csrBaseUrl) {
        this.csrBaseUrl = normalizeBase(csrBaseUrl);
    }

    /** Converts a relative CSR path to the configured public CSR base when needed. */
    public String resolve(String path) {
        if (path == null || !(path.equals("/csr") || path.startsWith("/csr/"))) {
            return path;
        }
        return csrBaseUrl + path.substring("/csr".length());
    }

    public String csrBaseUrl() {
        return csrBaseUrl;
    }

    private static String normalizeBase(String value) {
        String trimmed = value == null ? "" : value.trim();
        if (trimmed.isEmpty()) {
            return "/csr";
        }
        while (trimmed.length() > 1 && trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed;
    }
}
