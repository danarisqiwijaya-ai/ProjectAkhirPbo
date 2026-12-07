package wisata.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import wisata.model.Destinasi;
import wisata.model.DestinasiManager;
import wisata.model.DestinasiRepository;
import wisata.model.KategoriDestinasi;
import wisata.model.PenyimpananException;
import wisata.view.FiturView.Halaman;
import wisata.view.PenampilPesan.JenisPesan;
import wisata.view.FiturView.RekomendasiInput;
import wisata.view.FiturView.UlasanInput;

/** Pengujian FiturController memakai View palsu dan repository di memori. */
class FiturControllerTest {

    /** Repository di memori yang bisa dipaksa gagal menyimpan. */
    private static class MemoriRepository implements DestinasiRepository {
        private List<Destinasi> isi;
        private boolean gagalSimpan;

        @Override
        public Optional<List<Destinasi>> muat() {
            return Optional.ofNullable(isi);
        }

        @Override
        public void simpan(List<Destinasi> daftar) throws PenyimpananException {
            if (gagalSimpan) {
                throw new PenyimpananException("disk penuh");
            }
            isi = new ArrayList<>(daftar);
        }
    }

    private MemoriRepository repository;
    private DestinasiManager manager;
    private StubFiturView view;

    @BeforeEach
    void siapkan() {
        repository = new MemoriRepository();
        manager = new DestinasiManager(repository);
        view = new StubFiturView();
        new FiturController(manager, view);
    }

    @Test
    void saatDimulaiMemasangEventDanMenampilkanDashboardDanRekomendasi() {
        assertNotNull(view.kirimUlasan);
        assertNotNull(view.favorit);
        assertEquals(5, view.dashboard.totalDestinasi());
        assertEquals(5, view.rekomendasi.size());
    }

    @Test
    void membukaDashboardMemuatUlangStatistik() throws PenyimpananException {
        int sebelum = view.jumlahDashboard;
        manager.hapus(manager.getDaftar().get(0));
        view.halamanDibuka.accept(Halaman.DASHBOARD);
        assertEquals(sebelum + 1, view.jumlahDashboard);
        assertEquals(4, view.dashboard.totalDestinasi());
    }

    @Test
    void membukaRekomendasiMemuatUlangHasil() throws PenyimpananException {
        manager.hapus(manager.getDaftar().get(0));
        view.halamanDibuka.accept(Halaman.REKOMENDASI);
        assertEquals(4, view.rekomendasi.size());
    }

    @Test
    void membukaHalamanDestinasiMenyegarkanTampilan() {
        view.halamanDibuka.accept(Halaman.DESTINASI);
        assertEquals(1, view.jumlahSegarkan);
    }

    @Test
    void rekomendasiMengikutiKategoriBudgetDanFavorit() {
        view.rekomendasiInput = new RekomendasiInput(KategoriDestinasi.ALAM, "10000", false);
        view.cariRekomendasi.run();
        assertEquals(1, view.rekomendasi.size());
        assertEquals("Pantai Kuta", view.rekomendasi.get(0).getNama());

        view.rekomendasiInput = new RekomendasiInput(null, "", true);
        view.cariRekomendasi.run();
        assertEquals(2, view.rekomendasi.size());
        assertTrue(view.rekomendasi.stream().allMatch(Destinasi::isFavorit));
    }

    @Test
    void budgetKosongBerartiTanpaBatas() {
        view.rekomendasiInput = new RekomendasiInput(null, "   ", false);
        view.cariRekomendasi.run();
        assertEquals(5, view.rekomendasi.size());
    }

    @Test
    void budgetTidakValidMenampilkanPeringatan() {
        view.jumlahPesan = 0;
        view.rekomendasiInput = new RekomendasiInput(null, "murah", false);
        view.cariRekomendasi.run();
        assertEquals(JenisPesan.PERINGATAN, view.jenisPesanTerakhir);

        view.rekomendasiInput = new RekomendasiInput(null, "-5", false);
        view.cariRekomendasi.run();
        assertEquals(2, view.jumlahPesan);
    }

    @Test
    void kirimUlasanTanpaPilihanMenampilkanPeringatan() {
        view.terpilih = null;
        view.kirimUlasan.run();
        assertEquals(JenisPesan.PERINGATAN, view.jenisPesanTerakhir);
    }

    @Test
    void kirimUlasanValidMenambahUlasan() {
        Destinasi target = manager.getDaftar().get(1);
        int sebelum = target.getJumlahUlasan();
        view.terpilih = target;
        view.ulasanInput = new UlasanInput("Tes", 5, "Tempat yang indah");
        view.kirimUlasan.run();

        assertEquals(sebelum + 1, target.getJumlahUlasan());
        assertEquals(JenisPesan.INFORMASI, view.jenisPesanTerakhir);
        assertEquals(1, view.jumlahBersihUlasan);
        assertEquals(1, view.jumlahSegarkan);
    }

    @Test
    void kirimUlasanTanpaRatingDitolak() {
        Destinasi target = manager.getDaftar().get(1);
        int sebelum = target.getJumlahUlasan();
        view.terpilih = target;
        view.ulasanInput = new UlasanInput("Tes", null, "Bagus");
        view.kirimUlasan.run();
        assertEquals(JenisPesan.PERINGATAN, view.jenisPesanTerakhir);
        assertEquals(sebelum, target.getJumlahUlasan());
    }

    @Test
    void kirimUlasanKomentarKosongDitolak() {
        view.terpilih = manager.getDaftar().get(1);
        view.ulasanInput = new UlasanInput("Tes", 4, " ");
        view.kirimUlasan.run();
        assertEquals(JenisPesan.PERINGATAN, view.jenisPesanTerakhir);
        assertEquals(0, view.jumlahBersihUlasan);
    }

    @Test
    void kirimUlasanGagalSimpanMenampilkanKesalahan() {
        Destinasi target = manager.getDaftar().get(1);
        int sebelum = target.getJumlahUlasan();
        view.terpilih = target;
        view.ulasanInput = new UlasanInput("Tes", 5, "Bagus");
        repository.gagalSimpan = true;
        view.kirimUlasan.run();
        assertEquals(JenisPesan.KESALAHAN, view.jenisPesanTerakhir);
        assertEquals(sebelum, target.getJumlahUlasan());
    }

    @Test
    void favoritTanpaPilihanMenampilkanPeringatan() {
        view.favorit.run();
        assertEquals(JenisPesan.PERINGATAN, view.jenisPesanTerakhir);
    }

    @Test
    void favoritDapatDinyalakanLaluDimatikan() {
        Destinasi target = manager.getDaftar().get(1);
        view.terpilih = target;
        view.favorit.run();
        assertTrue(target.isFavorit());
        view.favorit.run();
        assertFalse(target.isFavorit());
        assertEquals(2, view.jumlahSegarkan);
    }

    @Test
    void favoritGagalSimpanMenampilkanKesalahanDanTidakBerubah() {
        Destinasi target = manager.getDaftar().get(1);
        view.terpilih = target;
        repository.gagalSimpan = true;
        view.favorit.run();
        assertEquals(JenisPesan.KESALAHAN, view.jenisPesanTerakhir);
        assertFalse(target.isFavorit());
    }
}
