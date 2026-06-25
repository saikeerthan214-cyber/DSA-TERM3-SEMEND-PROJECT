package com.edugraph.main;

import com.edugraph.database.CourseDatabase;
import com.edugraph.database.StudentDatabase;
import com.edugraph.model.Student;
import com.edugraph.service.*;
import com.edugraph.service.RecommendationEngine.Recommendation;
import com.edugraph.util.ConsoleUtils;
import com.edugraph.util.CSVHandler;

import java.util.*;

/**
 * Student Dashboard controller — handles all 15 student menu options.
 */
public class StudentDashboard {

    private final Student              student;
    private final StudentDatabase      studentDB;
    private final CourseDatabase       courseDB;
    private final AssessmentService    assessmentSvc;
    private final RecommendationEngine recEngine;
    private final CourseService        courseSvc;
    private final StudentService       studentSvc;
    private final LearningPathService  learningPathSvc;
    private final Scanner              scanner;

    public StudentDashboard(Student student, StudentDatabase studentDB,
                            CourseDatabase courseDB, Scanner scanner) {
        this.student         = student;
        this.studentDB       = studentDB;
        this.courseDB        = courseDB;
        this.scanner         = scanner;
        this.assessmentSvc   = new AssessmentService(studentDB);
        this.recEngine       = new RecommendationEngine(courseDB);
        this.courseSvc       = new CourseService(courseDB);
        this.studentSvc      = new StudentService(studentDB);
        this.learningPathSvc = new LearningPathService(courseDB);
    }

    // ── Entry Point ───────────────────────────────────────────────────────────

    public void show() {
        boolean running = true;
        while (running) {
            printDashboard();
            printMenu();
            int choice = readInt();
            System.out.println();
            switch (choice) {
                case 1:  takeAssessment();          break;
                case 2:  aiRecommendation();        break;
                case 3:  searchCourse();            break;
                case 4:  studentProfile();          break;
                case 5:  searchStudent();           break;
                case 6:  studentRanking();          break;
                case 7:  learningPath();            break;
                case 8:  courseCompletionOrder();   break;
                case 9:  learningRoutePlanner();    break;
                case 10: creditOptimisation();      break;
                case 11: curriculumAnalysis();      break;
                case 12: assessmentPerformance();   break;
                case 13: academicStatistics();      break;
                case 14: topPerformers();           break;
                case 15: coursePopularity();        break;
                case 16: exportMyReport();          break;
                case 17: running = false;           break;
                default: ConsoleUtils.printError("Invalid option. Please enter 1–17.");
            }
            if (running && choice >= 1 && choice <= 16) ConsoleUtils.pressEnter(scanner);
        }
    }

    // ── Header ────────────────────────────────────────────────────────────────

    private void printDashboard() {
        ConsoleUtils.clearScreen();
        ConsoleUtils.printTitle("  EduGraph — Student Dashboard  ");
        System.out.println();

        // Student info card
        System.out.println(ConsoleUtils.BOLD + ConsoleUtils.CYAN
                + "  Student Profile" + ConsoleUtils.RESET);
        ConsoleUtils.printDash();
        ConsoleUtils.printLabel("Name",              student.getName());
        ConsoleUtils.printLabel("Student ID",        student.getStudentId());
        ConsoleUtils.printLabel("Department",        student.getDepartment());
        ConsoleUtils.printLabel("Semester",          String.valueOf(student.getSemester()));
        ConsoleUtils.printLabel("CGPA",              String.format("%.2f", student.getCgpa()));
        ConsoleUtils.printLabel("Attendance",        String.format("%.1f%%", student.getAttendance()));
        ConsoleUtils.printLabel("Completed Credits", String.valueOf(student.getCompletedCredits()));
        ConsoleUtils.printLabel("Assessment Score",  student.getAssessmentScore() + " / 100");
        ConsoleUtils.printLabel("Completed Courses", student.getCompletedCourses().isEmpty()
                ? "None" : String.join(", ", student.getCompletedCourses()));
        ConsoleUtils.printDash();
        ConsoleUtils.printProgressBar("Learning Progress", student.getLearningProgress());
        System.out.println();
    }

    private void printMenu() {
        ConsoleUtils.printHeader("   MAIN MENU");
        ConsoleUtils.printMenuOption(1,  "Take Assessment");
        ConsoleUtils.printMenuOption(2,  "AI Course Recommendation");
        ConsoleUtils.printMenuOption(3,  "Search Course");
        ConsoleUtils.printMenuOption(4,  "Student Profile");
        ConsoleUtils.printMenuOption(5,  "Search Student");
        ConsoleUtils.printMenuOption(6,  "Student Ranking");
        ConsoleUtils.printMenuOption(7,  "Learning Path");
        ConsoleUtils.printMenuOption(8,  "Course Completion Order");
        ConsoleUtils.printMenuOption(9,  "Learning Route Planner");
        ConsoleUtils.printMenuOption(10, "Credit Optimization");
        ConsoleUtils.printMenuOption(11, "Curriculum Analysis");
        ConsoleUtils.printMenuOption(12, "Assessment Performance");
        ConsoleUtils.printMenuOption(13, "Academic Statistics");
        ConsoleUtils.printMenuOption(14, "Top Performers");
        ConsoleUtils.printMenuOption(15, "Course Popularity");
        ConsoleUtils.printMenuOption(16, "Export My Report (CSV)");
        ConsoleUtils.printMenuOption(17, "Exit");
        ConsoleUtils.printDash();
        System.out.print("  Enter option: ");
    }

    // ── Feature 1 – Take Assessment ───────────────────────────────────────────
    private void takeAssessment() {
        assessmentSvc.runAssessment(student, scanner);
    }

    // ── Feature 2 – AI Course Recommendation ─────────────────────────────────
    private void aiRecommendation() {
        ConsoleUtils.printHeader("   AI COURSE RECOMMENDATION");

        if (student.getInterests().isEmpty()) {
            System.out.println("  Enter your interests (comma-separated):");
            System.out.print("  e.g. ai,web,database : ");
            String input = scanner.nextLine().trim();
            for (String i : input.split(",")) student.addInterest(i.trim().toLowerCase());
            studentDB.updateStudent(student);
        }

        List<Recommendation> recs = recEngine.recommend(student, 5);

        ConsoleUtils.printSection("Recommended Courses");
        if (recs.isEmpty()) {
            ConsoleUtils.printWarning("No new courses to recommend at this time.");
        } else {
            for (int i = 0; i < recs.size(); i++) {
                Recommendation r = recs.get(i);
                System.out.println();
                System.out.printf("  %s%d. %s%s%n",
                        ConsoleUtils.BOLD + ConsoleUtils.CYAN,
                        i + 1, r.course.getCourseName(), ConsoleUtils.RESET);
                ConsoleUtils.printLabel("  Course ID",       r.course.getCourseId());
                ConsoleUtils.printLabel("  Credits",         String.valueOf(r.course.getCredits()));
                ConsoleUtils.printLabel("  Difficulty",      String.format("%.1f / 5.0", r.course.getDifficulty()));
                ConsoleUtils.printLabel("  Reason",          r.reason);
                ConsoleUtils.printLabel("  Confidence",      r.confidenceLevel);
                System.out.printf("  %-28s : %.0f%%%n", "  Score", r.score);
            }
        }
        ConsoleUtils.printAlgorithmInfo("Weighted Scoring + Greedy Filter", "O(n)");
    }

    // ── Feature 3 – Search Course ─────────────────────────────────────────────
    private void searchCourse() {
        System.out.print("  Enter course name / ID / keyword: ");
        String keyword = scanner.nextLine().trim();
        courseSvc.searchCourse(keyword);
    }

    // ── Feature 4 – Student Profile ───────────────────────────────────────────
    private void studentProfile() {
        ConsoleUtils.printHeader("   STUDENT PROFILE");
        studentSvc.printStudentSummary(student);

        ConsoleUtils.printSection("Recommended Course");
        List<Recommendation> recs = recEngine.recommend(student, 1);
        if (!recs.isEmpty()) {
            ConsoleUtils.printLabel("Top Recommendation", recs.get(0).course.getCourseName());
            ConsoleUtils.printLabel("Confidence",         recs.get(0).confidenceLevel);
        } else {
            ConsoleUtils.printInfo("No recommendation available.");
        }

        ConsoleUtils.printSection("Performance Summary");
        ConsoleUtils.printProgressBar("Learning Progress",  student.getLearningProgress());
        ConsoleUtils.printLabel("Performance Level",  student.getPerformanceLevel());
        ConsoleUtils.printLabel("Placement Readiness",student.getPlacementReadiness());
    }

    // ── Feature 5 – Search Student ────────────────────────────────────────────
    private void searchStudent() {
        System.out.print("  Enter Student Name or ID: ");
        String query = scanner.nextLine().trim();
        studentSvc.searchStudent(query);
    }

    // ── Feature 6 – Student Ranking ───────────────────────────────────────────
    private void studentRanking() {
        studentSvc.showStudentRanking();
    }

    // ── Feature 7 – Learning Path ─────────────────────────────────────────────
    private void learningPath() {
        System.out.print("  Enter Starting Course ID (e.g. CS101): ");
        String id = scanner.nextLine().trim().toUpperCase();
        if (id.isEmpty()) id = "CS101";
        learningPathSvc.showPersonalLearningPath(student);
        ConsoleUtils.printSection("Study Schedule (Activity Selection)");
        learningPathSvc.showActivitySelection();
    }

    // ── Feature 8 – Course Completion Order ───────────────────────────────────
    private void courseCompletionOrder() {
        courseSvc.showCourseCompletionOrder();
    }

    // ── Feature 9 – Learning Route Planner ───────────────────────────────────
    private void learningRoutePlanner() {
        System.out.print("  Enter Source Course ID (e.g. CS101): ");
        String id = scanner.nextLine().trim().toUpperCase();
        if (id.isEmpty()) id = "CS101";
        courseSvc.showLearningRoutePlanner(id);
        System.out.println();
        courseSvc.showBellmanFordRoute(id);
    }

    // ── Feature 10 – Credit Optimisation ─────────────────────────────────────
    private void creditOptimisation() {
        System.out.print("  Enter Credit Budget (e.g. 15): ");
        int budget = readInt();
        if (budget <= 0) budget = 15;
        courseSvc.showCreditOptimization(student, budget);
    }

    // ── Feature 11 – Curriculum Analysis ─────────────────────────────────────
    private void curriculumAnalysis() {
        System.out.print("  Enter Course ID to analyse (e.g. CS401): ");
        String id = scanner.nextLine().trim().toUpperCase();
        if (id.isEmpty()) id = "CS201";
        courseSvc.showCurriculumAnalysis(id);
    }

    // ── Feature 12 – Assessment Performance ──────────────────────────────────
    private void assessmentPerformance() {
        studentSvc.showAssessmentPerformance();
    }

    // ── Feature 13 – Academic Statistics ─────────────────────────────────────
    private void academicStatistics() {
        studentSvc.showAcademicStatistics();
    }

    // ── Feature 14 – Top Performers ──────────────────────────────────────────
    private void topPerformers() {
        studentSvc.showTopPerformers(10);
    }

    // ── Feature 16 – Export My Report (CSV) ──────────────────────────────────
    private void exportMyReport() {
        ConsoleUtils.printHeader("   EXPORT MY REPORT (CSV)");

        // Export this student's individual report
        List<Student> me = new ArrayList<>();
        me.add(student);

        CSVHandler.exportStudents(me);
        CSVHandler.exportAssessmentReport(me);

        System.out.println();
        ConsoleUtils.printSuccess("Your personal report has been exported:");
        ConsoleUtils.printInfo("  → " + CSVHandler.STUDENTS_CSV   + "  (Profile Report)");
        ConsoleUtils.printInfo("  → " + CSVHandler.ASSESSMENT_CSV + "  (Assessment Report)");
        ConsoleUtils.printInfo("Open these files in Microsoft Excel or Google Sheets.");
    }

    // ── Feature 15 – Course Popularity ───────────────────────────────────────
    private void coursePopularity() {
        courseSvc.showCoursePopularity();
    }

    // ── Helper ────────────────────────────────────────────────────────────────
    private int readInt() {
        try {
            String line = scanner.nextLine().trim();
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
