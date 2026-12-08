package gradetracker;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class ConsoleAppTest {

    private String run(GradeManager manager, String input) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        new ConsoleApp(manager, new Scanner(input), out).run();
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    void addsStudentWithScoresAndShowsReport() {
        GradeManager manager = new GradeManager();
        String input = String.join("\n",
                "1", "Asha", "y", "90", "abc", "150", "70", "",  // add student, 2 valid scores
                "8",                                              // summary report
                "0") + "\n";

        String output = run(manager, input);

        Student asha = manager.findById(1).orElseThrow();
        assertEquals(2, asha.getScoreCount());
        assertEquals(80.0, asha.average().getAsDouble(), 1e-9);
        assertTrue(output.contains("'abc' is not a number"));
        assertTrue(output.contains("Score must be between 0 and 100"));
        assertTrue(output.contains("STUDENT SUMMARY REPORT"));
        assertTrue(output.contains("Class average   : 80.00 (B)"));
        assertTrue(output.contains("Goodbye!"));
    }

    @Test
    void editsAndDeletesScores() {
        GradeManager manager = new GradeManager();
        Student s = manager.addStudent("Ravi");
        s.addScore(50);
        s.addScore(60);

        run(manager, String.join("\n",
                "3", "1", "1", "95",   // edit score 1 -> 95
                "3", "1", "2", "d",    // delete score 2
                "0") + "\n");

        assertEquals(1, s.getScoreCount());
        assertEquals(95.0, s.getScores().get(0));
    }

    @Test
    void showsScoresWithTwoDecimalsAndNoSupportLineForOneStudent() {
        GradeManager manager = new GradeManager();
        manager.addStudent("Ravi").addScore(50);

        String output = run(manager, "3\n1\n1\n55\n9\n0\n");

        assertTrue(output.contains("Score 1 updated to 55.00."));
        assertTrue(output.contains("Top student     : Ravi"));
        assertFalse(output.contains("Needs support"));
    }

    @Test
    void removesStudentAfterConfirmation() {
        GradeManager manager = new GradeManager();
        manager.addStudent("Meera");

        run(manager, "5\n1\ny\n0\n");

        assertTrue(manager.isEmpty());
    }

    @Test
    void handlesInvalidMenuInputAndEndOfInput() {
        String output = run(new GradeManager(), "hello\n42\n8\n");

        assertTrue(output.contains("Please enter a number from 0 to 10."));
        assertTrue(output.contains("No students yet."));
        assertTrue(output.contains("Goodbye!"));
    }

    @Test
    void loadsSampleData() {
        GradeManager manager = new GradeManager();
        String output = run(manager, "10\n9\n0\n");

        assertEquals(5, manager.getStudentCount());
        assertTrue(output.contains("Top student     : Isha Verma"));
    }
}
