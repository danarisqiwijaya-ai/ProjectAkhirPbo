package wisata.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Pengujian aturan rekomendasi wisata. */
class RekomendasiWisataTest {

    private Destinasi murahBagus;
    private Destinasi mahalBagus;
    private Destinasi gratisCukup;
    private Destinasi budayaTanpaUlasan;
    private List<Destinasi> semua;

    @BeforeEach
    void siapkan() {
        murahBagus = new DestinasiAlam("Murah Bagus", "A", 10000, "J", "I");
        murahBagus.tambahUlasan(new Ulasan("x", 5, "ok"));
        murahBagus.setFavorit(true);
        mahalBagus = new DestinasiAlam("Mahal Bagus", "B", 200000, "J", "I");
        mahalBagus.tambahUlasan(new Ulasan("x", 5, "ok"));
        mahalBagus.tambahUlasan(new Ulasan("y", 5, "ok"));
        gratisCukup = new DestinasiAlam("Gratis Cukup", "C", 0, "J", "I");
        gratisCukup.tambahUlasan(new Ulasan("x", 3, "ok"));
        budayaTanpaUlasan = new DestinasiBudaya("Budaya Baru", "D", 5000, "J", "I");
        semua = List.of(gratisCukup, budayaTanpaUlasan, mahalBagus, murahBagus);
    }

    @Test
    void urutanBerdasarkanRatingLaluJumlahUlasan() {
        List<Destinasi> hasil = RekomendasiWisata.rekomendasikan(
                semua, null, ValidasiData.MAKS_HARGA, false);
        assertEquals(List.of(mahalBagus, murahBagus, gratisCukup, budayaTanpaUlasan), hasil);
    }

    @Test
    void ratingSamaDiurutkanDariJumlahUlasanTerbanyakLaluHarga() {
        Destinasi a = new DestinasiAlam("A", "L", 100, "J", "I");
        a.tambahUlasan(new Ulasan("x", 4, "ok"));
        Destinasi b = new DestinasiAlam("B", "L", 50, "J", "I");
        b.tambahUlasan(new Ulasan("x", 4, "ok"));
        assertEquals(List.of(b, a), RekomendasiWisata.rekomendasikan(List.of(a, b), null, 1000, false));
    }

    @Test
    void filterBudgetBatasTepatDiikutkan() {
        List<Destinasi> hasil = RekomendasiWisata.rekomendasikan(semua, null, 10000, false);
        assertTrue(hasil.contains(murahBagus));
        assertTrue(hasil.contains(gratisCukup));
        assertTrue(!hasil.contains(mahalBagus));
    }

    @Test
    void budgetNolHanyaDestinasiGratis() {
        assertEquals(List.of(gratisCukup), RekomendasiWisata.rekomendasikan(semua, null, 0, false));
    }

    @Test
    void filterKategori() {
        assertEquals(List.of(budayaTanpaUlasan),
                RekomendasiWisata.rekomendasikan(semua, KategoriDestinasi.BUDAYA, ValidasiData.MAKS_HARGA, false));
    }

    @Test
    void hanyaFavorit() {
        assertEquals(List.of(murahBagus),
                RekomendasiWisata.rekomendasikan(semua, null, ValidasiData.MAKS_HARGA, true));
    }

    @Test
    void tanpaHasilMengembalikanDaftarKosong() {
        assertTrue(RekomendasiWisata.rekomendasikan(semua, KategoriDestinasi.REKREASI,
                ValidasiData.MAKS_HARGA, false).isEmpty());
        assertTrue(RekomendasiWisata.rekomendasikan(List.of(), null, 100, false).isEmpty());
    }

    @Test
    void hasilDibatasiSepuluh() {
        java.util.ArrayList<Destinasi> banyak = new java.util.ArrayList<>();
        for (int i = 0; i < RekomendasiWisata.BATAS_REKOMENDASI + 5; i++) {
            banyak.add(new DestinasiAlam("Tempat " + i, "L", 0, "J", "I"));
        }
        assertEquals(RekomendasiWisata.BATAS_REKOMENDASI,
                RekomendasiWisata.rekomendasikan(banyak, null, 0, false).size());
    }

    @Test
    void budgetTidakValidDitolak() {
        assertThrows(DataTidakValidException.class, () -> RekomendasiWisata.rekomendasikan(semua, null, -1, false));
        assertThrows(DataTidakValidException.class,
                () -> RekomendasiWisata.rekomendasikan(semua, null, Double.NaN, false));
        assertThrows(NullPointerException.class, () -> RekomendasiWisata.rekomendasikan(null, null, 0, false));
    }
}
