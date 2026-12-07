package wisata.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/** Pengujian enum kategori. */
class KategoriDestinasiTest {

    @Test
    void dariNamaTidakPekaHurufBesarKecil() {
        assertEquals(KategoriDestinasi.BUDAYA, KategoriDestinasi.dariNama("budaya"));
        assertEquals(KategoriDestinasi.ALAM, KategoriDestinasi.dariNama("  ALAM "));
    }

    @Test
    void dariNamaTidakDikenalMelempar() {
        assertThrows(DataTidakValidException.class, () -> KategoriDestinasi.dariNama("Kuliner"));
        assertThrows(DataTidakValidException.class, () -> KategoriDestinasi.dariNama(null));
    }

    @Test
    void labelInfoTambahanSesuaiKategori() {
        assertEquals("Aktivitas Utama", KategoriDestinasi.ALAM.getLabelInfoTambahan());
        assertEquals("Peninggalan Utama", KategoriDestinasi.BUDAYA.getLabelInfoTambahan());
        assertEquals("Fasilitas", KategoriDestinasi.REKREASI.getLabelInfoTambahan());
        assertEquals("Rekreasi", KategoriDestinasi.REKREASI.toString());
    }
}
