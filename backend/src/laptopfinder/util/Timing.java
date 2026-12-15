package laptopfinder.util;

public final class Timing {
    private Timing() {
    }

    /** Rata-rata waktu eksekusi (ms) dari fn yang dijalankan `repeats` kali. */
    public static double averageTimeMs(Runnable fn, int repeats) {
        fn.run(); // warm-up
        long start = System.nanoTime();
        for (int i = 0; i < repeats; i++) fn.run();
        return (System.nanoTime() - start) / 1_000_000.0 / repeats;
    }
}
