package com.edugraph.database;

import com.edugraph.model.Student;

import java.io.*;
import java.util.*;

/**
 * Handles persistent storage of Student records in students.txt.
 * Format per line (pipe-delimited):
 *   id|name|password|dept|semester|cgpa|attendance|credits|assessmentScore|courses|interests
 *   courses and interests are comma-separated sub-fields.
 */
public class StudentDatabase {

    private static final String FILE_PATH = "students.txt";
    private final Map<String, Student> studentMap = new LinkedHashMap<>();

    // ── Load ─────────────────────────────────────────────────────────────────

    /** Loads all students from students.txt into memory. */
    public void loadStudents() {
        File file = new File(FILE_PATH);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                Student s = deserialize(line);
                if (s != null) studentMap.put(s.getStudentId(), s);
            }
        } catch (IOException e) {
            System.err.println("[ERROR] Could not read students.txt: " + e.getMessage());
        }
    }

    // ── Save ──────────────────────────────────────────────────────────────────

    /** Saves all in-memory students back to students.txt (full overwrite). */
    public void saveStudents() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_PATH))) {
            for (Student s : studentMap.values()) {
                writer.println(serialize(s));
            }
        } catch (IOException e) {
            System.err.println("[ERROR] Could not write students.txt: " + e.getMessage());
        }
    }

    // ── CRUD ──────────────────────────────────────────────────────────────────

    public void addStudent(Student student) {
        studentMap.put(student.getStudentId(), student);
        saveStudents();
    }

    public boolean deleteStudent(String studentId) {
        if (studentMap.remove(studentId) != null) {
            saveStudents();
            return true;
        }
        return false;
    }

    public Student findById(String studentId) {
        return studentMap.get(studentId);
    }

    public Student findByName(String name) {
        for (Student s : studentMap.values()) {
            if (s.getName().equalsIgnoreCase(name)) return s;
        }
        return null;
    }

    public List<Student> getAllStudents() {
        return new ArrayList<>(studentMap.values());
    }

    public int getTotalStudents() { return studentMap.size(); }

    public boolean existsById(String id)     { return studentMap.containsKey(id); }

    /** Updates an existing student record in memory and persists it. */
    public void updateStudent(Student student) {
        studentMap.put(student.getStudentId(), student);
        saveStudents();
    }

    // ── Serialisation ─────────────────────────────────────────────────────────

    private String serialize(Student s) {
        String courses   = String.join(",", s.getCompletedCourses());
        String interests = String.join(",", s.getInterests());
        return s.getStudentId()       + "|" +
               s.getName()            + "|" +
               s.getPassword()        + "|" +
               s.getDepartment()      + "|" +
               s.getSemester()        + "|" +
               s.getCgpa()            + "|" +
               s.getAttendance()      + "|" +
               s.getCompletedCredits()+ "|" +
               s.getAssessmentScore() + "|" +
               courses                + "|" +
               interests;
    }

    private Student deserialize(String line) {
        try {
            String[] parts = line.split("\\|", -1);
            Student s = new Student();
            s.setStudentId(parts[0]);
            s.setName(parts[1]);
            s.setPassword(parts[2]);
            s.setDepartment(parts[3]);
            s.setSemester(Integer.parseInt(parts[4]));
            s.setCgpa(Double.parseDouble(parts[5]));
            s.setAttendance(Double.parseDouble(parts[6]));
            s.setCompletedCredits(Integer.parseInt(parts[7]));
            s.setAssessmentScore(Integer.parseInt(parts[8]));

            // completed courses
            if (parts.length > 9 && !parts[9].isEmpty()) {
                for (String c : parts[9].split(",")) s.addCompletedCourse(c.trim());
            }
            // interests
            if (parts.length > 10 && !parts[10].isEmpty()) {
                for (String i : parts[10].split(",")) s.addInterest(i.trim());
            }
            return s;
        } catch (Exception e) {
            System.err.println("[WARN] Skipping malformed line: " + line);
            return null;
        }
    }

    // ── Analytics helpers ─────────────────────────────────────────────────────

    public double getAverageCGPA() {
        if (studentMap.isEmpty()) return 0.0;
        double sum = 0;
        for (Student s : studentMap.values()) sum += s.getCgpa();
        return sum / studentMap.size();
    }
}
