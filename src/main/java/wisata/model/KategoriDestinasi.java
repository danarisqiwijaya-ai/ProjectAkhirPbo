package wisata.model;

/**
 * Kategori destinasi wisata beserta label informasi tambahan yang khas untuk tiap kategori.
 */
public enum KategoriDestinasi {

    /** Wisata alam, informasi tambahannya berupa aktivitas utama. */
    ALAM("Alam", "Aktivitas Utama"),
    /** Wisata budaya dan sejarah, informasi tambahannya berupa peninggalan utama. */
    BUDAYA("Budaya", "Peninggalan Utama"),
    /** Wisata rekreasi, informasi tambahannya berupa fasilitas. */
    REKREASI("Rekreasi", "Fasilitas");

    private final String nama;
    private final String labelInfoTambahan;

    KategoriDestinasi(String nama, String labelInfoTambahan) {
        this.nama = nama;
        this.labelInfoTambahan = labelInfoTambahan;
    }

    /**
     * Mengambil nama kategori yang ramah dibaca.
     *
     * @return nama kategori, misalnya "Alam"
     */
    public String getNama() {
        return nama;
    }

    /**
     * Mengambil label untuk kolom informasi tambahan kategori ini.
     *
     * @return label informasi tambahan, misalnya "Aktivitas Utama"
     */
    public String getLabelInfoTambahan() {
        return labelInfoTambahan;
    }

    /**
     * Mencari kategori berdasarkan nama (tidak peka huruf besar/kecil).
     *
     * @param nama nama kategori yang dicari
     * @return kategori yang cocok
     * @throws DataTidakValidException jika tidak ada kategori dengan nama tersebut
     */
    public static KategoriDestinasi dariNama(String nama) {
        for (KategoriDestinasi kategori : values()) {
            if (kategori.nama.equalsIgnoreCase(nama == null ? "" : nama.trim())) {
                return kategori;
            }
        }
        throw new DataTidakValidException("Kategori tidak dikenal: " + nama);
    }

    /**
     * Mengembalikan nama kategori agar tampil rapi pada komponen GUI.
     *
     * @return nama kategori
     */
    @Override
    public String toString() {
        return nama;
    }
}
