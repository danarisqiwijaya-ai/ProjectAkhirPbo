package wisata.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import wisata.view.DestinasiView.FormInput;
import wisata.view.PenampilPesan.JenisPesan;

/** Pengujian Controller menggunakan View palsu dan repository di memori. */
class DestinasiControllerTest {

    private static final int JUMLAH_DATA_AWAL = 5;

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
    private StubView view;

    @BeforeEach
    void siapkan() {
        repository = new MemoriRepository();
        manager = new DestinasiManager(repository);
        view = new StubView();
        new DestinasiController(manager, view);
    }

    private void isiForm(String harga, String nama) {
        view.form = new FormInput(KategoriDestinasi.BUDAYA, nama, "Solo", harga, "08.00", "Keraton");
    }

    @Test
    void saatDimulaiMenampilkanSemuaDanMemasangEvent() {
        assertEquals(JUMLAH_DATA_AWAL, view.daftarTampil.size());
        assertEquals("Aktivitas Utama", view.labelInfo);
        assertNotNull(view.tambah);
        assertNotNull(view.hapus);
    }

    @Test
    void tambahValidMenambahkanDataDanMembersihkanForm() {
        isiForm("25000", "Keraton Solo");
        view.tambah.run();

        assertEquals(JUMLAH_DATA_AWAL + 1, manager.getDaftar().size());
        assertEquals(JUMLAH_DATA_AWAL + 1, view.daftarTampil.size());
        assertEquals(JenisPesan.INFORMASI, view.jenisPesanTerakhir);
        assertEquals(1, view.jumlahBersihkan);
    }

    @Test
    void tambahHargaBukanAngkaMenampilkanPeringatan() {
        isiForm("mahal", "Keraton Solo");
        view.tambah.run();

        assertEquals(JUMLAH_DATA_AWAL, manager.getDaftar().size());
        assertEquals(JenisPesan.PERINGATAN, view.jenisPesanTerakhir);
    }

    @Test
    void tambahHargaNegatifMenampilkanPeringatan() {
        isiForm("-1", "Keraton Solo");
        view.tambah.run();
        assertEquals(JenisPesan.PERINGATAN, view.jenisPesanTerakhir);
        assertEquals(JUMLAH_DATA_AWAL, manager.getDaftar().size());
    }

    @Test
    void tambahNamaKosongMenampilkanPeringatan() {
        isiForm("1000", "  ");
        view.tambah.run();
        assertEquals(JenisPesan.PERINGATAN, view.jenisPesanTerakhir);
        assertTrue(view.pesanTerakhir.contains("Nama"));
    }

    @Test
    void tambahNamaDuplikatMenampilkanPeringatan() {
        isiForm("1000", "Pantai Kuta");
        view.tambah.run();
        assertEquals(JenisPesan.PERINGATAN, view.jenisPesanTerakhir);
        assertEquals(JUMLAH_DATA_AWAL, manager.getDaftar().size());
    }

    @Test
    void tambahGagalSimpanMenampilkanKesalahan() {
        repository.gagalSimpan = true;
        isiForm("1000", "Keraton Solo");
        view.tambah.run();
        assertEquals(JenisPesan.KESALAHAN, view.jenisPesanTerakhir);
        assertEquals(JUMLAH_DATA_AWAL, manager.getDaftar().size());
    }

    @Test
    void ubahTanpaPilihanMenampilkanPeringatan() {
        view.terpilih = null;
        view.ubah.run();
        assertEquals(JenisPesan.PERINGATAN, view.jenisPesanTerakhir);
    }

    @Test
    void ubahValidMemperbaruiDestinasiTerpilih() {
        Destinasi target = manager.getDaftar().get(0);
        view.terpilih = target;
        view.form = new FormInput(target.getKategori(), "Bromo Baru", "Probolinggo", "40000", "24 Jam", "Sunrise");
        view.ubah.run();

        assertEquals("Bromo Baru", target.getNama());
        assertEquals(40000.0, target.getHargaTiket(), 0.0001);
        assertEquals(target, view.detailDitampilkan);
        assertEquals(JenisPesan.INFORMASI, view.jenisPesanTerakhir);
    }

    @Test
    void ubahDenganHargaSalahTidakMengubahData() {
        Destinasi target = manager.getDaftar().get(0);
        String namaAwal = target.getNama();
        view.terpilih = target;
        view.form = new FormInput(target.getKategori(), "Baru", "L", "abc", "J", "I");
        view.ubah.run();

        assertEquals(namaAwal, target.getNama());
        assertEquals(JenisPesan.PERINGATAN, view.jenisPesanTerakhir);
    }

    @Test
    void hapusTanpaPilihanMenampilkanPeringatan() {
        view.hapus.run();
        assertEquals(JenisPesan.PERINGATAN, view.jenisPesanTerakhir);
        assertEquals(JUMLAH_DATA_AWAL, manager.getDaftar().size());
    }

    @Test
    void hapusDisetujuiMenghapusData() {
        view.terpilih = manager.getDaftar().get(0);
        view.setujuHapus = true;
        view.hapus.run();
        assertEquals(JUMLAH_DATA_AWAL - 1, manager.getDaftar().size());
        assertEquals(1, view.jumlahBersihkan);
    }

    @Test
    void hapusDibatalkanTidakMenghapusData() {
        view.terpilih = manager.getDaftar().get(0);
        view.setujuHapus = false;
        view.hapus.run();
        assertEquals(JUMLAH_DATA_AWAL, manager.getDaftar().size());
    }

    @Test
    void hapusGagalSimpanMenampilkanKesalahan() {
        view.terpilih = manager.getDaftar().get(0);
        repository.gagalSimpan = true;
        view.hapus.run();
        assertEquals(JenisPesan.KESALAHAN, view.jenisPesanTerakhir);
        assertEquals(JUMLAH_DATA_AWAL, manager.getDaftar().size());
    }

    @Test
    void cariMenerapkanKataKunciDanFilter() {
        view.kataCari = "candi";
        view.filter = KategoriDestinasi.BUDAYA;
        view.cari.run();
        assertEquals(1, view.daftarTampil.size());

        view.filter = KategoriDestinasi.ALAM;
        view.cari.run();
        assertTrue(view.daftarTampil.isEmpty());
    }

    @Test
    void pilihBarisMengisiFormTetapiNullDiabaikan() {
        Destinasi dipilih = manager.getDaftar().get(1);
        view.pilih.accept(dipilih);
        assertEquals(dipilih, view.formDiisiDengan);

        view.formDiisiDengan = null;
        view.pilih.accept(null);
        assertTrue(view.formDiisiDengan == null);
    }

    @Test
    void gantiKategoriMemperbaruiLabelInfo() {
        view.form = new FormInput(KategoriDestinasi.REKREASI, "", "", "", "", "");
        view.kategoriBerubah.run();
        assertEquals("Fasilitas", view.labelInfo);
    }

    @Test
    void bersihkanMemanggilViewDanMemulihkanLabel() {
        view.bersihkan.run();
        assertEquals(1, view.jumlahBersihkan);
    }

    @Test
    void peringatanAwalHanyaMunculBilaPemuatanGagal() {
        view.jumlahPesan = 0;
        new DestinasiController(manager, view).tampilkanPeringatanAwal();
        assertEquals(0, view.jumlahPesan);

        DestinasiRepository rusak = new DestinasiRepository() {
            @Override
            public Optional<List<Destinasi>> muat() throws PenyimpananException {
                throw new PenyimpananException("rusak");
            }

            @Override
            public void simpan(List<Destinasi> daftar) { }
        };
        StubView viewBaru = new StubView();
        new DestinasiController(new DestinasiManager(rusak), viewBaru).tampilkanPeringatanAwal();
        assertEquals(JenisPesan.PERINGATAN, viewBaru.jenisPesanTerakhir);
    }
}
