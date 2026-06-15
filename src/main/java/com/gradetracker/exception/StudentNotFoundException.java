package com.gradetracker.exception;

/**
 * Thrown when a lookup by student ID finds no matching record.
 */
public class StudentNotFoundException extends RuntimeException {
    public StudentNotFoundException(String studentId) {
        super("No student found with ID '" + studentId + "'. "
            + "Verify the ID or add the student first with addStudent().");
    }
}
