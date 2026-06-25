package com.edugraph.tree;

/**
 * Fenwick Tree (Binary Indexed Tree) — used for prefix-sum score aggregation
 * and efficient academic statistics computation.
 */
public class FenwickTree {

    private final int[]  tree;
    private final int    size;

    public FenwickTree(int size) {
        this.size = size;
        this.tree = new int[size + 1];
    }

    // ── Point update ──────────────────────────────────────────────────────────
    /** Add delta to position i (1-based). */
    public void update(int i, int delta) {
        for (; i <= size; i += i & (-i))
            tree[i] += delta;
    }

    // ── Prefix query ──────────────────────────────────────────────────────────
    /** Returns prefix sum [1..i]. */
    public int query(int i) {
        int sum = 0;
        for (; i > 0; i -= i & (-i))
            sum += tree[i];
        return sum;
    }

    /** Range sum [l..r] (1-based). */
    public int rangeQuery(int l, int r) {
        return query(r) - query(l - 1);
    }

    /** Build from an existing array (0-based input). */
    public void build(int[] arr) {
        for (int i = 0; i < arr.length && i < size; i++)
            update(i + 1, arr[i]);
    }

    public int getSize() { return size; }
}
