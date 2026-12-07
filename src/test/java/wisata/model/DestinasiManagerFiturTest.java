package wisata.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Pengujian ulasan, favorit, rekomendasi, dan statistik pada DestinasiManager. */
class DestinasiManagerFiturTest {

    private FakeRepository repository;
    private DestinasiManager manager;

    @BeforeEach
    void siapkan() {
        repository = new FakeRepository();
        manager = new DestinasiManager(repository);
    }

    @Test
    void tambahUlasanMenyimpan() throws PenyimpananException {
        Destinasi target = manager.getDaftar().get(1);
        int sebelum = target.getJumlahUlasan();
        manager.tambahUlasan(target, new Ulasan("Tes", 5, "Mantap"));
        assertEquals(sebelum + 1, target.getJumlahUlasan());
        assertEquals(sebelum + 1, repository.isi.get(1).getJumlahUlasan());
    }

    @Test
    void tambahUlasanDibatalkanBilaPenyimpananGagal() {
        Destinasi target = manager.getDaftar().get(1);
        int sebelum = target.getJumlahUlasan();
        repository.gagalSimpan = true;
        assertThrows(PenyimpananException.class,
                () -> manager.tambahUlasan(target, new Ulasan("Tes", 5, "Mantap")));
        assertEquals(sebelum, target.getJumlahUlasan());
    }

    @Test
    void tambahUlasanTargetTidakTerdaftarDitolak() {
        Destinasi asing = new DestinasiAlam("Asing", "L", 0, "J", "I");
        assertThrows(DataTidakValidException.class,
                () -> manager.tambahUlasan(asing, new Ulasan("A", 3, "ok")));
        assertThrows(DataTidakValidException.class,
                () -> manager.tambahUlasan(null, new Ulasan("A", 3, "ok")));
    }

    @Test
    void tambahUlasanNullDitolak() {
        Destinasi target = manager.getDaftar().get(0);
        assertThrows(DataTidakValidException.class, () -> manager.tambahUlasan(target, null));
    }

    @Test
    void aturFavoritMenyimpanDanDapatDibatalkan() throws PenyimpananException {
        Destinasi target = manager.getDaftar().get(1);
        assertFalse(target.isFavorit());
        manager.aturFavorit(target, true);
        assertTrue(target.isFavorit());
        assertTrue(repository.isi.get(1).isFavorit());

        repository.gagalSimpan = true;
        assertThrows(PenyimpananException.class, () -> manager.aturFavorit(target, false));
        assertTrue(target.isFavorit());
    }

    @Test
    void aturFavoritTargetTidakTerdaftarDitolak() {
        assertThrows(DataTidakValidException.class,
                () -> manager.aturFavorit(new DestinasiAlam("Asing", "L", 0, "J", "I"), true));
    }

    @Test
    void dataAwalMemilikiUlasanDanFavorit() {
        assertTrue(manager.hitungStatistik().jumlahUlasan() > 0);
        assertTrue(manager.hitungStatistik().jumlahFavorit() > 0);
    }

    @Test
    void rekomendasiMengikutiKategoriDanBudget() {
        List<Destinasi> hasil = manager.rekomendasikan(KategoriDestinasi.BUDAYA, 20000, false);
        assertEquals(1, hasil.size());
        assertEquals("Keraton Yogyakarta", hasil.get(0).getNama());
    }

    @Test
    void rekomendasiTeratasBerdasarkanRating() {
        List<Destinasi> hasil = manager.rekomendasikan(null, ValidasiData.MAKS_HARGA, false);
        assertEquals("Candi Borobudur", hasil.get(0).getNama());
    }

    @Test
    void statistikDataAwal() {
        StatistikDashboard s = manager.hitungStatistik();
        assertEquals(5, s.totalDestinasi());
        assertEquals(2, s.perKategori().get(KategoriDestinasi.ALAM).intValue());
        assertEquals(2, s.perKategori().get(KategoriDestinasi.BUDAYA).intValue());
        assertEquals(1, s.perKategori().get(KategoriDestinasi.REKREASI).intValue());
        assertEquals(1, s.jumlahGratis());
        assertEquals(2, s.jumlahFavorit());
        assertEquals(7, s.jumlahUlasan());
        assertEquals((35000 + 0 + 50000 + 15000 + 270000) / 5.0, s.rataRataHarga(), 0.0001);
        assertEquals(3, s.teratas().size());
        assertEquals("Candi Borobudur", s.teratas().get(0).getNama());
    }

    @Test
    void statistikDaftarKosong() throws PenyimpananException {
        for (Destinasi d : manager.getDaftar()) {
            manager.hapus(d);
        }
        StatistikDashboard s = manager.hitungStatistik();
        assertEquals(0, s.totalDestinasi());
        assertEquals(0.0, s.rataRataHarga(), 0.0001);
        assertEquals(0.0, s.rataRataRating(), 0.0001);
        assertTrue(s.teratas().isEmpty());
        assertEquals(KategoriDestinasi.values().length, s.perKategori().size());
    }
}
