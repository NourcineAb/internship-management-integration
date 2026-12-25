package com.iit.internship.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Component;

/**
 * Opt-in startup hook that provisions the first pedagogical administrator.
 *
 * <p>Disabled by default. When explicitly enabled, the service creates the
 * account only if no {@code PEDAGOGICAL_ADMIN} exists. The clear-text password
 * comes from the environment and is never logged.
 */
@Component
@ConditionalOnProperty(prefix = "app.bootstrap-admin", name = "enabled", havingValue = "true")
public class FirstAdminBootstrapRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(FirstAdminBootstrapRunner.class);

    private final FirstAdminBootstrapService service;
    private final ConfigurableApplicationContext context;
    private final String email;
    private final String firstName;
    private final String lastName;
    private final String password;
    private final boolean exitAfterRun;

    public FirstAdminBootstrapRunner(
            FirstAdminBootstrapService service,
            ConfigurableApplicationContext context,
            @Value("${app.bootstrap-admin.email:}") String email,
            @Value("${app.bootstrap-admin.first-name:}") String firstName,
            @Value("${app.bootstrap-admin.last-name:}") String lastName,
            @Value("${app.bootstrap-admin.password:}") String password,
            @Value("${app.bootstrap-admin.exit-after-run:false}") boolean exitAfterRun) {
        this.service = service;
        this.context = context;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.password = password;
        this.exitAfterRun = exitAfterRun;
    }

    @Override
    public void run(ApplicationArguments args) {
        FirstAdminBootstrapService.Outcome outcome = service.bootstrap(
                new FirstAdminBootstrapService.Command(email, firstName, lastName, password));

        if (outcome == FirstAdminBootstrapService.Outcome.CREATED) {
            log.info("First admin bootstrap: initial PEDAGOGICAL_ADMIN account created.");
        } else {
            log.info("First admin bootstrap: skipped because a PEDAGOGICAL_ADMIN account already exists.");
        }

        if (exitAfterRun) {
            int exitCode = SpringApplication.exit(context, () -> 0);
            System.exit(exitCode);
        }
    }
}
