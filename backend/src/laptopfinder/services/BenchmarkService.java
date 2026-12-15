package laptopfinder.services;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import laptopfinder.data.DatasetStore;
import laptopfinder.model.Laptop;
import laptopfinder.strategies.MergeSort;
import laptopfinder.strategies.SearchStrategy;
import laptopfinder.util.Strings;

/** Pengujian best / average / worst case dengan berbagai ukuran input (n). */
public final class BenchmarkService {
    private BenchmarkService() {
    }

    /** Ukuran input (n) yang diuji. */
    public static final int[] SIZES = {100, 200, 400, 600, 800, 1000};

    private static final int REPEATS = 100;
    private static final int ROUNDS = 7;
    private static final int AVG_TARGETS = 20;
    private static final String MISSING_KEY = "zzzz-produk-tidak-ada";

    private static volatile long sink = 0;

    private static final String ARROW = " \u2192 "; // tanda panah
    private static final String LOG2 = "log\u2082";
    private static final String FLOOR_LOG = "\u230Alog\u2082 n\u230B";

    private static Map<String, String> info(String title, String description, String linearCase, String binaryCase) {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("title", title);
        m.put("description", description);
        m.put("linearCase", linearCase);
        m.put("binaryCase", binaryCase);
        return m;
    }

    private static Map<String, String> scenarioInfo(String scenario) {
        switch (scenario) {
            case "best":
                return info("Best Case",
                        "Data yang dicari langsung ketemu pada perbandingan pertama.",
                        "Target berada di indeks pertama (indeks 0)" + ARROW + "1 langkah.",
                        "Target berada tepat di tengah data terurut" + ARROW + "1 langkah.");
            case "average":
                return info("Average Case",
                        "Rata-rata dari 20 target yang tersebar merata di seluruh data.",
                        "Target tersebar merata" + ARROW + "rata-rata sekitar n/2 langkah.",
                        "Target tersebar merata" + ARROW + "rata-rata mendekati " + LOG2 + "(n) langkah.");
            default:
                return info("Worst Case",
                        "Data yang dicari tidak ada, sehingga seluruh kemungkinan harus diperiksa.",
                        "Target tidak ada" + ARROW + "seluruh n data diperiksa.",
                        "Target tidak ada" + ARROW + "ruang pencarian dibelah sampai habis (" + FLOOR_LOG + " + 1 langkah).");
        }
    }

    /** Pseudo-random deterministik (mulberry32) supaya hasil pengujian bisa diulang. */
    private static final class SeededRandom {
        private int a;

        SeededRandom(int seed) {
            this.a = seed;
        }

        double next() {
            a += 0x6d2b79f5;
            int t = a;
            t = (t ^ (t >>> 15)) * (1 | t);
            t = (t + (t ^ (t >>> 7)) * (61 | t)) ^ t;
            return ((t ^ (t >>> 14)) & 0xFFFFFFFFL) / 4294967296.0;
        }
    }

    /** Ambil n data dari dataset (diduplikasi bila kurang), lalu diacak secara deterministik. */
    private static Laptop[] buildDataset(int n) {
        Laptop[] base = DatasetStore.INSTANCE.raw;
        Laptop[] items = new Laptop[n];
        for (int i = 0; i < n; i++) {
            Laptop src = base[i % base.length];
            int cycle = i / base.length;
            String product = cycle == 0 ? src.product : src.product + " (" + (cycle + 1) + ")";
            items[i] = src.copyWith(i + 1, product, Strings.normalizeKey(product), src.originalIndex);
        }
        SeededRandom rand = new SeededRandom(n);
        for (int i = items.length - 1; i > 0; i--) {
            int j = (int) Math.floor(rand.next() * (i + 1));
            Laptop tmp = items[i];
            items[i] = items[j];
            items[j] = tmp;
        }
        Laptop[] result = new Laptop[n];
        for (int idx = 0; idx < n; idx++) {
            Laptop it = items[idx];
            result[idx] = it.copyWith(it.id, it.product, it.productKey, idx);
        }
        return result;
    }

    /** Pasangan daftar kunci pencarian untuk Linear dan Binary. */
    private static final class Targets {
        final List<String> linear;
        final List<String> binary;

        Targets(List<String> linear, List<String> binary) {
            this.linear = linear;
            this.binary = binary;
        }
    }

    private static Targets targetsFor(String scenario, Laptop[] unsorted, Laptop[] sorted) {
        int n = unsorted.length;
        if (scenario.equals("best")) {
            return new Targets(Arrays.asList(unsorted[0].productKey), Arrays.asList(sorted[(n - 1) / 2].productKey));
        }
        if (scenario.equals("worst")) {
            return new Targets(Arrays.asList(MISSING_KEY), Arrays.asList(MISSING_KEY));
        }
        List<String> keys = new ArrayList<>();
        for (int i = 0; i < AVG_TARGETS; i++) {
            keys.add(unsorted[(int) Math.floor(((i + 0.5) * n) / AVG_TARGETS)].productKey);
        }
        return new Targets(keys, keys);
    }

    private static Map<String, Object> measure(SearchStrategy strategy, Laptop[] items, List<String> keys) {
        // Jumlah langkah = jumlah perbandingan (cop), dirata-ratakan untuk semua target.
        long totalSteps = 0;
        for (String k : keys) totalSteps += strategy.search(items, k).steps;

        // Beberapa putaran pengukuran lalu ambil median -> lebih stabil terhadap JIT warm-up dan noise OS.
        double[] rounds = new double[ROUNDS + 1];
        for (int round = 0; round < ROUNDS + 1; round++) {
            long start = System.nanoTime();
            long local = 0;
            for (int r = 0; r < REPEATS; r++) {
                for (String k : keys) local += strategy.search(items, k).steps;
            }
            sink += local;
            rounds[round] = (System.nanoTime() - start) / 1_000_000.0 / (REPEATS * keys.size());
        }
        double[] kept = Arrays.copyOfRange(rounds, 1, rounds.length); // putaran pertama = warm-up, dibuang
        Arrays.sort(kept);

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("timeMs", kept[kept.length / 2]);
        m.put("steps", (double) totalSteps / keys.size());
        return m;
    }

    private static double measureSort(Laptop[] items) {
        int runs = 20;
        for (int i = 0; i < 3; i++) sink += MergeSort.sortByProduct(items).length; // warm-up
        long start = System.nanoTime();
        for (int i = 0; i < runs; i++) sink += MergeSort.sortByProduct(items).length;
        return (System.nanoTime() - start) / 1_000_000.0 / runs;
    }

    public static synchronized Map<String, Object> runBenchmark(String scenario) {
        List<Object> results = new ArrayList<>();
        for (int n : SIZES) {
            Laptop[] unsorted = buildDataset(n);
            Laptop[] sorted = MergeSort.sortByProduct(unsorted);
            Targets keys = targetsFor(scenario, unsorted, sorted);

            Map<String, Object> linear = measure(SearchService.STRATEGIES.get("linear"), unsorted, keys.linear);
            Map<String, Object> binary = measure(SearchService.STRATEGIES.get("binary"), sorted, keys.binary);
            binary.put("sortTimeMs", measureSort(unsorted));

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("n", n);
            row.put("linear", linear);
            row.put("binary", binary);
            results.add(row);
        }

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("scenario", scenario);
        res.put("info", scenarioInfo(scenario));
        res.put("results", results);
        return res;
    }
}
