package wisata.view;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Scanner;
import java.util.function.Consumer;
import wisata.model.Destinasi;
import wisata.model.KategoriDestinasi;

/**
 * View berbasis teks (terminal) yang membaca input dengan {@link Scanner}.
 * Memakai Model dan Controller yang sama dengan versi GUI.
 */
public class ConsoleView implements DestinasiView {

    private static final int MENU_DAFTAR = 1;
    private static final int MENU_DETAIL = 2;
    private static final int MENU_CARI = 3;
    private static final int MENU_KATEGORI = 4;
    private static final int MENU_TAMBAH = 5;
    private static final int MENU_UBAH = 6;
    private static final int MENU_HAPUS = 7;
    private static final int MENU_KELUAR = 8;

    private final Scanner input;
    private final PrintStream output;

    private Runnable aksiCari = () -> { };
    private Runnable aksiTambah = () -> { };
    private Runnable aksiUbah = () -> { };
    private Runnable aksiHapus = () -> { };
    private Consumer<Destinasi> aksiPilih = d -> { };

    private String kataCari = "";
    private KategoriDestinasi filter;
    private FormInput form = new FormInput(KategoriDestinasi.ALAM, "", "", "", "", "");
    private Destinasi terpilih;
    private List<Destinasi> daftarTampil = new ArrayList<>();

    /**
     * Membuat View konsol.
     *
     * @param input sumber input pengguna
     * @param output tujuan teks keluaran
     */
    public ConsoleView(Scanner input, PrintStream output) {
        this.input = input;
        this.output = output;
    }

    /** Menjalankan perulangan menu sampai pengguna memilih keluar atau input habis. */
    public void jalankan() {
        try {
            boolean berjalan = true;
            while (berjalan) {
                tampilkanMenu();
                berjalan = prosesMenu(bacaAngka("Pilih menu: "));
            }
        } catch (NoSuchElementException e) {
            output.println("\nInput berakhir, program ditutup.");
        }
    }

    // ---------- Menu ----------

    private void tampilkanMenu() {
        output.println();
        output.println("=== APLIKASI INFORMASI DESTINASI WISATA ===");
        output.println("1. Lihat daftar destinasi");
        output.println("2. Lihat detail destinasi");
        output.println("3. Cari destinasi (nama)");
        output.println("4. Lihat berdasarkan kategori");
        output.println("5. Tambah destinasi");
        output.println("6. Ubah destinasi");
        output.println("7. Hapus destinasi");
        output.println("8. Keluar");
    }

    /** Menjalankan satu pilihan menu; mengembalikan false bila pengguna keluar. */
    private boolean prosesMenu(int pilihan) {
        switch (pilihan) {
            case MENU_DAFTAR -> menuDaftar();
            case MENU_DETAIL -> menuDetail();
            case MENU_CARI -> menuCari();
            case MENU_KATEGORI -> menuKategori();
            case MENU_TAMBAH -> menuTambah();
            case MENU_UBAH -> menuUbah();
            case MENU_HAPUS -> menuHapus();
            case MENU_KELUAR -> {
                output.println("Terima kasih telah menggunakan aplikasi. Sampai jumpa!");
                return false;
            }
            default -> output.println("Pilihan tidak valid, coba lagi.");
        }
        return true;
    }

    private void muatSemua() {
        kataCari = "";
        filter = null;
        aksiCari.run();
    }

    private void menuDaftar() {
        muatSemua();
        cetakDaftar("DAFTAR DESTINASI WISATA");
    }

    private void menuDetail() {
        muatSemua();
        cetakDaftar("DAFTAR DESTINASI WISATA");
        pilihDariDaftar("Pilih nomor destinasi: ").ifPresent(aksiPilih);
    }

    private void menuCari() {
        kataCari = bacaTeks("Masukkan nama destinasi: ");
        filter = null;
        aksiCari.run();
        cetakDaftar("HASIL PENCARIAN");
    }

    private void menuKategori() {
        KategoriDestinasi kategori = bacaKategori();
        if (kategori == null) {
            return;
        }
        kataCari = "";
        filter = kategori;
        aksiCari.run();
        cetakDaftar("DESTINASI KATEGORI " + kategori.getNama().toUpperCase());
    }

    private void menuTambah() {
        output.println("\n--- TAMBAH DESTINASI ---");
        KategoriDestinasi kategori = bacaKategori();
        if (kategori == null) {
            return;
        }
        String nama = bacaTeks("Nama tempat       : ");
        String lokasi = bacaTeks("Lokasi            : ");
        String harga = bacaTeks("Harga tiket (0=gratis): ");
        String jam = bacaTeks("Jam operasional   : ");
        String info = bacaTeks(kategori.getLabelInfoTambahan() + " : ");
        form = new FormInput(kategori, nama, lokasi, harga, jam, info);
        aksiTambah.run();
    }

    private void menuUbah() {
        muatSemua();
        cetakDaftar("DAFTAR DESTINASI WISATA");
        Optional<Destinasi> pilihan = pilihDariDaftar("Pilih nomor yang diubah: ");
        if (pilihan.isEmpty()) {
            return;
        }
        Destinasi d = pilihan.get();
        output.println("(Tekan Enter untuk mempertahankan nilai lama)");
        form = new FormInput(d.getKategori(),
                bacaTeksOpsional("Nama", d.getNama()),
                bacaTeksOpsional("Lokasi", d.getLokasi()),
                bacaTeksOpsional("Harga tiket", DestinasiFormatter.formatHargaInput(d.getHargaTiket())),
                bacaTeksOpsional("Jam operasional", d.getJamOperasional()),
                bacaTeksOpsional(d.getLabelInfoTambahan(), d.getInfoTambahan()));
        terpilih = d;
        aksiUbah.run();
        terpilih = null;
    }

    private void menuHapus() {
        muatSemua();
        cetakDaftar("DAFTAR DESTINASI WISATA");
        Optional<Destinasi> pilihan = pilihDariDaftar("Pilih nomor yang dihapus: ");
        if (pilihan.isPresent()) {
            terpilih = pilihan.get();
            aksiHapus.run();
            terpilih = null;
        }
    }

    // ---------- Membaca input (Scanner) ----------

    private int bacaAngka(String pesan) {
        while (true) {
            output.print(pesan);
            String baris = input.nextLine().trim();
            try {
                return Integer.parseInt(baris);
            } catch (NumberFormatException e) {
                output.println("Input harus berupa angka.");
            }
        }
    }

    private String bacaTeks(String pesan) {
        output.print(pesan);
        return input.nextLine();
    }

    private String bacaTeksOpsional(String label, String nilaiLama) {
        String baris = bacaTeks(label + " [" + nilaiLama + "]: ").trim();
        return baris.isEmpty() ? nilaiLama : baris;
    }

    private KategoriDestinasi bacaKategori() {
        KategoriDestinasi[] semua = KategoriDestinasi.values();
        for (int i = 0; i < semua.length; i++) {
            output.print((i + 1) + ". " + semua[i].getNama() + "   ");
        }
        output.println();
        int nomor = bacaAngka("Pilih kategori: ");
        if (nomor < 1 || nomor > semua.length) {
            output.println("Kategori tidak valid.");
            return null;
        }
        return semua[nomor - 1];
    }

    private Optional<Destinasi> pilihDariDaftar(String pesan) {
        if (daftarTampil.isEmpty()) {
            return Optional.empty();
        }
        int nomor = bacaAngka(pesan);
        if (nomor < 1 || nomor > daftarTampil.size()) {
            output.println("Nomor tidak ditemukan.");
            return Optional.empty();
        }
        return Optional.of(daftarTampil.get(nomor - 1));
    }

    private void cetakDaftar(String judul) {
        output.println("\n--- " + judul + " ---");
        if (daftarTampil.isEmpty()) {
            output.println("(Tidak ada data)");
            return;
        }
        for (int i = 0; i < daftarTampil.size(); i++) {
            Destinasi d = daftarTampil.get(i);
            output.printf("%2d. %-28s | %-10s | %s%n", i + 1, d.getNama(),
                    d.getKategori().getNama(), d.getLokasi());
        }
    }

    // ---------- Implementasi DestinasiView ----------

    @Override
    public void setOnCari(Runnable aksi) {
        aksiCari = aksi;
    }

    @Override
    public void setOnKategoriBerubah(Runnable aksi) {
        // Kategori dipilih lewat menu, tidak ada event perubahan terpisah.
    }

    @Override
    public void setOnPilih(Consumer<Destinasi> aksi) {
        aksiPilih = aksi;
    }

    @Override
    public void setOnTambah(Runnable aksi) {
        aksiTambah = aksi;
    }

    @Override
    public void setOnUbah(Runnable aksi) {
        aksiUbah = aksi;
    }

    @Override
    public void setOnHapus(Runnable aksi) {
        aksiHapus = aksi;
    }

    @Override
    public void setOnBersihkan(Runnable aksi) {
        // Tidak ada tombol Bersihkan pada tampilan konsol.
    }

    @Override
    public String getKataCari() {
        return kataCari;
    }

    @Override
    public Optional<KategoriDestinasi> getFilterKategori() {
        return Optional.ofNullable(filter);
    }

    @Override
    public FormInput getFormInput() {
        return form;
    }

    @Override
    public Optional<Destinasi> getDestinasiTerpilih() {
        return Optional.ofNullable(terpilih);
    }

    @Override
    public void tampilkanDaftar(List<Destinasi> daftar) {
        daftarTampil = new ArrayList<>(daftar);
    }

    @Override
    public void isiForm(Destinasi destinasi) {
        tampilkanDetail(destinasi);
    }

    @Override
    public void bersihkanForm() {
        form = new FormInput(KategoriDestinasi.ALAM, "", "", "", "", "");
        terpilih = null;
    }

    @Override
    public void setLabelInfo(String label) {
        // Label ditampilkan langsung saat menanyakan isian.
    }

    @Override
    public void tampilkanDetail(Destinasi destinasi) {
        output.println("==================================================");
        output.println(DestinasiFormatter.formatDetail(destinasi));
        output.println("==================================================");
    }

    @Override
    public void tampilkanPesan(JenisPesan jenis, String judul, String pesan) {
        output.println("[" + jenis + "] " + judul + ": " + pesan);
    }

    @Override
    public boolean konfirmasiHapus(String nama) {
        String jawab = bacaTeks("Yakin hapus '" + nama + "'? (y/t): ").trim().toLowerCase();
        return jawab.equals("y") || jawab.equals("ya");
    }
}
