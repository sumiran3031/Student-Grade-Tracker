package com.gradetracker.exception;

/**
 * Thrown when a student with the given ID already exists.
 */
public class DuplicateStudentException extends RuntimeException {
    public DuplicateStudentException(String studentId) {
        super("A student with ID '" + studentId + "' already exists. "
            + "Use update() to modify an existing record.");
    }
}
