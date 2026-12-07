package wisata.model;

import java.util.regex.Pattern;

/**
 * Kumpulan aturan validasi data destinasi dan ulasan. Semua method bersifat statis dan
 * melempar {@link DataTidakValidException} bila data tidak valid.
 */
public final class ValidasiData {

    /** Panjang maksimum untuk setiap isian teks biasa. */
    public static final int MAKS_PANJANG_TEKS = 150;

    /** Panjang maksimum untuk komentar ulasan. */
    public static final int MAKS_PANJANG_ULASAN = 300;

    /** Rating terendah yang diperbolehkan. */
    public static final int RATING_MIN = 1;

    /** Rating tertinggi yang diperbolehkan. */
    public static final int RATING_MAKS = 5;

    /** Harga tiket maksimum yang masih dianggap wajar (Rp 100 juta). */
    public static final double MAKS_HARGA = 100_000_000d;

    private static final Pattern POLA_ANGKA = Pattern.compile("\\d+(\\.\\d+)?");

    private ValidasiData() {
        // Kelas utilitas, tidak untuk diinstansiasi.
    }

    /**
     * Memastikan teks tidak kosong dan tidak melebihi {@link #MAKS_PANJANG_TEKS}.
     *
     * @param nilai teks yang diperiksa
     * @param namaField nama isian, dipakai untuk pesan kesalahan
     * @return teks yang sudah dipangkas spasi di kedua ujungnya
     * @throws DataTidakValidException jika teks {@code null}, kosong, atau terlalu panjang
     */
    public static String teksWajib(String nilai, String namaField) {
        return teksWajib(nilai, namaField, MAKS_PANJANG_TEKS);
    }

    /**
     * Memastikan teks tidak kosong dan tidak melebihi batas panjang yang ditentukan.
     *
     * @param nilai teks yang diperiksa
     * @param namaField nama isian, dipakai untuk pesan kesalahan
     * @param maksPanjang panjang maksimum yang diperbolehkan
     * @return teks yang sudah dipangkas spasi di kedua ujungnya
     * @throws DataTidakValidException jika teks {@code null}, kosong, atau terlalu panjang
     */
    public static String teksWajib(String nilai, String namaField, int maksPanjang) {
        String hasil = nilai == null ? "" : nilai.trim();
        if (hasil.isEmpty()) {
            throw new DataTidakValidException(namaField + " wajib diisi.");
        }
        if (hasil.length() > maksPanjang) {
            throw new DataTidakValidException(namaField + " maksimal " + maksPanjang + " karakter.");
        }
        return hasil;
    }

    /**
     * Memastikan harga tiket berada pada rentang 0 sampai {@link #MAKS_HARGA}.
     *
     * @param nilai harga tiket dalam rupiah
     * @return harga yang sama jika valid
     * @throws DataTidakValidException jika harga negatif, bukan angka, atau melebihi batas
     */
    public static double harga(double nilai) {
        if (Double.isNaN(nilai) || nilai < 0 || nilai > MAKS_HARGA) {
            throw new DataTidakValidException(
                    "Harga tiket harus antara 0 dan " + (long) MAKS_HARGA + ".");
        }
        return nilai;
    }

    /**
     * Mengubah teks isian harga menjadi angka sekaligus memvalidasinya.
     * Hanya digit dengan pecahan desimal opsional yang diterima.
     *
     * @param teks isian harga dari pengguna
     * @return harga tiket dalam rupiah
     * @throws DataTidakValidException jika teks kosong, bukan angka, negatif, atau melebihi batas
     */
    public static double parseHarga(String teks) {
        String bersih = teks == null ? "" : teks.trim();
        if (bersih.isEmpty()) {
            throw new DataTidakValidException("Harga tiket wajib diisi.");
        }
        if (!POLA_ANGKA.matcher(bersih).matches()) {
            throw new DataTidakValidException("Harga tiket harus berupa angka (0 atau lebih)!");
        }
        return harga(Double.parseDouble(bersih));
    }

    /**
     * Memastikan rating berada pada rentang {@link #RATING_MIN} sampai {@link #RATING_MAKS}.
     *
     * @param nilai rating yang dipilih, boleh {@code null} bila belum dipilih
     * @return rating yang valid
     * @throws DataTidakValidException jika rating belum dipilih atau di luar rentang
     */
    public static int rating(Integer nilai) {
        if (nilai == null) {
            throw new DataTidakValidException("Rating wajib dipilih.");
        }
        if (nilai < RATING_MIN || nilai > RATING_MAKS) {
            throw new DataTidakValidException(
                    "Rating harus antara " + RATING_MIN + " dan " + RATING_MAKS + ".");
        }
        return nilai;
    }
}
