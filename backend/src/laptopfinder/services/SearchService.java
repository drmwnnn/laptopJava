package laptopfinder.services;

import java.util.LinkedHashMap;
import java.util.Map;
import laptopfinder.data.DatasetStore;
import laptopfinder.model.Laptop;
import laptopfinder.model.SearchOutcome;
import laptopfinder.model.TraceStep;
import laptopfinder.strategies.BinarySearch;
import laptopfinder.strategies.LinearSearch;
import laptopfinder.strategies.SearchContext;
import laptopfinder.strategies.SearchStrategy;
import laptopfinder.util.Strings;
import laptopfinder.util.Timing;
import java.util.ArrayList;
import java.util.List;

public final class SearchService {
    private SearchService() {
    }

    /** Daftar algoritma yang tersedia (urutan: linear, lalu binary). */
    public static final Map<String, SearchStrategy> STRATEGIES = new LinkedHashMap<>();

    static {
        STRATEGIES.put("linear", new LinearSearch());
        STRATEGIES.put("binary", new BinarySearch());
    }

    private static final int TIMING_REPEATS = 200;
    private static volatile int sink = 0;

    public static synchronized Map<String, Object> runSearch(String keyword, String algorithm) {
        DatasetStore store = DatasetStore.INSTANCE;
        SearchContext context = new SearchContext(STRATEGIES.get(algorithm));
        SearchStrategy strategy = context.getStrategy();

        // Pemanggil tidak peduli algoritma apa yang dipakai; ia hanya mengikuti kontrak.
        final Laptop[] items = strategy.requiresSorted() ? store.sorted : store.raw;
        final String key = Strings.normalizeKey(keyword);

        SearchOutcome outcome = context.execute(items, key, true);
        // Waktu dirata-ratakan dari banyak pengulangan karena 1x pencarian terlalu singkat untuk diukur akurat.
        double timeMs = Timing.averageTimeMs(() -> sink += context.execute(items, key, false).steps, TIMING_REPEATS);

        List<Object> trace = new ArrayList<>();
        for (TraceStep t : outcome.trace) trace.add(t.toMap());

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("algorithm", strategy.id());
        res.put("algorithmLabel", strategy.label());
        res.put("keyword", keyword);
        res.put("found", outcome.found);
        res.put("laptop", outcome.found ? items[outcome.index].toMap() : null);
        res.put("index", outcome.index);
        res.put("steps", outcome.steps);
        res.put("timeMs", timeMs);
        res.put("sortTimeMs", strategy.requiresSorted() ? (Object) store.sortTimeMs : null);
        res.put("datasetSize", items.length);
        res.put("trace", trace);
        res.put("traceTruncated", outcome.traceTruncated);
        return res;
    }
}
