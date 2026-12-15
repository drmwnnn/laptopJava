package laptopfinder.strategies;

import laptopfinder.model.Laptop;
import laptopfinder.util.Strings;

/**
 * Merge Sort buatan sendiri (stabil, O(n log n)) untuk mengurutkan berdasarkan Product.
 * Dipakai sebagai langkah persiapan sebelum Binary Search.
 */
public final class MergeSort {
    private MergeSort() {
    }

    public static Laptop[] sortByProduct(Laptop[] input) {
        Laptop[] data = input.clone();
        Laptop[] aux = new Laptop[data.length];
        sortRange(data, aux, 0, data.length - 1);
        return data;
    }

    private static void sortRange(Laptop[] data, Laptop[] aux, int lo, int hi) {
        if (lo >= hi) return;
        int mid = lo + (hi - lo) / 2;
        sortRange(data, aux, lo, mid);
        sortRange(data, aux, mid + 1, hi);
        merge(data, aux, lo, mid, hi);
    }

    private static void merge(Laptop[] data, Laptop[] aux, int lo, int mid, int hi) {
        int i = lo;
        int j = mid + 1;
        int k = lo;
        while (i <= mid && j <= hi) {
            // "< 0" (bukan "<= 0") menjaga urutan data yang sama (stabil)
            if (Strings.compareStrings(data[j].productKey, data[i].productKey) < 0) aux[k++] = data[j++];
            else aux[k++] = data[i++];
        }
        while (i <= mid) aux[k++] = data[i++];
        while (j <= hi) aux[k++] = data[j++];
        for (int t = lo; t <= hi; t++) data[t] = aux[t];
    }
}
