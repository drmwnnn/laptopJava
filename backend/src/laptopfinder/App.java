package laptopfinder;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import laptopfinder.data.DatasetStore;
import laptopfinder.model.Laptop;
import laptopfinder.services.BenchmarkService;
import laptopfinder.services.SearchService;
import laptopfinder.strategies.SearchStrategy;
import laptopfinder.util.Json;

/** Server REST API memakai HttpServer bawaan JDK (tanpa framework / library luar). */
public class App {
    private final DatasetStore store = DatasetStore.INSTANCE;

    public void start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", this::handle);
        server.setExecutor(Executors.newFixedThreadPool(4));
        server.start();
        System.out.println("Backend berjalan di http://localhost:" + port);
    }

    private void handle(HttpExchange ex) throws IOException {
        try {
            route(ex);
        } catch (Exception e) {
            e.printStackTrace();
            send(ex, 500, error("Terjadi kesalahan di server: " + e.getMessage()));
        }
    }

    private void route(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        String path = ex.getRequestURI().getPath();

        if (method.equals("OPTIONS")) {
            addCors(ex);
            ex.sendResponseHeaders(204, -1);
            ex.close();
            return;
        }

        if (method.equals("GET") && path.equals("/api/health")) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("status", "ok");
            send(ex, 200, m);
        } else if (method.equals("GET") && path.equals("/api/meta")) {
            send(ex, 200, meta());
        } else if (method.equals("GET") && path.equals("/api/products")) {
            send(ex, 200, products());
        } else if (method.equals("GET") && path.equals("/api/laptops")) {
            send(ex, 200, laptops(queryParams(ex.getRequestURI())));
        } else if (method.equals("POST") && path.equals("/api/search")) {
            search(ex);
        } else if (method.equals("POST") && path.equals("/api/benchmark")) {
            benchmark(ex);
        } else {
            send(ex, 404, error("Endpoint tidak ditemukan."));
        }
    }

    private Map<String, Object> meta() {
        List<Object> algorithms = new ArrayList<>();
        for (SearchStrategy s : SearchService.STRATEGIES.values()) {
            Map<String, Object> a = new LinkedHashMap<>();
            a.put("id", s.id());
            a.put("label", s.label());
            a.put("requiresSorted", s.requiresSorted());
            algorithms.add(a);
        }
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("total", store.raw.length);
        m.put("source", store.source);
        m.put("companies", store.companies);
        m.put("algorithms", algorithms);
        return m;
    }

    /** Daftar nama Product unik (untuk saran input di browser). */
    private List<String> products() {
        LinkedHashSet<String> names = new LinkedHashSet<>();
        for (Laptop l : store.raw) names.add(l.product);
        return new ArrayList<>(names);
    }

    /** Katalog (urutan asli dataset) + paginasi + filter Company. */
    private Map<String, Object> laptops(Map<String, String> q) {
        int page = Math.max(1, intOr(q.get("page"), 1));
        int limit = Math.min(50, Math.max(1, intOr(q.get("limit"), 8)));
        String company = q.getOrDefault("company", "");

        List<Laptop> list = new ArrayList<>();
        for (Laptop l : store.raw) {
            if (company.isEmpty() || l.company.equals(company)) list.add(l);
        }
        int totalPages = Math.max(1, (int) Math.ceil(list.size() / (double) limit));
        int currentPage = Math.min(page, totalPages);
        int start = (currentPage - 1) * limit;
        int end = Math.min(list.size(), start + limit);

        List<Object> items = new ArrayList<>();
        for (int i = start; i < end; i++) items.add(list.get(i).toMap());

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("items", items);
        m.put("page", currentPage);
        m.put("limit", limit);
        m.put("total", list.size());
        m.put("totalPages", totalPages);
        return m;
    }

    private void search(HttpExchange ex) throws IOException {
        Map<String, Object> body = readBody(ex);
        Object keyword = body.get("keyword");
        Object algorithm = body.get("algorithm");

        if (!(keyword instanceof String) || ((String) keyword).trim().isEmpty()) {
            send(ex, 400, error("Keyword Product wajib diisi."));
            return;
        }
        if (!"linear".equals(algorithm) && !"binary".equals(algorithm)) {
            send(ex, 400, error("Algoritma harus 'linear' atau 'binary'."));
            return;
        }
        send(ex, 200, SearchService.runSearch((String) keyword, (String) algorithm));
    }

    private void benchmark(HttpExchange ex) throws IOException {
        Map<String, Object> body = readBody(ex);
        Object scenario = body.get("scenario");
        if (!"best".equals(scenario) && !"average".equals(scenario) && !"worst".equals(scenario)) {
            send(ex, 400, error("Skenario harus 'best', 'average', atau 'worst'."));
            return;
        }
        send(ex, 200, BenchmarkService.runBenchmark((String) scenario));
    }

    // ---------- fungsi bantu ----------

    private static Map<String, Object> error(String message) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("error", message);
        return m;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> readBody(HttpExchange ex) throws IOException {
        InputStream in = ex.getRequestBody();
        String text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        if (text.trim().isEmpty()) return new LinkedHashMap<>();
        try {
            Object parsed = Json.parse(text);
            if (parsed instanceof Map) return (Map<String, Object>) parsed;
        } catch (IllegalArgumentException e) {
            // JSON rusak dianggap body kosong, sehingga validasi di atas mengembalikan 400
        }
        return new LinkedHashMap<>();
    }

    private static Map<String, String> queryParams(URI uri) {
        Map<String, String> map = new LinkedHashMap<>();
        String raw = uri.getRawQuery();
        if (raw == null || raw.isEmpty()) return map;
        for (String pair : raw.split("&")) {
            int eq = pair.indexOf('=');
            String k = eq >= 0 ? pair.substring(0, eq) : pair;
            String v = eq >= 0 ? pair.substring(eq + 1) : "";
            map.put(URLDecoder.decode(k, StandardCharsets.UTF_8), URLDecoder.decode(v, StandardCharsets.UTF_8));
        }
        return map;
    }

    /** Angka dari teks; bila kosong / bukan angka / 0 dipakai nilai bawaan. */
    private static int intOr(String s, int fallback) {
        if (s == null) return fallback;
        try {
            int v = (int) Double.parseDouble(s.trim());
            return v == 0 ? fallback : v;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static void addCors(HttpExchange ex) {
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        ex.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
    }

    private static void send(HttpExchange ex, int status, Object body) throws IOException {
        byte[] bytes = Json.stringify(body).getBytes(StandardCharsets.UTF_8);
        addCors(ex);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }
}
