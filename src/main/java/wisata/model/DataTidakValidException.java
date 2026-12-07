package wisata.model;

/**
 * Dilempar ketika data destinasi yang diberikan tidak memenuhi aturan validasi
 * (misalnya kolom kosong, harga negatif, atau nama duplikat).
 */
public class DataTidakValidException extends IllegalArgumentException {

    private static final long serialVersionUID = 1L;

    /**
     * Membuat exception dengan pesan yang aman ditampilkan langsung ke pengguna.
     *
     * @param pesan penjelasan singkat mengapa data tidak valid
     */
    public DataTidakValidException(String pesan) {
        super(pesan);
    }
}
