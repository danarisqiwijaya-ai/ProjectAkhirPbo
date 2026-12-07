package wisata.view;

import wisata.view.PenampilPesan.JenisPesan;
import java.net.URL;
import java.util.Optional;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import wisata.model.KategoriDestinasi;

/** Komponen dan konstanta tampilan yang dipakai bersama oleh semua panel. */
final class KomponenUi {

    static final double JARAK_KECIL = 8;
    static final double JARAK_SEDANG = 12;
    static final double JARAK_BESAR = 20;
    static final double PADDING_KARTU = 20;
    static final double SELISIH_LEBAR_KARTU_DAFTAR = 36;
    static final String FILTER_SEMUA = "Semua";

    private static final String BERKAS_GAYA = "/wisata/style.css";
    private static final String GAYA_BADGE = "badge";

    private KomponenUi() {
        // Kelas utilitas, tidak untuk diinstansiasi.
    }

    /** Mengambil alamat berkas CSS, atau {@code null} bila tidak ditemukan. */
    static String urlGaya() {
        URL berkas = KomponenUi.class.getResource(BERKAS_GAYA);
        return berkas == null ? null : berkas.toExternalForm();
    }

    /** Membuat label dengan satu kelas gaya. */
    static Label label(String teks, String kelasGaya) {
        Label label = new Label(teks);
        label.getStyleClass().add(kelasGaya);
        return label;
    }

    /** Membuat kartu putih bersudut membulat berisi node-node yang diberikan. */
    static VBox kartu(Node... isi) {
        VBox kartu = new VBox(JARAK_SEDANG, isi);
        kartu.getStyleClass().add("card");
        kartu.setPadding(new Insets(PADDING_KARTU));
        return kartu;
    }

    /** Membuat judul halaman beserta keterangan singkat. */
    static VBox judulHalaman(String judul, String subjudul) {
        return new VBox(4, label(judul, "page-title"), label(subjudul, "page-subtitle"));
    }

    /** Membuat ruang kosong yang menyerap sisa lebar. */
    static Region pengisi() {
        Region pengisi = new Region();
        HBox.setHgrow(pengisi, Priority.ALWAYS);
        return pengisi;
    }

    /** Membuat label badge berwarna sesuai kategori. */
    static Label badge(KategoriDestinasi kategori) {
        Label badge = new Label();
        aturBadge(badge, kategori);
        return badge;
    }

    /** Mengatur teks dan warna badge sesuai kategori tanpa menghapus kelas gaya bawaan. */
    static void aturBadge(Label badge, KategoriDestinasi kategori) {
        badge.setText(kategori.getNama());
        badge.getStyleClass().removeIf(kelas -> kelas.startsWith(GAYA_BADGE));
        badge.getStyleClass().addAll(GAYA_BADGE, GAYA_BADGE + "-" + kategori.name().toLowerCase(java.util.Locale.ROOT));
    }

    /** Membuat baris chip filter (Semua + tiap kategori) dengan satu chip selalu terpilih. */
    static HBox barisFilter(ToggleGroup kelompok) {
        HBox baris = new HBox(JARAK_KECIL);
        ToggleButton semua = buatChip(FILTER_SEMUA, kelompok);
        baris.getChildren().add(semua);
        for (KategoriDestinasi kategori : KategoriDestinasi.values()) {
            baris.getChildren().add(buatChip(kategori.getNama(), kelompok));
        }
        semua.setSelected(true);
        kelompok.selectedToggleProperty().addListener((observasi, lama, baru) -> {
            if (baru == null && lama != null) {
                lama.setSelected(true);
            }
        });
        return baris;
    }

    private static ToggleButton buatChip(String teks, ToggleGroup kelompok) {
        ToggleButton chip = new ToggleButton(teks);
        chip.setToggleGroup(kelompok);
        chip.getStyleClass().add("chip");
        return chip;
    }

    /** Membaca kategori dari chip yang terpilih; kosong bila "Semua". */
    static Optional<KategoriDestinasi> kategoriTerpilih(ToggleGroup kelompok) {
        ToggleButton terpilih = (ToggleButton) kelompok.getSelectedToggle();
        if (terpilih == null || FILTER_SEMUA.equals(terpilih.getText())) {
            return Optional.empty();
        }
        return Optional.of(KategoriDestinasi.dariNama(terpilih.getText()));
    }

    /** Menampilkan dialog pesan sesuai jenisnya dan menunggu ditutup. */
    static void tampilkanPesan(JenisPesan jenis, String judul, String pesan) {
        Alert.AlertType tipe = switch (jenis) {
            case INFORMASI -> Alert.AlertType.INFORMATION;
            case PERINGATAN -> Alert.AlertType.WARNING;
            case KESALAHAN -> Alert.AlertType.ERROR;
        };
        Alert dialog = new Alert(tipe);
        dialog.setTitle(judul);
        dialog.setHeaderText(null);
        dialog.setContentText(pesan);
        gayai(dialog);
        dialog.showAndWait();
    }

    /** Menampilkan dialog konfirmasi Ya/Tidak; mengembalikan true bila dijawab Ya. */
    static boolean konfirmasi(String judul, String pesan) {
        Alert dialog = new Alert(Alert.AlertType.CONFIRMATION, pesan, ButtonType.YES, ButtonType.NO);
        dialog.setTitle(judul);
        dialog.setHeaderText(null);
        gayai(dialog);
        return dialog.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    private static void gayai(Alert dialog) {
        String url = urlGaya();
        if (url != null) {
            dialog.getDialogPane().getStylesheets().add(url);
        }
    }
}
