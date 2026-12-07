# Refactoring, Code Review, dan Panduan Debugging

## 1. Code smell yang ditemukan dan perbaikannya
| Smell pada kode awal | Perbaikan |
|---|---|
| **God Class** `MainApp` (UI + validasi + logika + event) | Dipecah menjadi `MainView`, `DestinasiController`, `DestinasiManager`, `ValidasiData` |
| God Class `MainConsole` + **Duplicated Code** (validasi dan menu tersalin dari GUI) | Dipecah: `ConsoleView` (View, input `Scanner`) memakai `DestinasiController` dan `DestinasiManager` yang sama dengan GUI |
| **Long Method** `MainApp.start()` (~100 baris) | Dipecah menjadi `buatHeader`, `buatPanelKiri`, `buatPanelKanan`, `siapkanTabel` |
| **Duplicated Code** pada `validasi()`/`ubah()` dan switch kategori | Satu `ValidasiData`, satu `DestinasiFactory`, satu `jalankan(AksiBerisiko)` di Controller |
| **Magic number/string** (ukuran UI, 560, 380, "Alam", harga data awal) | Konstanta bernama; kategori menjadi enum `KategoriDestinasi` |
| **Dead Code**: `hapus(int)`, `get(int)`, `cariNama`, `filterKategori`, `tampilkanRingkas/Detail`, setter tak terpakai | Dihapus / digabung menjadi `cari(kata, kategori)` |
| Model mencetak ke `System.out` (campur View dan Model) | Format tampilan dipindah ke `DestinasiFormatter` |
| Setter `setHargaTiket` mengabaikan nilai salah tanpa pemberitahuan | Setter tetap ada tetapi melempar `DataTidakValidException`; `perbarui(...)` memvalidasi semua data sekaligus |
| Error simpan/muat hanya dicetak ke konsol | `PenyimpananException` + rollback di Manager + dialog di Controller |

| `MainView` makin besar saat fitur bertambah (risiko God Class baru) | Dipecah: `MainView` (kerangka), `DashboardPanel`, `DestinasiPanel`, `RekomendasiPanel`, `KomponenUi` |
| `try-catch` yang sama akan diulang di dua Controller | Diekstrak ke `PelaksanaAksi` |
| Fitur baru berisiko merusak CRUD | Fitur baru memakai `FiturView`/`FiturController` terpisah; kontrak `DestinasiView` tidak diubah |

## 2. Checklist code review internal
- [x] Tiap kelas satu tanggung jawab; Model tidak mengimpor JavaFX
- [x] View tidak berisi validasi / aturan bisnis; Controller tidak membuat komponen UI
- [x] Tidak ada magic number; nama bermakna (Bahasa Indonesia konsisten)
- [x] Tidak ada method > ~25 baris, tidak ada kode tak terpakai
- [x] Setiap input pengguna divalidasi; setiap exception ditangani
- [x] Javadoc lengkap untuk kelas dan method publik

## 3. Panduan verifikasi dengan debugger (lakukan di IDE Anda)
Pasang breakpoint lalu jalankan *Debug*, dan catat hasilnya pada kolom kanan.

| Skenario | Breakpoint | Yang diamati | Hasil |
|---|---|---|---|
| Tambah data valid | `DestinasiController.tambah()` | `FormInput`, nilai `parseHarga`, objek hasil `DestinasiFactory.buat` |✅|
| Harga "abc" | `ValidasiData.parseHarga` | lompat ke blok `catch` di `jalankan` |✅|
| Nama duplikat | `DestinasiManager.pastikanNamaTersedia` | `sudahAda == true` |✅ |
| Penyimpanan gagal | `DestinasiManager.tambah` (blok catch) | `daftar` kembali ke ukuran semula (rollback) |✅ |
| Ubah data | `DestinasiManager.ubah` | nilai lama tersimpan sebelum `perbarui` |✅ |
| Tambah ulasan | `FiturController.kirimUlasan` | rating `null` memicu `DataTidakValidException` |✅|
| Rekomendasi | `RekomendasiWisata.rekomendasikan` | urutan hasil menurut rating |✅ |
| Muat data saat start | `DestinasiManager.muatDataAwal` | cabang `Optional` ada / kosong / exception |✅ |
