# 📚 Student Grade Tracker

> A console-based student grade management system built in pure Java — demonstrating OOP, Collections, File I/O, Streams, custom exceptions, and JUnit 5 unit tests.

---

## 🗂️ Table of Contents
- [What It Does](#what-it-does)
- [Features](#features)
- [Project Structure](#project-structure)
- [Tech Stack](#tech-stack)
- [How to Run](#how-to-run)
- [Running Tests](#running-tests)
- [Screenshots](#screenshots)
- [Design Decisions](#design-decisions)

---

## What It Does

A fully interactive CLI application that lets you **add, update, delete, and report on students and their grades** — with automatic CSV persistence so all data survives between sessions.

---

## Features

| Feature | Implementation |
|---|---|
| Student CRUD | `StudentService` backed by `LinkedHashMap<String, Student>` |
| Grade CRUD per student | `List<Grade>` inside each `Student` |
| File persistence | CSV via `FileStorage` (save on every write) |
| Custom exceptions | `DuplicateStudentException`, `StudentNotFoundException`, `InvalidGradeException`, `PersistenceException` |
| Stream reporting | Top students, at-risk students, subject averages, grade distribution, leaderboard |
| Name search | Case-insensitive partial match via `Stream.filter` |
| Unit tests | 25 tests across 6 nested test classes with JUnit 5 + `@TempDir` |

---

## Project Structure

```
StudentGradeTracker/
├── pom.xml
├── data/                          ← auto-created on first run
│   ├── students.csv
│   └── grades.csv
└── src/
    ├── main/java/com/gradetracker/
    │   ├── Main.java                   ← CLI entry point
    │   ├── model/
    │   │   ├── Student.java            ← Entity with grade helpers
    │   │   └── Grade.java              ← Score + subject + date
    │   ├── service/
    │   │   └── StudentService.java     ← All CRUD + stream queries
    │   ├── util/
    │   │   └── FileStorage.java        ← CSV save / load
    │   ├── report/
    │   │   └── ReportPrinter.java      ← Formatted console output
    │   └── exception/
    │       ├── DuplicateStudentException.java
    │       ├── StudentNotFoundException.java
    │       ├── InvalidGradeException.java
    │       └── PersistenceException.java
    └── test/java/com/gradetracker/
        └── StudentServiceTest.java     ← 25 JUnit 5 tests
```

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Build tool | Apache Maven 3.x |
| Collections | `LinkedHashMap`, `ArrayList`, `List`, `Map` |
| Persistence | Java NIO (`Files`, `Paths`, `BufferedReader/Writer`) — CSV format |
| Functional | Java Streams API (`filter`, `map`, `collect`, `groupingBy`, `averagingDouble`) |
| Exceptions | Custom unchecked `RuntimeException` subclasses |
| Testing | JUnit 5 (Jupiter) · `@TempDir` for isolated I/O tests |
| JDK | OpenJDK 17+ |

---

## How to Run

### Prerequisites
- Java 17+ installed (`java -version`)
- Maven 3.6+ installed (`mvn -version`)

### 1. Clone the repository
```bash
git clone https://github.com/your-username/StudentGradeTracker.git
cd StudentGradeTracker
```

### 2. Build the project
```bash
mvn clean package -DskipTests
```

### 3. Run the application
```bash
java -jar target/grade-tracker-jar-with-dependencies.jar
```

Or, specify a custom data directory:
```bash
java -jar target/grade-tracker-jar-with-dependencies.jar /path/to/data
```

### 4. Optional: run directly with Maven
```bash
mvn compile exec:java -Dexec.mainClass=com.gradetracker.Main
```

---

## Running Tests

```bash
mvn test
```

Expected output:
```
[INFO] Tests run: 25, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

### Test coverage

| Test class | Tests | What's covered |
|---|---|---|
| `AddStudentTests` | 4 | valid add, duplicate ID, blank name, bad email |
| `GetStudentTests` | 2 | found, not found |
| `UpdateStudentTests` | 3 | name-only, email-only, missing student |
| `DeleteStudentTests` | 2 | delete existing, delete non-existent |
| `GradeTests` | 6 | add, update, remove, invalid subject, score out of range |
| `AverageTests` | 2 | no-grade baseline, multi-grade average, letter boundaries |
| `StreamQueryTests` | 7 | top students, at-risk, class avg, subject avgs, search, topN, distribution |
| `PersistenceTests` | 3 | full save/reload cycle, deletion persists, fresh start |

---

## Screenshots
### Main Menu
![Main Menu](screenshots/main-menu.png)

### Add Student
![Add Student](screenshots/add-student.png)

### Student Profile
![Student Profile](screenshots/student-profile.png)

### Class Report
![Class Report](screenshots/class-report.png)
---

## Design Decisions

**Why CSV over serialization?**  
CSV files are human-readable and editable — a developer can inspect or seed `data/students.csv` directly without tooling.

**Why `LinkedHashMap` for the store?**  
Preserves insertion order for stable "list all" output while giving O(1) lookup by student ID.

**Why unchecked exceptions?**  
All custom exceptions extend `RuntimeException` so the service layer stays clean — callers in `Main` catch exactly what they care about in one `try/catch` block.

**Why save-on-every-write?**  
Keeps the in-memory state and disk state always in sync. With a small dataset this is fine; a production version would batch writes or use a transaction log.

---

## License

MIT — free to use, modify, and distribute.
