package wisata.view;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import wisata.model.Destinasi;
import wisata.model.KategoriDestinasi;
import wisata.model.StatistikDashboard;

/**
 * Kontrak antara {@code FiturController} dan View untuk fitur lanjutan: dashboard,
 * rekomendasi, favorit, serta rating dan ulasan. Dipisahkan dari {@link DestinasiView}
 * agar fitur CRUD tidak terpengaruh.
 */
public interface FiturView extends PenampilPesan {

    /** Halaman utama aplikasi yang dapat dibuka dari menu navigasi. */
    enum Halaman {
        /** Ringkasan statistik. */
        DASHBOARD,
        /** Daftar, detail, dan pengelolaan destinasi. */
        DESTINASI,
        /** Rekomendasi wisata berdasarkan kategori dan budget. */
        REKOMENDASI
    }

    /**
     * Pilihan pengguna pada halaman rekomendasi (belum divalidasi).
     *
     * @param kategori kategori yang dipilih, {@code null} berarti semua
     * @param budget isian budget maksimal dalam bentuk teks, kosong berarti tanpa batas
     * @param hanyaFavorit {@code true} jika hanya ingin destinasi favorit
     */
    record RekomendasiInput(KategoriDestinasi kategori, String budget, boolean hanyaFavorit) {
    }

    /**
     * Isian form ulasan seperti diketik pengguna (belum divalidasi).
     *
     * @param penulis nama pengulas
     * @param rating rating yang dipilih, {@code null} bila belum dipilih
     * @param komentar isi ulasan
     */
    record UlasanInput(String penulis, Integer rating, String komentar) {
    }

    /**
     * Mendaftarkan aksi saat pengguna membuka sebuah halaman.
     *
     * @param aksi aksi yang menerima halaman yang dibuka
     */
    void setOnHalamanDibuka(Consumer<Halaman> aksi);

    /**
     * Menampilkan statistik pada dashboard.
     *
     * @param statistik ringkasan data
     */
    void tampilkanDashboard(StatistikDashboard statistik);

    /**
     * Mendaftarkan aksi tombol pencarian rekomendasi.
     *
     * @param aksi aksi yang dijalankan
     */
    void setOnCariRekomendasi(Runnable aksi);

    /**
     * Mengambil pilihan pada halaman rekomendasi.
     *
     * @return kategori, budget, dan opsi favorit
     */
    RekomendasiInput getRekomendasiInput();

    /**
     * Menampilkan hasil rekomendasi.
     *
     * @param hasil destinasi yang direkomendasikan, urut dari terbaik
     */
    void tampilkanRekomendasi(List<Destinasi> hasil);

    /**
     * Mendaftarkan aksi tombol kirim ulasan.
     *
     * @param aksi aksi yang dijalankan
     */
    void setOnKirimUlasan(Runnable aksi);

    /**
     * Mengambil isian form ulasan.
     *
     * @return data mentah form ulasan
     */
    UlasanInput getUlasanInput();

    /** Mengosongkan form ulasan. */
    void bersihkanFormUlasan();

    /**
     * Mendaftarkan aksi tombol favorit.
     *
     * @param aksi aksi yang dijalankan
     */
    void setOnFavorit(Runnable aksi);

    /**
     * Mengambil destinasi yang sedang dipilih pada tabel.
     *
     * @return destinasi terpilih, atau kosong jika tidak ada
     */
    Optional<Destinasi> getDestinasiTerpilih();

    /** Menyegarkan tabel dan panel detail agar menampilkan data terbaru. */
    void segarkanTampilan();
}
