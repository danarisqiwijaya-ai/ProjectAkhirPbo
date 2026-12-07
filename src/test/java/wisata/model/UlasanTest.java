package wisata.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Pengujian ulasan dan aturan rating. */
class UlasanTest {

    private static final LocalDate TANGGAL = LocalDate.of(2026, 12, 5);

    @Test
    void ulasanValidMenyimpanData() {
        Ulasan u = new Ulasan(" Rina ", 5, " Bagus sekali ", TANGGAL);
        assertEquals("Rina", u.getPenulis());
        assertEquals(5, u.getRating());
        assertEquals("Bagus sekali", u.getKomentar());
        assertEquals(TANGGAL, u.getTanggal());
    }

    @Test
    void ratingBatasBawahDanAtasDiterima() {
        assertEquals(1, new Ulasan("A", ValidasiData.RATING_MIN, "ok", TANGGAL).getRating());
        assertEquals(5, new Ulasan("A", ValidasiData.RATING_MAKS, "ok", TANGGAL).getRating());
    }

    @Test
    void ratingDiLuarRentangDitolak() {
        assertThrows(DataTidakValidException.class, () -> new Ulasan("A", 0, "ok", TANGGAL));
        assertThrows(DataTidakValidException.class, () -> new Ulasan("A", 6, "ok", TANGGAL));
        assertThrows(DataTidakValidException.class, () -> new Ulasan("A", -1, "ok", TANGGAL));
    }

    @Test
    void ratingNullDitolak() {
        assertThrows(DataTidakValidException.class, () -> ValidasiData.rating(null));
    }

    @Test
    void penulisDanKomentarWajibDiisi() {
        assertThrows(DataTidakValidException.class, () -> new Ulasan("", 3, "ok", TANGGAL));
        assertThrows(DataTidakValidException.class, () -> new Ulasan("A", 3, "  ", TANGGAL));
        assertThrows(DataTidakValidException.class, () -> new Ulasan(null, 3, "ok", TANGGAL));
    }

    @Test
    void komentarBatasPanjang() {
        String persis = "a".repeat(ValidasiData.MAKS_PANJANG_ULASAN);
        assertEquals(persis, new Ulasan("A", 3, persis, TANGGAL).getKomentar());
        assertThrows(DataTidakValidException.class, () -> new Ulasan("A", 3, persis + "a", TANGGAL));
    }

    @Test
    void tanggalNullDitolakDanTanggalOtomatisHariIni() {
        assertThrows(DataTidakValidException.class, () -> new Ulasan("A", 3, "ok", null));
        assertEquals(LocalDate.now(), new Ulasan("A", 3, "ok").getTanggal());
    }
}
