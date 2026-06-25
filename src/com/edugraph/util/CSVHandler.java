package com.edugraph.util;

import com.edugraph.model.Course;
import com.edugraph.model.Student;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * CSV Handler — Export and Import data as .csv files.
 * Supports:
 *   - Export all students to students_report.csv
 *   - Export all courses to courses_report.csv
 *   - Export top performers to top_performers.csv
 *   - Export assessment report to assessment_report.csv
 *   - Import students from a CSV file
 */
public class CSVHandler {

    // ── File paths ────────────────────────────────────────────────────────────
    public static final String STUDENTS_CSV        = "students_report.csv";
    public static final String COURSES_CSV         = "courses_report.csv";
    public static final String TOP_PERFORMERS_CSV  = "top_performers.csv";
    public static final String ASSESSMENT_CSV      = "assessment_report.csv";
    public static final String IMPORT_STUDENTS_CSV = "import_students.csv";

    // ── Export Students ───────────────────────────────────────────────────────

    /**
     * Exports all students to students_report.csv
     */
    public static void exportStudents(List<Student> students) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(STUDENTS_CSV))) {

            // Header row
            pw.println("Student ID,Name,Department,Semester,CGPA,Attendance (%)" +
                       ",Completed Credits,Assessment Score,Performance Level" +
                       ",Learning Progress (%),Placement Readiness,Completed Courses,Interests");

            // Data rows
            for (Student s : students) {
                pw.printf("%s,%s,%s,%d,%.2f,%.1f,%d,%d,%s,%.1f,%s,\"%s\",\"%s\"%n",
                        s.getStudentId(),
                        escapeCsv(s.getName()),
                        s.getDepartment(),
                        s.getSemester(),
                        s.getCgpa(),
                        s.getAttendance(),
                        s.getCompletedCredits(),
                        s.getAssessmentScore(),
                        s.getPerformanceLevel(),
                        s.getLearningProgress(),
                        escapeCsv(s.getPlacementReadiness()),
                        String.join("; ", s.getCompletedCourses()),
                        String.join("; ", s.getInterests()));
            }

            System.out.println(ConsoleUtils.GREEN + "  ✔ Exported " + students.size()
                    + " students to: " + STUDENTS_CSV + ConsoleUtils.RESET);

        } catch (IOException e) {
            System.err.println(ConsoleUtils.RED + "  ✖ Failed to export students: "
                    + e.getMessage() + ConsoleUtils.RESET);
        }
    }

    // ── Export Courses ────────────────────────────────────────────────────────

    /**
     * Exports all courses to courses_report.csv
     */
    public static void exportCourses(List<Course> courses) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(COURSES_CSV))) {

            pw.println("Course ID,Course Name,Department,Credits,Semester" +
                       ",Difficulty,Enrollment Count,Prerequisites,Tags");

            for (Course c : courses) {
                pw.printf("%s,%s,%s,%d,%d,%.1f,%d,\"%s\",\"%s\"%n",
                        c.getCourseId(),
                        escapeCsv(c.getCourseName()),
                        c.getDepartment(),
                        c.getCredits(),
                        c.getSemester(),
                        c.getDifficulty(),
                        c.getEnrollmentCount(),
                        String.join("; ", c.getPrerequisites()),
                        String.join("; ", c.getTags()));
            }

            System.out.println(ConsoleUtils.GREEN + "  ✔ Exported " + courses.size()
                    + " courses to: " + COURSES_CSV + ConsoleUtils.RESET);

        } catch (IOException e) {
            System.err.println(ConsoleUtils.RED + "  ✖ Failed to export courses: "
                    + e.getMessage() + ConsoleUtils.RESET);
        }
    }

    // ── Export Top Performers ─────────────────────────────────────────────────

    /**
     * Exports top-performing students sorted by CGPA.
     */
    public static void exportTopPerformers(List<Student> students) {
        // Sort descending by CGPA
        students.sort((a, b) -> Double.compare(b.getCgpa(), a.getCgpa()));

        try (PrintWriter pw = new PrintWriter(new FileWriter(TOP_PERFORMERS_CSV))) {

            pw.println("Rank,Student ID,Name,Department,CGPA,Attendance (%)" +
                       ",Assessment Score,Performance Level,Placement Readiness");

            int rank = 1;
            for (Student s : students) {
                pw.printf("%d,%s,%s,%s,%.2f,%.1f,%d,%s,%s%n",
                        rank++,
                        s.getStudentId(),
                        escapeCsv(s.getName()),
                        s.getDepartment(),
                        s.getCgpa(),
                        s.getAttendance(),
                        s.getAssessmentScore(),
                        s.getPerformanceLevel(),
                        escapeCsv(s.getPlacementReadiness()));
            }

            System.out.println(ConsoleUtils.GREEN + "  ✔ Exported top performers to: "
                    + TOP_PERFORMERS_CSV + ConsoleUtils.RESET);

        } catch (IOException e) {
            System.err.println(ConsoleUtils.RED + "  ✖ Failed to export top performers: "
                    + e.getMessage() + ConsoleUtils.RESET);
        }
    }

    // ── Export Assessment Report ──────────────────────────────────────────────

    /**
     * Exports assessment scores report.
     */
    public static void exportAssessmentReport(List<Student> students) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(ASSESSMENT_CSV))) {

            pw.println("Student ID,Name,Department,Semester,Assessment Score,Grade,CGPA,Status");

            for (Student s : students) {
                String grade  = getGrade(s.getAssessmentScore());
                String status = s.getAssessmentScore() >= 60 ? "Pass" : "Needs Improvement";
                pw.printf("%s,%s,%s,%d,%d,%s,%.2f,%s%n",
                        s.getStudentId(),
                        escapeCsv(s.getName()),
                        s.getDepartment(),
                        s.getSemester(),
                        s.getAssessmentScore(),
                        grade,
                        s.getCgpa(),
                        status);
            }

            System.out.println(ConsoleUtils.GREEN + "  ✔ Exported assessment report to: "
                    + ASSESSMENT_CSV + ConsoleUtils.RESET);

        } catch (IOException e) {
            System.err.println(ConsoleUtils.RED + "  ✖ Failed to export assessment: "
                    + e.getMessage() + ConsoleUtils.RESET);
        }
    }

    // ── Import Students from CSV ──────────────────────────────────────────────

    /**
     * Imports students from import_students.csv
     * Expected format (no header required, or skip header):
     *   StudentID,Name,Password,Department,Semester,CGPA,Attendance,Credits
     *
     * Returns list of imported Student objects.
     */
    public static List<Student> importStudentsFromCsv(String filePath) {
        List<Student> imported = new ArrayList<>();
        File file = new File(filePath);

        if (!file.exists()) {
            System.out.println(ConsoleUtils.RED + "  ✖ File not found: " + filePath
                    + ConsoleUtils.RESET);
            return imported;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNum = 0;

            while ((line = br.readLine()) != null) {
                lineNum++;
                line = line.trim();
                if (line.isEmpty()) continue;

                // Skip header row
                if (lineNum == 1 && line.toLowerCase().startsWith("student")) continue;

                String[] parts = line.split(",", -1);
                if (parts.length < 8) {
                    System.out.println(ConsoleUtils.YELLOW
                            + "  ⚠ Skipping invalid row " + lineNum + ConsoleUtils.RESET);
                    continue;
                }

                try {
                    Student s = new Student(
                            parts[0].trim(),                        // ID
                            parts[1].trim(),                        // Name
                            parts[2].trim(),                        // Password
                            parts[3].trim().toUpperCase(),          // Department
                            Integer.parseInt(parts[4].trim()),      // Semester
                            Double.parseDouble(parts[5].trim()),    // CGPA
                            Double.parseDouble(parts[6].trim()),    // Attendance
                            Integer.parseInt(parts[7].trim())       // Credits
                    );
                    imported.add(s);
                } catch (NumberFormatException e) {
                    System.out.println(ConsoleUtils.YELLOW
                            + "  ⚠ Skipping row " + lineNum + " (invalid number format)"
                            + ConsoleUtils.RESET);
                }
            }

            System.out.println(ConsoleUtils.GREEN + "  ✔ Imported " + imported.size()
                    + " students from: " + filePath + ConsoleUtils.RESET);

        } catch (IOException e) {
            System.err.println(ConsoleUtils.RED + "  ✖ Failed to import CSV: "
                    + e.getMessage() + ConsoleUtils.RESET);
        }

        return imported;
    }

    // ── Generate Sample Import Template ──────────────────────────────────────

    /**
     * Creates a blank import_students.csv template with sample data.
     */
    public static void generateImportTemplate() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(IMPORT_STUDENTS_CSV))) {
            pw.println("StudentID,Name,Password,Department,Semester,CGPA,Attendance,Credits");
            pw.println("STU010,John Smith,pass123,CS,3,7.8,88,45");
            pw.println("STU011,Jane Doe,pass456,EC,2,8.2,92,30");
            pw.println("STU012,Bob Kumar,pass789,MATH,5,6.5,78,75");
            pw.println("STU013,Sara Ali,pass321,CS,4,9.1,95,60");

            System.out.println(ConsoleUtils.GREEN
                    + "  ✔ Template created: " + IMPORT_STUDENTS_CSV + ConsoleUtils.RESET);
            System.out.println(ConsoleUtils.CYAN
                    + "  ℹ Edit the file and use 'Import Students from CSV' to load them."
                    + ConsoleUtils.RESET);

        } catch (IOException e) {
            System.err.println(ConsoleUtils.RED + "  ✖ Failed to create template: "
                    + e.getMessage() + ConsoleUtils.RESET);
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /** Escapes commas and quotes in CSV values. */
    private static String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    /** Converts assessment score to letter grade. */
    private static String getGrade(int score) {
        if (score >= 90) return "A+";
        if (score >= 80) return "A";
        if (score >= 70) return "B";
        if (score >= 60) return "C";
        if (score >= 40) return "D";
        return "F";
    }
}
