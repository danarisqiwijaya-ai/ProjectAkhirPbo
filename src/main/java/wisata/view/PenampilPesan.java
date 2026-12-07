package wisata.view;

/** Kemampuan dasar sebuah View untuk menampilkan pesan kepada pengguna. */
public interface PenampilPesan {

    /** Jenis pesan yang dapat ditampilkan View kepada pengguna. */
    enum JenisPesan {
        /** Pemberitahuan keberhasilan. */
        INFORMASI,
        /** Peringatan karena input pengguna belum benar. */
        PERINGATAN,
        /** Kesalahan sistem, misalnya gagal menyimpan. */
        KESALAHAN
    }

    /**
     * Menampilkan pesan kepada pengguna.
     *
     * @param jenis jenis pesan
     * @param judul judul pesan
     * @param pesan isi pesan
     */
    void tampilkanPesan(JenisPesan jenis, String judul, String pesan);
}
