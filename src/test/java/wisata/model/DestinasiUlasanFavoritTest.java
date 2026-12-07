package wisata.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Pengujian rating, ulasan, dan favorit pada Destinasi. */
class DestinasiUlasanFavoritTest {

    private static Destinasi baru() {
        return new DestinasiAlam("Bromo", "Jatim", 35000, "24 Jam", "Trekking");
    }

    @Test
    void awalnyaBelumAdaUlasanDanBukanFavorit() {
        Destinasi d = baru();
        assertEquals(0, d.getJumlahUlasan());
        assertEquals(0.0, d.getRataRataRating(), 0.0001);
        assertFalse(d.isFavorit());
    }

    @Test
    void rataRataRatingDihitungDariSemuaUlasan() {
        Destinasi d = baru();
        d.tambahUlasan(new Ulasan("A", 5, "bagus"));
        d.tambahUlasan(new Ulasan("B", 4, "baik"));
        d.tambahUlasan(new Ulasan("C", 3, "cukup"));
        assertEquals(3, d.getJumlahUlasan());
        assertEquals(4.0, d.getRataRataRating(), 0.0001);
    }

    @Test
    void tambahUlasanNullDitolak() {
        assertThrows(DataTidakValidException.class, () -> baru().tambahUlasan(null));
    }

    @Test
    void daftarUlasanTidakDapatDiubahLangsung() {
        Destinasi d = baru();
        assertThrows(UnsupportedOperationException.class,
                () -> d.getUlasan().add(new Ulasan("A", 3, "ok")));
    }

    @Test
    void hapusUlasan() {
        Destinasi d = baru();
        Ulasan u = new Ulasan("A", 3, "ok");
        d.tambahUlasan(u);
        assertTrue(d.hapusUlasan(u));
        assertFalse(d.hapusUlasan(u));
        assertEquals(0, d.getJumlahUlasan());
    }

    @Test
    void favoritDapatDiubah() {
        Destinasi d = baru();
        d.setFavorit(true);
        assertTrue(d.isFavorit());
        d.setFavorit(false);
        assertFalse(d.isFavorit());
    }
}
