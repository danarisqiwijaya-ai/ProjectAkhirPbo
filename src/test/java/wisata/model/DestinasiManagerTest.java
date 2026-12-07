package wisata.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Pengujian logika bisnis DestinasiManager. */
class DestinasiManagerTest {

    private static final int JUMLAH_DATA_AWAL = 5;

    private FakeRepository repository;
    private DestinasiManager manager;

    @BeforeEach
    void siapkan() {
        repository = new FakeRepository();
        manager = new DestinasiManager(repository);
    }

    private static Destinasi contoh(String nama) {
        return new DestinasiAlam(nama, "Lokasi", 1000, "08.00 - 17.00", "Aktivitas");
    }

    @Test
    void tanpaDataTersimpanMemakaiDataAwalDanMenyimpannya() {
        assertEquals(JUMLAH_DATA_AWAL, manager.getDaftar().size());
        assertEquals(1, repository.jumlahSimpan);
        assertEquals(JUMLAH_DATA_AWAL, repository.isi.size());
        assertTrue(manager.getPeringatanAwal().isEmpty());
    }

    @Test
    void dataTersimpanDimuat() {
        DestinasiManager lain = new DestinasiManager(new FakeRepository(List.of(contoh("Satu"))));
        assertEquals(1, lain.getDaftar().size());
        assertEquals("Satu", lain.getDaftar().get(0).getNama());
    }

    @Test
    void gagalMuatMemakaiDataAwalDenganPeringatan() {
        FakeRepository rusak = new FakeRepository();
        rusak.gagalMuat = true;
        DestinasiManager lain = new DestinasiManager(rusak);
        assertEquals(JUMLAH_DATA_AWAL, lain.getDaftar().size());
        assertTrue(lain.getPeringatanAwal().isPresent());
    }

    @Test
    void repositoryNullDitolak() {
        assertThrows(NullPointerException.class, () -> new DestinasiManager(null));
    }

    @Test
    void daftarYangDikembalikanTidakDapatDiubah() {
        List<Destinasi> daftar = manager.getDaftar();
        assertThrows(UnsupportedOperationException.class, () -> daftar.add(contoh("X")));
    }

    @Test
    void tambahMenyimpanDestinasi() throws PenyimpananException {
        manager.tambah(contoh("Baru"));
        assertEquals(JUMLAH_DATA_AWAL + 1, manager.getDaftar().size());
        assertEquals(JUMLAH_DATA_AWAL + 1, repository.isi.size());
    }

    @Test
    void tambahNullDitolak() {
        assertThrows(DataTidakValidException.class, () -> manager.tambah(null));
    }

    @Test
    void tambahNamaDuplikatDitolakTanpaPeduliHurufBesarKecil() {
        assertThrows(DataTidakValidException.class, () -> manager.tambah(contoh("gunung bromo")));
        assertEquals(JUMLAH_DATA_AWAL, manager.getDaftar().size());
    }

    @Test
    void tambahDibatalkanBilaPenyimpananGagal() {
        repository.gagalSimpan = true;
        assertThrows(PenyimpananException.class, () -> manager.tambah(contoh("Baru")));
        assertEquals(JUMLAH_DATA_AWAL, manager.getDaftar().size());
    }

    @Test
    void ubahMemperbaruiDanMenyimpan() throws PenyimpananException {
        Destinasi target = manager.getDaftar().get(0);
        manager.ubah(target, "Nama Baru", "Lokasi Baru", 5000, "09.00", "Info Baru");
        assertEquals("Nama Baru", target.getNama());
        assertEquals(5000.0, repository.isi.get(0).getHargaTiket(), 0.0001);
    }

    @Test
    void ubahDenganNamaSendiriDiperbolehkan() throws PenyimpananException {
        Destinasi target = manager.getDaftar().get(0);
        manager.ubah(target, target.getNama(), "Lokasi Baru", 0, "09.00", "Info");
        assertEquals("Lokasi Baru", target.getLokasi());
    }

    @Test
    void ubahDenganNamaMilikLainDitolak() {
        Destinasi target = manager.getDaftar().get(0);
        String namaLain = manager.getDaftar().get(1).getNama();
        assertThrows(DataTidakValidException.class,
                () -> manager.ubah(target, namaLain, "L", 0, "J", "I"));
    }

    @Test
    void ubahTargetTidakTerdaftarAtauNullDitolak() {
        assertThrows(DataTidakValidException.class, () -> manager.ubah(null, "A", "L", 0, "J", "I"));
        assertThrows(DataTidakValidException.class,
                () -> manager.ubah(contoh("Asing"), "A", "L", 0, "J", "I"));
    }

    @Test
    void ubahDataTidakValidTidakMengubahApaPun() {
        Destinasi target = manager.getDaftar().get(0);
        String namaAwal = target.getNama();
        assertThrows(DataTidakValidException.class, () -> manager.ubah(target, "Baru", "L", -1, "J", "I"));
        assertEquals(namaAwal, target.getNama());
    }

    @Test
    void ubahDikembalikanBilaPenyimpananGagal() {
        Destinasi target = manager.getDaftar().get(0);
        String namaAwal = target.getNama();
        repository.gagalSimpan = true;
        assertThrows(PenyimpananException.class, () -> manager.ubah(target, "Baru", "L", 1, "J", "I"));
        assertEquals(namaAwal, target.getNama());
    }

    @Test
    void hapusMenghapusDanMenyimpan() throws PenyimpananException {
        Destinasi target = manager.getDaftar().get(2);
        assertTrue(manager.hapus(target));
        assertEquals(JUMLAH_DATA_AWAL - 1, manager.getDaftar().size());
        assertEquals(JUMLAH_DATA_AWAL - 1, repository.isi.size());
    }

    @Test
    void hapusYangTidakAdaMengembalikanFalse() throws PenyimpananException {
        assertFalse(manager.hapus(contoh("Asing")));
        assertFalse(manager.hapus(null));
    }

    @Test
    void hapusDibatalkanBilaPenyimpananGagal() {
        Destinasi target = manager.getDaftar().get(2);
        repository.gagalSimpan = true;
        assertThrows(PenyimpananException.class, () -> manager.hapus(target));
        assertEquals(JUMLAH_DATA_AWAL, manager.getDaftar().size());
        assertEquals(target, manager.getDaftar().get(2));
    }

    @Test
    void cariNamaTidakPekaHurufBesarKecil() {
        assertEquals(1, manager.cari("BROMO", null).size());
        assertEquals(1, manager.cari("  pantai ", null).size());
    }

    @Test
    void cariKosongAtauNullMengembalikanSemua() {
        assertEquals(JUMLAH_DATA_AWAL, manager.cari("", null).size());
        assertEquals(JUMLAH_DATA_AWAL, manager.cari(null, null).size());
    }

    @Test
    void cariTanpaHasilMengembalikanDaftarKosong() {
        assertTrue(manager.cari("tidak-ada", null).isEmpty());
    }

    @Test
    void filterKategori() {
        assertEquals(2, manager.cari("", KategoriDestinasi.ALAM).size());
        assertEquals(2, manager.cari("", KategoriDestinasi.BUDAYA).size());
        assertEquals(1, manager.cari("", KategoriDestinasi.REKREASI).size());
    }

    @Test
    void cariGabunganNamaDanKategori() {
        assertEquals(1, manager.cari("candi", KategoriDestinasi.BUDAYA).size());
        assertTrue(manager.cari("candi", KategoriDestinasi.ALAM).isEmpty());
    }
}
