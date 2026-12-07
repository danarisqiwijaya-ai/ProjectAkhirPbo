package wisata.view;

import java.util.Locale;
import java.util.Map;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import wisata.model.Destinasi;
import wisata.model.KategoriDestinasi;
import wisata.model.StatistikDashboard;

/** Halaman dashboard: kartu statistik, sebaran kategori, dan destinasi berating tertinggi. */
final class DashboardPanel {

    private static final double LEBAR_KARTU_STAT = 200;
    private static final double LEBAR_BAR = 260;
    private static final double TINGGI_BAR = 10;
    private static final double LEBAR_NAMA_KATEGORI = 80;
    private static final double LEBAR_URUTAN = 30;
    private static final String TEKS_KOSONG = "-";

    private final ScrollPane root = new ScrollPane();
    private final Label nilaiTotal = new Label(TEKS_KOSONG);
    private final Label nilaiRataHarga = new Label(TEKS_KOSONG);
    private final Label nilaiGratis = new Label(TEKS_KOSONG);
    private final Label nilaiFavorit = new Label(TEKS_KOSONG);
    private final Label nilaiUlasan = new Label(TEKS_KOSONG);
    private final Label nilaiRating = new Label(TEKS_KOSONG);
    private final VBox kotakKategori = new VBox(KomponenUi.JARAK_SEDANG);
    private final VBox kotakTeratas = new VBox(KomponenUi.JARAK_SEDANG);

    /** Menyusun seluruh komponen dashboard. */
    DashboardPanel() {
        FlowPane statistik = new FlowPane(KomponenUi.JARAK_BESAR, KomponenUi.JARAK_BESAR);
        statistik.getChildren().addAll(
                kartuStat("Total Destinasi", nilaiTotal, "nilai-indigo"),
                kartuStat("Rata-rata Harga Tiket", nilaiRataHarga, "nilai-biru"),
                kartuStat("Destinasi Gratis", nilaiGratis, "nilai-hijau"),
                kartuStat("Destinasi Favorit", nilaiFavorit, "nilai-pink"),
                kartuStat("Total Ulasan", nilaiUlasan, "nilai-kuning"),
                kartuStat("Rating Rata-rata", nilaiRating, "nilai-ungu"));

        VBox kartuKategori = KomponenUi.kartu(KomponenUi.label("Sebaran Kategori", "card-title"), kotakKategori);
        VBox kartuTeratas = KomponenUi.kartu(
                KomponenUi.label("Destinasi Rating Tertinggi", "card-title"), kotakTeratas);
        HBox.setHgrow(kartuKategori, Priority.ALWAYS);
        HBox.setHgrow(kartuTeratas, Priority.ALWAYS);
        HBox bawah = new HBox(KomponenUi.JARAK_BESAR, kartuKategori, kartuTeratas);

        VBox isi = new VBox(KomponenUi.JARAK_BESAR,
                KomponenUi.judulHalaman("Dashboard", "Ringkasan data destinasi wisata Anda"),
                statistik, bawah);
        isi.setPadding(new Insets(0, 4, 0, 0));
        root.setContent(isi);
        root.setFitToWidth(true);
        root.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        root.getStyleClass().add("transparent-scroll");
    }

    /** Mengambil node akar halaman. */
    Node getRoot() {
        return root;
    }

    /** Menampilkan statistik terbaru pada seluruh komponen dashboard. */
    void tampilkan(StatistikDashboard s) {
        nilaiTotal.setText(String.valueOf(s.totalDestinasi()));
        nilaiRataHarga.setText(s.totalDestinasi() == 0 ? TEKS_KOSONG
                : DestinasiFormatter.formatHarga(s.rataRataHarga()));
        nilaiGratis.setText(String.valueOf(s.jumlahGratis()));
        nilaiFavorit.setText(String.valueOf(s.jumlahFavorit()));
        nilaiUlasan.setText(String.valueOf(s.jumlahUlasan()));
        nilaiRating.setText(DestinasiFormatter.formatRatingSingkat(s.rataRataRating(), s.jumlahUlasan()));
        tampilkanKategori(s);
        tampilkanTeratas(s);
    }

    private VBox kartuStat(String keterangan, Label nilai, String kelasWarna) {
        nilai.getStyleClass().addAll("stat-value", kelasWarna);
        VBox kartu = KomponenUi.kartu(nilai, KomponenUi.label(keterangan, "stat-caption"));
        kartu.setSpacing(4);
        kartu.setPrefWidth(LEBAR_KARTU_STAT);
        return kartu;
    }

    private void tampilkanKategori(StatistikDashboard s) {
        kotakKategori.getChildren().clear();
        for (Map.Entry<KategoriDestinasi, Integer> entri : s.perKategori().entrySet()) {
            double bagian = s.totalDestinasi() == 0 ? 0 : (double) entri.getValue() / s.totalDestinasi();
            Label nama = KomponenUi.label(entri.getKey().getNama(), "detail-nilai");
            nama.setPrefWidth(LEBAR_NAMA_KATEGORI);
            HBox baris = new HBox(KomponenUi.JARAK_SEDANG, nama, buatBar(entri.getKey(), bagian),
                    KomponenUi.label(String.valueOf(entri.getValue()), "kartu-nama"));
            baris.setAlignment(Pos.CENTER_LEFT);
            kotakKategori.getChildren().add(baris);
        }
    }

    private HBox buatBar(KategoriDestinasi kategori, double bagian) {
        Region isi = new Region();
        isi.getStyleClass().addAll("bar-fill", "bar-" + kategori.name().toLowerCase(Locale.ROOT));
        double lebarIsi = LEBAR_BAR * bagian;
        isi.setMinWidth(lebarIsi);
        isi.setPrefWidth(lebarIsi);
        isi.setMaxWidth(lebarIsi);
        isi.setPrefHeight(TINGGI_BAR);
        HBox bar = new HBox(isi);
        bar.getStyleClass().add("bar-track");
        bar.setMinWidth(LEBAR_BAR);
        bar.setPrefWidth(LEBAR_BAR);
        bar.setMaxWidth(LEBAR_BAR);
        return bar;
    }

    private void tampilkanTeratas(StatistikDashboard s) {
        kotakTeratas.getChildren().clear();
        if (s.teratas().isEmpty()) {
            kotakTeratas.getChildren().add(
                    KomponenUi.label("Belum ada ulasan pada destinasi mana pun.", "muted"));
            return;
        }
        int urutan = 1;
        for (Destinasi d : s.teratas()) {
            Label nomor = KomponenUi.label(String.valueOf(urutan), "rank");
            nomor.setPrefWidth(LEBAR_URUTAN);
            nomor.setAlignment(Pos.CENTER);
            VBox kiri = new VBox(2, KomponenUi.label(d.getNama(), "kartu-nama"),
                    KomponenUi.label(d.getLokasi(), "kartu-lokasi"));
            VBox kanan = new VBox(4,
                    KomponenUi.label(DestinasiFormatter.formatRating(d.getRataRataRating(), d.getJumlahUlasan()),
                            "kartu-harga"),
                    KomponenUi.badge(d.getKategori()));
            kanan.setAlignment(Pos.CENTER_RIGHT);
            HBox baris = new HBox(KomponenUi.JARAK_SEDANG, nomor, kiri, KomponenUi.pengisi(), kanan);
            baris.setAlignment(Pos.CENTER_LEFT);
            kotakTeratas.getChildren().add(baris);
            urutan++;
        }
    }
}
