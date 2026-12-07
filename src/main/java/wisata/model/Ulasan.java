package wisata.model;

import java.io.Serializable;
import java.time.LocalDate;

/** Ulasan pengunjung terhadap sebuah destinasi. Objek bersifat tidak dapat diubah (immutable). */
public class Ulasan implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final String NAMA_FIELD_PENULIS = "Nama pengulas";
    private static final String NAMA_FIELD_KOMENTAR = "Ulasan";

    private final String penulis;
    private final int rating;
    private final String komentar;
    private final LocalDate tanggal;

    /**
     * Membuat ulasan bertanggal hari ini.
     *
     * @param penulis nama pengulas
     * @param rating nilai {@value ValidasiData#RATING_MIN} sampai {@value ValidasiData#RATING_MAKS}
     * @param komentar isi ulasan
     * @throws DataTidakValidException jika salah satu data tidak valid
     */
    public Ulasan(String penulis, int rating, String komentar) {
        this(penulis, rating, komentar, LocalDate.now());
    }

    /**
     * Membuat ulasan dengan tanggal tertentu.
     *
     * @param penulis nama pengulas
     * @param rating nilai rating
     * @param komentar isi ulasan
     * @param tanggal tanggal ulasan dibuat
     * @throws DataTidakValidException jika salah satu data tidak valid atau tanggal {@code null}
     */
    public Ulasan(String penulis, int rating, String komentar, LocalDate tanggal) {
        if (tanggal == null) {
            throw new DataTidakValidException("Tanggal ulasan wajib diisi.");
        }
        this.penulis = ValidasiData.teksWajib(penulis, NAMA_FIELD_PENULIS);
        this.rating = ValidasiData.rating(rating);
        this.komentar = ValidasiData.teksWajib(komentar, NAMA_FIELD_KOMENTAR,
                ValidasiData.MAKS_PANJANG_ULASAN);
        this.tanggal = tanggal;
    }

    /**
     * Mengambil nama pengulas.
     *
     * @return nama pengulas
     */
    public String getPenulis() {
        return penulis;
    }

    /**
     * Mengambil rating.
     *
     * @return rating antara {@value ValidasiData#RATING_MIN} dan {@value ValidasiData#RATING_MAKS}
     */
    public int getRating() {
        return rating;
    }

    /**
     * Mengambil isi ulasan.
     *
     * @return komentar ulasan
     */
    public String getKomentar() {
        return komentar;
    }

    /**
     * Mengambil tanggal ulasan.
     *
     * @return tanggal ulasan dibuat
     */
    public LocalDate getTanggal() {
        return tanggal;
    }
}
