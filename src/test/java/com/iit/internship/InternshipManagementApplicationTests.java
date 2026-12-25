package com.iit.internship;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.context.annotation.Import;

import com.iit.internship.persistence.support.DisposablePostgresTestConfiguration;

/**
 * Infrastructure-only test: the Spring context must start against disposable
 * PostgreSQL, never against the development database (internship_db).
 */
@ActiveProfiles("test")
@SpringBootTest
@Import(DisposablePostgresTestConfiguration.class)
class InternshipManagementApplicationTests {

    @Autowired
    private ApplicationContext context;

    @Autowired
    private Environment environment;

    @Autowired
    private DataSource dataSource;

    @Test
    void contextLoads() {
        assertThat(context).isNotNull();
    }

    @Test
    void activeProfileIsTest() {
        assertThat(environment.getActiveProfiles()).contains("test");
    }

    @Test
    void datasourcePointsToTestDatabase() throws Exception {
        String configuredUrl = environment.getProperty("spring.datasource.url", "");
        assertThat(configuredUrl).doesNotContain("internship_db");
        if (!configuredUrl.isBlank()) {
            assertThat(configuredUrl).contains("/internship_test");
        }

        try (Connection connection = dataSource.getConnection()) {
            String jdbcUrl = connection.getMetaData().getURL();
            assertThat(jdbcUrl)
                    .doesNotContain("internship_db")
                    .contains("/internship_test");

            try (Statement statement = connection.createStatement();
                    ResultSet resultSet = statement.executeQuery("select current_database()")) {
                assertThat(resultSet.next()).isTrue();
                assertThat(resultSet.getString(1)).isEqualTo("internship_test");
            }
        }
    }
}
