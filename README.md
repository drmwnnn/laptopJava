# LaptopFinder (Backend Java)

Tugas Besar: Linear Search (iteratif) vs Binary Search (rekursif) dengan Strategy Pattern.
Backend ditulis dalam **Java murni** (tanpa Maven/Gradle/library luar), frontend tetap React.

```
LaptopFinder-Java/
├── backend/    Java (HttpServer bawaan JDK)   port 4000
└── frontend/   React + Vite + Tailwind        port 5173
```

## Menjalankan

Butuh **JDK 11 atau lebih baru** (untuk backend) dan **Node.js 18+** (untuk frontend). Buka dua terminal.

```bash
# Terminal 1 - backend (Java)
cd backend
run.bat          # Windows
./run.sh         # Linux / macOS
# -> http://localhost:4000

# Tes algoritma (opsional)
test.bat   atau   ./test.sh

# Terminal 2 - frontend
cd frontend
npm install
npm run dev      # http://localhost:5173
```

Buka http://localhost:5173 di browser. Frontend meneruskan semua request `/api` ke backend Java di port 4000.

### Memakai dataset asli
1. Download `laptop_price.csv` dari https://www.kaggle.com/datasets/muhammetvarl/laptop-price
2. Taruh di `backend/data/laptop_price.csv`, lalu restart backend.

Tanpa file itu, backend memakai 31 data contoh.

## Struktur backend (`backend/src/laptopfinder/`)

| File | Isi |
|---|---|
| `strategies/SearchStrategy.java` | Kontrak Strategy Pattern (interface) |
| `strategies/SearchContext.java` | Context: pemanggil hanya tahu kontrak, bukan algoritma konkret |
| `strategies/LinearSearch.java` | Linear Search **iteratif** (cop ditandai `<- COP`) |
| `strategies/BinarySearch.java` | Binary Search **rekursif** (cop ditandai `<- COP`) |
| `strategies/MergeSort.java` | Merge Sort buatan sendiri (mengurutkan data untuk Binary Search) |
| `util/Strings.java` | `compareStrings` buatan sendiri (bukan `equals` / `compareTo`) |
| `services/BenchmarkService.java` | Pengujian best/average/worst, n = 100, 200, 400, 600, 800, 1000 |
| `services/SearchService.java` | Menjalankan pencarian dan mengukur waktu |
| `App.java` | Endpoint REST |
| `Main.java` | Titik mulai program |
| `tests/AlgorithmsTest.java` | Tes otomatis |

Tidak ada `indexOf`, `contains`, `equals`, `compareTo`, atau `Arrays.sort` bawaan di dalam algoritma pencarian.

## API

| Method | Endpoint | Fungsi |
|---|---|---|
| GET | `/api/meta` | Jumlah data, sumber data, daftar Company |
| GET | `/api/products` | Nama Product unik (saran input) |
| GET | `/api/laptops?page=&limit=&company=` | Katalog + paginasi |
| POST | `/api/search` | `{ "keyword": "...", "algorithm": "linear" atau "binary" }` |
| POST | `/api/benchmark` | `{ "scenario": "best" / "average" / "worst" }` |

## Catatan untuk laporan

**Definisi langkah:** 1 langkah = 1 perbandingan string Product (basic operation).

| Skenario | Linear Search | Binary Search |
|---|---|---|
| Best | 1 | 1 |
| Average | (n+1)/2 | sekitar log2(n) - 1 |
| Worst | n | floor(log2 n) + 1 |

Rekurensi Binary Search: T(n) = T(n/2) + 1, sehingga T(n) = floor(log2 n) + 1.
