package com.gradetracker.service;

import com.gradetracker.exception.*;
import com.gradetracker.model.Grade;
import com.gradetracker.model.Student;
import com.gradetracker.util.FileStorage;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Core service layer: CRUD for students/grades, stream-based queries, persistence.
 */
public class StudentService {

    private final Map<String, Student> store;
    private final FileStorage fileStorage;

    public StudentService(FileStorage fileStorage) {
        this.fileStorage = fileStorage;
        this.store = fileStorage.load();
    }

    // ══════════════════════════════════════════════════════════════
    //  STUDENT CRUD
    // ══════════════════════════════════════════════════════════════

    /** Add a new student. Throws DuplicateStudentException if ID already exists. */
    public Student addStudent(String id, String name, String email) {
        if (store.containsKey(id))
            throw new DuplicateStudentException(id);
        Student s = new Student(id, name, email);
        store.put(id, s);
        persist();
        return s;
    }

    /** Retrieve a student by ID. Throws StudentNotFoundException if absent. */
    public Student getStudent(String id) {
        Student s = store.get(id);
        if (s == null) throw new StudentNotFoundException(id);
        return s;
    }

    /** Return all students as an unmodifiable list. */
    public List<Student> getAllStudents() {
        return Collections.unmodifiableList(new ArrayList<>(store.values()));
    }

    /** Update name and/or email of an existing student. */
    public Student updateStudent(String id, String newName, String newEmail) {
        Student s = getStudent(id); // throws if missing
        if (newName  != null && !newName.isBlank())  s.setName(newName);
        if (newEmail != null && !newEmail.isBlank()) s.setEmail(newEmail);
        persist();
        return s;
    }

    /** Delete a student by ID. Returns true if removed, false if not found. */
    public boolean deleteStudent(String id) {
        boolean removed = store.remove(id) != null;
        if (removed) persist();
        return removed;
    }

    // ══════════════════════════════════════════════════════════════
    //  GRADE CRUD
    // ══════════════════════════════════════════════════════════════

    /** Add a grade to a student. Duplicate subjects are allowed (retakes). */
    public void addGrade(String studentId, String subject, double score) {
        Student s = getStudent(studentId);
        s.addGrade(new Grade(subject, score));
        persist();
    }

    /** Remove all grades for a given subject from a student. */
    public void removeGrade(String studentId, String subject) {
        Student s = getStudent(studentId);
        boolean removed = s.removeGrade(subject);
        if (!removed)
            throw new InvalidGradeException(
                "Student '" + studentId + "' has no grade for subject '" + subject + "'.");
        persist();
    }

    /** Update the score of the most recent grade for a given subject. */
    public void updateGrade(String studentId, String subject, double newScore) {
        Student s = getStudent(studentId);
        List<Grade> grades = new ArrayList<>(s.getGrades());
        // Find last occurrence
        ListIterator<Grade> iter = grades.listIterator(grades.size());
        while (iter.hasPrevious()) {
            Grade g = iter.previous();
            if (g.getSubject().equalsIgnoreCase(subject)) {
                g.setScore(newScore);
                persist();
                return;
            }
        }
        throw new InvalidGradeException(
            "No grade found for subject '" + subject + "' on student '" + studentId + "'.");
    }

    // ══════════════════════════════════════════════════════════════
    //  STREAM-BASED REPORTS
    // ══════════════════════════════════════════════════════════════

    /** Students with average >= threshold, sorted by average descending. */
    public List<Student> getTopStudents(double threshold) {
        return store.values().stream()
                    .filter(s -> s.getAverage() >= threshold)
                    .sorted(Comparator.comparingDouble(Student::getAverage).reversed())
                    .collect(Collectors.toList());
    }

    /** Students at risk: average below threshold, sorted by average ascending. */
    public List<Student> getAtRiskStudents(double threshold) {
        return store.values().stream()
                    .filter(s -> !s.getGrades().isEmpty() && s.getAverage() < threshold)
                    .sorted(Comparator.comparingDouble(Student::getAverage))
                    .collect(Collectors.toList());
    }

    /** Class average across all students (only those with at least one grade). */
    public double getClassAverage() {
        return store.values().stream()
                    .filter(s -> !s.getGrades().isEmpty())
                    .mapToDouble(Student::getAverage)
                    .average()
                    .orElse(0.0);
    }

    /** Subject-level average across all students. */
    public Map<String, Double> getSubjectAverages() {
        return store.values().stream()
                    .flatMap(s -> s.getGrades().stream())
                    .collect(Collectors.groupingBy(
                        Grade::getSubject,
                        Collectors.averagingDouble(Grade::getScore)
                    ));
    }

    /** Grade distribution count: A, B, C, D, F. */
    public Map<String, Long> getGradeDistribution() {
        return store.values().stream()
                    .filter(s -> !s.getGrades().isEmpty())
                    .collect(Collectors.groupingBy(Student::getLetterGrade, Collectors.counting()));
    }

    /** Search students by partial name (case-insensitive). */
    public List<Student> searchByName(String query) {
        String lc = query.toLowerCase();
        return store.values().stream()
                    .filter(s -> s.getName().toLowerCase().contains(lc))
                    .sorted(Comparator.comparing(Student::getName))
                    .collect(Collectors.toList());
    }

    /** Return top-N students by average. */
    public List<Student> getTopN(int n) {
        return store.values().stream()
                    .filter(s -> !s.getGrades().isEmpty())
                    .sorted(Comparator.comparingDouble(Student::getAverage).reversed())
                    .limit(n)
                    .collect(Collectors.toList());
    }

    // ══════════════════════════════════════════════════════════════
    //  PERSISTENCE
    // ══════════════════════════════════════════════════════════════

    private void persist() {
        fileStorage.save(store);
    }

    public int count() { return store.size(); }
}
