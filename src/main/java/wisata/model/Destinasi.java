package wisata.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Superclass abstrak untuk semua destinasi wisata. Seluruh data divalidasi
 * saat objek dibuat maupun diubah lewat setter sehingga objek selalu valid.
 * Informasi khas tiap kategori (aktivitas, peninggalan, fasilitas) disimpan di subclass.
 * Mengimplementasikan {@link Serializable} agar dapat disimpan ke berkas.
 */
public abstract class Destinasi implements Serializable {

    private static final long serialVersionUID = 4L;

    private String nama;
    private String lokasi;
    private double hargaTiket;
    private String jamOperasional;
    private boolean favorit;
    private final List<Ulasan> ulasan = new ArrayList<>();

    /**
     * Membuat destinasi baru setelah data umum divalidasi.
     *
     * @param nama nama tempat
     * @param lokasi lokasi tempat
     * @param hargaTiket harga tiket dalam rupiah (0 berarti gratis)
     * @param jamOperasional jam operasional
     * @throws DataTidakValidException jika salah satu data tidak valid
     */
    protected Destinasi(String nama, String lokasi, double hargaTiket, String jamOperasional) {
        setNama(nama);
        setLokasi(lokasi);
        setHargaTiket(hargaTiket);
        setJamOperasional(jamOperasional);
    }

    /**
     * Memperbarui seluruh data destinasi. Semua data divalidasi lebih dulu; bila ada
     * yang tidak valid, tidak ada satu pun data yang berubah.
     *
     * @param namaBaru nama tempat
     * @param lokasiBaru lokasi tempat
     * @param hargaBaru harga tiket dalam rupiah
     * @param jamBaru jam operasional
     * @param infoBaru informasi tambahan khas kategori
     * @throws DataTidakValidException jika salah satu data tidak valid
     */
    public final void perbarui(String namaBaru, String lokasiBaru, double hargaBaru,
                               String jamBaru, String infoBaru) {
        String namaValid = ValidasiData.teksWajib(namaBaru, "Nama tempat");
        String lokasiValid = ValidasiData.teksWajib(lokasiBaru, "Lokasi");
        double hargaValid = ValidasiData.harga(hargaBaru);
        String jamValid = ValidasiData.teksWajib(jamBaru, "Jam operasional");
        String infoValid = ValidasiData.teksWajib(infoBaru, "Informasi tambahan");

        this.nama = namaValid;
        this.lokasi = lokasiValid;
        this.hargaTiket = hargaValid;
        this.jamOperasional = jamValid;
        setInfoTambahan(infoValid);
    }

    /**
     * Mengambil kategori destinasi (polymorphism: ditentukan oleh subclass).
     *
     * @return kategori destinasi ini
     */
    public abstract KategoriDestinasi getKategori();

    /**
     * Mengambil label informasi tambahan sesuai kategori.
     *
     * @return label, misalnya "Aktivitas Utama"
     */
    public abstract String getLabelInfoTambahan();

    /**
     * Mengambil informasi tambahan khas kategori.
     *
     * @return aktivitas, peninggalan, atau fasilitas sesuai subclass
     */
    public abstract String getInfoTambahan();

    /**
     * Mengubah informasi tambahan khas kategori.
     *
     * @param info informasi tambahan baru
     * @throws DataTidakValidException jika {@code info} kosong atau terlalu panjang
     */
    public abstract void setInfoTambahan(String info);

    /**
     * Mengambil nama tempat.
     *
     * @return nama tempat
     */
    public String getNama() {
        return nama;
    }

    /**
     * Mengubah nama tempat.
     *
     * @param nama nama baru
     * @throws DataTidakValidException jika nama kosong atau terlalu panjang
     */
    public final void setNama(String nama) {
        this.nama = ValidasiData.teksWajib(nama, "Nama tempat");
    }

    /**
     * Mengambil lokasi tempat.
     *
     * @return lokasi tempat
     */
    public String getLokasi() {
        return lokasi;
    }

    /**
     * Mengubah lokasi tempat.
     *
     * @param lokasi lokasi baru
     * @throws DataTidakValidException jika lokasi kosong atau terlalu panjang
     */
    public final void setLokasi(String lokasi) {
        this.lokasi = ValidasiData.teksWajib(lokasi, "Lokasi");
    }

    /**
     * Mengambil harga tiket.
     *
     * @return harga tiket dalam rupiah, 0 berarti gratis
     */
    public double getHargaTiket() {
        return hargaTiket;
    }

    /**
     * Mengubah harga tiket.
     *
     * @param hargaTiket harga baru dalam rupiah
     * @throws DataTidakValidException jika harga negatif atau melebihi batas
     */
    public final void setHargaTiket(double hargaTiket) {
        this.hargaTiket = ValidasiData.harga(hargaTiket);
    }

    /**
     * Mengambil jam operasional.
     *
     * @return jam operasional
     */
    public String getJamOperasional() {
        return jamOperasional;
    }

    /**
     * Mengubah jam operasional.
     *
     * @param jamOperasional jam operasional baru
     * @throws DataTidakValidException jika kosong atau terlalu panjang
     */
    public final void setJamOperasional(String jamOperasional) {
        this.jamOperasional = ValidasiData.teksWajib(jamOperasional, "Jam operasional");
    }

    /**
     * Menandai apakah destinasi ini menjadi favorit.
     *
     * @return {@code true} jika favorit
     */
    public boolean isFavorit() {
        return favorit;
    }

    /**
     * Mengubah status favorit.
     *
     * @param favorit {@code true} untuk menjadikan favorit
     */
    public void setFavorit(boolean favorit) {
        this.favorit = favorit;
    }

    /**
     * Menambahkan ulasan pengunjung.
     *
     * @param ulasanBaru ulasan yang ditambahkan
     * @throws DataTidakValidException jika ulasan {@code null}
     */
    public void tambahUlasan(Ulasan ulasanBaru) {
        if (ulasanBaru == null) {
            throw new DataTidakValidException("Ulasan tidak boleh kosong.");
        }
        ulasan.add(ulasanBaru);
    }

    /**
     * Menghapus sebuah ulasan.
     *
     * @param ulasanLama ulasan yang dihapus
     * @return {@code true} jika ulasan ditemukan dan dihapus
     */
    public boolean hapusUlasan(Ulasan ulasanLama) {
        return ulasan.remove(ulasanLama);
    }

    /**
     * Mengambil seluruh ulasan.
     *
     * @return daftar ulasan yang tidak dapat diubah, urutan dari yang paling lama
     */
    public List<Ulasan> getUlasan() {
        return Collections.unmodifiableList(ulasan);
    }

    /**
     * Mengambil jumlah ulasan.
     *
     * @return banyaknya ulasan
     */
    public int getJumlahUlasan() {
        return ulasan.size();
    }

    /**
     * Menghitung rata-rata rating dari seluruh ulasan.
     *
     * @return rata-rata rating, atau 0 jika belum ada ulasan
     */
    public double getRataRataRating() {
        return ulasan.stream().mapToInt(Ulasan::getRating).average().orElse(0);
    }
}
