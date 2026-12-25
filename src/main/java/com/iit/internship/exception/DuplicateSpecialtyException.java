package com.iit.internship.exception;

/** Signals a collision with the unique specialty code or name constraint. */
public class DuplicateSpecialtyException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DuplicateSpecialtyException() {
        super("A specialty with this code or name already exists");
    }
}
