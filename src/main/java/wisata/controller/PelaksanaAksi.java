package wisata.controller;

import wisata.model.DataTidakValidException;
import wisata.model.PenyimpananException;
import wisata.view.PenampilPesan.JenisPesan;
import wisata.view.PenampilPesan;

/** Menjalankan aksi Controller sambil menerjemahkan exception menjadi pesan untuk pengguna. */
final class PelaksanaAksi {

    private static final String JUDUL_TIDAK_VALID = "Data Tidak Valid";
    private static final String JUDUL_GAGAL_SIMPAN = "Gagal Menyimpan";

    /** Aksi yang dapat melempar kegagalan penyimpanan. */
    @FunctionalInterface
    interface AksiBerisiko {
        void jalankan() throws PenyimpananException;
    }

    private PelaksanaAksi() {
        // Kelas utilitas, tidak untuk diinstansiasi.
    }

    /**
     * Menjalankan aksi; kesalahan input dilaporkan sebagai peringatan dan kegagalan
     * penyimpanan dilaporkan sebagai kesalahan.
     *
     * @param tampilan tempat pesan ditampilkan
     * @param aksi aksi yang dijalankan
     */
    static void jalankan(PenampilPesan tampilan, AksiBerisiko aksi) {
        try {
            aksi.jalankan();
        } catch (DataTidakValidException e) {
            tampilan.tampilkanPesan(JenisPesan.PERINGATAN, JUDUL_TIDAK_VALID, e.getMessage());
        } catch (PenyimpananException e) {
            tampilan.tampilkanPesan(JenisPesan.KESALAHAN, JUDUL_GAGAL_SIMPAN, e.getMessage());
        }
    }
}
