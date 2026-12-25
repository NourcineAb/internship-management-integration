package com.iit.internship.persistence.support;

import java.util.UUID;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** Shared disposable PostgreSQL container for Spring integration tests. */
@TestConfiguration(proxyBeanMethods = false)
public class DisposablePostgresTestConfiguration {

    @Bean
    @ServiceConnection
    PostgreSQLContainer disposablePostgres() {
        return new PostgreSQLContainer("postgres:17")
                .withDatabaseName("internship_test")
                .withUsername("internship_test")
                .withPassword(UUID.randomUUID().toString());
    }
}
