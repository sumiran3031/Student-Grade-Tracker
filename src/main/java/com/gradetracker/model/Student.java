package com.gradetracker.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a student with a unique ID, name, and a list of grades.
 */
public class Student implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String id;
    private String name;
    private String email;
    private final List<Grade> grades;

    public Student(String id, String name, String email) {
        if (id == null || id.isBlank())   throw new IllegalArgumentException("Student ID cannot be blank.");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Student name cannot be blank.");
        if (email == null || !email.contains("@")) throw new IllegalArgumentException("Invalid email: " + email);
        this.id     = id.trim();
        this.name   = name.trim();
        this.email  = email.trim();
        this.grades = new ArrayList<>();
    }

    // ── Accessors ──────────────────────────────────────────────────────────────
    public String getId()    { return id; }
    public String getName()  { return name; }
    public String getEmail() { return email; }
    public List<Grade> getGrades() { return Collections.unmodifiableList(grades); }

    // ── Mutators ───────────────────────────────────────────────────────────────
    public void setName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name cannot be blank.");
        this.name = name.trim();
    }
    public void setEmail(String email) {
        if (email == null || !email.contains("@")) throw new IllegalArgumentException("Invalid email: " + email);
        this.email = email.trim();
    }

    // ── Grade helpers ──────────────────────────────────────────────────────────
    public void addGrade(Grade grade) {
        if (grade == null) throw new IllegalArgumentException("Grade cannot be null.");
        grades.add(grade);
    }

    public boolean removeGrade(String subject) {
        return grades.removeIf(g -> g.getSubject().equalsIgnoreCase(subject));
    }

    public double getAverage() {
        return grades.stream()
                     .mapToDouble(Grade::getScore)
                     .average()
                     .orElse(0.0);
    }

    public String getLetterGrade() {
        double avg = getAverage();
        if (avg >= 90) return "A";
        if (avg >= 80) return "B";
        if (avg >= 70) return "C";
        if (avg >= 60) return "D";
        return "F";
    }

    @Override
    public String toString() {
        return String.format("Student[id=%s, name=%s, email=%s, avg=%.2f (%s)]",
                id, name, email, getAverage(), getLetterGrade());
    }
}
