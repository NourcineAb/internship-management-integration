package com.iit.internship.persistence.support;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import javax.sql.DataSource;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

/**
 * Guard reusable by every persistence test class.
 *
 * <p>It verifies that the Spring profile is {@code test}, that the datasource
 * connects to disposable PostgreSQL, and that no JDBC coordinate targets the
 * development database ({@code internship_db}).
 *
 * <p>Tests are transactional: each test method runs in a transaction that is
 * rolled back after completion, ensuring test isolation without manual cleanup.
 */
@ActiveProfiles("test")
@SpringBootTest
@Transactional
@Import(DisposablePostgresTestConfiguration.class)
public abstract class AbstractPersistenceIntegrationTest {

    protected static final String EXPECTED_DATABASE = "internship_test";
    protected static final String FORBIDDEN_DATABASE = "internship_db";

    @Autowired
    protected Environment environment;

    @Autowired
    protected DataSource dataSource;

    @Autowired
    protected EntityManager entityManager;

    @BeforeEach
    void assertIsolatedTestDatabase() throws Exception {
        assertThat(environment.getActiveProfiles()).contains("test");

        String configuredUrl = environment.getProperty("spring.datasource.url", "");
        assertThat(configuredUrl).doesNotContain(FORBIDDEN_DATABASE);
        if (!configuredUrl.isBlank()) {
            assertThat(configuredUrl).contains("/" + EXPECTED_DATABASE);
        }

        try (Connection connection = dataSource.getConnection()) {
            String jdbcUrl = connection.getMetaData().getURL();
            assertThat(jdbcUrl)
                    .doesNotContain(FORBIDDEN_DATABASE)
                    .contains("/" + EXPECTED_DATABASE);

            try (Statement statement = connection.createStatement();
                    ResultSet resultSet = statement.executeQuery("select current_database()")) {
                assertThat(resultSet.next()).isTrue();
                assertThat(resultSet.getString(1)).isEqualTo(EXPECTED_DATABASE);
            }
        }
    }

    /** Forces a real database round-trip before assertions on reloaded state. */
    protected void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }
}
