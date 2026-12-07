package wisata.view;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import wisata.model.Destinasi;
import wisata.model.ValidasiData;

/** Pengubah data destinasi menjadi teks tampilan. Bagian dari View, tanpa logika bisnis. */
public final class DestinasiFormatter {

    private static final String LABEL_GRATIS = "Gratis";
    private static final String FORMAT_BARIS = "%-17s: %s";
    private static final String BINTANG_PENUH = "\u2605";
    private static final String BINTANG_KOSONG = "\u2606";
    private static final String TEKS_BELUM_ADA_ULASAN = "Belum ada ulasan";
    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private DestinasiFormatter() {
        // Kelas utilitas, tidak untuk diinstansiasi.
    }

    /**
     * Memformat harga tiket sebagai teks rupiah.
     *
     * @param harga harga tiket dalam rupiah
     * @return "Gratis" untuk harga 0, selain itu misalnya "Rp 35.000"
     */
    public static String formatHarga(double harga) {
        if (harga == 0) {
            return LABEL_GRATIS;
        }
        return String.format(Locale.US, "Rp %,.0f", harga).replace(',', '.');
    }

    /**
     * Memformat harga sebagai teks angka polos untuk diisikan ke kolom input.
     *
     * @param harga harga tiket dalam rupiah
     * @return angka tanpa notasi ilmiah dan tanpa nol di belakang, misalnya "35000"
     */
    public static String formatHargaInput(double harga) {
        return BigDecimal.valueOf(harga).stripTrailingZeros().toPlainString();
    }

    /**
     * Menyusun teks detail satu destinasi, satu informasi per baris.
     *
     * @param destinasi destinasi yang ditampilkan
     * @return teks detail multi-baris
     */
    public static String formatDetail(Destinasi destinasi) {
        return String.join("\n",
                baris("Nama Tempat", destinasi.getNama()),
                baris("Lokasi", destinasi.getLokasi()),
                baris("Kategori Wisata", destinasi.getKategori().getNama()),
                baris("Harga Tiket", formatHarga(destinasi.getHargaTiket())),
                baris("Jam Operasional", destinasi.getJamOperasional()),
                baris(destinasi.getKategori().getLabelInfoTambahan(), destinasi.getInfoTambahan()));
    }

    /**
     * Memformat rata-rata rating beserta jumlah ulasan.
     *
     * @param rataRata rata-rata rating
     * @param jumlahUlasan banyaknya ulasan
     * @return misalnya "★ 4.5 (3 ulasan)", atau "Belum ada ulasan" bila belum ada ulasan
     */
    public static String formatRating(double rataRata, int jumlahUlasan) {
        if (jumlahUlasan == 0) {
            return TEKS_BELUM_ADA_ULASAN;
        }
        return String.format(Locale.US, BINTANG_PENUH + " %.1f (%d ulasan)", rataRata, jumlahUlasan);
    }

    /**
     * Memformat rata-rata rating secara ringkas untuk kolom tabel.
     *
     * @param rataRata rata-rata rating
     * @param jumlahUlasan banyaknya ulasan
     * @return misalnya "★ 4.5", atau "-" bila belum ada ulasan
     */
    public static String formatRatingSingkat(double rataRata, int jumlahUlasan) {
        if (jumlahUlasan == 0) {
            return "-";
        }
        return String.format(Locale.US, BINTANG_PENUH + " %.1f", rataRata);
    }

    /**
     * Menggambarkan rating sebagai deretan bintang.
     *
     * @param rating nilai rating (dibatasi pada rentang rating yang berlaku)
     * @return lima bintang dengan sebagian terisi, misalnya "★★★★☆" untuk rating 4
     */
    public static String formatBintang(int rating) {
        int isi = Math.max(0, Math.min(rating, ValidasiData.RATING_MAKS));
        return BINTANG_PENUH.repeat(isi) + BINTANG_KOSONG.repeat(ValidasiData.RATING_MAKS - isi);
    }

    /**
     * Memformat tanggal ulasan.
     *
     * @param tanggal tanggal yang diformat
     * @return teks berformat hari/bulan/tahun, misalnya "05/12/2026"
     */
    public static String formatTanggal(LocalDate tanggal) {
        return tanggal.format(FORMAT_TANGGAL);
    }

    private static String baris(String label, String nilai) {
        return String.format(FORMAT_BARIS, label, nilai);
    }
}
