package com.iit.internship.exception;

/**
 * Signals that the unique (student, teacher, academic year) constraint of a
 * supervision assignment would be violated. Handled centrally by the
 * GlobalExceptionHandler as a business conflict; no SQL detail is exposed.
 */
public class DuplicateSupervisionAssignmentException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DuplicateSupervisionAssignmentException() {
        super("A supervision assignment already exists for this student, teacher and academic year");
    }
}
