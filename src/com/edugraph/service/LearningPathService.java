package com.edugraph.service;

import com.edugraph.algorithms.GreedyAlgorithms;
import com.edugraph.algorithms.GreedyAlgorithms.Activity;
import com.edugraph.algorithms.DPAlgorithms;
import com.edugraph.database.CourseDatabase;
import com.edugraph.model.Course;
import com.edugraph.model.Student;
import com.edugraph.util.ConsoleUtils;

import java.util.*;

/**
 * Handles Learning Path display and Activity Selection scheduling.
 */
public class LearningPathService {

    private final CourseDatabase courseDB;

    public LearningPathService(CourseDatabase courseDB) {
        this.courseDB = courseDB;
    }

    // ── Learning Path (LIS on difficulty levels) ──────────────────────────────

    public void showPersonalLearningPath(Student student) {
        long start = System.nanoTime();

        List<Course> available = new ArrayList<>();
        for (Course c : courseDB.getAllCourses()) {
            if (!student.getCompletedCourses().contains(c.getCourseId())) {
                available.add(c);
            }
        }
        available.sort(Comparator.comparingInt(Course::getSemester));

        int[] diffLevels = new int[available.size()];
        for (int i = 0; i < available.size(); i++)
            diffLevels[i] = (int)(available.get(i).getDifficulty() * 10);

        int[] lisPath = DPAlgorithms.lis(diffLevels);
        long elapsed = System.nanoTime() - start;

        ConsoleUtils.printHeader("   LEARNING PATH");
        System.out.println("  Optimal progressive difficulty path (LIS):");
        System.out.println();

        Set<Integer> lisSet = new HashSet<>();
        for (int d : lisPath) lisSet.add(d);

        int rank = 1;
        for (Course c : available) {
            int d = (int)(c.getDifficulty() * 10);
            if (lisSet.contains(d)) {
                System.out.printf("  %s%2d.%s %-10s %-35s  Difficulty: %.1f  Sem: %d%n",
                        ConsoleUtils.GREEN, rank++, ConsoleUtils.RESET,
                        c.getCourseId(), c.getCourseName(), c.getDifficulty(), c.getSemester());
            }
        }

        ConsoleUtils.printAlgorithmInfoFull("Longest Increasing Subsequence (DP)", "O(n^2)", elapsed);
    }

    // ── Activity Selection (Greedy) ───────────────────────────────────────────

    public void showActivitySelection() {
        long start = System.nanoTime();
        List<Activity> activities = GreedyAlgorithms.buildDefaultActivities();
        List<Activity> selected   = GreedyAlgorithms.activitySelection(activities);
        long elapsed = System.nanoTime() - start;

        ConsoleUtils.printHeader("   OPTIMAL STUDY SCHEDULE");
        System.out.println("  Maximum non-overlapping course sessions (Greedy):");
        System.out.println();
        System.out.printf("  %-35s  %-8s  %-8s%n", "Activity", "Start", "Finish");
        ConsoleUtils.printDash();
        for (Activity a : selected) {
            System.out.printf("  %-35s  Week %-4d  Week %d%n", a.name, a.start, a.finish);
        }
        System.out.println();
        System.out.println("  Total Selected Activities : " + selected.size()
                + " / " + activities.size());
        ConsoleUtils.printAlgorithmInfoFull("Activity Selection (Greedy)", "O(n log n)", elapsed);
    }
}
