package com.gradetracker.util;

import com.gradetracker.exception.PersistenceException;
import com.gradetracker.model.Grade;
import com.gradetracker.model.Student;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

/**
 * CSV-based file persistence.
 *
 * Students file format  : id,name,email
 * Grades file format    : studentId,subject,score,date
 */
public class FileStorage {

    private final Path studentsFile;
    private final Path gradesFile;

    public FileStorage(String directory) {
        Path dir = Paths.get(directory);
        this.studentsFile = dir.resolve("students.csv");
        this.gradesFile   = dir.resolve("grades.csv");
    }

    // ── Save ──────────────────────────────────────────────────────────────────

    public void save(Map<String, Student> students) {
        ensureParentDirs();
        saveStudents(students);
        saveGrades(students);
    }

    private void saveStudents(Map<String, Student> students) {
        try (BufferedWriter bw = Files.newBufferedWriter(studentsFile, StandardCharsets.UTF_8)) {
            bw.write("id,name,email");
            bw.newLine();
            for (Student s : students.values()) {
                bw.write(escape(s.getId()) + "," + escape(s.getName()) + "," + escape(s.getEmail()));
                bw.newLine();
            }
        } catch (IOException e) {
            throw new PersistenceException("save students to", studentsFile.toString(), e);
        }
    }

    private void saveGrades(Map<String, Student> students) {
        try (BufferedWriter bw = Files.newBufferedWriter(gradesFile, StandardCharsets.UTF_8)) {
            bw.write("studentId,subject,score,date");
            bw.newLine();
            for (Student s : students.values()) {
                for (Grade g : s.getGrades()) {
                    bw.write(escape(s.getId()) + "," + escape(g.getSubject())
                           + "," + g.getScore() + "," + g.getDate());
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            throw new PersistenceException("save grades to", gradesFile.toString(), e);
        }
    }

    // ── Load ──────────────────────────────────────────────────────────────────

    public Map<String, Student> load() {
        Map<String, Student> students = new LinkedHashMap<>();
        if (!Files.exists(studentsFile)) return students;

        // Load students
        try (BufferedReader br = Files.newBufferedReader(studentsFile, StandardCharsets.UTF_8)) {
            String line;
            boolean firstLine = true;
            while ((line = br.readLine()) != null) {
                if (firstLine) { firstLine = false; continue; } // skip header
                String[] parts = line.split(",", -1);
                if (parts.length < 3) continue;
                Student s = new Student(unescape(parts[0]), unescape(parts[1]), unescape(parts[2]));
                students.put(s.getId(), s);
            }
        } catch (IOException e) {
            throw new PersistenceException("load students from", studentsFile.toString(), e);
        }

        // Load grades
        if (!Files.exists(gradesFile)) return students;
        try (BufferedReader br = Files.newBufferedReader(gradesFile, StandardCharsets.UTF_8)) {
            String line;
            boolean firstLine = true;
            while ((line = br.readLine()) != null) {
                if (firstLine) { firstLine = false; continue; }
                String[] parts = line.split(",", -1);
                if (parts.length < 4) continue;
                String studentId = unescape(parts[0]);
                Student s = students.get(studentId);
                if (s != null) {
                    Grade g = new Grade(unescape(parts[1]),
                                       Double.parseDouble(parts[2]),
                                       LocalDate.parse(parts[3]));
                    s.addGrade(g);
                }
            }
        } catch (IOException e) {
            throw new PersistenceException("load grades from", gradesFile.toString(), e);
        }

        return students;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void ensureParentDirs() {
        try {
            Files.createDirectories(studentsFile.getParent());
        } catch (IOException e) {
            throw new PersistenceException("create directories for", studentsFile.getParent().toString(), e);
        }
    }

    /** Simple CSV escaping: wrap in quotes if value contains comma or quote */
    private static String escape(String value) {
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private static String unescape(String value) {
        if (value.startsWith("\"") && value.endsWith("\"")) {
            return value.substring(1, value.length() - 1).replace("\"\"", "\"");
        }
        return value;
    }

    public Path getStudentsFile() { return studentsFile; }
    public Path getGradesFile()   { return gradesFile; }
}
