package com.edugraph.main;

import com.edugraph.database.StudentDatabase;
import com.edugraph.model.Student;
import com.edugraph.util.ConsoleUtils;

import java.util.Scanner;

/**
 * Handles new student registration with input validation.
 */
public class RegistrationService {

    private final StudentDatabase studentDB;
    private final Scanner         scanner;

    public RegistrationService(StudentDatabase studentDB, Scanner scanner) {
        this.studentDB = studentDB;
        this.scanner   = scanner;
    }

    public void register() {
        ConsoleUtils.printHeader("   STUDENT REGISTRATION");

        // ── Student ID ────────────────────────────────────────────────────────
        String studentId;
        while (true) {
            System.out.print("  Student ID   : ");
            studentId = scanner.nextLine().trim();
            if (studentId.isEmpty()) {
                ConsoleUtils.printError("Student ID cannot be empty.");
            } else if (studentDB.existsById(studentId)) {
                ConsoleUtils.printError("ID already registered. Please choose another.");
            } else {
                break;
            }
        }

        // ── Name ──────────────────────────────────────────────────────────────
        System.out.print("  Full Name    : ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) name = "Student_" + studentId;

        // ── Password ──────────────────────────────────────────────────────────
        System.out.print("  Password     : ");
        String password = scanner.nextLine().trim();
        if (password.isEmpty()) password = "pass123";

        // ── Department ───────────────────────────────────────────────────────
        System.out.println("  Departments  : CS | EC | MATH | IT | ME");
        System.out.print("  Department   : ");
        String dept = scanner.nextLine().trim().toUpperCase();
        if (dept.isEmpty()) dept = "CS";

        // ── Semester ──────────────────────────────────────────────────────────
        int semester = readIntInRange("  Semester (1-8)      : ", 1, 8, 1);

        // ── CGPA ──────────────────────────────────────────────────────────────
        double cgpa = readDoubleInRange("  CGPA (0.0-10.0)     : ", 0.0, 10.0, 7.5);

        // ── Attendance ────────────────────────────────────────────────────────
        double attendance = readDoubleInRange("  Attendance % (0-100): ", 0.0, 100.0, 80.0);

        // ── Completed Credits ─────────────────────────────────────────────────
        int credits = readIntInRange("  Completed Credits   : ", 0, 200, 0);

        // ── Build and save ────────────────────────────────────────────────────
        Student s = new Student(studentId, name, password, dept, semester, cgpa, attendance, credits);
        studentDB.addStudent(s);

        System.out.println();
        ConsoleUtils.printSuccess("Registration successful! Welcome, " + name + ".");
        ConsoleUtils.printInfo("You can now log in with ID: " + studentId);
        ConsoleUtils.sleep(800);
    }

    // ── Input helpers ──────────────────────────────────────────────────────────

    private int readIntInRange(String prompt, int min, int max, int defaultVal) {
        while (true) {
            System.out.print(prompt);
            try {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) return defaultVal;
                int val = Integer.parseInt(line);
                if (val >= min && val <= max) return val;
                ConsoleUtils.printError("Enter a value between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                ConsoleUtils.printError("Invalid number. Try again.");
            }
        }
    }

    private double readDoubleInRange(String prompt, double min, double max, double defaultVal) {
        while (true) {
            System.out.print(prompt);
            try {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) return defaultVal;
                double val = Double.parseDouble(line);
                if (val >= min && val <= max) return val;
                ConsoleUtils.printError("Enter a value between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                ConsoleUtils.printError("Invalid number. Try again.");
            }
        }
    }
}
