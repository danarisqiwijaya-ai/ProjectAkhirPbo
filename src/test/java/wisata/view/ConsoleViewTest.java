package wisata.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import org.junit.jupiter.api.Test;
import wisata.controller.DestinasiController;
import wisata.model.Destinasi;
import wisata.model.DestinasiManager;
import wisata.model.DestinasiRepository;

/** Pengujian sesi konsol dengan input Scanner yang dituliskan sebelumnya. */
class ConsoleViewTest {

    private static final int JUMLAH_DATA_AWAL = 5;

    /** Repository di memori. */
    private static class MemoriRepository implements DestinasiRepository {
        private List<Destinasi> isi;

        @Override
        public Optional<List<Destinasi>> muat() {
            return Optional.ofNullable(isi);
        }

        @Override
        public void simpan(List<Destinasi> daftar) {
            isi = new ArrayList<>(daftar);
        }
    }

    private DestinasiManager manager;

    private String jalankan(String... baris) {
        manager = new DestinasiManager(new MemoriRepository());
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream keluaran = new PrintStream(buffer);
        ConsoleView view = new ConsoleView(new Scanner(String.join("\n", baris) + "\n"), keluaran);
        new DestinasiController(manager, view);
        view.jalankan();
        return buffer.toString();
    }

    @Test
    void daftarDanKeluar() {
        String hasil = jalankan("1", "8");
        assertTrue(hasil.contains("Gunung Bromo"));
        assertTrue(hasil.contains("Sampai jumpa"));
    }

    @Test
    void inputBukanAngkaDiulang() {
        String hasil = jalankan("abc", "99", "8");
        assertTrue(hasil.contains("Input harus berupa angka."));
        assertTrue(hasil.contains("Pilihan tidak valid"));
    }

    @Test
    void detailDestinasi() {
        String hasil = jalankan("2", "3", "8");
        assertTrue(hasil.contains("Candi Borobudur"));
        assertTrue(hasil.contains("Peninggalan Utama"));
    }

    @Test
    void detailNomorDiLuarRentang() {
        assertTrue(jalankan("2", "50", "8").contains("Nomor tidak ditemukan."));
    }

    @Test
    void cariDanKategori() {
        assertTrue(jalankan("3", "kuta", "8").contains("Pantai Kuta"));
        assertTrue(jalankan("3", "zzz", "8").contains("(Tidak ada data)"));
        assertTrue(jalankan("4", "3", "8").contains("Dunia Fantasi"));
        assertTrue(jalankan("4", "9", "8").contains("Kategori tidak valid."));
    }

    @Test
    void tambahValid() {
        String hasil = jalankan("5", "2", "Keraton Solo", "Solo", "25000", "08.00 - 15.00", "Istana", "8");
        assertEquals(JUMLAH_DATA_AWAL + 1, manager.getDaftar().size());
        assertTrue(hasil.contains("berhasil ditambahkan"));
    }

    @Test
    void tambahHargaSalahDitolakDenganPesan() {
        String hasil = jalankan("5", "1", "Tempat", "Kota", "mahal", "08.00", "Info", "8");
        assertEquals(JUMLAH_DATA_AWAL, manager.getDaftar().size());
        assertTrue(hasil.contains("PERINGATAN"));
    }

    @Test
    void ubahDenganEnterMempertahankanNilaiLama() {
        String hasil = jalankan("6", "1", "Bromo Baru", "", "", "", "", "8");
        assertEquals("Bromo Baru", manager.getDaftar().get(0).getNama());
        assertEquals("Jawa Timur", manager.getDaftar().get(0).getLokasi());
        assertEquals(35000.0, manager.getDaftar().get(0).getHargaTiket(), 0.0001);
        assertTrue(hasil.contains("berhasil diubah"));
    }

    @Test
    void hapusDenganKonfirmasiYaDanTidak() {
        jalankan("7", "1", "y", "8");
        assertEquals(JUMLAH_DATA_AWAL - 1, manager.getDaftar().size());
        jalankan("7", "1", "t", "8");
        assertEquals(JUMLAH_DATA_AWAL, manager.getDaftar().size());
    }

    @Test
    void inputBerakhirTanpaKeluarTidakCrash() {
        assertTrue(jalankan("1").contains("Input berakhir"));
    }
}
