package com.edugraph.tree;

import java.util.ArrayList;
import java.util.List;

/**
 * Binary Search Tree — used for course/student lookups.
 */
public class BST<T extends Comparable<T>> {

    private BSTNode<T> root;

    // ── Insert ────────────────────────────────────────────────────────────────
    public void insert(T data) {
        root = insertRec(root, data);
    }

    private BSTNode<T> insertRec(BSTNode<T> node, T data) {
        if (node == null) return new BSTNode<>(data);
        int cmp = data.compareTo(node.data);
        if (cmp < 0)      node.left  = insertRec(node.left,  data);
        else if (cmp > 0) node.right = insertRec(node.right, data);
        return node;
    }

    // ── Search ────────────────────────────────────────────────────────────────
    public boolean search(T data) {
        return searchRec(root, data);
    }

    private boolean searchRec(BSTNode<T> node, T data) {
        if (node == null) return false;
        int cmp = data.compareTo(node.data);
        if (cmp == 0) return true;
        return cmp < 0 ? searchRec(node.left, data) : searchRec(node.right, data);
    }

    // ── In-order traversal ────────────────────────────────────────────────────
    public List<T> inOrder() {
        List<T> result = new ArrayList<>();
        inOrderRec(root, result);
        return result;
    }

    private void inOrderRec(BSTNode<T> node, List<T> result) {
        if (node == null) return;
        inOrderRec(node.left, result);
        result.add(node.data);
        inOrderRec(node.right, result);
    }

    /** Returns the height of the tree. */
    public int height() { return heightRec(root); }

    private int heightRec(BSTNode<T> node) {
        if (node == null) return 0;
        return 1 + Math.max(heightRec(node.left), heightRec(node.right));
    }
}
