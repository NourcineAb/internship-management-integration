package com.iit.internship.exception;

/**
 * Signals that an email or a profile identifier is already in use. Handled
 * centrally by the GlobalExceptionHandler as a business conflict; no SQL or
 * credential detail is exposed.
 */
public class DuplicateAccountException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DuplicateAccountException() {
        super("An account with this email or identifier already exists");
    }
}
