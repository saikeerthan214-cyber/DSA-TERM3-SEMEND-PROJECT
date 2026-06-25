package com.edugraph.algorithms;

import java.util.*;

/**
 * Greedy algorithm: Activity Selection.
 * Used to schedule non-overlapping courses / study sessions.
 * Time Complexity: O(n log n)
 */
public class GreedyAlgorithms {

    public static class Activity {
        public final String name;
        public final int    start;
        public final int    finish;

        public Activity(String name, int start, int finish) {
            this.name   = name;
            this.start  = start;
            this.finish = finish;
        }
    }

    /**
     * Selects maximum non-overlapping activities sorted by finish time.
     * Returns selected activities in order.
     */
    public static List<Activity> activitySelection(List<Activity> activities) {
        // Sort by finish time
        activities.sort(Comparator.comparingInt(a -> a.finish));

        List<Activity> selected = new ArrayList<>();
        int lastFinish = -1;

        for (Activity a : activities) {
            if (a.start >= lastFinish) {
                selected.add(a);
                lastFinish = a.finish;
            }
        }
        return selected;
    }

    /** Builds a default set of semester-based course activities. */
    public static List<Activity> buildDefaultActivities() {
        List<Activity> list = new ArrayList<>();
        list.add(new Activity("Intro to Programming",      1, 4));
        list.add(new Activity("Basic Electronics",         1, 3));
        list.add(new Activity("Calculus",                  2, 5));
        list.add(new Activity("Data Structures",           4, 7));
        list.add(new Activity("Discrete Mathematics",      5, 8));
        list.add(new Activity("Algorithms",                7, 10));
        list.add(new Activity("DBMS",                      8, 11));
        list.add(new Activity("Operating Systems",         10, 13));
        list.add(new Activity("Computer Networks",         11, 14));
        list.add(new Activity("Machine Learning",          13, 16));
        list.add(new Activity("Software Engineering",      14, 17));
        list.add(new Activity("Cloud Computing",           16, 19));
        list.add(new Activity("Artificial Intelligence",   18, 22));
        list.add(new Activity("Cybersecurity",             20, 24));
        return list;
    }
}
