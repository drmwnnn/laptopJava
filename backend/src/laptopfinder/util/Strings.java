package laptopfinder.util;

import java.util.Locale;

public final class Strings {
    private Strings() {
    }

    /** Rapikan keyword: trim, satukan spasi ganda, huruf kecil. */
    public static String normalizeKey(String text) {
        return text.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    /**
     * Perbandingan string buatan sendiri (per karakter, berdasarkan kode karakter).
     * Mengembalikan -1 jika a < b, 0 jika sama, 1 jika a > b.
     * Tidak memakai String.compareTo / equals bawaan Java.
     */
    public static int compareStrings(String a, String b) {
        int limit = a.length() < b.length() ? a.length() : b.length();
        for (int i = 0; i < limit; i++) {
            char ca = a.charAt(i);
            char cb = b.charAt(i);
            if (ca != cb) return ca < cb ? -1 : 1;
        }
        if (a.length() == b.length()) return 0;
        return a.length() < b.length() ? -1 : 1;
    }
}
