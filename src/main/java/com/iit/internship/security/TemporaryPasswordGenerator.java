package com.iit.internship.security;

import java.security.SecureRandom;

import org.springframework.stereotype.Component;

/**
 * Generates one-time passwords with a cryptographically secure source.
 *
 * <p>The clear-text value is returned directly to the creation service and is
 * never logged, persisted or attached to an entity. The alphabet excludes
 * visually ambiguous characters; 20 symbols out of 64 give 120 bits of entropy.
 */
@Component
public class TemporaryPasswordGenerator {

    private static final String ALPHABET =
            "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789!@#$%&*?_-";
    private static final int LENGTH = 20;

    private final SecureRandom secureRandom = new SecureRandom();

    public String generate() {
        StringBuilder password = new StringBuilder(LENGTH);
        for (int i = 0; i < LENGTH; i++) {
            password.append(ALPHABET.charAt(secureRandom.nextInt(ALPHABET.length())));
        }
        return password.toString();
    }
}
