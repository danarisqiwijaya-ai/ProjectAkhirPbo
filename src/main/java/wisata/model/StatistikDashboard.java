package wisata.model;

import java.util.List;
import java.util.Map;

/**
 * Ringkasan data untuk halaman dashboard.
 *
 * @param totalDestinasi jumlah seluruh destinasi
 * @param perKategori jumlah destinasi pada tiap kategori (semua kategori selalu ada)
 * @param rataRataHarga rata-rata harga tiket dalam rupiah, 0 bila tidak ada destinasi
 * @param jumlahGratis banyaknya destinasi bertiket gratis
 * @param jumlahFavorit banyaknya destinasi favorit
 * @param jumlahUlasan total ulasan pada semua destinasi
 * @param rataRataRating rata-rata seluruh rating, 0 bila belum ada ulasan
 * @param teratas destinasi berating tertinggi yang sudah punya ulasan
 */
public record StatistikDashboard(int totalDestinasi, Map<KategoriDestinasi, Integer> perKategori,
                                 double rataRataHarga, int jumlahGratis, int jumlahFavorit,
                                 int jumlahUlasan, double rataRataRating, List<Destinasi> teratas) {
}
