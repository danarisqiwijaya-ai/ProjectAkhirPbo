package wisata.controller;

import wisata.model.Destinasi;
import wisata.model.DestinasiFactory;
import wisata.model.DestinasiManager;
import wisata.model.ValidasiData;
import wisata.view.DestinasiView;
import wisata.view.DestinasiView.FormInput;
import wisata.view.PenampilPesan.JenisPesan;

/**
 * Controller: menangani event dari View, memanggil Model, lalu memperbarui View.
 * Seluruh kesalahan input dan penyimpanan ditangkap di sini dan dilaporkan ke pengguna.
 */
public class DestinasiController {

    private static final String JUDUL_BERHASIL = "Berhasil";
    private static final String JUDUL_BELUM_MEMILIH = "Belum Memilih";

    private final DestinasiManager manager;
    private final DestinasiView view;

    /**
     * Menghubungkan Model dan View, memasang event handler, lalu menampilkan data awal.
     *
     * @param manager Model yang dikelola
     * @param view View yang dikendalikan
     */
    public DestinasiController(DestinasiManager manager, DestinasiView view) {
        this.manager = manager;
        this.view = view;
        pasangEvent();
        segarkanDaftar();
        perbaruiLabelInfo();
    }

    /** Menampilkan peringatan jika data tersimpan gagal dimuat saat aplikasi dimulai. */
    public void tampilkanPeringatanAwal() {
        manager.getPeringatanAwal().ifPresent(
                pesan -> view.tampilkanPesan(JenisPesan.PERINGATAN, "Peringatan", pesan));
    }

    private void pasangEvent() {
        view.setOnCari(this::segarkanDaftar);
        view.setOnKategoriBerubah(this::perbaruiLabelInfo);
        view.setOnPilih(this::saatDestinasiDipilih);
        view.setOnTambah(this::tambah);
        view.setOnUbah(this::ubah);
        view.setOnHapus(this::hapus);
        view.setOnBersihkan(this::bersihkan);
    }

    private void segarkanDaftar() {
        view.tampilkanDaftar(manager.cari(view.getKataCari(), view.getFilterKategori().orElse(null)));
    }

    private void perbaruiLabelInfo() {
        FormInput form = view.getFormInput();
        if (form.kategori() != null) {
            view.setLabelInfo(form.kategori().getLabelInfoTambahan());
        }
    }

    private void saatDestinasiDipilih(Destinasi dipilih) {
        if (dipilih != null) {
            view.isiForm(dipilih);
        }
    }

    private void tambah() {
        PelaksanaAksi.jalankan(view, () -> {
            FormInput form = view.getFormInput();
            Destinasi baru = DestinasiFactory.buat(form.kategori(), form.nama(), form.lokasi(),
                    ValidasiData.parseHarga(form.harga()), form.jam(), form.info());
            manager.tambah(baru);
            segarkanDaftar();
            bersihkan();
            view.tampilkanPesan(JenisPesan.INFORMASI, JUDUL_BERHASIL,
                    "Destinasi '" + baru.getNama() + "' berhasil ditambahkan.");
        });
    }

    private void ubah() {
        Destinasi dipilih = view.getDestinasiTerpilih().orElse(null);
        if (dipilih == null) {
            view.tampilkanPesan(JenisPesan.PERINGATAN, JUDUL_BELUM_MEMILIH,
                    "Pilih destinasi pada tabel yang ingin diubah.");
            return;
        }
        PelaksanaAksi.jalankan(view, () -> {
            FormInput form = view.getFormInput();
            manager.ubah(dipilih, form.nama(), form.lokasi(),
                    ValidasiData.parseHarga(form.harga()), form.jam(), form.info());
            segarkanDaftar();
            view.tampilkanDetail(dipilih);
            view.tampilkanPesan(JenisPesan.INFORMASI, JUDUL_BERHASIL, "Data destinasi berhasil diubah.");
        });
    }

    private void hapus() {
        Destinasi dipilih = view.getDestinasiTerpilih().orElse(null);
        if (dipilih == null) {
            view.tampilkanPesan(JenisPesan.PERINGATAN, JUDUL_BELUM_MEMILIH,
                    "Pilih destinasi pada tabel yang ingin dihapus.");
            return;
        }
        if (!view.konfirmasiHapus(dipilih.getNama())) {
            return;
        }
        PelaksanaAksi.jalankan(view, () -> {
            manager.hapus(dipilih);
            segarkanDaftar();
            bersihkan();
        });
    }

    private void bersihkan() {
        view.bersihkanForm();
        perbaruiLabelInfo();
    }
}
