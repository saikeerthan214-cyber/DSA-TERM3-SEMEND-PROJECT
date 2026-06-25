package com.edugraph.main;

import com.edugraph.database.CourseDatabase;
import com.edugraph.database.StudentDatabase;
import com.edugraph.model.Student;
import com.edugraph.util.ConsoleUtils;

import java.util.Scanner;

/**
 * EduGraph – Adaptive Learning Platform
 * Main entry point.
 */
public class EduGraphApp {

    private static final StudentDatabase studentDB = new StudentDatabase();
    private static final CourseDatabase  courseDB  = new CourseDatabase();
    private static final Scanner         scanner   = new Scanner(System.in);

    public static void main(String[] args) {
        showLoadingScreen();
        runHomeMenu();
        System.out.println(ConsoleUtils.CYAN
                + "\n  Thank you for using EduGraph. Goodbye!\n" + ConsoleUtils.RESET);
        scanner.close();
    }

    // ── Loading Screen ────────────────────────────────────────────────────────

    private static void showLoadingScreen() {
        ConsoleUtils.clearScreen();
        System.out.println();
        System.out.println(ConsoleUtils.CYAN + ConsoleUtils.BOLD);
        System.out.println("  ╔══════════════════════════════════════════════════════════════╗");
        System.out.println("  ║                                                              ║");
        System.out.println("  ║        ███████╗██████╗ ██╗   ██╗ ██████╗ ██████╗  █████╗   ║");
        System.out.println("  ║        ██╔════╝██╔══██╗██║   ██║██╔════╝ ██╔══██╗██╔══██╗  ║");
        System.out.println("  ║        █████╗  ██║  ██║██║   ██║██║  ███╗██████╔╝███████║  ║");
        System.out.println("  ║        ██╔══╝  ██║  ██║██║   ██║██║   ██║██╔══██╗██╔══██║  ║");
        System.out.println("  ║        ███████╗██████╔╝╚██████╔╝╚██████╔╝██║  ██║██║  ██║  ║");
        System.out.println("  ║        ╚══════╝╚═════╝  ╚═════╝  ╚═════╝ ╚═╝  ╚═╝╚═╝  ╚═╝  ║");
        System.out.println("  ║                                                              ║");
        System.out.println("  ║             Adaptive Learning Platform  v1.0                ║");
        System.out.println("  ║          Data Structures & Algorithms Project               ║");
        System.out.println("  ║                                                              ║");
        System.out.println("  ╚══════════════════════════════════════════════════════════════╝");
        System.out.println(ConsoleUtils.RESET);
        System.out.println();

        String[] steps = {
            "Initializing System",
            "Loading Student Database",
            "Loading Course Database",
            "Loading Assessment Records",
            "Building AVL Tree",
            "Building B+ Tree",
            "Initializing Recommendation Engine",
            "Loading Analytics Engine"
        };

        for (String step : steps) {
            System.out.print("  " + ConsoleUtils.YELLOW + step + "..." + ConsoleUtils.RESET);
            ConsoleUtils.sleep(280);

            // Perform actual work on relevant steps
            if (step.equals("Loading Student Database")) {
                studentDB.loadStudents();
            }

            System.out.println("  " + ConsoleUtils.GREEN + "✔" + ConsoleUtils.RESET);
        }

        System.out.println();
        System.out.println(ConsoleUtils.BOLD + ConsoleUtils.GREEN
                + "  System Ready." + ConsoleUtils.RESET);
        System.out.println();
        ConsoleUtils.sleep(600);
    }

    // ── Home Menu ─────────────────────────────────────────────────────────────

    private static void runHomeMenu() {
        boolean running = true;
        while (running) {
            ConsoleUtils.clearScreen();
            ConsoleUtils.printTitle("  EduGraph — Home  ");
            System.out.println();
            ConsoleUtils.printMenuOption(1, "Register Student");
            ConsoleUtils.printMenuOption(2, "Student Login");
            ConsoleUtils.printMenuOption(3, "Admin Login");
            ConsoleUtils.printMenuOption(4, "Exit");
            ConsoleUtils.printDash();
            System.out.print("  Enter option: ");

            int choice = readInt();
            System.out.println();

            switch (choice) {
                case 1: registerStudent();    break;
                case 2: studentLogin();       break;
                case 3: adminLogin();         break;
                case 4: running = false;      break;
                default:
                    ConsoleUtils.printError("Invalid option. Enter 1–4.");
                    ConsoleUtils.pressEnter(scanner);
            }
        }
    }

    // ── Register ──────────────────────────────────────────────────────────────

    private static void registerStudent() {
        RegistrationService reg = new RegistrationService(studentDB, scanner);
        reg.register();
        ConsoleUtils.pressEnter(scanner);
    }

    // ── Student Login ─────────────────────────────────────────────────────────

    private static void studentLogin() {
        ConsoleUtils.printHeader("   STUDENT LOGIN");
        System.out.print("  Student ID : ");
        String id  = scanner.nextLine().trim();
        System.out.print("  Password   : ");
        String pwd = scanner.nextLine().trim();

        Student student = studentDB.findById(id);
        if (student == null || !student.getPassword().equals(pwd)) {
            ConsoleUtils.printError("Invalid Student ID or Password.");
            ConsoleUtils.pressEnter(scanner);
            return;
        }

        ConsoleUtils.printSuccess("Welcome back, " + student.getName() + "!");
        ConsoleUtils.sleep(500);
        new StudentDashboard(student, studentDB, courseDB, scanner).show();
    }

    // ── Admin Login ───────────────────────────────────────────────────────────

    private static void adminLogin() {
        AdminDashboard admin = new AdminDashboard(studentDB, courseDB, scanner);
        if (admin.login()) {
            admin.show();
        } else {
            ConsoleUtils.pressEnter(scanner);
        }
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private static int readInt() {
        try { return Integer.parseInt(scanner.nextLine().trim()); }
        catch (NumberFormatException e) { return -1; }
    }
}
