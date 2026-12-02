# Task 1: Student Grade Tracker

A console application to input and manage student grades.

## Features
- Add, rename, search and remove students
- Add multiple scores per student (0-100), edit or delete individual scores
- Per-student average, highest and lowest score, plus letter grade (A-F)
- Class statistics: class average, highest and lowest score (and who earned them), top student
- Summary report of all students, ranked by average
- Input validation: non-numeric or out-of-range values are rejected with a message
- Sample data option for a quick demo

## Run
From the repository root:
```bash
mvn package
java -jar task1-grade-tracker/target/task1-grade-tracker-1.0-SNAPSHOT.jar
```

## Design
| Class | Responsibility |
|---|---|
| `Student` | Name, id and an `ArrayList<Double>` of scores; average / highest / lowest |
| `GradeManager` | Stores students in an `ArrayList`; class-wide statistics and ranking |
| `ReportPrinter` | Formats the summary report, class statistics and student details |
| `ConsoleApp` | Menu loop and input handling using `Scanner` |
| `Grades` | Converts a score to a letter grade |
| `Main` | Entry point |

## Sample report
```
=================== STUDENT SUMMARY REPORT ===================
ID   Name                 Scores  Average  Highest   Lowest  Grade
--------------------------------------------------------------
4    Isha Verma                4    95.75   100.00    91.00      A
1    Aarav Shah                4    88.50    95.00    79.00      B
5    Rohan Gupta               4    78.00    85.00    69.00      C
2    Diya Patel                4    73.75    80.00    68.00      C
3    Kabir Mehta               4    58.50    70.00    48.00      F
--------------------------------------------------------------
CLASS STATISTICS
  Students        : 5
  Scores recorded : 20
  Class average   : 78.90 (C)
  Highest score   : 100.00 by Isha Verma
  Lowest score    : 48.00 by Kabir Mehta
  Top student     : Isha Verma (avg 95.75)
  Needs support   : Kabir Mehta (avg 58.50)
```

## Tests
```bash
mvn -pl task1-grade-tracker test
```
