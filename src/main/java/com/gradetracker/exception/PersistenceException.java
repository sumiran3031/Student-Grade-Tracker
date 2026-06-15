package com.gradetracker.exception;

/**
 * Wraps I/O failures during save or load operations.
 */
public class PersistenceException extends RuntimeException {
    public PersistenceException(String operation, String filePath, Throwable cause) {
        super("Failed to " + operation + " data at '" + filePath + "': " + cause.getMessage(), cause);
    }
}
