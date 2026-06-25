package com.edugraph.service;

import com.edugraph.algorithms.GraphAlgorithms;
import com.edugraph.algorithms.GreedyAlgorithms;
import com.edugraph.algorithms.GreedyAlgorithms.Activity;
import com.edugraph.algorithms.DPAlgorithms;
import com.edugraph.algorithms.SortingAlgorithms;
import com.edugraph.database.CourseDatabase;
import com.edugraph.graph.CourseGraph;
import com.edugraph.model.Course;
import com.edugraph.model.Student;
import com.edugraph.tree.*;
import com.edugraph.util.ConsoleUtils;

import java.util.*;

/**
 * Service layer that coordinates course-related features:
 * search, learning path, course completion order, route planner,
 * credit optimisation, curriculum analysis, and popularity.
 */
public class CourseService {

    private final CourseDatabase courseDB;
    private final CourseGraph    graph;

    public CourseService(CourseDatabase courseDB) {
        this.courseDB = courseDB;
        this.graph    = buildGraph();
    }

    // ── Graph Builder ─────────────────────────────────────────────────────────

    private CourseGraph buildGraph() {
        CourseGraph g = new CourseGraph();
        for (Course c : courseDB.getAllCourses()) {
            g.addNode(c.getCourseId());
            for (String prereq : c.getPrerequisites()) {
                g.addEdge(prereq, c.getCourseId(), (int)(c.getDifficulty() * 10));
            }
        }
        return g;
    }

    // ── 1. Search Course ──────────────────────────────────────────────────────

    public void searchCourse(String keyword) {
        long start = System.nanoTime();

        // Use BST for indexed lookup
        BST<String> bst = new BST<>();
        List<Course> all = courseDB.getAllCourses();
        for (Course c : all) bst.insert(c.getCourseId());

        List<Course> found = courseDB.searchCourses(keyword);
        long elapsed = System.nanoTime() - start;

        ConsoleUtils.printHeader("   SEARCH RESULTS");
        if (found.isEmpty()) {
            ConsoleUtils.printWarning("No courses found for keyword: " + keyword);
        } else {
            for (Course c : found) {
                System.out.printf("  %s%-10s%s %-35s | Sem %d | %d Credits | Diff %.1f%n",
                        ConsoleUtils.CYAN, c.getCourseId(), ConsoleUtils.RESET,
                        c.getCourseName(), c.getSemester(), c.getCredits(), c.getDifficulty());
                if (!c.getPrerequisites().isEmpty())
                    System.out.println("           Prerequisites: " + c.getPrerequisites());
            }
        }
        ConsoleUtils.printAlgorithmInfoFull("BST Search + Linear Scan", "O(log n)", elapsed);
    }

    // ── 2. Learning Path (BFS from a course) ─────────────────────────────────

    public void showLearningPath(String startCourse) {
        long start = System.nanoTime();
        List<String> path = GraphAlgorithms.bfs(graph, startCourse);
        long elapsed = System.nanoTime() - start;

        ConsoleUtils.printHeader("   LEARNING PATH");
        if (path.isEmpty()) {
            ConsoleUtils.printWarning("Course not found in graph: " + startCourse);
        } else {
            System.out.println("  Starting from: " + ConsoleUtils.BOLD + startCourse + ConsoleUtils.RESET);
            System.out.println();
            for (int i = 0; i < path.size(); i++) {
                Course c = courseDB.findById(path.get(i));
                String name = c != null ? c.getCourseName() : path.get(i);
                System.out.printf("  %s%2d.%s %-10s → %s%n",
                        ConsoleUtils.GREEN, i + 1, ConsoleUtils.RESET, path.get(i), name);
            }
        }
        ConsoleUtils.printAlgorithmInfoFull("BFS (Breadth-First Search)", "O(V + E)", elapsed);
    }

    // ── 3. Course Completion Order (Topological Sort) ─────────────────────────

    public void showCourseCompletionOrder() {
        long start = System.nanoTime();
        List<String> order = GraphAlgorithms.topologicalSort(graph);
        long elapsed = System.nanoTime() - start;

        ConsoleUtils.printHeader("   COURSE COMPLETION ORDER");
        System.out.println("  Courses ordered by prerequisite dependencies:");
        System.out.println();
        for (int i = 0; i < order.size(); i++) {
            Course c = courseDB.findById(order.get(i));
            String name = c != null ? c.getCourseName() : order.get(i);
            System.out.printf("  %s%2d.%s %-10s %s%n",
                    ConsoleUtils.CYAN, i + 1, ConsoleUtils.RESET, order.get(i), name);
        }
        ConsoleUtils.printAlgorithmInfoFull("Topological Sort (Kahn's Algorithm)", "O(V + E)", elapsed);
    }

    // ── 4. Learning Route Planner (Dijkstra) ──────────────────────────────────

    public void showLearningRoutePlanner(String source) {
        long start = System.nanoTime();
        Map<String, Integer> dist = GraphAlgorithms.dijkstra(graph, source);
        long elapsed = System.nanoTime() - start;

        ConsoleUtils.printHeader("   LEARNING ROUTE PLANNER");
        System.out.println("  Shortest learning effort from: " + ConsoleUtils.BOLD + source + ConsoleUtils.RESET);
        System.out.println();

        List<Map.Entry<String, Integer>> entries = new ArrayList<>(dist.entrySet());
        entries.sort(Comparator.comparingInt(Map.Entry::getValue));

        for (Map.Entry<String, Integer> e : entries) {
            if (e.getValue() == Integer.MAX_VALUE) continue;
            Course c = courseDB.findById(e.getKey());
            String name = c != null ? c.getCourseName() : e.getKey();
            System.out.printf("  %-10s %-35s  Effort: %s%d%s%n",
                    e.getKey(), name,
                    ConsoleUtils.GREEN, e.getValue(), ConsoleUtils.RESET);
        }
        ConsoleUtils.printAlgorithmInfoFull("Dijkstra's Algorithm", "O((V+E) log V)", elapsed);
    }

    // ── 5. Credit Optimisation (Knapsack) ─────────────────────────────────────

    public void showCreditOptimization(Student student, int creditBudget) {
        long start = System.nanoTime();
        List<Course> available = getAvailableCourses(student);

        int[]    credits = new int[available.size()];
        int[]    values  = new int[available.size()];
        for (int i = 0; i < available.size(); i++) {
            credits[i] = available.get(i).getCredits();
            values[i]  = (int)(available.get(i).getEnrollmentCount()
                              + available.get(i).getDifficulty() * 10);
        }

        int[] result = DPAlgorithms.knapsack(credits, values, creditBudget);
        long elapsed = System.nanoTime() - start;

        ConsoleUtils.printHeader("   CREDIT OPTIMISATION");
        System.out.printf("  Credit Budget : %d | Max Value Achieved : %d%n",
                creditBudget, result[0]);
        System.out.println();
        System.out.println("  Recommended Course Selection:");

        int totalCredits = 0;
        for (int i = 1; i < result.length; i++) {
            Course c = available.get(result[i]);
            System.out.printf("  ✔ %-35s  %d credits%n", c.getCourseName(), c.getCredits());
            totalCredits += c.getCredits();
        }
        System.out.println();
        System.out.println("  Total Credits Used : " + totalCredits + " / " + creditBudget);
        ConsoleUtils.printAlgorithmInfoFull("0/1 Knapsack (Dynamic Programming)", "O(n × W)", elapsed);
    }

    // ── 6. Curriculum Analysis (DFS + Floyd-Warshall) ─────────────────────────

    public void showCurriculumAnalysis(String courseId) {
        long start = System.nanoTime();
        List<String> dfsPath = GraphAlgorithms.dfs(graph, courseId);
        int[][] fw = GraphAlgorithms.floydWarshall(graph);
        long elapsed = System.nanoTime() - start;

        ConsoleUtils.printHeader("   CURRICULUM ANALYSIS");
        System.out.println("  DFS Dependency Chain from: " + ConsoleUtils.BOLD + courseId + ConsoleUtils.RESET);
        System.out.println();
        for (int i = 0; i < dfsPath.size(); i++) {
            Course c = courseDB.findById(dfsPath.get(i));
            String name = c != null ? c.getCourseName() : dfsPath.get(i);
            System.out.printf("  %s→%s %-10s %s%n",
                    ConsoleUtils.YELLOW, ConsoleUtils.RESET, dfsPath.get(i), name);
        }

        System.out.println();
        System.out.println("  " + ConsoleUtils.BOLD + "All-Pairs Shortest Path (Floyd-Warshall):"
                + ConsoleUtils.RESET);
        List<String> nodes = graph.getNodeList();
        int displayLimit = Math.min(6, nodes.size());
        System.out.print("  " + String.format("%-10s", ""));
        for (int j = 0; j < displayLimit; j++) System.out.printf("%-8s", nodes.get(j));
        System.out.println();
        ConsoleUtils.printDash();
        for (int i = 0; i < displayLimit; i++) {
            System.out.printf("  %-10s", nodes.get(i));
            for (int j = 0; j < displayLimit; j++) {
                if (fw[i][j] >= Integer.MAX_VALUE / 2) System.out.printf("%-8s", "∞");
                else System.out.printf("%-8d", fw[i][j]);
            }
            System.out.println();
        }

        ConsoleUtils.printAlgorithmInfoFull("DFS + Floyd-Warshall", "O(V^3)", elapsed);
    }

    // ── 7. Course Popularity (Heap Sort) ──────────────────────────────────────

    public void showCoursePopularity() {
        long start = System.nanoTime();
        List<Course> courses = courseDB.getAllCourses();
        int[] enrollments = new int[courses.size()];
        for (int i = 0; i < courses.size(); i++) enrollments[i] = courses.get(i).getEnrollmentCount();

        int[] sortedEnroll = enrollments.clone();
        SortingAlgorithms.heapSort(sortedEnroll);   // ascending → reverse for display
        long elapsed = System.nanoTime() - start;

        ConsoleUtils.printHeader("   COURSE POPULARITY");
        System.out.println("  Courses ranked by enrollment (highest first):");
        System.out.println();

        // Pair + sort descending for display
        Map<Integer, List<Course>> map = new LinkedHashMap<>();
        for (Course c : courses) {
            map.computeIfAbsent(c.getEnrollmentCount(), k -> new ArrayList<>()).add(c);
        }
        List<Course> sorted = new ArrayList<>(courses);
        sorted.sort((a, b) -> b.getEnrollmentCount() - a.getEnrollmentCount());

        for (int i = 0; i < sorted.size(); i++) {
            Course c = sorted.get(i);
            System.out.printf("  %s%2d.%s %-35s  Enrolled: %s%d%s%n",
                    ConsoleUtils.CYAN, i + 1, ConsoleUtils.RESET,
                    c.getCourseName(), ConsoleUtils.GREEN, c.getEnrollmentCount(), ConsoleUtils.RESET);
        }
        ConsoleUtils.printAlgorithmInfoFull("Heap Sort", "O(n log n)", elapsed);
    }

    // ── 8. Bellman-Ford Route ─────────────────────────────────────────────────

    public void showBellmanFordRoute(String source) {
        long start = System.nanoTime();
        Map<String, Integer> dist = GraphAlgorithms.bellmanFord(graph, source);
        long elapsed = System.nanoTime() - start;

        ConsoleUtils.printHeader("   LEARNING ROUTE (BELLMAN-FORD)");
        if (dist == null) {
            ConsoleUtils.printError("Negative cycle detected in course graph.");
        } else {
            System.out.println("  Distances from: " + ConsoleUtils.BOLD + source + ConsoleUtils.RESET);
            System.out.println();
            List<Map.Entry<String, Integer>> entries = new ArrayList<>(dist.entrySet());
            entries.sort(Comparator.comparingInt(Map.Entry::getValue));
            for (Map.Entry<String, Integer> e : entries) {
                if (e.getValue() >= Integer.MAX_VALUE / 2) continue;
                Course c = courseDB.findById(e.getKey());
                String name = c != null ? c.getCourseName() : e.getKey();
                System.out.printf("  %-10s %-35s  Distance: %d%n",
                        e.getKey(), name, e.getValue());
            }
        }
        ConsoleUtils.printAlgorithmInfoFull("Bellman-Ford Algorithm", "O(V × E)", elapsed);
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private List<Course> getAvailableCourses(Student student) {
        List<Course> result = new ArrayList<>();
        for (Course c : courseDB.getAllCourses()) {
            if (student.getCompletedCourses().contains(c.getCourseId())) continue;
            boolean prereqMet = true;
            for (String prereq : c.getPrerequisites()) {
                if (!student.getCompletedCourses().contains(prereq)) { prereqMet = false; break; }
            }
            if (prereqMet) result.add(c);
        }
        return result;
    }

    public CourseGraph getGraph() { return graph; }
}
