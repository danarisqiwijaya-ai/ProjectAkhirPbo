# Aplikasi Informasi Destinasi Wisata (JavaFX + MVC)

## Deskripsi Aplikasi
Aplikasi desktop JavaFX untuk mengelola informasi destinasi wisata Indonesia.
GUI bergaya aplikasi web modern: sidebar navigasi, kartu, chip filter, badge kategori, dan pencarian langsung.

### Fitur
| Halaman | Fitur |
|---|---|
| **Dashboard** | Total destinasi, rata-rata harga, jumlah gratis, favorit, ulasan, rating rata-rata, sebaran kategori, dan 3 destinasi berating tertinggi |
| **Destinasi** | Tabel, pencarian, filter kategori, detail, tambah/ubah/hapus (CRUD), favorit, serta rating dan ulasan pengunjung |
| **Rekomendasi** | Rekomendasi berdasarkan kategori dan budget maksimal, opsi hanya favorit, diurutkan menurut rating lalu jumlah ulasan lalu harga termurah |

Tersedia dua tampilan: GUI JavaFX dan konsol (input `Scanner`), memakai Model dan Controller yang sama.
Fitur: melihat daftar & detail destinasi, mencari berdasarkan nama, memfilter
berdasarkan kategori (Alam, Budaya, Rekreasi), serta menambah, mengubah, dan
menghapus data. Data disimpan otomatis ke berkas `data_destinasi.dat`
(Java Serialization) dan dimuat kembali saat aplikasi dibuka.

Semua input divalidasi (kolom wajib, harga berupa angka 0 sampai Rp 100.000.000,
nama tidak boleh duplikat) dan kesalahan ditangani dengan `try-catch` lalu
ditampilkan lewat dialog, sehingga aplikasi tidak crash.

## Peta Singkat (6 file inti untuk dipelajari)
| Konsep | File |
|---|---|
| Class, encapsulation, getter/setter | `model/Destinasi.java` |
| Inheritance & polymorphism | `model/DestinasiAlam.java` (turunan `Destinasi`) |
| Logika bisnis (CRUD, cari, filter) | `model/DestinasiManager.java` |
| Validasi & exception | `model/ValidasiData.java` |
| Event handling (penghubung) | `controller/DestinasiController.java` |
| Scanner & control flow | `view/ConsoleView.java` |

Analogi restoran: **Model** = dapur & resep, **View** = meja & menu, **Controller** = pelayan.

## Struktur MVC
```
src/main/java/wisata
├── Launcher.java, MainApp.java        # titik masuk GUI & perakit M-V-C
├── MainConsole.java                   # titik masuk versi terminal (Scanner)
├── model                              # MODEL: data + logika bisnis
│   ├── Destinasi (abstract), DestinasiAlam/Budaya/Rekreasi
│   ├── Ulasan, StatistikDashboard, RekomendasiWisata
│   ├── KategoriDestinasi (enum), DestinasiFactory
│   ├── ValidasiData                   # aturan validasi
│   ├── DestinasiManager               # tambah/ubah/hapus/cari/filter
│   ├── DestinasiRepository (interface), FileDestinasiRepository
│   └── DataTidakValidException, PenyimpananException
├── view                               # VIEW: tampilan tanpa logika bisnis
│   ├── DestinasiView, FiturView, PenampilPesan   # kontrak View (memuat FormInput, JenisPesan, Halaman, dst.)
│   ├── MainView (kerangka + sidebar), DashboardPanel, DestinasiPanel, RekomendasiPanel
│   └── ConsoleView (terminal, Scanner), KomponenUi, DestinasiFormatter
└── controller
    ├── DestinasiController            # CRUD, cari, filter, detail
    ├── FiturController                # dashboard, rekomendasi, favorit, ulasan
    └── PelaksanaAksi                  # penanganan try-catch bersama
src/main/resources/wisata/style.css    # tema tampilan GUI (CSS JavaFX)
src/test/java/wisata                   # unit test JUnit 5
docs/REFACTORING_DAN_CODE_REVIEW.md    # catatan refactoring, code review, panduan debugging
```
Alur: pengguna menekan tombol di **View** -> **Controller** membaca `FormInput`,
memanggil **Model** (`DestinasiManager`) -> hasil/kesalahan dikirim balik ke View
lewat interface `DestinasiView`. Model tidak mengenal View, dan View tidak
mengandung validasi atau aturan bisnis.

## Cara Menjalankan Program
Konsep OOP yang dipakai: class & object, encapsulation (atribut private + getter/setter
bervalidasi), inheritance (`Destinasi` -> `DestinasiAlam/Budaya/Rekreasi`), polymorphism
(method abstract di-override subclass), control flow, event handling, validasi + Alert.

Catatan: bila ada berkas `data_destinasi.dat` dari versi lama, hapus dulu (formatnya berubah
karena ada rating, ulasan, dan favorit). Aplikasi tetap berjalan dan memakai data awal bila berkas lama tidak terbaca.

Prasyarat: JDK 17+ dan Apache Maven (atau buka sebagai Maven Project di NetBeans /
IntelliJ). Koneksi internet diperlukan pertama kali untuk mengunduh JavaFX & JUnit.

```bash
mvn clean compile
mvn javafx:run            # menjalankan aplikasi
```
Versi konsol (tanpa JavaFX):
```bash
mvn compile
java -cp target/classes wisata.MainConsole
```
Alternatif di NetBeans: File > Open Project, lalu Run (main class `wisata.Launcher`).

## Cara Menjalankan Pengujian
```bash
mvn test
```
Pengujian JUnit 5 mencakup skenario normal, kasus batas (harga 0, harga maksimum,
teks tepat 150 karakter, daftar kosong), dan exception (data tidak valid, nama
duplikat, berkas rusak, penyimpanan gagal) pada Model dan Controller. Controller
diuji memakai `StubView` sehingga tidak butuh JavaFX. Laporan ada di `target/surefire-reports`.

## Dokumentasi Kode
Seluruh kelas dan method publik memiliki Javadoc (`@param`, `@return`, `@throws`).
Untuk membuat HTML: `mvn javadoc:javadoc` (hasil di `target/site/apidocs`).
