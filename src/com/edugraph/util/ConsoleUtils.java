package com.edugraph.util;

import java.util.Scanner;

/**
 * Utility class for console formatting and common UI operations.
 */
public class ConsoleUtils {

    public static final String RESET  = "\u001B[0m";
    public static final String BOLD   = "\u001B[1m";
    public static final String CYAN   = "\u001B[36m";
    public static final String GREEN  = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String RED    = "\u001B[31m";
    public static final String BLUE   = "\u001B[34m";
    public static final String PURPLE = "\u001B[35m";
    public static final String WHITE  = "\u001B[37m";

    private static final int WIDTH = 65;

    // ── Borders ───────────────────────────────────────────────────────────────

    public static void printLine() {
        System.out.println(CYAN + "═".repeat(WIDTH) + RESET);
    }

    public static void printDash() {
        System.out.println(CYAN + "─".repeat(WIDTH) + RESET);
    }

    public static void printDoubleLine() {
        System.out.println(CYAN + "╔" + "═".repeat(WIDTH - 2) + "╗" + RESET);
    }

    public static void printDoubleBottom() {
        System.out.println(CYAN + "╚" + "═".repeat(WIDTH - 2) + "╝" + RESET);
    }

    public static void printTitle(String title) {
        printDoubleLine();
        System.out.println(CYAN + "║" + RESET + BOLD + center(title, WIDTH - 2) + RESET + CYAN + "║" + RESET);
        printDoubleBottom();
    }

    public static void printHeader(String title) {
        printLine();
        System.out.println(BOLD + CYAN + center(title, WIDTH) + RESET);
        printLine();
    }

    public static void printSection(String title) {
        System.out.println();
        System.out.println(YELLOW + "  ► " + BOLD + title + RESET);
        System.out.println(YELLOW + "  " + "─".repeat(WIDTH - 4) + RESET);
    }

    // ── Labels ────────────────────────────────────────────────────────────────

    public static void printLabel(String key, String value) {
        System.out.printf("  %-28s : %s%n", key, value);
    }

    public static void printLabelColored(String key, String value, String color) {
        System.out.printf("  %-28s : %s%s%s%n", key, color, value, RESET);
    }

    public static void printSuccess(String msg) {
        System.out.println(GREEN + "  ✔ " + msg + RESET);
    }

    public static void printError(String msg) {
        System.out.println(RED + "  ✖ " + msg + RESET);
    }

    public static void printInfo(String msg) {
        System.out.println(CYAN + "  ℹ " + msg + RESET);
    }

    public static void printWarning(String msg) {
        System.out.println(YELLOW + "  ⚠ " + msg + RESET);
    }

    // ── Progress bar ──────────────────────────────────────────────────────────

    public static void printProgressBar(String label, double percent) {
        int filled = (int) (percent / 100 * 30);
        StringBuilder bar = new StringBuilder("[");
        for (int i = 0; i < 30; i++) bar.append(i < filled ? "█" : "░");
        bar.append("]");
        System.out.printf("  %-20s %s %s%.1f%%%s%n",
                label, bar, GREEN, percent, RESET);
    }

    // ── Algorithm info box ────────────────────────────────────────────────────

    public static void printAlgorithmInfo(String algorithm, String timeComplexity) {
        System.out.println();
        System.out.println(PURPLE + "  ┌─────────────────────────────────────────────────┐" + RESET);
        System.out.printf( PURPLE + "  │  Algorithm Used   : %-28s│%n" + RESET, algorithm);
        System.out.printf( PURPLE + "  │  Time Complexity  : %-28s│%n" + RESET, timeComplexity);
        System.out.println(PURPLE + "  └─────────────────────────────────────────────────┘" + RESET);
    }

    public static void printAlgorithmInfoFull(String algorithm, String timeComplexity, long execTimeNs) {
        double ms = execTimeNs / 1_000_000.0;
        System.out.println();
        System.out.println(PURPLE + "  ┌─────────────────────────────────────────────────┐" + RESET);
        System.out.printf( PURPLE + "  │  Algorithm Used   : %-28s│%n" + RESET, algorithm);
        System.out.printf( PURPLE + "  │  Execution Time   : %-28s│%n" + RESET, String.format("%.4f ms", ms));
        System.out.printf( PURPLE + "  │  Time Complexity  : %-28s│%n" + RESET, timeComplexity);
        System.out.println(PURPLE + "  └─────────────────────────────────────────────────┘" + RESET);
    }

    // ── Misc ──────────────────────────────────────────────────────────────────

    public static void printMenuOption(int num, String label) {
        System.out.printf("  %s[%d]%s %s%n", CYAN, num, RESET, label);
    }

    public static void pressEnter(Scanner scanner) {
        System.out.print("\n  Press [ENTER] to continue...");
        scanner.nextLine();
    }

    public static void clearScreen() {
        // Works on Windows console; gracefully ignored elsewhere
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    public static void sleep(long millis) {
        try { Thread.sleep(millis); } catch (InterruptedException ignored) {}
    }

    // ── Internal helpers ──────────────────────────────────────────────────────

    private static String center(String text, int width) {
        if (text.length() >= width) return text;
        int pad = (width - text.length()) / 2;
        return " ".repeat(pad) + text + " ".repeat(width - text.length() - pad);
    }

    public static String prompt(String label) {
        System.out.print("  " + label + " : ");
        return "";   // caller reads from Scanner
    }
}
