package com.edugraph.main;

import com.edugraph.database.CourseDatabase;
import com.edugraph.database.StudentDatabase;
import com.edugraph.model.Student;
import com.edugraph.service.StudentService;
import com.edugraph.util.ConsoleUtils;
import com.edugraph.util.CSVHandler;

import java.util.List;
import java.util.Scanner;

/**
 * Admin Dashboard — view all students, search, delete, and view statistics.
 */
public class AdminDashboard {

    private static final String ADMIN_ID       = "admin";
    private static final String ADMIN_PASSWORD = "admin123";

    private final StudentDatabase studentDB;
    private final StudentService  studentSvc;
    private final CourseDatabase  courseDB;
    private final Scanner         scanner;

    public AdminDashboard(StudentDatabase studentDB, CourseDatabase courseDB, Scanner scanner) {
        this.studentDB  = studentDB;
        this.courseDB   = courseDB;
        this.studentSvc = new StudentService(studentDB);
        this.scanner    = scanner;
    }

    // ── Login ─────────────────────────────────────────────────────────────────

    public boolean login() {
        ConsoleUtils.printHeader("   ADMIN LOGIN");
        System.out.print("  Admin ID       : ");
        String id  = scanner.nextLine().trim();
        System.out.print("  Admin Password : ");
        String pwd = scanner.nextLine().trim();

        if (ADMIN_ID.equals(id) && ADMIN_PASSWORD.equals(pwd)) {
            ConsoleUtils.printSuccess("Admin authenticated successfully.");
            ConsoleUtils.sleep(500);
            return true;
        }
        ConsoleUtils.printError("Invalid admin credentials.");
        return false;
    }

    // ── Dashboard ─────────────────────────────────────────────────────────────

    public void show() {
        boolean running = true;
        while (running) {
            printDashboard();
            int choice = readInt();
            System.out.println();
            switch (choice) {
                case 1: viewAllStudents();  break;
                case 2: searchStudent();    break;
                case 3: deleteStudent();    break;
                case 4: showSummary();      break;
                case 5: csvReportsMenu();   break;
                case 6: running = false;    break;
                default: ConsoleUtils.printError("Invalid option.");
            }
            if (running && choice >= 1 && choice <= 5) ConsoleUtils.pressEnter(scanner);
        }
    }

    // ── Header ────────────────────────────────────────────────────────────────

    private void printDashboard() {
        ConsoleUtils.clearScreen();
        ConsoleUtils.printTitle("  EduGraph — Admin Dashboard  ");
        System.out.println();
        ConsoleUtils.printLabel("Total Students", String.valueOf(studentDB.getTotalStudents()));
        ConsoleUtils.printLabel("Average CGPA",   String.format("%.2f", studentDB.getAverageCGPA()));
        System.out.println();
        ConsoleUtils.printHeader("   ADMIN MENU");
        ConsoleUtils.printMenuOption(1, "View All Students");
        ConsoleUtils.printMenuOption(2, "Search Student");
        ConsoleUtils.printMenuOption(3, "Delete Student");
        ConsoleUtils.printMenuOption(4, "Summary Statistics");
        ConsoleUtils.printMenuOption(5, "CSV Reports");
        ConsoleUtils.printMenuOption(6, "Exit Admin Panel");
        ConsoleUtils.printDash();
        System.out.print("  Enter option: ");
    }

    // ── Actions ───────────────────────────────────────────────────────────────

    private void viewAllStudents() {
        ConsoleUtils.printHeader("   ALL REGISTERED STUDENTS");
        List<Student> students = studentDB.getAllStudents();
        if (students.isEmpty()) {
            ConsoleUtils.printWarning("No students registered.");
            return;
        }
        System.out.printf("  %-10s %-22s %-8s  %-6s  %-8s  %-8s%n",
                "ID", "Name", "Dept", "Sem", "CGPA", "Attend.");
        ConsoleUtils.printDash();
        for (Student s : students) {
            System.out.printf("  %-10s %-22s %-8s  %-6d  %-8.2f  %-8.1f%%%n",
                    s.getStudentId(), s.getName(), s.getDepartment(),
                    s.getSemester(), s.getCgpa(), s.getAttendance());
        }
        ConsoleUtils.printDash();
        System.out.printf("  Total: %d students%n", students.size());
    }

    private void searchStudent() {
        System.out.print("  Enter Student Name or ID: ");
        String query = scanner.nextLine().trim();
        studentSvc.searchStudent(query);
    }

    private void deleteStudent() {
        System.out.print("  Enter Student ID to delete: ");
        String id = scanner.nextLine().trim();
        Student s = studentDB.findById(id);
        if (s == null) {
            ConsoleUtils.printError("Student not found: " + id);
            return;
        }
        System.out.printf("  Are you sure you want to delete %s (%s)? [Y/N]: ",
                s.getName(), s.getStudentId());
        String confirm = scanner.nextLine().trim();
        if ("Y".equalsIgnoreCase(confirm)) {
            studentDB.deleteStudent(id);
            ConsoleUtils.printSuccess("Student deleted: " + s.getName());
        } else {
            ConsoleUtils.printInfo("Delete cancelled.");
        }
    }

    private void showSummary() {
        ConsoleUtils.printHeader("   SUMMARY STATISTICS");
        List<Student> students = studentDB.getAllStudents();
        if (students.isEmpty()) {
            ConsoleUtils.printWarning("No student data.");
            return;
        }

        int total = students.size();
        double sumCgpa = 0, sumAttend = 0, sumAssess = 0;
        int above8 = 0, above7 = 0, below6 = 0;

        for (Student s : students) {
            sumCgpa   += s.getCgpa();
            sumAttend += s.getAttendance();
            sumAssess += s.getAssessmentScore();
            if (s.getCgpa() >= 8) above8++;
            if (s.getCgpa() >= 7) above7++;
            if (s.getCgpa() < 6)  below6++;
        }

        ConsoleUtils.printLabel("Total Students",    String.valueOf(total));
        ConsoleUtils.printLabel("Average CGPA",      String.format("%.2f", sumCgpa / total));
        ConsoleUtils.printLabel("Average Attendance",String.format("%.1f%%", sumAttend / total));
        ConsoleUtils.printLabel("Average Assessment",String.format("%.1f / 100", sumAssess / total));
        ConsoleUtils.printLabel("CGPA >= 8.0",       above8 + " students");
        ConsoleUtils.printLabel("CGPA >= 7.0",       above7 + " students");
        ConsoleUtils.printLabel("CGPA < 6.0",        below6 + " students");
    }

    // ── CSV Reports Menu ──────────────────────────────────────────────────────

    private void csvReportsMenu() {
        boolean back = false;
        while (!back) {
            ConsoleUtils.printHeader("   CSV REPORTS");
            ConsoleUtils.printMenuOption(1, "Export All Students Report");
            ConsoleUtils.printMenuOption(2, "Export Course Catalogue");
            ConsoleUtils.printMenuOption(3, "Export Top Performers");
            ConsoleUtils.printMenuOption(4, "Export Assessment Report");
            ConsoleUtils.printMenuOption(5, "Import Students from CSV");
            ConsoleUtils.printMenuOption(6, "Generate Import Template");
            ConsoleUtils.printMenuOption(7, "Back");
            ConsoleUtils.printDash();
            System.out.print("  Enter option: ");
            int choice = readInt();
            System.out.println();

            List<Student> students = studentDB.getAllStudents();

            switch (choice) {
                case 1:
                    CSVHandler.exportStudents(students);
                    break;

                case 2:
                    CSVHandler.exportCourses(courseDB.getAllCourses());
                    break;

                case 3:
                    CSVHandler.exportTopPerformers(new java.util.ArrayList<>(students));
                    break;

                case 4:
                    CSVHandler.exportAssessmentReport(students);
                    break;

                case 5:
                    System.out.print("  Enter CSV file path (default: import_students.csv): ");
                    String path = scanner.nextLine().trim();
                    if (path.isEmpty()) path = CSVHandler.IMPORT_STUDENTS_CSV;
                    List<Student> imported = CSVHandler.importStudentsFromCsv(path);
                    if (!imported.isEmpty()) {
                        System.out.print("  Save imported students to database? [Y/N]: ");
                        String confirm = scanner.nextLine().trim();
                        if ("Y".equalsIgnoreCase(confirm)) {
                            int added = 0;
                            for (Student s : imported) {
                                if (!studentDB.existsById(s.getStudentId())) {
                                    studentDB.addStudent(s);
                                    added++;
                                } else {
                                    ConsoleUtils.printWarning("Skipped (already exists): "
                                            + s.getStudentId());
                                }
                            }
                            ConsoleUtils.printSuccess(added + " students added to database.");
                        }
                    }
                    break;

                case 6:
                    CSVHandler.generateImportTemplate();
                    break;

                case 7:
                    back = true;
                    break;

                default:
                    ConsoleUtils.printError("Invalid option.");
            }
            if (!back) ConsoleUtils.pressEnter(scanner);
        }
    }

    // ── Helper ────────────────────────────────────────────────────────────────
    private int readInt() {
        try { return Integer.parseInt(scanner.nextLine().trim()); }
        catch (NumberFormatException e) { return -1; }
    }
}
