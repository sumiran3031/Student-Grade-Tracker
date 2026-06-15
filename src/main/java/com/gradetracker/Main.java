package com.gradetracker;

import com.gradetracker.exception.*;
import com.gradetracker.model.Student;
import com.gradetracker.report.ReportPrinter;
import com.gradetracker.service.StudentService;
import com.gradetracker.util.FileStorage;

import java.util.List;
import java.util.Scanner;

/**
 * Entry point: interactive console menu for the Student Grade Tracker.
 */
public class Main {

    private static StudentService  service;
    private static ReportPrinter   printer;
    private static final Scanner   sc = new Scanner(System.in);

    public static void main(String[] args) {
        String dataDir = args.length > 0 ? args[0] : "data";
        FileStorage storage = new FileStorage(dataDir);
        service = new StudentService(storage);
        printer = new ReportPrinter(service);

        banner();
        System.out.printf("  Data directory : %s%n", dataDir);
        System.out.printf("  Loaded %d student(s) from disk.%n", service.count());

        boolean running = true;
        while (running) {
            printMenu();
            String choice = prompt("Enter choice").trim();
            try {
                running = dispatch(choice);
            } catch (StudentNotFoundException | DuplicateStudentException
                   | InvalidGradeException | IllegalArgumentException e) {
                System.out.println("\n  [!] " + e.getMessage());
            } catch (PersistenceException e) {
                System.out.println("\n  [!] Persistence error: " + e.getMessage());
            }
        }

        System.out.println("\n  Goodbye! All data saved.\n");
    }

    // ── Menu ──────────────────────────────────────────────────────

    private static void printMenu() {
        System.out.println();
        System.out.println("  ┌─────────────────────────────────────┐");
        System.out.println("  │        STUDENT GRADE TRACKER        │");
        System.out.println("  ├──── Students ───────────────────────┤");
        System.out.println("  │  1) Add student                     │");
        System.out.println("  │  2) View student                    │");
        System.out.println("  │  3) Update student                  │");
        System.out.println("  │  4) Delete student                  │");
        System.out.println("  │  5) List all students               │");
        System.out.println("  │  6) Search by name                  │");
        System.out.println("  ├──── Grades ─────────────────────────┤");
        System.out.println("  │  7) Add grade                       │");
        System.out.println("  │  8) Update grade                    │");
        System.out.println("  │  9) Remove grade                    │");
        System.out.println("  ├──── Reports ────────────────────────┤");
        System.out.println("  │  10) Class summary                  │");
        System.out.println("  │  11) Top students (avg ≥ 80)        │");
        System.out.println("  │  12) At-risk students (avg < 60)    │");
        System.out.println("  │  13) Top-N leaderboard              │");
        System.out.println("  ├─────────────────────────────────────┤");
        System.out.println("  │  0) Exit                            │");
        System.out.println("  └─────────────────────────────────────┘");
    }

    private static boolean dispatch(String choice) {
        switch (choice) {
            case "1"  -> handleAddStudent();
            case "2"  -> handleViewStudent();
            case "3"  -> handleUpdateStudent();
            case "4"  -> handleDeleteStudent();
            case "5"  -> printer.printAllStudents();
            case "6"  -> handleSearchByName();
            case "7"  -> handleAddGrade();
            case "8"  -> handleUpdateGrade();
            case "9"  -> handleRemoveGrade();
            case "10" -> printer.printClassSummary();
            case "11" -> printer.printTopStudents(80);
            case "12" -> printer.printAtRiskStudents(60);
            case "13" -> handleTopN();
            case "0"  -> { return false; }
            default   -> System.out.println("\n  [!] Unknown option: " + choice);
        }
        return true;
    }

    // ── Student handlers ──────────────────────────────────────────

    private static void handleAddStudent() {
        String id    = prompt("Student ID");
        String name  = prompt("Full name");
        String email = prompt("Email");
        Student s = service.addStudent(id, name, email);
        System.out.println("\n  ✓ Added: " + s);
    }

    private static void handleViewStudent() {
        String id = prompt("Student ID");
        printer.printStudentDetail(service.getStudent(id));
    }

    private static void handleUpdateStudent() {
        String id    = prompt("Student ID to update");
        String name  = prompt("New name  (Enter to skip)");
        String email = prompt("New email (Enter to skip)");
        Student s = service.updateStudent(id,
            name.isBlank()  ? null : name,
            email.isBlank() ? null : email);
        System.out.println("\n  ✓ Updated: " + s);
    }

    private static void handleDeleteStudent() {
        String id = prompt("Student ID to delete");
        boolean deleted = service.deleteStudent(id);
        System.out.println(deleted
            ? "\n  ✓ Student '" + id + "' deleted."
            : "\n  [!] Student '" + id + "' not found.");
    }

    private static void handleSearchByName() {
        String query = prompt("Search name (partial OK)");
        List<Student> results = service.searchByName(query);
        System.out.println("\n  Found " + results.size() + " result(s):");
        results.forEach(s -> System.out.printf("    %-10s %-22s avg: %.2f%n",
                                                s.getId(), s.getName(), s.getAverage()));
    }

    // ── Grade handlers ────────────────────────────────────────────

    private static void handleAddGrade() {
        String id      = prompt("Student ID");
        String subject = prompt("Subject");
        double score   = parseDouble(prompt("Score (0-100)"));
        service.addGrade(id, subject, score);
        System.out.println("\n  ✓ Grade added.");
    }

    private static void handleUpdateGrade() {
        String id       = prompt("Student ID");
        String subject  = prompt("Subject to update");
        double newScore = parseDouble(prompt("New score (0-100)"));
        service.updateGrade(id, subject, newScore);
        System.out.println("\n  ✓ Grade updated.");
    }

    private static void handleRemoveGrade() {
        String id      = prompt("Student ID");
        String subject = prompt("Subject to remove");
        service.removeGrade(id, subject);
        System.out.println("\n  ✓ Grade(s) for '" + subject + "' removed.");
    }

    private static void handleTopN() {
        int n = (int) parseDouble(prompt("Show top N students"));
        List<Student> top = service.getTopN(n);
        System.out.println("\n  Top " + n + " students:");
        int rank = 1;
        for (Student s : top) {
            System.out.printf("  %2d. %-10s %-22s  %.2f (%s)%n",
                              rank++, s.getId(), s.getName(),
                              s.getAverage(), s.getLetterGrade());
        }
    }

    // ── Utilities ─────────────────────────────────────────────────

    private static String prompt(String label) {
        System.out.print("  > " + label + ": ");
        return sc.nextLine();
    }

    private static double parseDouble(String s) {
        try { return Double.parseDouble(s.trim()); }
        catch (NumberFormatException e) {
            throw new IllegalArgumentException("Expected a number but got: '" + s + "'");
        }
    }

    private static void banner() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════╗");
        System.out.println("  ║       Student Grade Tracker  v1.0            ║");
        System.out.println("  ║  Pure Java · Collections · File I/O · OOP    ║");
        System.out.println("  ╚══════════════════════════════════════════════╝");
    }
}
