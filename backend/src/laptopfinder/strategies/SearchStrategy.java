package laptopfinder.strategies;

import laptopfinder.model.Laptop;
import laptopfinder.model.SearchOutcome;

/**
 * Kontrak (interface) Strategy Pattern.
 * Semua algoritma pencarian harus mengikuti kontrak ini sehingga
 * bisa ditukar tanpa mengubah kode pemanggil.
 */
public interface SearchStrategy {
    String id();

    String label();

    /** true jika algoritma mensyaratkan data terurut berdasarkan Product. */
    boolean requiresSorted();

    SearchOutcome search(Laptop[] items, String key, boolean collectTrace);

    default SearchOutcome search(Laptop[] items, String key) {
        return search(items, key, false);
    }
}
