package com.edugraph.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents an academic course in the EduGraph platform.
 */
public class Course {

    private String courseId;
    private String courseName;
    private String department;
    private int    credits;
    private int    semester;
    private double difficulty;       // 1.0 (easy) – 5.0 (hard)
    private List<String> prerequisites;
    private List<String> tags;       // topic tags used for recommendation
    private int enrollmentCount;     // popularity metric

    public Course() {
        this.prerequisites   = new ArrayList<>();
        this.tags            = new ArrayList<>();
        this.enrollmentCount = 0;
    }

    public Course(String courseId, String courseName, String department,
                  int credits, int semester, double difficulty) {
        this.courseId        = courseId;
        this.courseName      = courseName;
        this.department      = department;
        this.credits         = credits;
        this.semester        = semester;
        this.difficulty      = difficulty;
        this.prerequisites   = new ArrayList<>();
        this.tags            = new ArrayList<>();
        this.enrollmentCount = 0;
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public String getCourseId()          { return courseId; }
    public String getCourseName()        { return courseName; }
    public String getDepartment()        { return department; }
    public int    getCredits()           { return credits; }
    public int    getSemester()          { return semester; }
    public double getDifficulty()        { return difficulty; }
    public List<String> getPrerequisites() { return prerequisites; }
    public List<String> getTags()          { return tags; }
    public int    getEnrollmentCount()   { return enrollmentCount; }

    // ── Setters ──────────────────────────────────────────────────────────────
    public void setCourseId(String courseId)           { this.courseId = courseId; }
    public void setCourseName(String courseName)       { this.courseName = courseName; }
    public void setDepartment(String department)       { this.department = department; }
    public void setCredits(int credits)                { this.credits = credits; }
    public void setSemester(int semester)              { this.semester = semester; }
    public void setDifficulty(double difficulty)       { this.difficulty = difficulty; }
    public void setPrerequisites(List<String> list)    { this.prerequisites = list; }
    public void setTags(List<String> list)             { this.tags = list; }
    public void setEnrollmentCount(int count)          { this.enrollmentCount = count; }

    public void addPrerequisite(String prereq) {
        if (!prerequisites.contains(prereq)) prerequisites.add(prereq);
    }

    public void addTag(String tag) {
        if (!tags.contains(tag)) tags.add(tag);
    }

    public void incrementEnrollment() { this.enrollmentCount++; }

    @Override
    public String toString() {
        return courseId + " - " + courseName + " [" + department + ", " + credits + " credits]";
    }
}
