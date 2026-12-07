package wisata.view;

import wisata.view.FiturView.UlasanInput;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import wisata.model.Destinasi;
import wisata.model.KategoriDestinasi;
import wisata.model.Ulasan;
import wisata.model.ValidasiData;

/**
 * Halaman destinasi: pencarian, filter kategori, tabel, detail, ulasan, favorit, dan form CRUD.
 * Hanya menyusun komponen dan meneruskan event; tidak berisi logika bisnis atau validasi.
 */
final class DestinasiPanel implements DestinasiView {

    private static final String TEKS_DETAIL_KOSONG = "Pilih destinasi pada tabel untuk melihat detail dan ulasannya.";
    private static final String TEKS_TABEL_KOSONG = "Tidak ada destinasi yang cocok.";
    private static final String TEKS_FAVORIT_AKTIF = "\u2605 Favorit";
    private static final String TEKS_FAVORIT_NONAKTIF = "\u2606 Jadikan Favorit";
    private static final String KELAS_FAVORIT_AKTIF = "btn-favorit-aktif";
    private static final String KELAS_FAVORIT_NONAKTIF = "btn-secondary";
    private static final String TANDA_FAVORIT = "\u2605";

    private static final double LEBAR_PANEL_KANAN = 460;
    private static final double LEBAR_KOLOM_FAVORIT = 36;
    private static final double LEBAR_KOLOM_NAMA = 170;
    private static final double LEBAR_KOLOM_KATEGORI = 80;
    private static final double LEBAR_KOLOM_LOKASI = 130;
    private static final double LEBAR_KOLOM_HARGA = 90;
    private static final double LEBAR_KOLOM_RATING = 70;
    private static final int BARIS_KOMENTAR = 3;

    private final ObservableList<Destinasi> data = FXCollections.observableArrayList();
    private final HBox root = new HBox(KomponenUi.JARAK_BESAR);
    private final TableView<Destinasi> tabel = new TableView<>(data);
    private final TextField tfCari = new TextField();
    private final Button btnCari = new Button("Cari");
    private final ToggleGroup kelompokFilter = new ToggleGroup();

    private final ComboBox<KategoriDestinasi> cbKategori = new ComboBox<>();
    private final TextField tfNama = new TextField();
    private final TextField tfLokasi = new TextField();
    private final TextField tfHarga = new TextField();
    private final TextField tfJam = new TextField();
    private final TextField tfInfo = new TextField();
    private final Label lblInfo = new Label();
    private final Button btnTambah = new Button("Tambah");
    private final Button btnUbah = new Button("Ubah");
    private final Button btnHapus = new Button("Hapus");
    private final Button btnBersih = new Button("Bersihkan");

    private final Label lblDetailKosong = KomponenUi.label(TEKS_DETAIL_KOSONG, "muted");
    private final VBox detailKonten = new VBox(KomponenUi.JARAK_SEDANG);
    private final Label lblDetailBadge = new Label();
    private final Label lblDetailNama = KomponenUi.label("", "detail-nama");
    private final Label lblDetailRating = KomponenUi.label("", "detail-rating");
    private final Label lblDetailHarga = KomponenUi.label("", "detail-harga");
    private final Label lblDetailLokasi = KomponenUi.label("", "detail-nilai");
    private final Label lblDetailJam = KomponenUi.label("", "detail-nilai");
    private final Label lblDetailInfoKunci = KomponenUi.label("", "detail-kunci");
    private final Label lblDetailInfoNilai = KomponenUi.label("", "detail-nilai");
    private final Button btnFavorit = new Button();
    private final VBox kotakUlasan = new VBox(KomponenUi.JARAK_KECIL);
    private final TextField tfPenulis = new TextField();
    private final ComboBox<Integer> cbRating = new ComboBox<>();
    private final TextArea taKomentar = new TextArea();
    private final Button btnKirimUlasan = new Button("Kirim Ulasan");

    /** Menyusun seluruh komponen halaman destinasi. */
    DestinasiPanel() {
        VBox kiri = buatKartuTabel();
        HBox.setHgrow(kiri, Priority.ALWAYS);
        root.getChildren().addAll(kiri, buatKartuKanan());
        aturDetail(false);
    }

    /** Mengambil node akar halaman. */
    Node getRoot() {
        return root;
    }

    // ---------- Penyusunan komponen ----------

    private VBox buatKartuTabel() {
        tfCari.setPromptText("Cari nama destinasi...");
        HBox.setHgrow(tfCari, Priority.ALWAYS);
        btnCari.getStyleClass().addAll("app-button", "btn-primary");
        HBox barisCari = new HBox(KomponenUi.JARAK_KECIL, tfCari, btnCari);

        siapkanTabel();
        VBox kartu = KomponenUi.kartu(KomponenUi.label("Daftar Destinasi", "card-title"), barisCari,
                KomponenUi.barisFilter(kelompokFilter), tabel);
        VBox.setVgrow(tabel, Priority.ALWAYS);
        return kartu;
    }

    private void siapkanTabel() {
        tabel.getColumns().add(kolom("", LEBAR_KOLOM_FAVORIT, d -> d.isFavorit() ? TANDA_FAVORIT : ""));
        tabel.getColumns().add(kolom("Nama", LEBAR_KOLOM_NAMA, Destinasi::getNama));
        tabel.getColumns().add(kolom("Kategori", LEBAR_KOLOM_KATEGORI, d -> d.getKategori().getNama()));
        tabel.getColumns().add(kolom("Lokasi", LEBAR_KOLOM_LOKASI, Destinasi::getLokasi));
        tabel.getColumns().add(kolom("Harga", LEBAR_KOLOM_HARGA,
                d -> DestinasiFormatter.formatHarga(d.getHargaTiket())));
        tabel.getColumns().add(kolom("Rating", LEBAR_KOLOM_RATING,
                d -> DestinasiFormatter.formatRatingSingkat(d.getRataRataRating(), d.getJumlahUlasan())));
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabel.setPlaceholder(KomponenUi.label(TEKS_TABEL_KOSONG, "muted"));
    }

    private TableColumn<Destinasi, String> kolom(String judul, double lebar, Function<Destinasi, String> isi) {
        TableColumn<Destinasi, String> kolom = new TableColumn<>(judul);
        kolom.setPrefWidth(lebar);
        kolom.setCellValueFactory(sel -> new SimpleStringProperty(isi.apply(sel.getValue())));
        return kolom;
    }

    private VBox buatKartuKanan() {
        Tab tabDetail = new Tab("Detail & Ulasan", bungkusGulir(buatIsiDetail()));
        Tab tabForm = new Tab("Kelola Data", bungkusGulir(buatIsiForm()));
        TabPane tab = new TabPane(tabDetail, tabForm);
        tab.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(tab, Priority.ALWAYS);

        VBox kartu = new VBox(tab);
        kartu.getStyleClass().add("card");
        kartu.setPrefWidth(LEBAR_PANEL_KANAN);
        kartu.setMinWidth(LEBAR_PANEL_KANAN);
        kartu.setMaxWidth(LEBAR_PANEL_KANAN);
        return kartu;
    }

    private ScrollPane bungkusGulir(Node isi) {
        ScrollPane gulir = new ScrollPane(isi);
        gulir.setFitToWidth(true);
        gulir.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        gulir.getStyleClass().add("transparent-scroll");
        return gulir;
    }

    private VBox buatIsiDetail() {
        lblDetailNama.setWrapText(true);
        lblDetailInfoNilai.setWrapText(true);
        btnFavorit.getStyleClass().addAll("app-button", KELAS_FAVORIT_NONAKTIF);
        btnFavorit.setText(TEKS_FAVORIT_NONAKTIF);

        HBox barisAtas = new HBox(KomponenUi.JARAK_SEDANG, lblDetailBadge, KomponenUi.pengisi(), btnFavorit);
        barisAtas.setAlignment(Pos.CENTER_LEFT);

        siapkanFormUlasan();
        detailKonten.getChildren().addAll(barisAtas, lblDetailNama, lblDetailRating, lblDetailHarga,
                kolomDetail("LOKASI", lblDetailLokasi), kolomDetail("JAM OPERASIONAL", lblDetailJam),
                new VBox(2, lblDetailInfoKunci, lblDetailInfoNilai),
                new Separator(),
                KomponenUi.label("Ulasan Pengunjung", "card-title"), kotakUlasan,
                new Separator(),
                KomponenUi.label("Tulis Ulasan", "card-title"),
                tfPenulis, cbRating, taKomentar, btnKirimUlasan);

        VBox isi = new VBox(KomponenUi.JARAK_SEDANG, lblDetailKosong, detailKonten);
        isi.setPadding(new Insets(KomponenUi.PADDING_KARTU));
        return isi;
    }

    private void siapkanFormUlasan() {
        tfPenulis.setPromptText("Nama Anda");
        cbRating.setPromptText("Pilih rating (1-5)");
        cbRating.setMaxWidth(Double.MAX_VALUE);
        for (int nilai = ValidasiData.RATING_MIN; nilai <= ValidasiData.RATING_MAKS; nilai++) {
            cbRating.getItems().add(nilai);
        }
        taKomentar.setPromptText("Bagikan pengalaman Anda...");
        taKomentar.setWrapText(true);
        taKomentar.setPrefRowCount(BARIS_KOMENTAR);
        btnKirimUlasan.getStyleClass().addAll("app-button", "btn-primary");
    }

    private VBox kolomDetail(String kunci, Label nilai) {
        return new VBox(2, KomponenUi.label(kunci, "detail-kunci"), nilai);
    }

    private VBox buatIsiForm() {
        cbKategori.getItems().addAll(KategoriDestinasi.values());
        cbKategori.setValue(KategoriDestinasi.ALAM);
        cbKategori.setMaxWidth(Double.MAX_VALUE);
        tfNama.setPromptText("contoh: Candi Borobudur");
        tfLokasi.setPromptText("contoh: Magelang, Jawa Tengah");
        tfHarga.setPromptText("0 = gratis");
        tfJam.setPromptText("08.00 - 17.00");
        lblInfo.setText(KategoriDestinasi.ALAM.getLabelInfoTambahan());

        VBox kolomHarga = kolomForm(new Label("Harga Tiket (Rp)"), tfHarga);
        VBox kolomJam = kolomForm(new Label("Jam Operasional"), tfJam);
        HBox.setHgrow(kolomHarga, Priority.ALWAYS);
        HBox.setHgrow(kolomJam, Priority.ALWAYS);

        btnTambah.getStyleClass().addAll("app-button", "btn-primary");
        btnUbah.getStyleClass().addAll("app-button", "btn-secondary");
        btnHapus.getStyleClass().addAll("app-button", "btn-danger");
        btnBersih.getStyleClass().addAll("app-button", "btn-ghost");

        VBox isi = new VBox(KomponenUi.JARAK_SEDANG,
                KomponenUi.label("Pilih destinasi pada tabel untuk mengubah atau menghapus, "
                        + "atau isi form untuk menambah data baru.", "muted"),
                kolomForm(new Label("Kategori"), cbKategori),
                kolomForm(new Label("Nama Tempat"), tfNama),
                kolomForm(new Label("Lokasi"), tfLokasi),
                new HBox(KomponenUi.JARAK_SEDANG, kolomHarga, kolomJam),
                kolomForm(lblInfo, tfInfo),
                new HBox(KomponenUi.JARAK_KECIL, btnTambah, btnUbah, btnHapus, btnBersih));
        ((Label) isi.getChildren().get(0)).setWrapText(true);
        isi.setPadding(new Insets(KomponenUi.PADDING_KARTU));
        return isi;
    }

    private VBox kolomForm(Label label, Node masukan) {
        label.getStyleClass().add("form-label");
        return new VBox(4, label, masukan);
    }

    private void aturDetail(boolean adaDestinasi) {
        detailKonten.setVisible(adaDestinasi);
        detailKonten.setManaged(adaDestinasi);
        lblDetailKosong.setVisible(!adaDestinasi);
        lblDetailKosong.setManaged(!adaDestinasi);
    }

    private void tampilkanUlasan(List<Ulasan> daftar) {
        kotakUlasan.getChildren().clear();
        if (daftar.isEmpty()) {
            kotakUlasan.getChildren().add(
                    KomponenUi.label("Belum ada ulasan. Jadilah yang pertama!", "muted"));
            return;
        }
        for (int i = daftar.size() - 1; i >= 0; i--) {
            kotakUlasan.getChildren().add(buatKartuUlasan(daftar.get(i)));
        }
    }

    private VBox buatKartuUlasan(Ulasan ulasan) {
        HBox atas = new HBox(KomponenUi.JARAK_KECIL,
                KomponenUi.label(ulasan.getPenulis(), "ulasan-penulis"),
                KomponenUi.label(DestinasiFormatter.formatBintang(ulasan.getRating()), "ulasan-bintang"),
                KomponenUi.pengisi(),
                KomponenUi.label(DestinasiFormatter.formatTanggal(ulasan.getTanggal()), "kartu-lokasi"));
        atas.setAlignment(Pos.CENTER_LEFT);
        Label komentar = KomponenUi.label(ulasan.getKomentar(), "detail-nilai");
        komentar.setWrapText(true);
        VBox kartu = new VBox(4, atas, komentar);
        kartu.getStyleClass().add("ulasan-item");
        return kartu;
    }

    private void aturTombolFavorit(boolean favorit) {
        btnFavorit.setText(favorit ? TEKS_FAVORIT_AKTIF : TEKS_FAVORIT_NONAKTIF);
        btnFavorit.getStyleClass().removeAll(KELAS_FAVORIT_AKTIF, KELAS_FAVORIT_NONAKTIF);
        btnFavorit.getStyleClass().add(favorit ? KELAS_FAVORIT_AKTIF : KELAS_FAVORIT_NONAKTIF);
    }

    // ---------- Fitur ulasan dan favorit (dipakai FiturView lewat MainView) ----------

    /** Mendaftarkan aksi tombol kirim ulasan. */
    void setOnKirimUlasan(Runnable aksi) {
        btnKirimUlasan.setOnAction(e -> aksi.run());
    }

    /** Mendaftarkan aksi tombol favorit. */
    void setOnFavorit(Runnable aksi) {
        btnFavorit.setOnAction(e -> aksi.run());
    }

    /** Mengambil isian form ulasan. */
    UlasanInput getUlasanInput() {
        return new UlasanInput(tfPenulis.getText(), cbRating.getValue(), taKomentar.getText());
    }

    /** Mengosongkan form ulasan. */
    void bersihkanFormUlasan() {
        tfPenulis.clear();
        cbRating.setValue(null);
        taKomentar.clear();
    }

    /** Menyegarkan tabel dan detail destinasi yang sedang dipilih. */
    void segarkanTampilan() {
        tabel.refresh();
        getDestinasiTerpilih().ifPresent(this::tampilkanDetail);
    }

    // ---------- Pendaftaran event ----------

    @Override
    public void setOnCari(Runnable aksi) {
        btnCari.setOnAction(e -> aksi.run());
        tfCari.setOnAction(e -> aksi.run());
        tfCari.textProperty().addListener((observasi, lama, baru) -> aksi.run());
        kelompokFilter.selectedToggleProperty().addListener((observasi, lama, baru) -> {
            if (baru != null) {
                aksi.run();
            }
        });
    }

    @Override
    public void setOnKategoriBerubah(Runnable aksi) {
        cbKategori.setOnAction(e -> aksi.run());
    }

    @Override
    public void setOnPilih(Consumer<Destinasi> aksi) {
        tabel.getSelectionModel().selectedItemProperty()
                .addListener((observasi, lama, baru) -> aksi.accept(baru));
    }

    @Override
    public void setOnTambah(Runnable aksi) {
        btnTambah.setOnAction(e -> aksi.run());
    }

    @Override
    public void setOnUbah(Runnable aksi) {
        btnUbah.setOnAction(e -> aksi.run());
    }

    @Override
    public void setOnHapus(Runnable aksi) {
        btnHapus.setOnAction(e -> aksi.run());
    }

    @Override
    public void setOnBersihkan(Runnable aksi) {
        btnBersih.setOnAction(e -> aksi.run());
    }

    // ---------- Membaca keadaan tampilan ----------

    @Override
    public String getKataCari() {
        return tfCari.getText();
    }

    @Override
    public Optional<KategoriDestinasi> getFilterKategori() {
        return KomponenUi.kategoriTerpilih(kelompokFilter);
    }

    @Override
    public FormInput getFormInput() {
        return new FormInput(cbKategori.getValue(), tfNama.getText(), tfLokasi.getText(),
                tfHarga.getText(), tfJam.getText(), tfInfo.getText());
    }

    @Override
    public Optional<Destinasi> getDestinasiTerpilih() {
        return Optional.ofNullable(tabel.getSelectionModel().getSelectedItem());
    }

    // ---------- Memperbarui tampilan ----------

    @Override
    public void tampilkanDaftar(List<Destinasi> daftar) {
        data.setAll(daftar);
    }

    @Override
    public void isiForm(Destinasi destinasi) {
        cbKategori.setValue(destinasi.getKategori());
        cbKategori.setDisable(true);
        tfNama.setText(destinasi.getNama());
        tfLokasi.setText(destinasi.getLokasi());
        tfHarga.setText(DestinasiFormatter.formatHargaInput(destinasi.getHargaTiket()));
        tfJam.setText(destinasi.getJamOperasional());
        tfInfo.setText(destinasi.getInfoTambahan());
        tampilkanDetail(destinasi);
    }

    @Override
    public void bersihkanForm() {
        tabel.getSelectionModel().clearSelection();
        cbKategori.setDisable(false);
        cbKategori.setValue(KategoriDestinasi.ALAM);
        tfNama.clear();
        tfLokasi.clear();
        tfHarga.clear();
        tfJam.clear();
        tfInfo.clear();
        aturDetail(false);
    }

    @Override
    public void setLabelInfo(String label) {
        lblInfo.setText(label);
    }

    @Override
    public void tampilkanDetail(Destinasi destinasi) {
        KomponenUi.aturBadge(lblDetailBadge, destinasi.getKategori());
        lblDetailNama.setText(destinasi.getNama());
        lblDetailRating.setText(DestinasiFormatter.formatRating(
                destinasi.getRataRataRating(), destinasi.getJumlahUlasan()));
        lblDetailHarga.setText(DestinasiFormatter.formatHarga(destinasi.getHargaTiket()));
        lblDetailLokasi.setText(destinasi.getLokasi());
        lblDetailJam.setText(destinasi.getJamOperasional());
        lblDetailInfoKunci.setText(destinasi.getLabelInfoTambahan().toUpperCase(java.util.Locale.ROOT));
        lblDetailInfoNilai.setText(destinasi.getInfoTambahan());
        aturTombolFavorit(destinasi.isFavorit());
        tampilkanUlasan(destinasi.getUlasan());
        aturDetail(true);
    }

    @Override
    public void tampilkanPesan(JenisPesan jenis, String judul, String pesan) {
        KomponenUi.tampilkanPesan(jenis, judul, pesan);
    }

    @Override
    public boolean konfirmasiHapus(String nama) {
        return KomponenUi.konfirmasi("Konfirmasi Hapus", "Yakin ingin menghapus '" + nama + "'?");
    }
}
