package laptopfinder.strategies;

import laptopfinder.model.Laptop;
import laptopfinder.model.SearchOutcome;

/** Context: pemanggil hanya bergantung pada SearchStrategy, bukan algoritma konkret. */
public class SearchContext {
    private SearchStrategy strategy;

    public SearchContext(SearchStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(SearchStrategy strategy) {
        this.strategy = strategy;
    }

    public SearchStrategy getStrategy() {
        return strategy;
    }

    public SearchOutcome execute(Laptop[] items, String key, boolean collectTrace) {
        return strategy.search(items, key, collectTrace);
    }

    public SearchOutcome execute(Laptop[] items, String key) {
        return strategy.search(items, key, false);
    }
}
