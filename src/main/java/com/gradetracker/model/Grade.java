package com.gradetracker.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Represents a single grade entry for one subject.
 */
public class Grade implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String subject;
    private double score;
    private final LocalDate date;

    public Grade(String subject, double score) {
        this(subject, score, LocalDate.now());
    }

    public Grade(String subject, double score, LocalDate date) {
        if (subject == null || subject.isBlank())
            throw new IllegalArgumentException("Subject cannot be blank.");
        if (score < 0 || score > 100)
            throw new IllegalArgumentException("Score must be between 0 and 100, got: " + score);
        this.subject = subject.trim();
        this.score   = score;
        this.date    = date != null ? date : LocalDate.now();
    }

    public String  getSubject() { return subject; }
    public double  getScore()   { return score; }
    public LocalDate getDate()  { return date; }

    public void setScore(double score) {
        if (score < 0 || score > 100)
            throw new IllegalArgumentException("Score must be between 0 and 100, got: " + score);
        this.score = score;
    }

    @Override
    public String toString() {
        return String.format("Grade[subject=%s, score=%.1f, date=%s]", subject, score, date);
    }
}
