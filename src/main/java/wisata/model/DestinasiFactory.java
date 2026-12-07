package wisata.model;

/**
 * Factory untuk membuat objek {@link Destinasi} sesuai kategorinya sehingga
 * pemilihan subclass tidak tersebar di Controller.
 */
public final class DestinasiFactory {

    private DestinasiFactory() {
        // Kelas utilitas, tidak untuk diinstansiasi.
    }

    /**
     * Membuat destinasi dengan subclass yang sesuai kategori.
     *
     * @param kategori kategori destinasi
     * @param nama nama tempat
     * @param lokasi lokasi tempat
     * @param hargaTiket harga tiket dalam rupiah
     * @param jamOperasional jam operasional
     * @param infoTambahan informasi khas kategori
     * @return objek destinasi baru
     * @throws DataTidakValidException jika kategori {@code null} atau data tidak valid
     */
    public static Destinasi buat(KategoriDestinasi kategori, String nama, String lokasi,
                                 double hargaTiket, String jamOperasional, String infoTambahan) {
        if (kategori == null) {
            throw new DataTidakValidException("Kategori wajib dipilih.");
        }
        return switch (kategori) {
            case ALAM -> new DestinasiAlam(nama, lokasi, hargaTiket, jamOperasional, infoTambahan);
            case BUDAYA -> new DestinasiBudaya(nama, lokasi, hargaTiket, jamOperasional, infoTambahan);
            case REKREASI -> new DestinasiRekreasi(nama, lokasi, hargaTiket, jamOperasional, infoTambahan);
        };
    }
}
