package com.gradetracker.exception;

/**
 * Thrown when a grade operation is invalid (e.g. subject not found).
 */
public class InvalidGradeException extends RuntimeException {
    public InvalidGradeException(String message) {
        super(message);
    }
}
