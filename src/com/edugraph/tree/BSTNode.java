package com.edugraph.tree;

/**
 * Generic Binary Search Tree node.
 */
public class BSTNode<T extends Comparable<T>> {
    T data;
    BSTNode<T> left, right;

    BSTNode(T data) { this.data = data; }
}
