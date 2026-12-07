package wisata.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/** Pengujian entitas Destinasi, subclass, dan factory. */
class DestinasiTest {

    @Test
    void konstruktorMenyimpanDataDanMemangkasSpasi() {
        Destinasi d = new DestinasiAlam(" Bromo ", "Jatim", 35000, "24 Jam", "Trekking");
        assertEquals("Bromo", d.getNama());
        assertEquals("Jatim", d.getLokasi());
        assertEquals(35000.0, d.getHargaTiket(), 0.0001);
        assertEquals("24 Jam", d.getJamOperasional());
        assertEquals("Trekking", d.getInfoTambahan());
    }

    @Test
    void kategoriSesuaiSubclass() {
        assertEquals(KategoriDestinasi.ALAM, new DestinasiAlam("A", "L", 0, "J", "I").getKategori());
        assertEquals(KategoriDestinasi.BUDAYA, new DestinasiBudaya("A", "L", 0, "J", "I").getKategori());
        assertEquals(KategoriDestinasi.REKREASI, new DestinasiRekreasi("A", "L", 0, "J", "I").getKategori());
    }

    @Test
    void hargaNolDiperbolehkan() {
        assertEquals(0.0, new DestinasiAlam("A", "L", 0, "J", "I").getHargaTiket(), 0.0001);
    }

    @Test
    void konstruktorMenolakDataTidakValid() {
        assertThrows(DataTidakValidException.class, () -> new DestinasiAlam("", "L", 0, "J", "I"));
        assertThrows(DataTidakValidException.class, () -> new DestinasiAlam("A", null, 0, "J", "I"));
        assertThrows(DataTidakValidException.class, () -> new DestinasiAlam("A", "L", -1, "J", "I"));
        assertThrows(DataTidakValidException.class, () -> new DestinasiAlam("A", "L", 0, " ", "I"));
        assertThrows(DataTidakValidException.class, () -> new DestinasiAlam("A", "L", 0, "J", ""));
    }

    @Test
    void perbaruiMengubahSemuaData() {
        Destinasi d = new DestinasiBudaya("A", "L", 10, "J", "I");
        d.perbarui("B", "M", 20, "K", "J2");
        assertEquals("B", d.getNama());
        assertEquals("M", d.getLokasi());
        assertEquals(20.0, d.getHargaTiket(), 0.0001);
        assertEquals("K", d.getJamOperasional());
        assertEquals("J2", d.getInfoTambahan());
    }

    @Test
    void perbaruiGagalTidakMengubahDataSamaSekali() {
        Destinasi d = new DestinasiBudaya("A", "L", 10, "J", "I");
        assertThrows(DataTidakValidException.class, () -> d.perbarui("B", "M", -5, "K", "J2"));
        assertEquals("A", d.getNama());
        assertEquals("L", d.getLokasi());
        assertEquals(10.0, d.getHargaTiket(), 0.0001);
    }

    @Test
    void factoryMembuatSubclassSesuaiKategori() {
        assertEquals(DestinasiAlam.class,
                DestinasiFactory.buat(KategoriDestinasi.ALAM, "A", "L", 0, "J", "I").getClass());
        assertEquals(DestinasiBudaya.class,
                DestinasiFactory.buat(KategoriDestinasi.BUDAYA, "A", "L", 0, "J", "I").getClass());
        assertEquals(DestinasiRekreasi.class,
                DestinasiFactory.buat(KategoriDestinasi.REKREASI, "A", "L", 0, "J", "I").getClass());
    }

    @Test
    void factoryMenolakKategoriNull() {
        assertThrows(DataTidakValidException.class,
                () -> DestinasiFactory.buat(null, "A", "L", 0, "J", "I"));
    }

    @Test
    void setterMengubahDataTunggal() {
        Destinasi d = new DestinasiAlam("A", "L", 10, "J", "Trekking");
        d.setNama(" B ");
        d.setLokasi("M");
        d.setHargaTiket(0);
        d.setJamOperasional("K");
        d.setInfoTambahan("Camping");
        assertEquals("B", d.getNama());
        assertEquals("M", d.getLokasi());
        assertEquals(0.0, d.getHargaTiket(), 0.0001);
        assertEquals("K", d.getJamOperasional());
        assertEquals("Camping", d.getInfoTambahan());
    }

    @Test
    void setterMenolakDataTidakValidDanMempertahankanNilaiLama() {
        Destinasi d = new DestinasiAlam("A", "L", 10, "J", "I");
        assertThrows(DataTidakValidException.class, () -> d.setNama(""));
        assertThrows(DataTidakValidException.class, () -> d.setLokasi(null));
        assertThrows(DataTidakValidException.class, () -> d.setHargaTiket(-1));
        assertThrows(DataTidakValidException.class, () -> d.setJamOperasional(" "));
        assertThrows(DataTidakValidException.class, () -> d.setInfoTambahan(""));
        assertEquals("A", d.getNama());
        assertEquals(10.0, d.getHargaTiket(), 0.0001);
        assertEquals("I", d.getInfoTambahan());
    }

    @Test
    void labelInfoTambahanKhasSubclass() {
        assertEquals("Aktivitas Utama", new DestinasiAlam("A", "L", 0, "J", "I").getLabelInfoTambahan());
        assertEquals("Peninggalan Utama", new DestinasiBudaya("A", "L", 0, "J", "I").getLabelInfoTambahan());
        assertEquals("Fasilitas", new DestinasiRekreasi("A", "L", 0, "J", "I").getLabelInfoTambahan());
    }
}
