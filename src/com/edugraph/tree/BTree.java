package com.edugraph.tree;

import java.util.ArrayList;
import java.util.List;

/**
 * Minimal B-Tree (order t=3) — used for multi-level course indexing.
 */
public class BTree {

    private static final int T = 3;   // minimum degree

    private static class BTreeNode {
        int[]      keys;
        String[]   values;
        BTreeNode[] children;
        int        n;          // current number of keys
        boolean    leaf;

        BTreeNode(boolean leaf) {
            this.leaf     = leaf;
            this.keys     = new int[2 * T - 1];
            this.values   = new String[2 * T - 1];
            this.children = new BTreeNode[2 * T];
            this.n        = 0;
        }
    }

    private BTreeNode root;

    public BTree() {
        root      = new BTreeNode(true);
    }

    // ── Search ────────────────────────────────────────────────────────────────
    public String search(int key) {
        return searchRec(root, key);
    }

    private String searchRec(BTreeNode node, int key) {
        int i = 0;
        while (i < node.n && key > node.keys[i]) i++;
        if (i < node.n && key == node.keys[i]) return node.values[i];
        if (node.leaf) return null;
        return searchRec(node.children[i], key);
    }

    // ── Insert ────────────────────────────────────────────────────────────────
    public void insert(int key, String value) {
        BTreeNode r = root;
        if (r.n == 2 * T - 1) {
            BTreeNode s = new BTreeNode(false);
            root = s;
            s.children[0] = r;
            splitChild(s, 0, r);
            insertNonFull(s, key, value);
        } else {
            insertNonFull(r, key, value);
        }
    }

    private void splitChild(BTreeNode x, int i, BTreeNode y) {
        BTreeNode z = new BTreeNode(y.leaf);
        z.n = T - 1;
        System.arraycopy(y.keys,     T,   z.keys,     0, T - 1);
        System.arraycopy(y.values,   T,   z.values,   0, T - 1);
        if (!y.leaf) System.arraycopy(y.children, T, z.children, 0, T);
        y.n = T - 1;

        System.arraycopy(x.children, i + 1, x.children, i + 2, x.n - i);
        x.children[i + 1] = z;
        System.arraycopy(x.keys,   i, x.keys,   i + 1, x.n - i);
        System.arraycopy(x.values, i, x.values, i + 1, x.n - i);
        x.keys[i]   = y.keys[T - 1];
        x.values[i] = y.values[T - 1];
        x.n++;
    }

    private void insertNonFull(BTreeNode x, int key, String value) {
        int i = x.n - 1;
        if (x.leaf) {
            while (i >= 0 && key < x.keys[i]) {
                x.keys[i + 1]   = x.keys[i];
                x.values[i + 1] = x.values[i];
                i--;
            }
            x.keys[i + 1]   = key;
            x.values[i + 1] = value;
            x.n++;
        } else {
            while (i >= 0 && key < x.keys[i]) i--;
            i++;
            if (x.children[i].n == 2 * T - 1) {
                splitChild(x, i, x.children[i]);
                if (key > x.keys[i]) i++;
            }
            insertNonFull(x.children[i], key, value);
        }
    }

    // ── In-order collection ───────────────────────────────────────────────────
    public List<String> getAllOrdered() {
        List<String> result = new ArrayList<>();
        collectRec(root, result);
        return result;
    }

    private void collectRec(BTreeNode node, List<String> result) {
        if (node == null) return;
        for (int i = 0; i < node.n; i++) {
            if (!node.leaf) collectRec(node.children[i], result);
            result.add(node.keys[i] + " -> " + node.values[i]);
        }
        if (!node.leaf) collectRec(node.children[node.n], result);
    }
}
