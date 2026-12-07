package wisata.model;

/** Destinasi wisata budaya dan sejarah. */
public class DestinasiBudaya extends Destinasi {

    private static final long serialVersionUID = 3L;

    private String peninggalan;

    /**
     * Membuat destinasi wisata budaya dan sejarah.
     *
     * @param nama nama tempat
     * @param lokasi lokasi tempat
     * @param hargaTiket harga tiket dalam rupiah
     * @param jamOperasional jam operasional
     * @param peninggalan peninggalan utama
     * @throws DataTidakValidException jika salah satu data tidak valid
     */
    public DestinasiBudaya(String nama, String lokasi, double hargaTiket,
                         String jamOperasional, String peninggalan) {
        super(nama, lokasi, hargaTiket, jamOperasional);
        setInfoTambahan(peninggalan);
    }

    /**
     * Mengambil kategori destinasi ini.
     *
     * @return {@link KategoriDestinasi#BUDAYA}
     */
    @Override
    public KategoriDestinasi getKategori() {
        return KategoriDestinasi.BUDAYA;
    }

    /**
     * Mengambil label informasi tambahan kategori ini.
     *
     * @return label dari {@link KategoriDestinasi#BUDAYA}
     */
    @Override
    public String getLabelInfoTambahan() {
        return KategoriDestinasi.BUDAYA.getLabelInfoTambahan();
    }

    /**
     * Mengambil peninggalan utama.
     *
     * @return peninggalan utama
     */
    @Override
    public String getInfoTambahan() {
        return peninggalan;
    }

    /**
     * Mengubah peninggalan utama.
     *
     * @param info nilai baru
     * @throws DataTidakValidException jika kosong atau terlalu panjang
     */
    @Override
    public void setInfoTambahan(String info) {
        this.peninggalan = ValidasiData.teksWajib(info, "Informasi tambahan");
    }
}
