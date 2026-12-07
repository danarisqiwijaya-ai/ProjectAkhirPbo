package wisata.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import wisata.model.Destinasi;
import wisata.model.KategoriDestinasi;
import wisata.view.DestinasiView;
import wisata.view.DestinasiView.FormInput;
import wisata.view.PenampilPesan.JenisPesan;

/** View palsu untuk menguji Controller tanpa JavaFX. */
class StubView implements DestinasiView {

    Runnable cari;
    Runnable kategoriBerubah;
    Consumer<Destinasi> pilih;
    Runnable tambah;
    Runnable ubah;
    Runnable hapus;
    Runnable bersihkan;

    String kataCari = "";
    KategoriDestinasi filter;
    FormInput form = new FormInput(KategoriDestinasi.ALAM, "", "", "", "", "");
    Destinasi terpilih;
    boolean setujuHapus = true;

    List<Destinasi> daftarTampil = new ArrayList<>();
    Destinasi formDiisiDengan;
    int jumlahBersihkan;
    String labelInfo;
    Destinasi detailDitampilkan;
    JenisPesan jenisPesanTerakhir;
    String pesanTerakhir;
    int jumlahPesan;

    @Override public void setOnCari(Runnable aksi) { cari = aksi; }
    @Override public void setOnKategoriBerubah(Runnable aksi) { kategoriBerubah = aksi; }
    @Override public void setOnPilih(Consumer<Destinasi> aksi) { pilih = aksi; }
    @Override public void setOnTambah(Runnable aksi) { tambah = aksi; }
    @Override public void setOnUbah(Runnable aksi) { ubah = aksi; }
    @Override public void setOnHapus(Runnable aksi) { hapus = aksi; }
    @Override public void setOnBersihkan(Runnable aksi) { bersihkan = aksi; }

    @Override public String getKataCari() { return kataCari; }
    @Override public Optional<KategoriDestinasi> getFilterKategori() { return Optional.ofNullable(filter); }
    @Override public FormInput getFormInput() { return form; }
    @Override public Optional<Destinasi> getDestinasiTerpilih() { return Optional.ofNullable(terpilih); }

    @Override public void tampilkanDaftar(List<Destinasi> daftar) { daftarTampil = new ArrayList<>(daftar); }
    @Override public void isiForm(Destinasi destinasi) { formDiisiDengan = destinasi; }
    @Override public void bersihkanForm() { jumlahBersihkan++; }
    @Override public void setLabelInfo(String label) { labelInfo = label; }
    @Override public void tampilkanDetail(Destinasi destinasi) { detailDitampilkan = destinasi; }

    @Override
    public void tampilkanPesan(JenisPesan jenis, String judul, String pesan) {
        jenisPesanTerakhir = jenis;
        pesanTerakhir = pesan;
        jumlahPesan++;
    }

    @Override public boolean konfirmasiHapus(String nama) { return setujuHapus; }
}
