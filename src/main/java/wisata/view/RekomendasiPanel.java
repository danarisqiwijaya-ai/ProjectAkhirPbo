package wisata.view;

import wisata.view.FiturView.RekomendasiInput;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import wisata.model.Destinasi;

/** Halaman rekomendasi: pilih kategori, budget, dan favorit, lalu lihat destinasi terbaik. */
final class RekomendasiPanel {

    private static final double LEBAR_URUTAN = 34;

    private final VBox root = new VBox(KomponenUi.JARAK_BESAR);
    private final ToggleGroup kelompokKategori = new ToggleGroup();
    private final TextField tfBudget = new TextField();
    private final CheckBox cbFavorit = new CheckBox("Hanya destinasi favorit");
    private final Button btnCari = new Button("Tampilkan Rekomendasi");
    private final Label lblJumlah = new Label();
    private final ObservableList<Destinasi> data = FXCollections.observableArrayList();
    private final ListView<Destinasi> daftar = new ListView<>(data);

    /** Menyusun seluruh komponen halaman rekomendasi. */
    RekomendasiPanel() {
        tfBudget.setPromptText("Kosongkan jika tanpa batas");
        btnCari.getStyleClass().addAll("app-button", "btn-primary");

        VBox kolomKategori = kolom("Kategori", KomponenUi.barisFilter(kelompokKategori));
        VBox kolomBudget = kolom("Budget maksimal per tiket (Rp)", tfBudget);
        HBox.setHgrow(kolomBudget, Priority.ALWAYS);
        HBox barisAtas = new HBox(KomponenUi.JARAK_BESAR, kolomKategori, kolomBudget);
        HBox barisBawah = new HBox(KomponenUi.JARAK_SEDANG, cbFavorit, KomponenUi.pengisi(), btnCari);
        barisBawah.setAlignment(Pos.CENTER_LEFT);
        VBox kartuFilter = KomponenUi.kartu(KomponenUi.label("Preferensi Anda", "card-title"),
                barisAtas, barisBawah);

        lblJumlah.getStyleClass().add("muted");
        daftar.setPlaceholder(KomponenUi.label("Tidak ada destinasi yang sesuai dengan pilihan Anda.", "muted"));
        daftar.setCellFactory(lv -> new ListCell<Destinasi>() {
            @Override
            protected void updateItem(Destinasi destinasi, boolean kosong) {
                super.updateItem(destinasi, kosong);
                setText(null);
                setGraphic(kosong || destinasi == null ? null : buatKartu(destinasi, getIndex() + 1));
            }
        });
        VBox kartuHasil = KomponenUi.kartu(KomponenUi.label("Hasil Rekomendasi", "card-title"), lblJumlah, daftar);
        VBox.setVgrow(daftar, Priority.ALWAYS);
        VBox.setVgrow(kartuHasil, Priority.ALWAYS);

        root.getChildren().addAll(
                KomponenUi.judulHalaman("Rekomendasi Wisata",
                        "Temukan destinasi terbaik sesuai kategori dan budget Anda"),
                kartuFilter, kartuHasil);
    }

    /** Mengambil node akar halaman. */
    Node getRoot() {
        return root;
    }

    /** Mendaftarkan aksi pencarian rekomendasi pada tombol, Enter, chip, dan opsi favorit. */
    void setOnCari(Runnable aksi) {
        btnCari.setOnAction(e -> aksi.run());
        tfBudget.setOnAction(e -> aksi.run());
        cbFavorit.setOnAction(e -> aksi.run());
        kelompokKategori.selectedToggleProperty().addListener((observasi, lama, baru) -> {
            if (baru != null) {
                aksi.run();
            }
        });
    }

    /** Mengambil pilihan pengguna saat ini. */
    RekomendasiInput getInput() {
        return new RekomendasiInput(KomponenUi.kategoriTerpilih(kelompokKategori).orElse(null),
                tfBudget.getText(), cbFavorit.isSelected());
    }

    /** Menampilkan hasil rekomendasi beserta jumlahnya. */
    void tampilkan(List<Destinasi> hasil) {
        data.setAll(hasil);
        lblJumlah.setText(hasil.size() + " destinasi direkomendasikan");
    }

    private VBox kolom(String judul, Node isi) {
        return new VBox(4, KomponenUi.label(judul, "form-label"), isi);
    }

    private HBox buatKartu(Destinasi d, int urutan) {
        Label nomor = KomponenUi.label(String.valueOf(urutan), "rank");
        nomor.setPrefWidth(LEBAR_URUTAN);
        nomor.setAlignment(Pos.CENTER);

        HBox baris1 = new HBox(6, KomponenUi.label(d.getNama(), "kartu-nama"));
        if (d.isFavorit()) {
            baris1.getChildren().add(KomponenUi.label("\u2605", "favorit-bintang"));
        }
        baris1.setAlignment(Pos.CENTER_LEFT);
        VBox kiri = new VBox(4, baris1, KomponenUi.label(d.getLokasi(), "kartu-lokasi"),
                KomponenUi.label(DestinasiFormatter.formatRating(d.getRataRataRating(), d.getJumlahUlasan()),
                        "kartu-rating"));

        VBox kanan = new VBox(6, KomponenUi.badge(d.getKategori()),
                KomponenUi.label(DestinasiFormatter.formatHarga(d.getHargaTiket()), "kartu-harga"));
        kanan.setAlignment(Pos.CENTER_RIGHT);

        HBox kartu = new HBox(KomponenUi.JARAK_SEDANG, nomor, kiri, KomponenUi.pengisi(), kanan);
        kartu.setAlignment(Pos.CENTER_LEFT);
        kartu.getStyleClass().add("destinasi-card");
        kartu.prefWidthProperty().bind(daftar.widthProperty().subtract(KomponenUi.SELISIH_LEBAR_KARTU_DAFTAR));
        return kartu;
    }
}
