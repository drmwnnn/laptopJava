package laptopfinder.tests;

import java.util.List;
import laptopfinder.model.Laptop;
import laptopfinder.model.SearchOutcome;
import laptopfinder.strategies.BinarySearch;
import laptopfinder.strategies.LinearSearch;
import laptopfinder.strategies.MergeSort;
import laptopfinder.strategies.SearchContext;
import laptopfinder.util.Csv;
import laptopfinder.util.Json;
import laptopfinder.util.Strings;

/** Tes sederhana tanpa library (JUnit tidak dipakai). Jalankan lewat test.bat / test.sh. */
public class AlgorithmsTest {
    private static int passed = 0;
    private static int failed = 0;

    private static void check(boolean ok, String name) {
        if (ok) {
            passed++;
            System.out.println("  OK    " + name);
        } else {
            failed++;
            System.out.println("  GAGAL " + name);
        }
    }

    private static Laptop[] make(String[] names) {
        Laptop[] out = new Laptop[names.length];
        for (int i = 0; i < names.length; i++) {
            out[i] = new Laptop(i + 1, "X", names[i], "Notebook", 14, "", "", "8GB", "", "", "", "", 1, i, Strings.normalizeKey(names[i]));
        }
        return out;
    }

    public static void main(String[] args) {
        String[] names = {"Zeta 9", "Alpha 1", "Mango 5", "Beta 2", "Kilo 7", "Delta 4", "Echo 3", "Gamma 8", "Omega 6", "Sigma 0"};
        Laptop[] raw = make(names);
        Laptop[] sorted = MergeSort.sortByProduct(raw);

        System.out.println("compareStrings");
        check(Strings.compareStrings("a", "b") == -1, "a < b");
        check(Strings.compareStrings("b", "a") == 1, "b > a");
        check(Strings.compareStrings("abc", "abc") == 0, "abc == abc");
        check(Strings.compareStrings("ab", "abc") == -1, "ab < abc");

        System.out.println("Merge Sort");
        boolean ascending = true;
        for (int i = 1; i < sorted.length; i++) {
            if (Strings.compareStrings(sorted[i - 1].productKey, sorted[i].productKey) > 0) ascending = false;
        }
        check(ascending && sorted.length == raw.length, "terurut naik berdasarkan Product");

        System.out.println("Linear Search");
        SearchOutcome r1 = new LinearSearch().search(raw, Strings.normalizeKey("Kilo 7"));
        check(r1.found && r1.index == 4 && r1.steps == 5, "ketemu: langkah = indeks + 1");
        SearchOutcome r2 = new LinearSearch().search(raw, "tidak ada");
        check(!r2.found && r2.steps == raw.length, "tidak ketemu: n langkah");

        System.out.println("Binary Search");
        BinarySearch bs = new BinarySearch();
        boolean allFound = true;
        for (Laptop l : sorted) {
            SearchOutcome r = bs.search(sorted, l.productKey);
            if (!r.found || !sorted[r.index].productKey.equals(l.productKey)) allFound = false;
        }
        check(allFound, "ketemu pada semua elemen");
        SearchOutcome r3 = bs.search(sorted, "zzz");
        int maxSteps = (int) Math.floor(Math.log(sorted.length) / Math.log(2)) + 1;
        check(!r3.found && r3.steps <= maxSteps, "tidak ketemu: maksimal floor(log2 n)+1 langkah (" + r3.steps + " <= " + maxSteps + ")");

        System.out.println("Strategy Pattern");
        SearchContext ctx = new SearchContext(new LinearSearch());
        SearchOutcome a = ctx.execute(raw, "echo 3");
        ctx.setStrategy(new BinarySearch());
        SearchOutcome b = ctx.execute(sorted, "echo 3");
        check(raw[a.index].product.equals(sorted[b.index].product), "dua algoritma bisa ditukar lewat context yang sama");

        System.out.println("Worst case sesuai rumus (n = 100..1000)");
        int[] ns = {100, 200, 400, 600, 800, 1000};
        int[] expected = {7, 8, 9, 10, 10, 10};
        for (int k = 0; k < ns.length; k++) {
            String[] nm = new String[ns[k]];
            for (int i = 0; i < nm.length; i++) nm[i] = String.format("laptop %05d", i);
            Laptop[] data = make(nm);
            int lin = new LinearSearch().search(data, "zzzz").steps;
            int bin = bs.search(data, "zzzz").steps;
            check(lin == ns[k] && bin == expected[k], "n=" + ns[k] + ": linear=" + lin + " binary=" + bin);
        }

        System.out.println("CSV dan JSON");
        List<List<String>> rows = Csv.parse("a,b\n\"x,1\",\"y\"\"z\"\n");
        check(rows.size() == 2 && rows.get(1).get(0).equals("x,1") && rows.get(1).get(1).equals("y\"z"), "parser CSV mendukung kutip dan koma");
        Object parsed = Json.parse("{\"k\":\"a\\nb\",\"n\":[1,2.5,true,null]}");
        check(Json.stringify(parsed).equals("{\"k\":\"a\\nb\",\"n\":[1,2.5,true,null]}"), "JSON parse lalu stringify");

        System.out.println();
        System.out.println(passed + " lulus, " + failed + " gagal");
        if (failed > 0) System.exit(1);
    }
}
