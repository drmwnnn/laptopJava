package laptopfinder.model;

import java.util.List;

/** Hasil satu kali pencarian: ketemu atau tidak, posisinya, dan jumlah langkah (jumlah perbandingan). */
public final class SearchOutcome {
    public final boolean found;
    public final int index;
    public final int steps;
    public final List<TraceStep> trace;
    public final boolean traceTruncated;

    public SearchOutcome(boolean found, int index, int steps, List<TraceStep> trace, boolean traceTruncated) {
        this.found = found;
        this.index = index;
        this.steps = steps;
        this.trace = trace;
        this.traceTruncated = traceTruncated;
    }
}
