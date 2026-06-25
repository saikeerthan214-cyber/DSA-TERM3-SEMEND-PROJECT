package com.edugraph.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Student model representing a student's full academic profile.
 */
public class Student {

    private String studentId;
    private String name;
    private String password;
    private String department;
    private int semester;
    private double cgpa;
    private double attendance;
    private int completedCredits;
    private int assessmentScore;
    private List<String> completedCourses;
    private List<String> interests;

    public Student() {
        this.completedCourses = new ArrayList<>();
        this.interests = new ArrayList<>();
    }

    public Student(String studentId, String name, String password, String department,
                   int semester, double cgpa, double attendance, int completedCredits) {
        this.studentId = studentId;
        this.name = name;
        this.password = password;
        this.department = department;
        this.semester = semester;
        this.cgpa = cgpa;
        this.attendance = attendance;
        this.completedCredits = completedCredits;
        this.assessmentScore = 0;
        this.completedCourses = new ArrayList<>();
        this.interests = new ArrayList<>();
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public String getStudentId()        { return studentId; }
    public String getName()             { return name; }
    public String getPassword()         { return password; }
    public String getDepartment()       { return department; }
    public int    getSemester()         { return semester; }
    public double getCgpa()             { return cgpa; }
    public double getAttendance()       { return attendance; }
    public int    getCompletedCredits() { return completedCredits; }
    public int    getAssessmentScore()  { return assessmentScore; }
    public List<String> getCompletedCourses() { return completedCourses; }
    public List<String> getInterests()        { return interests; }

    // ── Setters ──────────────────────────────────────────────────────────────
    public void setStudentId(String studentId)              { this.studentId = studentId; }
    public void setName(String name)                        { this.name = name; }
    public void setPassword(String password)                { this.password = password; }
    public void setDepartment(String department)            { this.department = department; }
    public void setSemester(int semester)                   { this.semester = semester; }
    public void setCgpa(double cgpa)                        { this.cgpa = cgpa; }
    public void setAttendance(double attendance)            { this.attendance = attendance; }
    public void setCompletedCredits(int completedCredits)   { this.completedCredits = completedCredits; }
    public void setAssessmentScore(int assessmentScore)     { this.assessmentScore = assessmentScore; }
    public void setCompletedCourses(List<String> list)      { this.completedCourses = list; }
    public void setInterests(List<String> list)             { this.interests = list; }

    // ── Helpers ───────────────────────────────────────────────────────────────
    public void addCompletedCourse(String course) {
        if (!completedCourses.contains(course)) completedCourses.add(course);
    }

    public void addInterest(String interest) {
        if (!interests.contains(interest)) interests.add(interest);
    }

    /** Learning progress percentage (max 160 credits = 100%). */
    public double getLearningProgress() {
        return Math.min(100.0, (completedCredits / 160.0) * 100);
    }

    /** Placement readiness composite score. */
    public String getPlacementReadiness() {
        double score = (cgpa / 10.0) * 40 + (attendance / 100.0) * 30 + (assessmentScore / 100.0) * 30;
        if (score >= 80) return "Excellent  — Ready for Placement";
        if (score >= 60) return "Good       — Minor Improvement Needed";
        if (score >= 40) return "Average    — Requires Focused Preparation";
        return            "Below Avg  — Significant Improvement Needed";
    }

    /** CGPA-based performance tier. */
    public String getPerformanceLevel() {
        if (cgpa >= 9.0) return "Outstanding";
        if (cgpa >= 8.0) return "Excellent";
        if (cgpa >= 7.0) return "Good";
        if (cgpa >= 6.0) return "Average";
        return "Below Average";
    }

    @Override
    public String toString() {
        return "Student{id=" + studentId + ", name=" + name + ", dept=" + department + "}";
    }
}
