package wisata.view;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import wisata.model.Destinasi;
import wisata.model.KategoriDestinasi;

/**
 * Kontrak antara Controller dan View. Controller hanya mengenal interface ini,
 * sehingga logika Controller dapat diuji tanpa menjalankan JavaFX.
 */
public interface DestinasiView extends PenampilPesan {

    /**
     * Data mentah dari form destinasi seperti diketik pengguna (belum divalidasi).
     *
     * @param kategori kategori yang dipilih, bisa {@code null}
     * @param nama isian nama tempat
     * @param lokasi isian lokasi
     * @param harga isian harga tiket dalam bentuk teks
     * @param jam isian jam operasional
     * @param info isian informasi tambahan
     */
    record FormInput(KategoriDestinasi kategori, String nama, String lokasi,
                     String harga, String jam, String info) {
    }

    /**
     * Mendaftarkan aksi saat pengguna mencari atau mengganti filter kategori.
     *
     * @param aksi aksi yang dijalankan
     */
    void setOnCari(Runnable aksi);

    /**
     * Mendaftarkan aksi saat kategori pada form diganti.
     *
     * @param aksi aksi yang dijalankan
     */
    void setOnKategoriBerubah(Runnable aksi);

    /**
     * Mendaftarkan aksi saat baris tabel dipilih.
     *
     * @param aksi aksi yang menerima destinasi terpilih (bisa {@code null} bila pilihan dilepas)
     */
    void setOnPilih(Consumer<Destinasi> aksi);

    /**
     * Mendaftarkan aksi tombol Tambah.
     *
     * @param aksi aksi yang dijalankan
     */
    void setOnTambah(Runnable aksi);

    /**
     * Mendaftarkan aksi tombol Ubah.
     *
     * @param aksi aksi yang dijalankan
     */
    void setOnUbah(Runnable aksi);

    /**
     * Mendaftarkan aksi tombol Hapus.
     *
     * @param aksi aksi yang dijalankan
     */
    void setOnHapus(Runnable aksi);

    /**
     * Mendaftarkan aksi tombol Bersihkan.
     *
     * @param aksi aksi yang dijalankan
     */
    void setOnBersihkan(Runnable aksi);

    /**
     * Mengambil kata kunci pencarian yang diketik pengguna.
     *
     * @return kata kunci, boleh kosong
     */
    String getKataCari();

    /**
     * Mengambil filter kategori yang dipilih.
     *
     * @return kategori terpilih, atau kosong jika "Semua"
     */
    Optional<KategoriDestinasi> getFilterKategori();

    /**
     * Mengambil isi form saat ini.
     *
     * @return data mentah form
     */
    FormInput getFormInput();

    /**
     * Mengambil destinasi yang sedang dipilih pada tabel.
     *
     * @return destinasi terpilih, atau kosong jika tidak ada
     */
    Optional<Destinasi> getDestinasiTerpilih();

    /**
     * Menampilkan daftar destinasi pada tabel.
     *
     * @param daftar destinasi yang ditampilkan
     */
    void tampilkanDaftar(List<Destinasi> daftar);

    /**
     * Mengisi form dengan data sebuah destinasi dan menampilkan detailnya.
     *
     * @param destinasi destinasi sumber data
     */
    void isiForm(Destinasi destinasi);

    /** Mengosongkan form, melepas pilihan tabel, dan mereset panel detail. */
    void bersihkanForm();

    /**
     * Mengganti label kolom informasi tambahan.
     *
     * @param label label baru
     */
    void setLabelInfo(String label);

    /**
     * Menampilkan detail sebuah destinasi pada panel detail.
     *
     * @param destinasi destinasi yang ditampilkan
     */
    void tampilkanDetail(Destinasi destinasi);

    /**
     * Meminta konfirmasi penghapusan.
     *
     * @param nama nama destinasi yang akan dihapus
     * @return {@code true} jika pengguna menyetujui
     */
    boolean konfirmasiHapus(String nama);
}
