package com.edugraph.algorithms;

import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;

/**
 * Dynamic Programming algorithms:
 *   Knapsack (0/1) — Credit Optimization
 *   Longest Increasing Subsequence — Learning Path Analysis
 */
public class DPAlgorithms {

    // ── 0/1 Knapsack ──────────────────────────────────────────────────────────
    /**
     * Selects courses to maximise total "value" within a credit budget.
     * Time Complexity: O(n * W)
     */
    public static int[] knapsack(int[] credits, int[] values, int budget) {
        int n = credits.length;
        int[][] dp = new int[n + 1][budget + 1];

        for (int i = 1; i <= n; i++) {
            for (int w = 0; w <= budget; w++) {
                dp[i][w] = dp[i - 1][w];
                if (credits[i - 1] <= w) {
                    dp[i][w] = Math.max(dp[i][w], dp[i - 1][w - credits[i - 1]] + values[i - 1]);
                }
            }
        }

        // Backtrack to find selected items
        List<Integer> selected = new ArrayList<>();
        int w = budget;
        for (int i = n; i > 0; i--) {
            if (dp[i][w] != dp[i - 1][w]) {
                selected.add(i - 1);
                w -= credits[i - 1];
            }
        }

        int[] result = new int[selected.size() + 1];
        result[0] = dp[n][budget];  // max value
        for (int i = 0; i < selected.size(); i++) result[i + 1] = selected.get(i);
        return result;
    }

    // ── Longest Increasing Subsequence ────────────────────────────────────────
    /**
     * Standard LIS using DP.
     * Time Complexity: O(n^2)
     * Used to find the longest improving sequence of course difficulty levels
     * in a student's learning history.
     */
    public static int[] lis(int[] arr) {
        int n = arr.length;
        if (n == 0) return new int[0];

        int[] dp   = new int[n];
        int[] prev = new int[n];
        java.util.Arrays.fill(dp, 1);
        java.util.Arrays.fill(prev, -1);

        int maxLen = 1, maxIdx = 0;
        for (int i = 1; i < n; i++) {
            for (int j = 0; j < i; j++) {
                if (arr[j] < arr[i] && dp[j] + 1 > dp[i]) {
                    dp[i]   = dp[j] + 1;
                    prev[i] = j;
                }
            }
            if (dp[i] > maxLen) { maxLen = dp[i]; maxIdx = i; }
        }

        // Reconstruct path
        int[] path = new int[maxLen];
        for (int i = maxLen - 1; i >= 0; i--) {
            path[i] = arr[maxIdx];
            maxIdx  = prev[maxIdx];
        }
        return path;
    }

}
