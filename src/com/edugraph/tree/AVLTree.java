package com.edugraph.tree;

import java.util.ArrayList;
import java.util.List;

/**
 * Self-balancing AVL Tree — used for maintaining sorted student CGPA rankings.
 */
public class AVLTree {

    // ── Node ──────────────────────────────────────────────────────────────────
    private static class AVLNode {
        double key;        // CGPA
        String value;      // Student name
        int height;
        AVLNode left, right;

        AVLNode(double key, String value) {
            this.key   = key;
            this.value = value;
            this.height = 1;
        }
    }

    private AVLNode root;

    // ── Height ────────────────────────────────────────────────────────────────
    private int height(AVLNode n) { return n == null ? 0 : n.height; }

    private void updateHeight(AVLNode n) {
        if (n != null) n.height = 1 + Math.max(height(n.left), height(n.right));
    }

    private int balanceFactor(AVLNode n) {
        return n == null ? 0 : height(n.left) - height(n.right);
    }

    // ── Rotations ─────────────────────────────────────────────────────────────
    private AVLNode rotateRight(AVLNode y) {
        AVLNode x = y.left, T2 = x.right;
        x.right = y; y.left = T2;
        updateHeight(y); updateHeight(x);
        return x;
    }

    private AVLNode rotateLeft(AVLNode x) {
        AVLNode y = x.right, T2 = y.left;
        y.left = x; x.right = T2;
        updateHeight(x); updateHeight(y);
        return y;
    }

    // ── Insert ────────────────────────────────────────────────────────────────
    public void insert(double key, String value) {
        root = insertRec(root, key, value);
    }

    private AVLNode insertRec(AVLNode node, double key, String value) {
        if (node == null) return new AVLNode(key, value);
        if (key < node.key)      node.left  = insertRec(node.left,  key, value);
        else if (key > node.key) node.right = insertRec(node.right, key, value);
        else { node.value = value; return node; }   // duplicate key — update

        updateHeight(node);
        int bf = balanceFactor(node);

        // Left-Left
        if (bf > 1 && key < node.left.key)   return rotateRight(node);
        // Right-Right
        if (bf < -1 && key > node.right.key) return rotateLeft(node);
        // Left-Right
        if (bf > 1 && key > node.left.key) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        // Right-Left
        if (bf < -1 && key < node.right.key) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }
        return node;
    }

    // ── Traversal: descending order (highest CGPA first) ──────────────────────
    public List<String> getRankedStudents() {
        List<String> result = new ArrayList<>();
        descendingRec(root, result);
        return result;
    }

    private void descendingRec(AVLNode node, List<String> result) {
        if (node == null) return;
        descendingRec(node.right, result);
        result.add(String.format("  CGPA: %.2f  →  %s", node.key, node.value));
        descendingRec(node.left, result);
    }

    public int getHeight() { return height(root); }
}
