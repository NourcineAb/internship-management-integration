package com.iit.internship.config;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iit.internship.entity.Role;
import com.iit.internship.entity.User;
import com.iit.internship.repository.UserRepository;

/**
 * One-off, opt-in provisioning of the very first pedagogical administrator.
 *
 * <p>The service is only reachable through {@link FirstAdminBootstrapRunner},
 * which is disabled unless {@code app.bootstrap-admin.enabled=true}. It never
 * overwrites an existing account and never creates a second administrator.
 */
@Service
@Transactional(readOnly = true)
public class FirstAdminBootstrapService {

    /** Strict enough to reject obvious input errors; the database keeps the unique email constraint. */
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    /**
     * Transaction-scoped PostgreSQL advisory lock. It serializes concurrent
     * bootstrap attempts across application instances without creating a table.
     */
    private static final long BOOTSTRAP_LOCK_KEY = 7_342_019_551L;

    private static final int MIN_PASSWORD_BYTES = 12;
    private static final int MAX_PASSWORD_BYTES = 72;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    public FirstAdminBootstrapService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JdbcTemplate jdbcTemplate) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Creates the first administrator only when none exists. The check and the
     * insert run under the same advisory lock, so two concurrent starts cannot
     * both observe "no administrator".
     */
    @Transactional
    public Outcome bootstrap(Command command) {
        if (command == null) {
            throw new IllegalArgumentException("Bootstrap command is required");
        }

        acquireBootstrapLock();

        if (userRepository.existsByRole(Role.PEDAGOGICAL_ADMIN)) {
            return Outcome.SKIPPED_ADMIN_EXISTS;
        }

        ValidatedAdmin validated = validate(command);

        // Refuse any pre-existing account, even with a different letter case.
        if (userRepository.findByEmailIgnoreCase(validated.email()).isPresent()) {
            throw new IllegalStateException("An account with this email already exists");
        }

        User user = new User(
                validated.email(),
                passwordEncoder.encode(validated.password()),
                validated.firstName(),
                validated.lastName(),
                Role.PEDAGOGICAL_ADMIN);
        user.setEnabled(true);
        user.setMustChangePassword(true);
        userRepository.saveAndFlush(user);

        return Outcome.CREATED;
    }

    private void acquireBootstrapLock() {
        // JdbcTemplate participates in the current transaction, so this
        // transaction-scoped lock is released on commit or rollback.
        jdbcTemplate.execute("SELECT pg_advisory_xact_lock(" + BOOTSTRAP_LOCK_KEY + ")");
    }

    private ValidatedAdmin validate(Command command) {
        String email = requiredText(command.email(), "app.bootstrap-admin.email", 255);
        if (!EMAIL.matcher(email).matches()) {
            throw new IllegalArgumentException("app.bootstrap-admin.email is not a valid email address");
        }

        String firstName = requiredText(command.firstName(), "app.bootstrap-admin.first-name", 100);
        String lastName = requiredText(command.lastName(), "app.bootstrap-admin.last-name", 100);

        String password = command.password();
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("app.bootstrap-admin.password is required");
        }
        int passwordBytes = password.getBytes(StandardCharsets.UTF_8).length;
        if (passwordBytes < MIN_PASSWORD_BYTES || passwordBytes > MAX_PASSWORD_BYTES) {
            throw new IllegalArgumentException(
                    "app.bootstrap-admin.password must be between "
                            + MIN_PASSWORD_BYTES + " and " + MAX_PASSWORD_BYTES + " UTF-8 bytes");
        }

        return new ValidatedAdmin(email, firstName, lastName, password);
    }

    private static String requiredText(String value, String property, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(property + " is required");
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new IllegalArgumentException(property + " must not exceed " + maxLength + " characters");
        }
        return trimmed;
    }

    public enum Outcome {
        CREATED,
        SKIPPED_ADMIN_EXISTS
    }

    /** Inputs are supplied by the operator through environment variables, never by HTTP. */
    public record Command(String email, String firstName, String lastName, String password) {
    }

    private record ValidatedAdmin(String email, String firstName, String lastName, String password) {
    }
}
