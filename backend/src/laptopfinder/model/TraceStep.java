package laptopfinder.model;

import java.util.LinkedHashMap;
import java.util.Map;

/** Satu baris jejak langkah pencarian (hanya untuk ditampilkan di web). */
public final class TraceStep {
    public final int step;
    public final int index;
    /** low dan high hanya dipakai Binary Search (null untuk Linear Search). */
    public final Integer low;
    public final Integer high;
    public final String product;
    /** match = cocok, skip = tidak cocok (linear), left/right = target di sisi kiri/kanan (binary). */
    public final String result;

    public TraceStep(int step, int index, Integer low, Integer high, String product, String result) {
        this.step = step;
        this.index = index;
        this.low = low;
        this.high = high;
        this.product = product;
        this.result = result;
    }

    public Map<String, Object> toMap() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("step", step);
        m.put("index", index);
        if (low != null) m.put("low", low);
        if (high != null) m.put("high", high);
        m.put("product", product);
        m.put("result", result);
        return m;
    }
}
