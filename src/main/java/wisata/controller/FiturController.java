package wisata.controller;

import wisata.model.Destinasi;
import wisata.model.DataTidakValidException;
import wisata.model.DestinasiManager;
import wisata.model.Ulasan;
import wisata.model.ValidasiData;
import wisata.view.FiturView;
import wisata.view.FiturView.Halaman;
import wisata.view.PenampilPesan.JenisPesan;
import wisata.view.FiturView.RekomendasiInput;
import wisata.view.FiturView.UlasanInput;

/**
 * Controller fitur lanjutan: dashboard, rekomendasi, favorit, serta rating dan ulasan.
 * Berdiri terpisah dari {@link DestinasiController} sehingga fitur CRUD tidak terpengaruh.
 */
public class FiturController {

    private static final String JUDUL_BELUM_MEMILIH = "Belum Memilih";

    private final DestinasiManager manager;
    private final FiturView view;

    /**
     * Menghubungkan Model dan View, memasang event handler, lalu menampilkan data awal.
     *
     * @param manager Model yang dikelola
     * @param view View fitur lanjutan
     */
    public FiturController(DestinasiManager manager, FiturView view) {
        this.manager = manager;
        this.view = view;
        pasangEvent();
        segarkanDashboard();
        cariRekomendasi();
    }

    private void pasangEvent() {
        view.setOnHalamanDibuka(this::saatHalamanDibuka);
        view.setOnCariRekomendasi(this::cariRekomendasi);
        view.setOnKirimUlasan(this::kirimUlasan);
        view.setOnFavorit(this::ubahFavorit);
    }

    /** Memuat ulang data halaman agar mencerminkan perubahan yang dibuat di halaman lain. */
    private void saatHalamanDibuka(Halaman halaman) {
        switch (halaman) {
            case DASHBOARD -> segarkanDashboard();
            case REKOMENDASI -> cariRekomendasi();
            case DESTINASI -> view.segarkanTampilan();
        }
    }

    private void segarkanDashboard() {
        view.tampilkanDashboard(manager.hitungStatistik());
    }

    private void cariRekomendasi() {
        try {
            RekomendasiInput input = view.getRekomendasiInput();
            double budget = input.budget() == null || input.budget().isBlank()
                    ? ValidasiData.MAKS_HARGA
                    : ValidasiData.parseHarga(input.budget());
            view.tampilkanRekomendasi(
                    manager.rekomendasikan(input.kategori(), budget, input.hanyaFavorit()));
        } catch (DataTidakValidException e) {
            view.tampilkanPesan(JenisPesan.PERINGATAN, "Budget Tidak Valid", e.getMessage());
        }
    }

    private void kirimUlasan() {
        Destinasi dipilih = view.getDestinasiTerpilih().orElse(null);
        if (dipilih == null) {
            view.tampilkanPesan(JenisPesan.PERINGATAN, JUDUL_BELUM_MEMILIH,
                    "Pilih destinasi yang ingin diulas.");
            return;
        }
        PelaksanaAksi.jalankan(view, () -> {
            UlasanInput input = view.getUlasanInput();
            Ulasan ulasan = new Ulasan(input.penulis(), ValidasiData.rating(input.rating()),
                    input.komentar());
            manager.tambahUlasan(dipilih, ulasan);
            view.bersihkanFormUlasan();
            view.segarkanTampilan();
            view.tampilkanPesan(JenisPesan.INFORMASI, "Terima Kasih", "Ulasan Anda berhasil ditambahkan.");
        });
    }

    private void ubahFavorit() {
        Destinasi dipilih = view.getDestinasiTerpilih().orElse(null);
        if (dipilih == null) {
            view.tampilkanPesan(JenisPesan.PERINGATAN, JUDUL_BELUM_MEMILIH,
                    "Pilih destinasi yang ingin dijadikan favorit.");
            return;
        }
        PelaksanaAksi.jalankan(view, () -> {
            manager.aturFavorit(dipilih, !dipilih.isFavorit());
            view.segarkanTampilan();
        });
    }
}
