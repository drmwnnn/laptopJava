package laptopfinder.data;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.TreeSet;
import laptopfinder.model.Laptop;
import laptopfinder.strategies.MergeSort;
import laptopfinder.util.Csv;
import laptopfinder.util.Strings;

/** Penyimpan dataset: data urutan asli (raw) dan data yang sudah diurutkan (sorted) untuk Binary Search. */
public class DatasetStore {
    public static final DatasetStore INSTANCE = new DatasetStore();

    public Laptop[] raw = new Laptop[0];
    public Laptop[] sorted = new Laptop[0];
    public double sortTimeMs = 0;
    public String source = "sample";
    public List<String> companies = new ArrayList<>();

    public void load() {
        Path csvPath = findCsv();

        if (csvPath != null) {
            try {
                raw = loadFromCsv(csvPath);
                source = "csv";
            } catch (IOException e) {
                throw new RuntimeException("Gagal membaca " + csvPath + ": " + e.getMessage(), e);
            }
        } else {
            raw = new Laptop[SampleData.ROWS.length];
            for (int i = 0; i < raw.length; i++) {
                raw[i] = rowToLaptop(SampleData.ROWS[i].split("\\|", -1), i);
            }
            source = "sample";
            System.out.println("[dataset] data/laptop_price.csv tidak ditemukan, memakai " + raw.length + " data contoh.");
        }

        // Data untuk Binary Search diurutkan sekali di awal (biaya sorting diukur di sini).
        int runs = 5;
        long start = System.nanoTime();
        for (int i = 0; i < runs; i++) sorted = MergeSort.sortByProduct(raw);
        sortTimeMs = (System.nanoTime() - start) / 1_000_000.0 / runs;

        TreeSet<String> unique = new TreeSet<>();
        for (Laptop l : raw) unique.add(l.company);
        companies = new ArrayList<>(unique);

        System.out.println(String.format(Locale.ROOT, "[dataset] %d laptop dimuat (%s), sorting %.3f ms", raw.length, source, sortTimeMs));
    }

    private static Path findCsv() {
        String env = System.getenv("LAPTOP_CSV");
        if (env != null && !env.isEmpty()) {
            Path p = Paths.get(env);
            return Files.exists(p) ? p : null;
        }
        String[] candidates = {"data/laptop_price.csv", "backend/data/laptop_price.csv"};
        for (String c : candidates) {
            Path p = Paths.get(c);
            if (Files.exists(p)) return p;
        }
        return null;
    }

    private static Laptop[] loadFromCsv(Path file) throws IOException {
        byte[] buf = Files.readAllBytes(file);
        String text = new String(buf, StandardCharsets.UTF_8);
        if (text.indexOf('\uFFFD') >= 0) text = new String(buf, StandardCharsets.ISO_8859_1); // dataset Kaggle ber-encoding ISO-8859-1
        if (!text.isEmpty() && text.charAt(0) == 0xFEFF) text = text.substring(1);

        List<List<String>> rows = Csv.parse(text);
        List<String> header = new ArrayList<>();
        for (String h : rows.get(0)) header.add(h.trim().toLowerCase(Locale.ROOT));

        int iCompany = header.indexOf("company");
        int iProduct = header.indexOf("product");
        int iType = header.indexOf("typename");
        int iInches = header.indexOf("inches");
        int iRes = header.indexOf("screenresolution");
        int iCpu = header.indexOf("cpu");
        int iRam = header.indexOf("ram");
        int iMemory = header.indexOf("memory");
        int iGpu = header.indexOf("gpu");
        int iOs = header.indexOf("opsys");
        int iWeight = header.indexOf("weight");
        int iPrice = -1;
        for (int i = 0; i < header.size(); i++) {
            if (header.get(i).startsWith("price")) {
                iPrice = i;
                break;
            }
        }
        if (iProduct < 0 || iCompany < 0) throw new IllegalStateException("CSV tidak memiliki kolom Company/Product");

        List<Laptop> out = new ArrayList<>();
        for (int r = 1; r < rows.size(); r++) {
            List<String> c = rows.get(r);
            String[] f = {
                cell(c, iCompany), cell(c, iProduct), cell(c, iType), cell(c, iInches), cell(c, iRes), cell(c, iCpu),
                cell(c, iRam), cell(c, iMemory), cell(c, iGpu), cell(c, iOs), cell(c, iWeight), cell(c, iPrice),
            };
            out.add(rowToLaptop(f, out.size()));
        }
        return out.toArray(new Laptop[0]);
    }

    private static String cell(List<String> row, int idx) {
        if (idx < 0 || idx >= row.size()) return "";
        return row.get(idx);
    }

    private static double toNumber(String s) {
        if (s == null || s.trim().isEmpty()) return 0;
        try {
            return Double.parseDouble(s.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static String at(String[] f, int i) {
        return i < f.length && f[i] != null ? f[i].trim() : "";
    }

    private static Laptop rowToLaptop(String[] f, int index) {
        String product = at(f, 1);
        return new Laptop(
                index + 1,
                at(f, 0),
                product,
                at(f, 2),
                toNumber(at(f, 3)),
                at(f, 4),
                at(f, 5),
                at(f, 6),
                at(f, 7),
                at(f, 8),
                at(f, 9),
                at(f, 10),
                toNumber(at(f, 11)),
                index,
                Strings.normalizeKey(product));
    }
}
