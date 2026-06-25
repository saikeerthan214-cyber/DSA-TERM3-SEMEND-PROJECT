package com.edugraph.tree;

/**
 * Segment Tree — supports range-max queries on assessment scores.
 */
public class SegmentTree {

    private final int[] tree;
    private final int[] arr;
    private final int   n;

    public SegmentTree(int[] data) {
        this.n    = data.length;
        this.arr  = data.clone();
        this.tree = new int[4 * n];
        if (n > 0) build(0, 0, n - 1);
    }

    // ── Build ─────────────────────────────────────────────────────────────────
    private void build(int node, int start, int end) {
        if (start == end) { tree[node] = arr[start]; return; }
        int mid = (start + end) / 2;
        build(2 * node + 1, start, mid);
        build(2 * node + 2, mid + 1, end);
        tree[node] = Math.max(tree[2 * node + 1], tree[2 * node + 2]);
    }

    // ── Range max query ───────────────────────────────────────────────────────
    public int queryMax(int l, int r) {
        if (n == 0) return 0;
        return queryRec(0, 0, n - 1, l, r);
    }

    private int queryRec(int node, int start, int end, int l, int r) {
        if (r < start || end < l) return Integer.MIN_VALUE;
        if (l <= start && end <= r) return tree[node];
        int mid = (start + end) / 2;
        return Math.max(
            queryRec(2 * node + 1, start, mid, l, r),
            queryRec(2 * node + 2, mid + 1, end, l, r)
        );
    }

    // ── Point update ──────────────────────────────────────────────────────────
    public void update(int idx, int value) {
        if (idx < 0 || idx >= n) return;
        arr[idx] = value;
        updateRec(0, 0, n - 1, idx, value);
    }

    private void updateRec(int node, int start, int end, int idx, int value) {
        if (start == end) { tree[node] = value; return; }
        int mid = (start + end) / 2;
        if (idx <= mid) updateRec(2 * node + 1, start, mid, idx, value);
        else            updateRec(2 * node + 2, mid + 1, end, idx, value);
        tree[node] = Math.max(tree[2 * node + 1], tree[2 * node + 2]);
    }

    // ── Range sum (overloaded semantics for analytics) ────────────────────────
    public int querySum(int l, int r) {
        int sum = 0;
        for (int i = l; i <= r && i < n; i++) sum += arr[i];
        return sum;
    }

    public int getSize() { return n; }
}
