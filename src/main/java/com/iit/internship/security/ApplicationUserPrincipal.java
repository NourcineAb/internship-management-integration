package com.iit.internship.security;

import java.io.Serial;
import java.util.Collection;
import java.util.List;
import java.util.regex.Pattern;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.iit.internship.entity.Role;
import com.iit.internship.entity.User;

/**
 * Immutable authentication adapter around {@link User}.
 *
 * <p>The entity itself is never exposed as the principal: only scalar identity
 * fields are copied here, so no lazy relation can be loaded from a detached
 * entity and no caller can mutate the persisted user through the principal.
 *
 * <p>Credential state is derived syntactically from the stored hash. Hashes
 * that do not have a strict BCrypt shape are classified as {@code LEGACY_UNKNOWN}
 * and are rejected by the authentication provider before any password
 * comparison. This is a temporary, migration-free guard: it cannot prove the
 * origin of a value, only its format. A durable fix requires an explicit
 * {@code password_format} column and a controlled SQL migration.
 */
public final class ApplicationUserPrincipal implements UserDetails {

    @Serial
    private static final long serialVersionUID = 1L;

    /** Strict BCrypt encoded form: $2a$/$2b$/$2y$, cost 04-31, 53 encoded chars. */
    private static final Pattern BCRYPT_HASH =
            Pattern.compile("^\\$2[aby]\\$(?:0[4-9]|[12][0-9]|3[01])\\$[./A-Za-z0-9]{53}$");

    public enum CredentialState {
        /** The stored value has a BCrypt shape and may be checked by BCryptPasswordEncoder. */
        MANAGED_BCRYPT,
        /** The stored format is unknown: it must never be compared with a submitted password. */
        LEGACY_UNKNOWN
    }

    private final Long userId;
    private final String email;
    private final String firstName;
    private final String lastName;
    private final String passwordHash;
    private final Role role;
    private final boolean enabled;
    private final boolean mustChangePassword;
    private final CredentialState credentialState;
    private final Collection<? extends GrantedAuthority> authorities;

    public ApplicationUserPrincipal(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User is required");
        }
        this.userId = user.getId();
        this.email = user.getEmail();
        this.firstName = user.getFirstName();
        this.lastName = user.getLastName();
        this.passwordHash = user.getPasswordHash();
        this.role = user.getRole();
        this.enabled = user.isEnabled();
        this.mustChangePassword = user.isMustChangePassword();
        this.credentialState = classify(passwordHash);
        this.authorities = role == null
                ? List.of()
                : List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    private static CredentialState classify(String hash) {
        if (hash == null || !BCRYPT_HASH.matcher(hash).matches()) {
            return CredentialState.LEGACY_UNKNOWN;
        }
        return CredentialState.MANAGED_BCRYPT;
    }

    public Long getUserId() {
        return userId;
    }

    public String getEmail() {
        return email;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public Role getRole() {
        return role;
    }

    public boolean isMustChangePassword() {
        return mustChangePassword;
    }

    public CredentialState getCredentialState() {
        return credentialState;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public String getPassword() {
        // Returned verbatim; the authentication provider decides whether it may be used.
        return passwordHash;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return credentialState == CredentialState.MANAGED_BCRYPT;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }
}
