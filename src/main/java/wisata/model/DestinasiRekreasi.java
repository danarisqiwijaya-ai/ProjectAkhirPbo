package wisata.model;

/** Destinasi wisata rekreasi atau taman hiburan. */
public class DestinasiRekreasi extends Destinasi {

    private static final long serialVersionUID = 3L;

    private String fasilitas;

    /**
     * Membuat destinasi wisata rekreasi atau taman hiburan.
     *
     * @param nama nama tempat
     * @param lokasi lokasi tempat
     * @param hargaTiket harga tiket dalam rupiah
     * @param jamOperasional jam operasional
     * @param fasilitas fasilitas yang tersedia
     * @throws DataTidakValidException jika salah satu data tidak valid
     */
    public DestinasiRekreasi(String nama, String lokasi, double hargaTiket,
                         String jamOperasional, String fasilitas) {
        super(nama, lokasi, hargaTiket, jamOperasional);
        setInfoTambahan(fasilitas);
    }

    /**
     * Mengambil kategori destinasi ini.
     *
     * @return {@link KategoriDestinasi#REKREASI}
     */
    @Override
    public KategoriDestinasi getKategori() {
        return KategoriDestinasi.REKREASI;
    }

    /**
     * Mengambil label informasi tambahan kategori ini.
     *
     * @return label dari {@link KategoriDestinasi#REKREASI}
     */
    @Override
    public String getLabelInfoTambahan() {
        return KategoriDestinasi.REKREASI.getLabelInfoTambahan();
    }

    /**
     * Mengambil fasilitas yang tersedia.
     *
     * @return fasilitas yang tersedia
     */
    @Override
    public String getInfoTambahan() {
        return fasilitas;
    }

    /**
     * Mengubah fasilitas yang tersedia.
     *
     * @param info nilai baru
     * @throws DataTidakValidException jika kosong atau terlalu panjang
     */
    @Override
    public void setInfoTambahan(String info) {
        this.fasilitas = ValidasiData.teksWajib(info, "Informasi tambahan");
    }
}
