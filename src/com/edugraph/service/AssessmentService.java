package com.edugraph.service;

import com.edugraph.model.Question;
import com.edugraph.model.Student;
import com.edugraph.database.StudentDatabase;
import com.edugraph.util.ConsoleUtils;

import java.util.*;

/**
 * Handles the five-question MCQ assessment.
 * Each correct answer = 20 marks → total = 100.
 */
public class AssessmentService {

    private final StudentDatabase studentDB;
    private final List<Question>  questionBank = new ArrayList<>();

    public AssessmentService(StudentDatabase studentDB) {
        this.studentDB = studentDB;
        loadQuestions();
    }

    // ── Question Bank ─────────────────────────────────────────────────────────

    private void loadQuestions() {
        questionBank.add(new Question(
            "What is the time complexity of Binary Search?",
            new String[]{"O(n)", "O(log n)", "O(n^2)", "O(1)"},
            1));

        questionBank.add(new Question(
            "Which data structure uses LIFO ordering?",
            new String[]{"Queue", "Linked List", "Stack", "Tree"},
            2));

        questionBank.add(new Question(
            "What is the worst-case time complexity of Quick Sort?",
            new String[]{"O(n log n)", "O(n)", "O(n^2)", "O(log n)"},
            2));

        questionBank.add(new Question(
            "Which algorithm is used to find the shortest path in a weighted graph?",
            new String[]{"BFS", "DFS", "Dijkstra", "Kruskal"},
            2));

        questionBank.add(new Question(
            "Which traversal visits nodes level by level?",
            new String[]{"In-order", "Pre-order", "Post-order", "BFS"},
            3));

        questionBank.add(new Question(
            "What does AVL stand for in AVL Tree?",
            new String[]{"Automatic Variable List", "Adelson-Velsky and Landis",
                         "Array Variable List", "Advanced Vertex Logic"},
            1));

        questionBank.add(new Question(
            "Which DP algorithm is used for optimal selection within a budget?",
            new String[]{"Floyd-Warshall", "LIS", "Knapsack", "Activity Selection"},
            2));

        questionBank.add(new Question(
            "In a B+ Tree, where is all data stored?",
            new String[]{"Root", "Internal nodes", "Leaf nodes", "All nodes"},
            2));

        questionBank.add(new Question(
            "What is the space complexity of Merge Sort?",
            new String[]{"O(1)", "O(log n)", "O(n)", "O(n^2)"},
            2));

        questionBank.add(new Question(
            "Which algorithm detects negative weight cycles?",
            new String[]{"Dijkstra", "BFS", "Floyd-Warshall", "Bellman-Ford"},
            3));
    }

    // ── Run Assessment ────────────────────────────────────────────────────────

    public int runAssessment(Student student, Scanner scanner) {
        ConsoleUtils.printHeader("   ASSESSMENT MODULE");
        System.out.println(ConsoleUtils.YELLOW
                + "  Five MCQ questions. Each correct answer = 20 marks."
                + ConsoleUtils.RESET);
        ConsoleUtils.printDash();

        // Pick 5 random questions
        List<Question> pool = new ArrayList<>(questionBank);
        Collections.shuffle(pool);
        List<Question> selected = pool.subList(0, Math.min(5, pool.size()));

        int score = 0;
        for (int i = 0; i < selected.size(); i++) {
            Question q = selected.get(i);
            System.out.println();
            System.out.printf("  %sQ%d.%s %s%n", ConsoleUtils.BOLD, i + 1, ConsoleUtils.RESET, q.getQuestionText());

            String[] opts = q.getOptions();
            String[] labels = {"A", "B", "C", "D"};
            for (int j = 0; j < opts.length; j++) {
                System.out.printf("      [%s] %s%n", labels[j], opts[j]);
            }

            int answer = -1;
            while (answer < 0 || answer > 3) {
                System.out.print("  Your Answer (A/B/C/D): ");
                String input = scanner.nextLine().trim().toUpperCase();
                switch (input) {
                    case "A": answer = 0; break;
                    case "B": answer = 1; break;
                    case "C": answer = 2; break;
                    case "D": answer = 3; break;
                    default:
                        ConsoleUtils.printError("Invalid input. Enter A, B, C, or D.");
                }
            }

            if (answer == q.getCorrectOption()) {
                ConsoleUtils.printSuccess("Correct!");
                score += 20;
            } else {
                ConsoleUtils.printError("Incorrect. Correct answer: "
                        + labels[q.getCorrectOption()] + " - " + opts[q.getCorrectOption()]);
            }
        }

        System.out.println();
        ConsoleUtils.printDash();
        System.out.printf("  %sFinal Score : %d / 100%s%n",
                ConsoleUtils.BOLD + ConsoleUtils.GREEN, score, ConsoleUtils.RESET);

        // Persist
        student.setAssessmentScore(score);
        studentDB.updateStudent(student);
        ConsoleUtils.printSuccess("Assessment score saved.");

        ConsoleUtils.printAlgorithmInfo("Random Shuffle (Assessment)", "O(n)");
        return score;
    }
}
