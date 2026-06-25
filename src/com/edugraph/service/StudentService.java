package com.edugraph.service;

import com.edugraph.algorithms.SortingAlgorithms;
import com.edugraph.database.StudentDatabase;
import com.edugraph.model.Student;
import com.edugraph.tree.AVLTree;
import com.edugraph.tree.FenwickTree;
import com.edugraph.tree.SegmentTree;
import com.edugraph.util.ConsoleUtils;

import java.util.*;

/**
 * Student-level analytics: ranking, statistics, top performers, and profile.
 */
public class StudentService {

    private final StudentDatabase studentDB;

    public StudentService(StudentDatabase studentDB) {
        this.studentDB = studentDB;
    }

    // ── Student Ranking (AVL Tree + Merge Sort) ───────────────────────────────

    public void showStudentRanking() {
        long start = System.nanoTime();
        List<Student> students = studentDB.getAllStudents();

        // Build AVL Tree
        AVLTree avl = new AVLTree();
        double[] cgpaArr   = new double[students.size()];
        String[] nameArr   = new String[students.size()];
        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            avl.insert(s.getCgpa(), s.getName() + " [" + s.getStudentId() + "]");
            cgpaArr[i] = s.getCgpa();
            nameArr[i] = s.getName() + " [" + s.getStudentId() + "]";
        }

        // Merge sort (descending by CGPA)
        SortingAlgorithms.mergeSort(cgpaArr, 0, cgpaArr.length - 1);
        long elapsed = System.nanoTime() - start;

        ConsoleUtils.printHeader("   STUDENT RANKING");
        System.out.println("  AVL Tree Height : " + avl.getHeight());
        System.out.println();
        List<String> ranked = avl.getRankedStudents();
        for (int i = 0; i < ranked.size(); i++) {
            System.out.printf("  %s#%d%s %s%n", ConsoleUtils.YELLOW, i + 1, ConsoleUtils.RESET, ranked.get(i));
        }
        ConsoleUtils.printAlgorithmInfoFull("AVL Tree + Merge Sort", "O(n log n)", elapsed);
    }

    // ── Top Performers (Quick Sort) ───────────────────────────────────────────

    public void showTopPerformers(int topN) {
        long start = System.nanoTime();
        List<Student> students = studentDB.getAllStudents();

        double[] keys   = new double[students.size()];
        String[] labels = new String[students.size()];
        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            keys[i]   = s.getCgpa();
            labels[i] = String.format("%-20s Dept:%-6s CGPA:%.2f Attend:%.0f%%",
                    s.getName(), s.getDepartment(), s.getCgpa(), s.getAttendance());
        }
        SortingAlgorithms.quickSortDesc(keys, labels, 0, keys.length - 1);
        long elapsed = System.nanoTime() - start;

        ConsoleUtils.printHeader("   TOP PERFORMERS");
        int limit = Math.min(topN, labels.length);
        for (int i = 0; i < limit; i++) {
            System.out.printf("  %s%2d.%s %s%n", ConsoleUtils.GREEN, i + 1, ConsoleUtils.RESET, labels[i]);
        }
        ConsoleUtils.printAlgorithmInfoFull("Quick Sort (Descending CGPA)", "O(n log n)", elapsed);
    }

    // ── Academic Statistics (Fenwick + Segment Tree) ──────────────────────────

    public void showAcademicStatistics() {
        long start = System.nanoTime();
        List<Student> students = studentDB.getAllStudents();
        if (students.isEmpty()) {
            ConsoleUtils.printWarning("No student data available.");
            return;
        }

        int n = students.size();
        int[] scores = new int[n];
        for (int i = 0; i < n; i++) scores[i] = students.get(i).getAssessmentScore();

        // Fenwick for prefix sums
        FenwickTree fenwick = new FenwickTree(101);  // scores 0..100
        for (int s : scores) fenwick.update(s + 1, 1);   // +1 for 1-based

        // Segment Tree for range max
        SegmentTree segTree = new SegmentTree(scores);

        long elapsed = System.nanoTime() - start;

        ConsoleUtils.printHeader("   ACADEMIC STATISTICS");

        double sumCgpa = 0, sumAttend = 0, sumAssess = 0;
        double maxCgpa = 0, minCgpa  = 10;
        for (Student s : students) {
            sumCgpa   += s.getCgpa();
            sumAttend += s.getAttendance();
            sumAssess += s.getAssessmentScore();
            if (s.getCgpa() > maxCgpa) maxCgpa = s.getCgpa();
            if (s.getCgpa() < minCgpa) minCgpa = s.getCgpa();
        }

        ConsoleUtils.printSection("General Statistics");
        ConsoleUtils.printLabel("Total Students",       String.valueOf(n));
        ConsoleUtils.printLabel("Average CGPA",         String.format("%.2f", sumCgpa / n));
        ConsoleUtils.printLabel("Highest CGPA",         String.format("%.2f", maxCgpa));
        ConsoleUtils.printLabel("Lowest CGPA",          String.format("%.2f", minCgpa));
        ConsoleUtils.printLabel("Average Attendance",   String.format("%.1f%%", sumAttend / n));
        ConsoleUtils.printLabel("Average Assessment",   String.format("%.1f / 100", sumAssess / n));

        ConsoleUtils.printSection("Score Distribution (Fenwick Tree Prefix Sums)");
        System.out.printf("  Students scoring 0–40   : %d%n", fenwick.rangeQuery(1, 41));
        System.out.printf("  Students scoring 41–60  : %d%n", fenwick.rangeQuery(42, 61));
        System.out.printf("  Students scoring 61–80  : %d%n", fenwick.rangeQuery(62, 81));
        System.out.printf("  Students scoring 81–100 : %d%n", fenwick.rangeQuery(82, 101));

        ConsoleUtils.printSection("Segment Tree Analysis");
        System.out.printf("  Max Assessment Score    : %d%n", segTree.queryMax(0, n - 1));
        System.out.printf("  Sum (All Scores)        : %d%n", segTree.querySum(0, n - 1));

        ConsoleUtils.printAlgorithmInfoFull("Fenwick Tree + Segment Tree", "O(n log n)", elapsed);
    }

    // ── Assessment Performance (B+ Tree) ──────────────────────────────────────

    public void showAssessmentPerformance() {
        long start = System.nanoTime();
        List<Student> students = studentDB.getAllStudents();

        com.edugraph.tree.BPlusTree bpt = new com.edugraph.tree.BPlusTree();
        for (Student s : students)
            bpt.insert(s.getAssessmentScore(), s.getName() + " [" + s.getStudentId() + "]");

        List<String> entries = bpt.getAllEntries();
        long elapsed = System.nanoTime() - start;

        ConsoleUtils.printHeader("   ASSESSMENT PERFORMANCE");
        System.out.println("  B+ Tree — Students sorted by Assessment Score:");
        System.out.println();
        for (int i = entries.size() - 1; i >= 0; i--) {
            System.out.printf("  %s%2d.%s %s%n",
                    ConsoleUtils.CYAN, entries.size() - i, ConsoleUtils.RESET, entries.get(i));
        }
        ConsoleUtils.printAlgorithmInfoFull("B+ Tree (Sorted Leaves)", "O(log n)", elapsed);
    }

    // ── Search Student ─────────────────────────────────────────────────────────

    public void searchStudent(String nameOrId) {
        long start = System.nanoTime();

        // Use BTree for index
        com.edugraph.tree.BTree bTree = new com.edugraph.tree.BTree();
        List<Student> all = studentDB.getAllStudents();
        for (int i = 0; i < all.size(); i++)
            bTree.insert(i, all.get(i).getStudentId());

        Student found = studentDB.findById(nameOrId);
        if (found == null) found = studentDB.findByName(nameOrId);
        long elapsed = System.nanoTime() - start;

        ConsoleUtils.printHeader("   SEARCH STUDENT");
        if (found == null) {
            ConsoleUtils.printWarning("No student found with ID/Name: " + nameOrId);
        } else {
            printStudentSummary(found);
        }
        ConsoleUtils.printAlgorithmInfoFull("B-Tree Index + Linear Search", "O(log n)", elapsed);
    }

    // ── Print helpers ──────────────────────────────────────────────────────────

    public void printStudentSummary(Student s) {
        ConsoleUtils.printDash();
        ConsoleUtils.printLabel("Student ID",         s.getStudentId());
        ConsoleUtils.printLabel("Name",               s.getName());
        ConsoleUtils.printLabel("Department",         s.getDepartment());
        ConsoleUtils.printLabel("Semester",           String.valueOf(s.getSemester()));
        ConsoleUtils.printLabel("CGPA",               String.format("%.2f", s.getCgpa()));
        ConsoleUtils.printLabel("Attendance",         String.format("%.1f%%", s.getAttendance()));
        ConsoleUtils.printLabel("Completed Credits",  String.valueOf(s.getCompletedCredits()));
        ConsoleUtils.printLabel("Assessment Score",   s.getAssessmentScore() + " / 100");
        ConsoleUtils.printLabel("Performance Level",  s.getPerformanceLevel());
        ConsoleUtils.printLabel("Placement Readiness",s.getPlacementReadiness());
        if (!s.getCompletedCourses().isEmpty())
            ConsoleUtils.printLabel("Completed Courses",s.getCompletedCourses().toString());
        if (!s.getInterests().isEmpty())
            ConsoleUtils.printLabel("Interests",      s.getInterests().toString());
        ConsoleUtils.printDash();
    }
}
