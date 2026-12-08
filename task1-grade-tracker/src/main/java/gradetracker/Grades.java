package gradetracker;

/**
 * Converts numeric scores to letter grades.
 */
public final class Grades {

    private Grades() {
    }

    /** Letter grade for a score: A (90+), B (80+), C (70+), D (60+) or F. */
    public static String letterFor(double score) {
        if (score >= 90) return "A";
        if (score >= 80) return "B";
        if (score >= 70) return "C";
        if (score >= 60) return "D";
        return "F";
    }
}
