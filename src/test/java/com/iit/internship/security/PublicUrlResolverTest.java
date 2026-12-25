package com.iit.internship.security;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PublicUrlResolverTest {

    @Test
    void keepsRelativeCsrPathsByDefault() {
        PublicUrlResolver resolver = new PublicUrlResolver("/csr");

        assertThat(resolver.resolve("/csr/teacher")).isEqualTo("/csr/teacher");
        assertThat(resolver.resolve("/csr/student")).isEqualTo("/csr/student");
        assertThat(resolver.resolve("/app/admin")).isEqualTo("/app/admin");
    }

    @Test
    void resolvesCsrPathsAgainstConfiguredPortAndOrigin() {
        PublicUrlResolver resolver = new PublicUrlResolver("http://localhost:8081/csr/");

        assertThat(resolver.resolve("/csr/teacher")).isEqualTo("http://localhost:8081/csr/teacher");
        assertThat(resolver.resolve("/csr/student")).isEqualTo("http://localhost:8081/csr/student");
        assertThat(resolver.resolve("/app/admin")).isEqualTo("/app/admin");

        PublicUrlResolver devServer = new PublicUrlResolver("http://localhost:4200");
        assertThat(devServer.resolve("/csr/student")).isEqualTo("http://localhost:4200/student");
    }
}
