package com.iit.internship.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.iit.internship.config.FirstAdminBootstrapService.Command;
import com.iit.internship.config.FirstAdminBootstrapService.Outcome;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.User;
import com.iit.internship.persistence.support.AbstractPersistenceIntegrationTest;
import com.iit.internship.repository.UserRepository;
import com.iit.internship.security.ApplicationUserPrincipal;

/**
 * Integration tests for the one-off first-admin provisioning, executed against
 * the {@code internship_test} database on the development PostgreSQL server.
 */
@ActiveProfiles("test")
@SpringBootTest
@Transactional
class FirstAdminBootstrapServiceTest extends AbstractPersistenceIntegrationTest {

    private static final String EMAIL = "first.admin@example.test";
    private static final String OTHER_EMAIL = "second.admin@example.test";
    private static final String PASSWORD = "Initial-Password-2026!";

    @Autowired
    private FirstAdminBootstrapService service;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ApplicationContext applicationContext;

    private final List<String> touchedEmails = new ArrayList<>();

    @AfterEach
    void removeProvisionedAccounts() {
        for (String email : touchedEmails) {
            userRepository.findByEmailIgnoreCase(email).ifPresent(userRepository::delete);
        }
        touchedEmails.clear();
    }

    @Test
    void runnerIsDisabledByDefault() {
        assertThat(environment.getProperty("app.bootstrap-admin.enabled", Boolean.class)).isFalse();
        assertThat(applicationContext.getBeanNamesForType(FirstAdminBootstrapRunner.class)).isEmpty();
    }

    @Test
    void createsAdminWithBcryptHashEnabledAndForcedPasswordChange() {
        Outcome outcome = service.bootstrap(command(EMAIL));

        assertThat(outcome).isEqualTo(Outcome.CREATED);

        User user = userRepository.findByEmail(EMAIL).orElseThrow();
        assertThat(user.getRole()).isEqualTo(Role.PEDAGOGICAL_ADMIN);
        assertThat(user.isEnabled()).isTrue();
        assertThat(user.isMustChangePassword()).isTrue();
        assertThat(user.getPasswordHash()).isNotEqualTo(PASSWORD);
        assertThat(user.getPasswordHash()).doesNotContain(PASSWORD);
        assertThat(passwordEncoder.matches(PASSWORD, user.getPasswordHash())).isTrue();
        assertThat(new ApplicationUserPrincipal(user).getCredentialState())
                .isEqualTo(ApplicationUserPrincipal.CredentialState.MANAGED_BCRYPT);
        assertThat(user.getFirstName()).isEqualTo("First");
        assertThat(user.getLastName()).isEqualTo("Admin");
        assertThat(user.getEmail()).isEqualTo(EMAIL);
    }

    @Test
    void normalizesSurroundingWhitespaceOnNamesAndEmail() {
        service.bootstrap(new Command("  " + EMAIL + "  ", "  First  ", "  Admin  ", PASSWORD));

        User user = userRepository.findByEmail(EMAIL).orElseThrow();
        assertThat(user.getEmail()).isEqualTo(EMAIL);
        assertThat(user.getFirstName()).isEqualTo("First");
        assertThat(user.getLastName()).isEqualTo("Admin");
    }

    @Test
    void doesNotCreateSecondAdminWhenOneAlreadyExists() {
        service.bootstrap(command(EMAIL));

        Outcome second = service.bootstrap(command(OTHER_EMAIL));

        assertThat(second).isEqualTo(Outcome.SKIPPED_ADMIN_EXISTS);
        assertThat(userRepository.findByRole(Role.PEDAGOGICAL_ADMIN)).hasSize(1);
        assertThat(userRepository.findByEmail(OTHER_EMAIL)).isEmpty();
    }

    @Test
    void neverModifiesAnExistingAdmin() {
        User existing = new User(EMAIL, passwordEncoder.encode("Existing-Password-2025!"),
                "Existing", "Admin", Role.PEDAGOGICAL_ADMIN);
        existing.setMustChangePassword(false);
        userRepository.saveAndFlush(existing);
        String originalHash = existing.getPasswordHash();

        Outcome outcome = service.bootstrap(command(EMAIL));

        assertThat(outcome).isEqualTo(Outcome.SKIPPED_ADMIN_EXISTS);
        User reloaded = userRepository.findByEmail(EMAIL).orElseThrow();
        assertThat(reloaded.getPasswordHash()).isEqualTo(originalHash);
        assertThat(reloaded.getFirstName()).isEqualTo("Existing");
        assertThat(reloaded.isMustChangePassword()).isFalse();
    }

    @Test
    void refusesEmailAlreadyUsedByAnotherRole() {
        userRepository.saveAndFlush(new User("student@example.test", passwordEncoder.encode(PASSWORD),
                "Stu", "Dent", Role.STUDENT));
        touchedEmails.add("student@example.test");

        assertThatThrownBy(() -> service.bootstrap(command("STUDENT@example.test")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("already exists");

        assertThat(userRepository.existsByRole(Role.PEDAGOGICAL_ADMIN)).isFalse();
    }

    @Test
    void rejectsNullCommand() {
        assertThatThrownBy(() -> service.bootstrap(null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(userRepository.existsByRole(Role.PEDAGOGICAL_ADMIN)).isFalse();
    }

    @Test
    void rejectsInvalidInputs() {
        assertThatThrownBy(() -> service.bootstrap(new Command("", "First", "Admin", PASSWORD)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.bootstrap(new Command("not-an-email", "First", "Admin", PASSWORD)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.bootstrap(new Command(EMAIL, " ", "Admin", PASSWORD)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.bootstrap(new Command(EMAIL, "First", "", PASSWORD)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.bootstrap(new Command(EMAIL, "First", "Admin", null)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.bootstrap(new Command(EMAIL, "First", "Admin", "short-pass1")))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.bootstrap(new Command(EMAIL, "First", "Admin", "a".repeat(73))))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(userRepository.existsByRole(Role.PEDAGOGICAL_ADMIN)).isFalse();
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void concurrentBootstrapsCreateExactlyOneAdmin() throws Exception {
        String firstEmail = "concurrent.first@example.test";
        String secondEmail = "concurrent.second@example.test";
        touchedEmails.add(firstEmail);
        touchedEmails.add(secondEmail);

        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            List<Future<Outcome>> futures = new ArrayList<>();
            for (String email : List.of(firstEmail, secondEmail)) {
                futures.add(executor.submit(() -> {
                    start.await(10, TimeUnit.SECONDS);
                    return service.bootstrap(command(email));
                }));
            }
            start.countDown();

            List<Outcome> outcomes = new ArrayList<>();
            for (Future<Outcome> future : futures) {
                outcomes.add(future.get(30, TimeUnit.SECONDS));
            }

            assertThat(outcomes).containsExactlyInAnyOrder(Outcome.CREATED, Outcome.SKIPPED_ADMIN_EXISTS);
            assertThat(userRepository.findByRole(Role.PEDAGOGICAL_ADMIN)).hasSize(1);
        } finally {
            executor.shutdownNow();
        }
    }

    private static Command command(String email) {
        return new Command(email, "First", "Admin", PASSWORD);
    }
}
