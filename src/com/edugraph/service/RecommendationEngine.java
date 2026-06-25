package com.edugraph.service;

import com.edugraph.model.Course;
import com.edugraph.model.Student;
import com.edugraph.database.CourseDatabase;
import com.edugraph.util.ConsoleUtils;

import java.util.*;

/**
 * AI-style course recommendation engine.
 * Scores courses based on student profile, interests, CGPA,
 * attendance, assessment score, and completed prerequisites.
 */
public class RecommendationEngine {

    private final CourseDatabase courseDB;

    public RecommendationEngine(CourseDatabase courseDB) {
        this.courseDB = courseDB;
    }

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Analyses the student profile and returns the top-N recommended courses
     * with explanation metadata.
     */
    public List<Recommendation> recommend(Student student, int topN) {
        printAnalysis(student);

        List<Course> candidates = courseDB.getAllCourses();
        List<Recommendation> results = new ArrayList<>();

        for (Course c : candidates) {
            if (student.getCompletedCourses().contains(c.getCourseId())) continue;
            if (!prerequisitesMet(c, student)) continue;

            double score    = computeScore(c, student);
            String reason   = buildReason(c, student, score);
            String confLevel = confidenceLevel(score);
            results.add(new Recommendation(c, score, reason, confLevel));
        }

        results.sort((a, b) -> Double.compare(b.score, a.score));
        return results.subList(0, Math.min(topN, results.size()));
    }

    // ── Analysis display ──────────────────────────────────────────────────────

    private void printAnalysis(Student student) {
        System.out.println();
        System.out.println(ConsoleUtils.CYAN + "  Analyzing Student Profile..." + ConsoleUtils.RESET);
        ConsoleUtils.sleep(300);

        printCheck("Assessment Score : " + student.getAssessmentScore() + "/100");
        ConsoleUtils.sleep(200);
        printCheck("CGPA             : " + String.format("%.2f", student.getCgpa()));
        ConsoleUtils.sleep(200);
        printCheck("Attendance       : " + String.format("%.1f", student.getAttendance()) + "%");
        ConsoleUtils.sleep(200);
        printCheck("Completed Courses: " + student.getCompletedCourses().size());
        ConsoleUtils.sleep(200);
        printCheck("Student Interest : " + (student.getInterests().isEmpty()
                ? "Not specified" : String.join(", ", student.getInterests())));
        ConsoleUtils.sleep(200);

        double profileScore = computeProfileScore(student);
        System.out.println();
        System.out.printf("  %sRecommendation Score : %.0f%%%s%n",
                ConsoleUtils.GREEN, profileScore, ConsoleUtils.RESET);
        System.out.println();
        System.out.println("  Checking Prerequisites...");
        ConsoleUtils.sleep(400);
    }

    private void printCheck(String label) {
        System.out.println(ConsoleUtils.GREEN + "  ✔ " + ConsoleUtils.RESET + label);
    }

    // ── Score computation ─────────────────────────────────────────────────────

    /** Composite profile score (0-100). */
    public double computeProfileScore(Student s) {
        double cgpaScore       = (s.getCgpa() / 10.0) * 30;
        double attendanceScore = (s.getAttendance() / 100.0) * 20;
        double assessScore     = (s.getAssessmentScore() / 100.0) * 30;
        double progressScore   = (s.getLearningProgress() / 100.0) * 20;
        return Math.min(100, cgpaScore + attendanceScore + assessScore + progressScore);
    }

    /** Individual course score for a student (0-100). */
    private double computeScore(Course course, Student student) {
        double score = 0;

        // Interest match (40%)
        double interestBonus = 0;
        for (String tag : course.getTags()) {
            for (String interest : student.getInterests()) {
                if (tag.toLowerCase().contains(interest.toLowerCase()) ||
                    interest.toLowerCase().contains(tag.toLowerCase())) {
                    interestBonus = 40;
                    break;
                }
            }
        }
        score += interestBonus;

        // CGPA weight (25%) — favour courses matched to level
        double cgpaNorm = student.getCgpa() / 10.0;
        double diffNorm = course.getDifficulty() / 5.0;
        double match    = 1.0 - Math.abs(cgpaNorm - diffNorm);
        score += match * 25;

        // Assessment bonus (15%)
        score += (student.getAssessmentScore() / 100.0) * 15;

        // Attendance bonus (10%)
        score += (student.getAttendance() / 100.0) * 10;

        // Semester match (10%)
        int semDiff = Math.abs(student.getSemester() - course.getSemester());
        score += Math.max(0, 10 - semDiff * 2);

        return Math.min(100, score);
    }

    /** Checks all prerequisites are in student's completed courses. */
    private boolean prerequisitesMet(Course course, Student student) {
        List<String> completed = student.getCompletedCourses();
        for (String prereq : course.getPrerequisites()) {
            if (!completed.contains(prereq)) return false;
        }
        return true;
    }

    private String buildReason(Course c, Student s, double score) {
        StringBuilder sb = new StringBuilder();
        if (!c.getPrerequisites().isEmpty()) sb.append("Prerequisites met. ");
        for (String tag : c.getTags()) {
            for (String interest : s.getInterests()) {
                if (tag.toLowerCase().contains(interest.toLowerCase())) {
                    sb.append("Matches your interest in '").append(interest).append("'. ");
                    break;
                }
            }
        }
        if (s.getCgpa() >= 8.0 && c.getDifficulty() >= 3.5) sb.append("Suitable for high achiever. ");
        if (c.getEnrollmentCount() > 90) sb.append("Popular course. ");
        if (sb.length() == 0) sb.append("Recommended based on your academic profile.");
        return sb.toString().trim();
    }

    private String confidenceLevel(double score) {
        if (score >= 80) return "High";
        if (score >= 55) return "Medium";
        return "Low";
    }

    // ── Inner class ───────────────────────────────────────────────────────────

    public static class Recommendation {
        public final Course course;
        public final double score;
        public final String reason;
        public final String confidenceLevel;

        Recommendation(Course course, double score, String reason, String confidenceLevel) {
            this.course          = course;
            this.score           = score;
            this.reason          = reason;
            this.confidenceLevel = confidenceLevel;
        }
    }
}
