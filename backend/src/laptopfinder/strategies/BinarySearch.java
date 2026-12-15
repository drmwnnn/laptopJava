package laptopfinder.strategies;

import java.util.ArrayList;
import java.util.List;
import laptopfinder.model.Laptop;
import laptopfinder.model.SearchOutcome;
import laptopfinder.model.TraceStep;
import laptopfinder.util.Strings;

/**
 * Binary Search (REKURSIF): setiap pemanggilan membuang separuh ruang pencarian.
 * Data WAJIB sudah terurut naik berdasarkan Product. O(log n).
 */
public class BinarySearch implements SearchStrategy {

    /** Wadah untuk menyimpan jumlah langkah dan jejak selama rekursi berjalan. */
    private static final class Context {
        int steps = 0;
        final List<TraceStep> trace = new ArrayList<>();
        final boolean collect;

        Context(boolean collect) {
            this.collect = collect;
        }
    }

    @Override
    public String id() {
        return "binary";
    }

    @Override
    public String label() {
        return "Binary Search (Rekursif)";
    }

    @Override
    public boolean requiresSorted() {
        return true;
    }

    @Override
    public SearchOutcome search(Laptop[] items, String key, boolean collectTrace) {
        Context ctx = new Context(collectTrace);
        int index = searchRecursive(items, key, 0, items.length - 1, ctx);
        return new SearchOutcome(index != -1, index, ctx.steps, ctx.trace, false);
    }

    private int searchRecursive(Laptop[] items, String key, int low, int high, Context ctx) {
        // Basis rekursi: ruang pencarian habis -> tidak ditemukan
        if (low > high) return -1;

        int mid = low + (high - low) / 2;
        ctx.steps++; // 1 langkah = 1 perbandingan Product
        int cmp = Strings.compareStrings(items[mid].productKey, key); // <- COP (basic operation)

        if (ctx.collect) {
            ctx.trace.add(new TraceStep(ctx.steps, mid, low, high, items[mid].product,
                    cmp == 0 ? "match" : cmp > 0 ? "left" : "right"));
        }

        if (cmp == 0) return mid; // basis rekursi: ketemu
        if (cmp > 0) return searchRecursive(items, key, low, mid - 1, ctx); // target di kiri
        return searchRecursive(items, key, mid + 1, high, ctx); // target di kanan
    }
}
