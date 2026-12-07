package wisata.model;

/**
 * Dilempar ketika data destinasi gagal dibaca dari atau ditulis ke media penyimpanan.
 */
public class PenyimpananException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Membuat exception penyimpanan.
     *
     * @param pesan penjelasan kegagalan
     * @param penyebab exception asli yang menyebabkan kegagalan (boleh {@code null})
     */
    public PenyimpananException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }

    /**
     * Membuat exception penyimpanan tanpa penyebab.
     *
     * @param pesan penjelasan kegagalan
     */
    public PenyimpananException(String pesan) {
        super(pesan);
    }
}
