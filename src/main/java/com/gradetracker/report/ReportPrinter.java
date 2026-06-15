package com.gradetracker.report;

import com.gradetracker.model.Grade;
import com.gradetracker.model.Student;
import com.gradetracker.service.StudentService;

import java.util.List;
import java.util.Map;

/**
 * Pretty-prints reports to stdout.
 */
public class ReportPrinter {

    private static final String LINE  = "─".repeat(62);
    private static final String DLINE = "═".repeat(62);

    private final StudentService service;

    public ReportPrinter(StudentService service) {
        this.service = service;
    }

    // ── All Students ──────────────────────────────────────────────

    public void printAllStudents() {
        List<Student> students = service.getAllStudents();
        header("ALL STUDENTS (" + students.size() + ")");
        if (students.isEmpty()) {
            System.out.println("  No students enrolled.");
        } else {
            System.out.printf("  %-10s %-22s %-28s %6s %4s%n",
                              "ID", "Name", "Email", "Avg", "Grade");
            System.out.println("  " + LINE);
            for (Student s : students) {
                System.out.printf("  %-10s %-22s %-28s %6.2f  %s%n",
                                  s.getId(), s.getName(), s.getEmail(),
                                  s.getAverage(), s.getLetterGrade());
            }
        }
        footer();
    }

    // ── Student Detail ────────────────────────────────────────────

    public void printStudentDetail(Student s) {
        header("STUDENT PROFILE");
        System.out.printf("  ID     : %s%n", s.getId());
        System.out.printf("  Name   : %s%n", s.getName());
        System.out.printf("  Email  : %s%n", s.getEmail());
        System.out.printf("  Average: %.2f  (%s)%n", s.getAverage(), s.getLetterGrade());
        System.out.println();
        System.out.printf("  %-20s %8s  %-12s%n", "Subject", "Score", "Date");
        System.out.println("  " + "─".repeat(44));
        if (s.getGrades().isEmpty()) {
            System.out.println("  No grades recorded.");
        } else {
            for (Grade g : s.getGrades()) {
                System.out.printf("  %-20s %8.1f  %-12s%n",
                                  g.getSubject(), g.getScore(), g.getDate());
            }
        }
        footer();
    }

    // ── Class Summary ─────────────────────────────────────────────

    public void printClassSummary() {
        header("CLASS SUMMARY");
        System.out.printf("  Total Students : %d%n", service.count());
        System.out.printf("  Class Average  : %.2f%n", service.getClassAverage());

        System.out.println();
        System.out.println("  Grade Distribution:");
        Map<String, Long> dist = service.getGradeDistribution();
        for (String letter : new String[]{"A","B","C","D","F"}) {
            long count = dist.getOrDefault(letter, 0L);
            System.out.printf("    %s : %s (%d)%n", letter, bar(count, 20), count);
        }

        System.out.println();
        System.out.println("  Subject Averages:");
        Map<String, Double> subjectAvg = service.getSubjectAverages();
        if (subjectAvg.isEmpty()) {
            System.out.println("    No grade data yet.");
        } else {
            subjectAvg.entrySet().stream()
                      .sorted(Map.Entry.<String,Double>comparingByValue().reversed())
                      .forEach(e -> System.out.printf("    %-22s : %5.2f%n", e.getKey(), e.getValue()));
        }
        footer();
    }

    // ── Top Students ──────────────────────────────────────────────

    public void printTopStudents(double threshold) {
        List<Student> top = service.getTopStudents(threshold);
        header("TOP STUDENTS (avg ≥ " + threshold + ")");
        if (top.isEmpty()) {
            System.out.println("  No students meet this threshold.");
        } else {
            top.forEach(s -> System.out.printf("  %-10s %-22s  avg: %.2f (%s)%n",
                                                s.getId(), s.getName(),
                                                s.getAverage(), s.getLetterGrade()));
        }
        footer();
    }

    // ── At-Risk Students ──────────────────────────────────────────

    public void printAtRiskStudents(double threshold) {
        List<Student> risk = service.getAtRiskStudents(threshold);
        header("AT-RISK STUDENTS (avg < " + threshold + ")");
        if (risk.isEmpty()) {
            System.out.println("  No at-risk students — great news!");
        } else {
            risk.forEach(s -> System.out.printf("  %-10s %-22s  avg: %.2f (%s)%n",
                                                 s.getId(), s.getName(),
                                                 s.getAverage(), s.getLetterGrade()));
        }
        footer();
    }

    // ── Helpers ───────────────────────────────────────────────────

    private static void header(String title) {
        System.out.println();
        System.out.println("  ╔══ " + title + " " + "═".repeat(Math.max(0, 54 - title.length())) + "╗");
    }
    private static void footer() {
        System.out.println("  ╚" + "═".repeat(60) + "╝");
    }
    private static String bar(long value, int maxWidth) {
        int filled = (int) Math.min(value * 2, maxWidth);
        return "█".repeat(filled) + "░".repeat(maxWidth - filled);
    }
}
