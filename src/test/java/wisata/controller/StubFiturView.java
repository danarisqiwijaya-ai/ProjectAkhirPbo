package wisata.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import wisata.model.Destinasi;
import wisata.model.StatistikDashboard;
import wisata.view.FiturView;
import wisata.view.FiturView.Halaman;
import wisata.view.PenampilPesan.JenisPesan;
import wisata.view.FiturView.RekomendasiInput;
import wisata.view.FiturView.UlasanInput;

/** View fitur palsu untuk menguji FiturController tanpa JavaFX. */
class StubFiturView implements FiturView {

    Consumer<Halaman> halamanDibuka;
    Runnable cariRekomendasi;
    Runnable kirimUlasan;
    Runnable favorit;

    RekomendasiInput rekomendasiInput = new RekomendasiInput(null, "", false);
    UlasanInput ulasanInput = new UlasanInput("", null, "");
    Destinasi terpilih;

    StatistikDashboard dashboard;
    int jumlahDashboard;
    List<Destinasi> rekomendasi = new ArrayList<>();
    int jumlahBersihUlasan;
    int jumlahSegarkan;
    JenisPesan jenisPesanTerakhir;
    String pesanTerakhir;
    int jumlahPesan;

    @Override public void setOnHalamanDibuka(Consumer<Halaman> aksi) { halamanDibuka = aksi; }
    @Override public void setOnCariRekomendasi(Runnable aksi) { cariRekomendasi = aksi; }
    @Override public void setOnKirimUlasan(Runnable aksi) { kirimUlasan = aksi; }
    @Override public void setOnFavorit(Runnable aksi) { favorit = aksi; }

    @Override
    public void tampilkanDashboard(StatistikDashboard statistik) {
        dashboard = statistik;
        jumlahDashboard++;
    }

    @Override public RekomendasiInput getRekomendasiInput() { return rekomendasiInput; }
    @Override public void tampilkanRekomendasi(List<Destinasi> hasil) { rekomendasi = new ArrayList<>(hasil); }
    @Override public UlasanInput getUlasanInput() { return ulasanInput; }
    @Override public void bersihkanFormUlasan() { jumlahBersihUlasan++; }
    @Override public Optional<Destinasi> getDestinasiTerpilih() { return Optional.ofNullable(terpilih); }
    @Override public void segarkanTampilan() { jumlahSegarkan++; }

    @Override
    public void tampilkanPesan(JenisPesan jenis, String judul, String pesan) {
        jenisPesanTerakhir = jenis;
        pesanTerakhir = pesan;
        jumlahPesan++;
    }
}
