package com.edugraph.tree;

import java.util.*;

/**
 * Simplified B+ Tree (order 3) — used for efficient course catalogue browsing.
 * All data is stored at leaf level; leaves are linked for range queries.
 */
public class BPlusTree {

    private static final int ORDER = 4; // max keys per node

    // ── Nodes ─────────────────────────────────────────────────────────────────
    private abstract static class Node {
        List<Integer> keys = new ArrayList<>();
        abstract boolean isLeaf();
    }

    private static class InternalNode extends Node {
        List<Node> children = new ArrayList<>();
        boolean isLeaf() { return false; }
    }

    private static class LeafNode extends Node {
        List<String> values  = new ArrayList<>();
        LeafNode     next;          // linked leaf list
        boolean isLeaf() { return true; }
    }

    private Node root;

    public BPlusTree() {
        root = new LeafNode();
    }

    // ── Insert ────────────────────────────────────────────────────────────────
    public void insert(int key, String value) {
        Object[] result = insertRec(root, key, value);
        if (result != null) {
            InternalNode newRoot = new InternalNode();
            newRoot.keys.add((Integer) result[0]);
            newRoot.children.add(root);
            newRoot.children.add((Node) result[1]);
            root = newRoot;
        }
    }

    /** Returns {splitKey, newNode} if split occurred, else null. */
    private Object[] insertRec(Node node, int key, String value) {
        if (node.isLeaf()) {
            LeafNode leaf = (LeafNode) node;
            int idx = Collections.binarySearch(leaf.keys, key);
            if (idx >= 0) { leaf.values.set(idx, value); return null; }
            idx = -(idx + 1);
            leaf.keys.add(idx, key);
            leaf.values.add(idx, value);

            if (leaf.keys.size() < ORDER) return null;
            return splitLeaf(leaf);
        } else {
            InternalNode internal = (InternalNode) node;
            int idx = upperBound(internal.keys, key);
            Object[] result = insertRec(internal.children.get(idx), key, value);
            if (result == null) return null;

            int splitKey  = (Integer) result[0];
            Node newChild = (Node) result[1];
            internal.keys.add(idx, splitKey);
            internal.children.add(idx + 1, newChild);

            if (internal.keys.size() < ORDER) return null;
            return splitInternal(internal);
        }
    }

    private Object[] splitLeaf(LeafNode leaf) {
        int mid = leaf.keys.size() / 2;
        LeafNode newLeaf = new LeafNode();
        newLeaf.keys.addAll(leaf.keys.subList(mid, leaf.keys.size()));
        newLeaf.values.addAll(leaf.values.subList(mid, leaf.values.size()));
        leaf.keys   = new ArrayList<>(leaf.keys.subList(0, mid));
        leaf.values = new ArrayList<>(leaf.values.subList(0, mid));
        newLeaf.next = leaf.next;
        leaf.next    = newLeaf;
        return new Object[]{newLeaf.keys.get(0), newLeaf};
    }

    private Object[] splitInternal(InternalNode node) {
        int mid = node.keys.size() / 2;
        int splitKey = node.keys.get(mid);
        InternalNode newNode = new InternalNode();
        newNode.keys.addAll(node.keys.subList(mid + 1, node.keys.size()));
        newNode.children.addAll(node.children.subList(mid + 1, node.children.size()));
        node.keys     = new ArrayList<>(node.keys.subList(0, mid));
        node.children = new ArrayList<>(node.children.subList(0, mid + 1));
        return new Object[]{splitKey, newNode};
    }

    // ── Search ────────────────────────────────────────────────────────────────
    public String search(int key) {
        LeafNode leaf = findLeaf(key);
        int idx = leaf.keys.indexOf(key);
        return idx >= 0 ? leaf.values.get(idx) : null;
    }

    private LeafNode findLeaf(int key) {
        Node node = root;
        while (!node.isLeaf()) {
            InternalNode internal = (InternalNode) node;
            node = internal.children.get(upperBound(internal.keys, key));
        }
        return (LeafNode) node;
    }

    // ── Range Query ───────────────────────────────────────────────────────────
    public List<String> rangeQuery(int lo, int hi) {
        List<String> result = new ArrayList<>();
        LeafNode leaf = findLeaf(lo);
        while (leaf != null) {
            for (int i = 0; i < leaf.keys.size(); i++) {
                int k = leaf.keys.get(i);
                if (k > hi) return result;
                if (k >= lo) result.add(leaf.keys.get(i) + " → " + leaf.values.get(i));
            }
            leaf = leaf.next;
        }
        return result;
    }

    // ── All entries ───────────────────────────────────────────────────────────
    public List<String> getAllEntries() {
        return rangeQuery(Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    // ── Helper ────────────────────────────────────────────────────────────────
    private int upperBound(List<Integer> keys, int key) {
        int lo = 0, hi = keys.size();
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (keys.get(mid) <= key) lo = mid + 1;
            else hi = mid;
        }
        return lo;
    }
}
