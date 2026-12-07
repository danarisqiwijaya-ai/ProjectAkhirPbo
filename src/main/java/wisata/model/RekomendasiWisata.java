package wisata.model;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Aturan rekomendasi wisata: menyaring berdasarkan kategori, budget, dan favorit,
 * lalu mengurutkan dari yang paling layak direkomendasikan.
 */
public final class RekomendasiWisata {

    /** Jumlah maksimum rekomendasi yang dikembalikan. */
    public static final int BATAS_REKOMENDASI = 10;

    private RekomendasiWisata() {
        // Kelas utilitas, tidak untuk diinstansiasi.
    }

    /**
     * Urutan terbaik: rata-rata rating tertinggi, lalu ulasan terbanyak, lalu harga termurah,
     * lalu nama menurut abjad.
     *
     * @return pembanding destinasi dari yang terbaik
     */
    public static Comparator<Destinasi> urutanTerbaik() {
        return Comparator.<Destinasi>comparingDouble(Destinasi::getRataRataRating).reversed()
                .thenComparing(Comparator.<Destinasi>comparingInt(Destinasi::getJumlahUlasan).reversed())
                .thenComparingDouble(Destinasi::getHargaTiket)
                .thenComparing(Destinasi::getNama, String.CASE_INSENSITIVE_ORDER);
    }

    /**
     * Menyusun rekomendasi destinasi.
     *
     * @param semua seluruh destinasi yang tersedia
     * @param kategori kategori yang diinginkan; {@code null} berarti semua kategori
     * @param budgetMaks harga tiket maksimum dalam rupiah (gunakan {@link ValidasiData#MAKS_HARGA} untuk tanpa batas)
     * @param hanyaFavorit {@code true} untuk hanya menampilkan destinasi favorit
     * @return paling banyak {@link #BATAS_REKOMENDASI} destinasi terbaik, boleh kosong
     * @throws DataTidakValidException jika budget negatif, bukan angka, atau melebihi batas
     * @throws NullPointerException jika {@code semua} bernilai {@code null}
     */
    public static List<Destinasi> rekomendasikan(List<Destinasi> semua, KategoriDestinasi kategori,
                                                 double budgetMaks, boolean hanyaFavorit) {
        Objects.requireNonNull(semua, "semua");
        double batasHarga = ValidasiData.harga(budgetMaks);
        return semua.stream()
                .filter(d -> kategori == null || d.getKategori() == kategori)
                .filter(d -> d.getHargaTiket() <= batasHarga)
                .filter(d -> !hanyaFavorit || d.isFavorit())
                .sorted(urutanTerbaik())
                .limit(BATAS_REKOMENDASI)
                .collect(Collectors.toList());
    }
}
