package com.edugraph.algorithms;

/**
 * Merge Sort, Heap Sort, and Quick Sort implementations.
 */
public class SortingAlgorithms {

    // ── Merge Sort ────────────────────────────────────────────────────────────
    /** Sorts arr[] in descending order using Merge Sort. O(n log n) */
    public static void mergeSort(double[] arr, int left, int right) {
        if (left >= right) return;
        int mid = (left + right) / 2;
        mergeSort(arr, left, mid);
        mergeSort(arr, mid + 1, right);
        merge(arr, left, mid, right);
    }

    private static void merge(double[] arr, int left, int mid, int right) {
        double[] L = new double[mid - left + 1];
        double[] R = new double[right - mid];
        System.arraycopy(arr, left,      L, 0, L.length);
        System.arraycopy(arr, mid + 1,   R, 0, R.length);

        int i = 0, j = 0, k = left;
        while (i < L.length && j < R.length)
            arr[k++] = (L[i] >= R[j]) ? L[i++] : R[j++];   // descending
        while (i < L.length) arr[k++] = L[i++];
        while (j < R.length) arr[k++] = R[j++];
    }

    // ── Heap Sort ─────────────────────────────────────────────────────────────
    /** Sorts arr[] in ascending order using Heap Sort. O(n log n) */
    public static void heapSort(int[] arr) {
        int n = arr.length;
        for (int i = n / 2 - 1; i >= 0; i--) heapify(arr, n, i);
        for (int i = n - 1; i > 0; i--) {
            int tmp = arr[0]; arr[0] = arr[i]; arr[i] = tmp;
            heapify(arr, i, 0);
        }
    }

    private static void heapify(int[] arr, int n, int i) {
        int largest = i, l = 2 * i + 1, r = 2 * i + 2;
        if (l < n && arr[l] > arr[largest]) largest = l;
        if (r < n && arr[r] > arr[largest]) largest = r;
        if (largest != i) {
            int tmp = arr[i]; arr[i] = arr[largest]; arr[largest] = tmp;
            heapify(arr, n, largest);
        }
    }

    // ── Quick Sort ────────────────────────────────────────────────────────────
    /** Sorts arr[] in ascending order using Quick Sort. O(n log n) avg */
    public static void quickSort(int[] arr, int low, int high) {
        if (low < high) {
            int pi = partition(arr, low, high);
            quickSort(arr, low, pi - 1);
            quickSort(arr, pi + 1, high);
        }
    }

    private static int partition(int[] arr, int low, int high) {
        int pivot = arr[high], i = low - 1;
        for (int j = low; j < high; j++) {
            if (arr[j] <= pivot) {
                i++;
                int tmp = arr[i]; arr[i] = arr[j]; arr[j] = tmp;
            }
        }
        int tmp = arr[i + 1]; arr[i + 1] = arr[high]; arr[high] = tmp;
        return i + 1;
    }

    // ── Generic object sort (students by CGPA) ────────────────────────────────
    /** Quick-sort on parallel arrays: keys (double) and labels (String). Descending. */
    public static void quickSortDesc(double[] keys, String[] labels, int low, int high) {
        if (low < high) {
            int pi = partitionDesc(keys, labels, low, high);
            quickSortDesc(keys, labels, low, pi - 1);
            quickSortDesc(keys, labels, pi + 1, high);
        }
    }

    private static int partitionDesc(double[] keys, String[] labels, int low, int high) {
        double pivot = keys[high]; int i = low - 1;
        for (int j = low; j < high; j++) {
            if (keys[j] >= pivot) {
                i++;
                double tmpK = keys[i]; keys[i] = keys[j]; keys[j] = tmpK;
                String tmpL = labels[i]; labels[i] = labels[j]; labels[j] = tmpL;
            }
        }
        i++;
        double tmpK = keys[i]; keys[i] = keys[high]; keys[high] = tmpK;
        String tmpL = labels[i]; labels[i] = labels[high]; labels[high] = tmpL;
        return i;
    }
}
