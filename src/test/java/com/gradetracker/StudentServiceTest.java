package com.gradetracker;

import com.gradetracker.exception.*;
import com.gradetracker.model.Grade;
import com.gradetracker.model.Student;
import com.gradetracker.service.StudentService;
import com.gradetracker.util.FileStorage;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Full JUnit 5 test suite for StudentService.
 * Uses @TempDir for isolated, side-effect-free file I/O tests.
 */
@DisplayName("StudentService Tests")
class StudentServiceTest {

    @TempDir
    Path tempDir;

    private StudentService service;

    @BeforeEach
    void setUp() {
        FileStorage storage = new FileStorage(tempDir.toString());
        service = new StudentService(storage);
    }

    // ══════════════════════════════════════════════════════════════
    //  STUDENT CRUD
    // ══════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("Add Student")
    class AddStudentTests {

        @Test
        @DisplayName("should add a valid student")
        void addValidStudent() {
            Student s = service.addStudent("S001", "Alice Smith", "alice@uni.edu");
            assertNotNull(s);
            assertEquals("S001",            s.getId());
            assertEquals("Alice Smith",     s.getName());
            assertEquals("alice@uni.edu",   s.getEmail());
            assertEquals(1, service.count());
        }

        @Test
        @DisplayName("should throw DuplicateStudentException on duplicate ID")
        void addDuplicateId() {
            service.addStudent("S001", "Alice", "a@b.com");
            DuplicateStudentException ex = assertThrows(
                DuplicateStudentException.class,
                () -> service.addStudent("S001", "Bob", "b@b.com")
            );
            assertTrue(ex.getMessage().contains("S001"));
        }

        @Test
        @DisplayName("should throw IllegalArgumentException for blank name")
        void addBlankName() {
            assertThrows(IllegalArgumentException.class,
                () -> service.addStudent("S002", "  ", "x@x.com"));
        }

        @Test
        @DisplayName("should throw IllegalArgumentException for invalid email")
        void addInvalidEmail() {
            assertThrows(IllegalArgumentException.class,
                () -> service.addStudent("S003", "Bob", "notanemail"));
        }
    }

    @Nested
    @DisplayName("Get Student")
    class GetStudentTests {

        @Test
        @DisplayName("should return existing student")
        void getExistingStudent() {
            service.addStudent("S001", "Alice", "a@b.com");
            Student s = service.getStudent("S001");
            assertEquals("Alice", s.getName());
        }

        @Test
        @DisplayName("should throw StudentNotFoundException for unknown ID")
        void getMissingStudent() {
            StudentNotFoundException ex = assertThrows(
                StudentNotFoundException.class,
                () -> service.getStudent("GHOST")
            );
            assertTrue(ex.getMessage().contains("GHOST"));
        }
    }

    @Nested
    @DisplayName("Update Student")
    class UpdateStudentTests {

        @Test
        @DisplayName("should update name only")
        void updateNameOnly() {
            service.addStudent("S001", "Alice", "a@b.com");
            Student updated = service.updateStudent("S001", "Alice Wonder", null);
            assertEquals("Alice Wonder", updated.getName());
            assertEquals("a@b.com",      updated.getEmail());
        }

        @Test
        @DisplayName("should update email only")
        void updateEmailOnly() {
            service.addStudent("S001", "Alice", "old@b.com");
            Student updated = service.updateStudent("S001", null, "new@b.com");
            assertEquals("Alice",       updated.getName());
            assertEquals("new@b.com",   updated.getEmail());
        }

        @Test
        @DisplayName("should throw StudentNotFoundException on unknown ID")
        void updateMissingStudent() {
            assertThrows(StudentNotFoundException.class,
                () -> service.updateStudent("GHOST", "X", null));
        }
    }

    @Nested
    @DisplayName("Delete Student")
    class DeleteStudentTests {

        @Test
        @DisplayName("should delete existing student and return true")
        void deleteExistingStudent() {
            service.addStudent("S001", "Alice", "a@b.com");
            assertTrue(service.deleteStudent("S001"));
            assertEquals(0, service.count());
        }

        @Test
        @DisplayName("should return false for non-existent student")
        void deleteNonExistentStudent() {
            assertFalse(service.deleteStudent("GHOST"));
        }
    }

    // ══════════════════════════════════════════════════════════════
    //  GRADE CRUD
    // ══════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("Grade Operations")
    class GradeTests {

        @BeforeEach
        void addTestStudent() {
            service.addStudent("S001", "Alice", "a@b.com");
        }

        @Test
        @DisplayName("should add a grade successfully")
        void addGrade() {
            service.addGrade("S001", "Math", 92.5);
            Student s = service.getStudent("S001");
            assertEquals(1, s.getGrades().size());
            assertEquals(92.5, s.getGrades().get(0).getScore());
        }

        @Test
        @DisplayName("should update the most recent grade for a subject")
        void updateGrade() {
            service.addGrade("S001", "Math", 70.0);
            service.updateGrade("S001", "Math", 85.0);
            assertEquals(85.0, service.getStudent("S001").getGrades().get(0).getScore());
        }

        @Test
        @DisplayName("should remove all grades for a subject")
        void removeGrade() {
            service.addGrade("S001", "Math", 80.0);
            service.addGrade("S001", "Science", 75.0);
            service.removeGrade("S001", "Math");
            List<Grade> grades = service.getStudent("S001").getGrades();
            assertEquals(1, grades.size());
            assertEquals("Science", grades.get(0).getSubject());
        }

        @Test
        @DisplayName("should throw InvalidGradeException when removing absent subject")
        void removeAbsentGrade() {
            assertThrows(InvalidGradeException.class,
                () -> service.removeGrade("S001", "Philosophy"));
        }

        @Test
        @DisplayName("should throw IllegalArgumentException for score > 100")
        void addInvalidScore() {
            assertThrows(IllegalArgumentException.class,
                () -> service.addGrade("S001", "Math", 105.0));
        }

        @Test
        @DisplayName("should throw IllegalArgumentException for negative score")
        void addNegativeScore() {
            assertThrows(IllegalArgumentException.class,
                () -> service.addGrade("S001", "Math", -5.0));
        }
    }

    // ══════════════════════════════════════════════════════════════
    //  AVERAGES & LETTER GRADES
    // ══════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("Average and Letter Grade")
    class AverageTests {

        @Test
        @DisplayName("average should be 0.0 with no grades")
        void averageWithNoGrades() {
            service.addStudent("S001", "Alice", "a@b.com");
            assertEquals(0.0, service.getStudent("S001").getAverage());
        }

        @Test
        @DisplayName("average should be correct across multiple grades")
        void averageMultipleGrades() {
            service.addStudent("S001", "Alice", "a@b.com");
            service.addGrade("S001", "Math", 80.0);
            service.addGrade("S001", "Science", 90.0);
            service.addGrade("S001", "English", 70.0);
            assertEquals(80.0, service.getStudent("S001").getAverage(), 0.001);
        }

        @Test
        @DisplayName("letter grade boundaries should be correct")
        void letterGradeBoundaries() {
            service.addStudent("A", "A-student", "a@x.com");
            service.addGrade("A", "X", 95); assertEquals("A", service.getStudent("A").getLetterGrade());

            service.addStudent("B", "B-student", "b@x.com");
            service.addGrade("B", "X", 85); assertEquals("B", service.getStudent("B").getLetterGrade());

            service.addStudent("C", "C-student", "c@x.com");
            service.addGrade("C", "X", 75); assertEquals("C", service.getStudent("C").getLetterGrade());

            service.addStudent("D", "D-student", "d@x.com");
            service.addGrade("D", "X", 65); assertEquals("D", service.getStudent("D").getLetterGrade());

            service.addStudent("F", "F-student", "f@x.com");
            service.addGrade("F", "X", 55); assertEquals("F", service.getStudent("F").getLetterGrade());
        }
    }

    // ══════════════════════════════════════════════════════════════
    //  STREAM-BASED QUERIES
    // ══════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("Stream Queries")
    class StreamQueryTests {

        @BeforeEach
        void seedData() {
            service.addStudent("S001", "Alice",   "a@x.com");
            service.addGrade("S001", "Math", 95);
            service.addGrade("S001", "Science", 90);

            service.addStudent("S002", "Bob",     "b@x.com");
            service.addGrade("S002", "Math", 55);
            service.addGrade("S002", "Science", 50);

            service.addStudent("S003", "Charlie", "c@x.com");
            service.addGrade("S003", "Math", 75);
            service.addGrade("S003", "Science", 80);
        }

        @Test
        @DisplayName("getTopStudents should return students above threshold")
        void topStudents() {
            List<Student> top = service.getTopStudents(80.0);
            assertEquals(2, top.size());
            assertEquals("S001", top.get(0).getId()); // highest avg first
        }

        @Test
        @DisplayName("getAtRiskStudents should return students below threshold")
        void atRiskStudents() {
            List<Student> risk = service.getAtRiskStudents(60.0);
            assertEquals(1, risk.size());
            assertEquals("S002", risk.get(0).getId());
        }

        @Test
        @DisplayName("getClassAverage should compute correctly")
        void classAverage() {
            // Alice: 92.5, Bob: 52.5, Charlie: 77.5 → avg = 74.1667
            assertEquals(74.1667, service.getClassAverage(), 0.01);
        }

        @Test
        @DisplayName("getSubjectAverages should return per-subject averages")
        void subjectAverages() {
            Map<String, Double> avgs = service.getSubjectAverages();
            // Math: (95+55+75)/3 = 75.0,  Science: (90+50+80)/3 = 73.333
            assertEquals(75.0, avgs.get("Math"),    0.01);
            assertEquals(73.33, avgs.get("Science"), 0.01);
        }

        @Test
        @DisplayName("searchByName should find partial matches case-insensitively")
        void searchByName() {
            List<Student> results = service.searchByName("ali");
            assertEquals(1, results.size());
            assertEquals("Alice", results.get(0).getName());
        }

        @Test
        @DisplayName("getTopN should return correct count sorted by average")
        void topN() {
            List<Student> top2 = service.getTopN(2);
            assertEquals(2, top2.size());
            assertTrue(top2.get(0).getAverage() >= top2.get(1).getAverage());
        }

        @Test
        @DisplayName("getGradeDistribution should count letters correctly")
        void gradeDistribution() {
            Map<String, Long> dist = service.getGradeDistribution();
            assertEquals(1L, dist.getOrDefault("A", 0L)); // Alice
            assertEquals(1L, dist.getOrDefault("F", 0L)); // Bob
            assertEquals(1L, dist.getOrDefault("C", 0L)); // Charlie
        }
    }

    // ══════════════════════════════════════════════════════════════
    //  FILE PERSISTENCE
    // ══════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("File Persistence")
    class PersistenceTests {

        @Test
        @DisplayName("data should survive a full save-and-reload cycle")
        void saveAndReload() {
            service.addStudent("S001", "Alice", "alice@uni.edu");
            service.addGrade("S001", "Math", 88.0);

            // Create a NEW service instance pointing at the same directory → reload from disk
            FileStorage storage2 = new FileStorage(tempDir.toString());
            StudentService service2 = new StudentService(storage2);

            assertEquals(1, service2.count());
            Student loaded = service2.getStudent("S001");
            assertEquals("Alice",          loaded.getName());
            assertEquals("alice@uni.edu",  loaded.getEmail());
            assertEquals(1,                loaded.getGrades().size());
            assertEquals(88.0,             loaded.getGrades().get(0).getScore(), 0.001);
        }

        @Test
        @DisplayName("deletion should persist across reload")
        void deletionPersists() {
            service.addStudent("S001", "Alice", "a@b.com");
            service.addStudent("S002", "Bob",   "b@b.com");
            service.deleteStudent("S001");

            FileStorage storage2 = new FileStorage(tempDir.toString());
            StudentService service2 = new StudentService(storage2);

            assertEquals(1, service2.count());
            assertThrows(StudentNotFoundException.class, () -> service2.getStudent("S001"));
        }

        @Test
        @DisplayName("empty store should start fresh when no files exist")
        void emptyStoreFreshStart() {
            assertEquals(0, service.count());
        }
    }
}
