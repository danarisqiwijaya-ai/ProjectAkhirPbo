# Refactoring, Code Review, dan Panduan Debugging

## 1. Code smell yang ditemukan dan perbaikannya

| Smell pada kode awal | Perbaikan |
|---|---|
| **God Class** `MainApp` (288 baris: UI + validasi + logika + event) | Dipecah menjadi `MainView`, `DestinasiPanel`, `DestinasiController`, `DestinasiManager`, `ValidasiData` |
| God Class `MainConsole` (238 baris) + **Duplicated Code** (validasi dan menu tersalin dari GUI) | Dipecah: `ConsoleView` (View, input `Scanner`) memakai `DestinasiController` dan `DestinasiManager` yang sama dengan GUI |
| **Long Method** `MainApp.start()` (±100 baris) | Dipecah menjadi `buatKartuTabel`, `siapkanTabel`, `buatKartuKanan`, `buatIsiDetail`, `buatIsiForm` di `DestinasiPanel` |
| **Duplicated Code** pada `validasi()`/`ubah()` dan switch kategori | Satu `ValidasiData`, satu `DestinasiFactory`, satu `PelaksanaAksi.jalankan(...)` di Controller |
| **Magic number/string** (ukuran UI, 560, 380, "Alam", harga data awal) | Konstanta bernama; kategori menjadi enum `KategoriDestinasi` |
| **Duplicated Code / tanggung jawab bercampur**: `cariNama` dan `filterKategori` terpisah, `hapus(int)`/`get(int)` berbasis nomor, `tampilkanRingkas/Detail` mencetak dari Model | Digabung menjadi satu `cari(kata, kategori)`; hapus berbasis objek; format tampilan dipindah ke `DestinasiFormatter` |
| Model mencetak ke `System.out` (campur View dan Model) | Format tampilan dipindah ke `DestinasiFormatter` |
| Setter `setHargaTiket` mengabaikan nilai salah tanpa pemberitahuan | Setter melempar `DataTidakValidException`; `perbarui(...)` memvalidasi semua data sekaligus |
| Error simpan/muat hanya dicetak ke konsol | `PenyimpananException` + rollback di Manager + dialog di Controller |
| `MainView` makin besar saat fitur bertambah (risiko God Class baru) | Dipecah: `MainView` (kerangka), `DashboardPanel`, `DestinasiPanel`, `RekomendasiPanel`, `KomponenUi` |
| `try-catch` yang sama akan diulang di dua Controller | Diekstrak ke `PelaksanaAksi` |
| Fitur baru berisiko merusak CRUD | Fitur baru memakai `FiturView`/`FiturController` terpisah; kontrak `DestinasiView` tidak diubah |

## 2. Checklist code review internal
- ✅ Tiap kelas satu tanggung jawab; Model tidak mengimpor JavaFX
- ✅ View tidak berisi validasi / aturan bisnis; Controller tidak membuat komponen UI
- ✅ Konstanta bernama dipakai untuk nilai bermakna (batas harga, rating, ukuran panel); nama bermakna
- ✅ Method logika bisnis pendek; method penyusun tampilan yang lebih panjang hanya merangkai komponen
- ✅ Setiap input pengguna divalidasi; setiap exception ditangani
- ✅ Javadoc untuk kelas dan method publik
- ✅ 133 unit test lulus (`mvn test`: Failures 0, Errors 0, BUILD SUCCESS)

## 3. Verifikasi dengan debugger

| Skenario | Breakpoint | Yang diamati | Hasil |
|---|---|---|---|
| Tambah data valid | `DestinasiController.tambah()` | `FormInput`, nilai `parseHarga`, objek hasil `DestinasiFactory.buat` | ✅ |
| Harga "abc" | `ValidasiData.parseHarga` | lompat ke blok `catch` di `PelaksanaAksi.jalankan` | ✅ |
| Nama duplikat | `DestinasiManager.pastikanNamaTersedia` | `sudahAda == true` | ✅ |
| Penyimpanan gagal | `DestinasiManager.tambah` (blok catch) | `daftar` kembali ke ukuran semula (rollback) | ✅ |
| Ubah data | `DestinasiManager.ubah` | nilai lama tersimpan sebelum `perbarui` | ✅ |
| Tambah ulasan | `FiturController.kirimUlasan` | rating `null` memicu `DataTidakValidException` | ✅ |
| Rekomendasi | `RekomendasiWisata.rekomendasikan` | urutan hasil menurut rating | ✅ |
| Muat data saat start | `DestinasiManager.muatDataAwal` | cabang `Optional` ada / kosong / exception | ✅ |
