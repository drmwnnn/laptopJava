package laptopfinder.strategies;

import java.util.ArrayList;
import java.util.List;
import laptopfinder.model.Laptop;
import laptopfinder.model.SearchOutcome;
import laptopfinder.model.TraceStep;
import laptopfinder.util.Strings;

/** Linear Search (ITERATIF): periksa data satu per satu dari indeks 0. O(n). */
public class LinearSearch implements SearchStrategy {
    private static final int MAX_TRACE = 30;

    @Override
    public String id() {
        return "linear";
    }

    @Override
    public String label() {
        return "Linear Search (Iteratif)";
    }

    @Override
    public boolean requiresSorted() {
        return false;
    }

    @Override
    public SearchOutcome search(Laptop[] items, String key, boolean collectTrace) {
        List<TraceStep> trace = new ArrayList<>();
        int steps = 0;
        boolean truncated = false;

        for (int i = 0; i < items.length; i++) {
            steps++; // 1 langkah = 1 perbandingan Product
            boolean isMatch = Strings.compareStrings(items[i].productKey, key) == 0; // <- COP (basic operation)

            if (collectTrace) {
                TraceStep entry = new TraceStep(steps, i, null, null, items[i].product, isMatch ? "match" : "skip");
                if (trace.size() < MAX_TRACE) {
                    trace.add(entry);
                } else {
                    truncated = true;
                    if (isMatch) trace.set(trace.size() - 1, entry); // selalu tampilkan langkah terakhir
                }
            }

            if (isMatch) return new SearchOutcome(true, i, steps, trace, truncated);
        }

        return new SearchOutcome(false, -1, steps, trace, truncated);
    }
}
