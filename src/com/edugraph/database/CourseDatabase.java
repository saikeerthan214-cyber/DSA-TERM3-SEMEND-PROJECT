package com.edugraph.database;

import com.edugraph.model.Course;

import java.util.*;

/**
 * In-memory course catalogue.  No file backing needed – courses are seeded at startup.
 */
public class CourseDatabase {

    private final Map<String, Course> courseMap = new LinkedHashMap<>();

    public CourseDatabase() {
        seedCourses();
    }

    // ── Seed ─────────────────────────────────────────────────────────────────

    private void seedCourses() {

        // ── Computer Science ─────────────────────────────────────────────────
        addCourse("CS101", "Introduction to Programming",    "CS", 4, 1, 1.5,
                  new String[]{},
                  new String[]{"programming","python","basics"}, 120);

        addCourse("CS102", "Data Structures",                "CS", 4, 2, 2.5,
                  new String[]{"CS101"},
                  new String[]{"dsa","arrays","linked-list","trees"}, 110);

        addCourse("CS201", "Algorithms",                     "CS", 4, 3, 3.5,
                  new String[]{"CS102"},
                  new String[]{"algorithms","sorting","graphs"}, 95);

        addCourse("CS202", "Database Management Systems",    "CS", 3, 3, 2.5,
                  new String[]{"CS101"},
                  new String[]{"database","sql","normalization"}, 88);

        addCourse("CS301", "Operating Systems",              "CS", 4, 4, 3.0,
                  new String[]{"CS102"},
                  new String[]{"os","processes","memory"}, 75);

        addCourse("CS302", "Computer Networks",              "CS", 3, 4, 2.5,
                  new String[]{"CS201"},
                  new String[]{"networking","protocols","tcp"}, 70);

        addCourse("CS401", "Machine Learning",               "CS", 4, 5, 4.0,
                  new String[]{"CS201","MATH201"},
                  new String[]{"ml","ai","data-science","python"}, 130);

        addCourse("CS402", "Web Development",                "CS", 3, 4, 2.0,
                  new String[]{"CS101"},
                  new String[]{"web","html","css","javascript"}, 100);

        addCourse("CS403", "Software Engineering",           "CS", 3, 5, 2.5,
                  new String[]{"CS202"},
                  new String[]{"software","sdlc","agile"}, 68);

        addCourse("CS501", "Artificial Intelligence",        "CS", 4, 6, 4.5,
                  new String[]{"CS401"},
                  new String[]{"ai","deep-learning","nlp"}, 85);

        addCourse("CS502", "Cloud Computing",                "CS", 3, 6, 3.0,
                  new String[]{"CS302"},
                  new String[]{"cloud","aws","devops"}, 90);

        addCourse("CS601", "Cybersecurity",                  "CS", 3, 7, 3.5,
                  new String[]{"CS302"},
                  new String[]{"security","cryptography","network"}, 65);

        // ── Mathematics ───────────────────────────────────────────────────────
        addCourse("MATH101","Calculus",                      "MATH", 4, 1, 2.0,
                  new String[]{},
                  new String[]{"calculus","math","derivatives"}, 95);

        addCourse("MATH201","Linear Algebra",                "MATH", 4, 2, 2.5,
                  new String[]{"MATH101"},
                  new String[]{"algebra","matrices","vectors"}, 80);

        addCourse("MATH301","Probability & Statistics",      "MATH", 3, 3, 2.5,
                  new String[]{"MATH101"},
                  new String[]{"statistics","probability","data"}, 85);

        addCourse("MATH401","Discrete Mathematics",          "MATH", 3, 4, 3.0,
                  new String[]{"MATH101"},
                  new String[]{"discrete","logic","graph-theory"}, 72);

        // ── Electronics ───────────────────────────────────────────────────────
        addCourse("EC101", "Basic Electronics",              "EC", 3, 1, 1.5,
                  new String[]{},
                  new String[]{"electronics","circuits","hardware"}, 60);

        addCourse("EC201", "Digital Circuits",               "EC", 3, 2, 2.0,
                  new String[]{"EC101"},
                  new String[]{"digital","logic-gates","vlsi"}, 55);

        addCourse("EC301", "Embedded Systems",               "EC", 4, 4, 3.5,
                  new String[]{"EC201","CS101"},
                  new String[]{"embedded","iot","microcontroller"}, 62);

        addCourse("EC401", "IoT & Smart Devices",            "EC", 3, 5, 3.0,
                  new String[]{"EC301"},
                  new String[]{"iot","sensors","cloud"}, 70);
    }

    private void addCourse(String id, String name, String dept, int credits, int sem,
                           double diff, String[] prereqs, String[] tags, int enroll) {
        Course c = new Course(id, name, dept, credits, sem, diff);
        for (String p : prereqs) c.addPrerequisite(p);
        for (String t : tags)    c.addTag(t);
        c.setEnrollmentCount(enroll);
        courseMap.put(id, c);
    }

    // ── Queries ───────────────────────────────────────────────────────────────

    public Course findById(String id)    { return courseMap.get(id); }

    public Course findByName(String name) {
        for (Course c : courseMap.values())
            if (c.getCourseName().equalsIgnoreCase(name)) return c;
        return null;
    }

    public List<Course> getAllCourses()  { return new ArrayList<>(courseMap.values()); }

    public List<Course> getCoursesByDept(String dept) {
        List<Course> result = new ArrayList<>();
        for (Course c : courseMap.values())
            if (c.getDepartment().equalsIgnoreCase(dept)) result.add(c);
        return result;
    }

    public List<Course> searchCourses(String keyword) {
        List<Course> result = new ArrayList<>();
        String kw = keyword.toLowerCase();
        for (Course c : courseMap.values()) {
            if (c.getCourseName().toLowerCase().contains(kw) ||
                c.getCourseId().toLowerCase().contains(kw)   ||
                c.getDepartment().toLowerCase().contains(kw) ||
                c.getTags().stream().anyMatch(t -> t.contains(kw))) {
                result.add(c);
            }
        }
        return result;
    }

    public Map<String, Course> getCourseMap() { return courseMap; }
}
