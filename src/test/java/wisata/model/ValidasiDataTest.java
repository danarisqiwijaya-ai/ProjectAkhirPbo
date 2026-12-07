package wisata.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/** Pengujian aturan validasi data. */
class ValidasiDataTest {

    @Test
    void teksWajibMemangkasSpasi() {
        assertEquals("Bali", ValidasiData.teksWajib("  Bali  ", "Lokasi"));
    }

    @Test
    void teksWajibMenolakNullDanKosong() {
        assertThrows(DataTidakValidException.class, () -> ValidasiData.teksWajib(null, "Lokasi"));
        assertThrows(DataTidakValidException.class, () -> ValidasiData.teksWajib("   ", "Lokasi"));
    }

    @Test
    void teksWajibBatasPanjang() {
        String persisBatas = "a".repeat(ValidasiData.MAKS_PANJANG_TEKS);
        assertEquals(persisBatas, ValidasiData.teksWajib(persisBatas, "Nama"));
        assertThrows(DataTidakValidException.class,
                () -> ValidasiData.teksWajib(persisBatas + "a", "Nama"));
    }

    @Test
    void hargaBatasBawahDanAtas() {
        assertEquals(0.0, ValidasiData.harga(0), 0.0001);
        assertEquals(ValidasiData.MAKS_HARGA, ValidasiData.harga(ValidasiData.MAKS_HARGA), 0.0001);
        assertThrows(DataTidakValidException.class, () -> ValidasiData.harga(-1));
        assertThrows(DataTidakValidException.class, () -> ValidasiData.harga(ValidasiData.MAKS_HARGA + 1));
        assertThrows(DataTidakValidException.class, () -> ValidasiData.harga(Double.NaN));
    }

    @Test
    void parseHargaNormal() {
        assertEquals(35000.0, ValidasiData.parseHarga(" 35000 "), 0.0001);
        assertEquals(1500.5, ValidasiData.parseHarga("1500.5"), 0.0001);
        assertEquals(0.0, ValidasiData.parseHarga("0"), 0.0001);
    }

    @Test
    void parseHargaMenolakInputSalah() {
        assertThrows(DataTidakValidException.class, () -> ValidasiData.parseHarga(null));
        assertThrows(DataTidakValidException.class, () -> ValidasiData.parseHarga(""));
        assertThrows(DataTidakValidException.class, () -> ValidasiData.parseHarga("abc"));
        assertThrows(DataTidakValidException.class, () -> ValidasiData.parseHarga("-5"));
        assertThrows(DataTidakValidException.class, () -> ValidasiData.parseHarga("35000d"));
        assertThrows(DataTidakValidException.class, () -> ValidasiData.parseHarga("NaN"));
        assertThrows(DataTidakValidException.class, () -> ValidasiData.parseHarga("1e5"));
        assertThrows(DataTidakValidException.class, () -> ValidasiData.parseHarga("9".repeat(400)));
    }
}
