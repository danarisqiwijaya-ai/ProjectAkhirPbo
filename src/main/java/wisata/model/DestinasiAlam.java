package wisata.model;

/** Destinasi wisata alam. */
public class DestinasiAlam extends Destinasi {

    private static final long serialVersionUID = 3L;

    private String aktivitas;

    /**
     * Membuat destinasi wisata alam.
     *
     * @param nama nama tempat
     * @param lokasi lokasi tempat
     * @param hargaTiket harga tiket dalam rupiah
     * @param jamOperasional jam operasional
     * @param aktivitas aktivitas utama
     * @throws DataTidakValidException jika salah satu data tidak valid
     */
    public DestinasiAlam(String nama, String lokasi, double hargaTiket,
                         String jamOperasional, String aktivitas) {
        super(nama, lokasi, hargaTiket, jamOperasional);
        setInfoTambahan(aktivitas);
    }

    /**
     * Mengambil kategori destinasi ini.
     *
     * @return {@link KategoriDestinasi#ALAM}
     */
    @Override
    public KategoriDestinasi getKategori() {
        return KategoriDestinasi.ALAM;
    }

    /**
     * Mengambil label informasi tambahan kategori ini.
     *
     * @return label dari {@link KategoriDestinasi#ALAM}
     */
    @Override
    public String getLabelInfoTambahan() {
        return KategoriDestinasi.ALAM.getLabelInfoTambahan();
    }

    /**
     * Mengambil aktivitas utama.
     *
     * @return aktivitas utama
     */
    @Override
    public String getInfoTambahan() {
        return aktivitas;
    }

    /**
     * Mengubah aktivitas utama.
     *
     * @param info nilai baru
     * @throws DataTidakValidException jika kosong atau terlalu panjang
     */
    @Override
    public void setInfoTambahan(String info) {
        this.aktivitas = ValidasiData.teksWajib(info, "Informasi tambahan");
    }
}
