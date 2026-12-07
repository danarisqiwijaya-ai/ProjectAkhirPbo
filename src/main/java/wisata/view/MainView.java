package wisata.view;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import wisata.model.Destinasi;
import wisata.model.StatistikDashboard;

/**
 * Kerangka aplikasi JavaFX: sidebar navigasi dan tiga halaman (Dashboard, Destinasi,
 * Rekomendasi). Tidak berisi logika bisnis. Fitur CRUD dikendalikan lewat
 * {@link #getPanelDestinasi()}, sedangkan fitur lanjutan lewat {@link FiturView}.
 */
public class MainView implements FiturView {

    /** Lebar jendela aplikasi. */
    public static final double LEBAR_JENDELA = 1320;
    /** Tinggi jendela aplikasi. */
    public static final double TINGGI_JENDELA = 800;
    /** Lebar minimum jendela agar tata letak tidak terpotong. */
    public static final double LEBAR_MINIMUM = 1180;
    /** Tinggi minimum jendela agar tata letak tidak terpotong. */
    public static final double TINGGI_MINIMUM = 700;

    private static final double LEBAR_SIDEBAR = 230;
    private static final double PADDING_KONTEN = 28;
    private static final double JARAK_NAVIGASI = 6;
    private static final double JARAK_SIDEBAR_ATAS = 24;

    private final BorderPane root = new BorderPane();
    private final DashboardPanel panelDashboard = new DashboardPanel();
    private final DestinasiPanel panelDestinasi = new DestinasiPanel();
    private final RekomendasiPanel panelRekomendasi = new RekomendasiPanel();
    private final ToggleGroup kelompokNavigasi = new ToggleGroup();
    private final Map<Halaman, Node> halaman = new EnumMap<>(Halaman.class);
    private final Map<Halaman, ToggleButton> tombolNavigasi = new EnumMap<>(Halaman.class);

    private Consumer<Halaman> aksiHalaman = h -> { };

    /** Membuat dan menyusun seluruh tampilan. Harus dipanggil dari thread JavaFX. */
    public MainView() {
        halaman.put(Halaman.DASHBOARD, panelDashboard.getRoot());
        halaman.put(Halaman.DESTINASI, panelDestinasi.getRoot());
        halaman.put(Halaman.REKOMENDASI, panelRekomendasi.getRoot());

        root.getStyleClass().add("app-root");
        root.setLeft(buatSidebar());
        root.setCenter(buatKonten());
        pasangGaya();
        pasangNavigasi();
    }

    /**
     * Mengambil node akar tampilan untuk dipasang ke Scene.
     *
     * @return node akar
     */
    public BorderPane getRoot() {
        return root;
    }

    /**
     * Mengambil panel destinasi yang menjalankan fitur CRUD, pencarian, filter, dan detail.
     *
     * @return View untuk {@code DestinasiController}
     */
    public DestinasiView getPanelDestinasi() {
        return panelDestinasi;
    }

    // ---------- Penyusunan komponen ----------

    private void pasangGaya() {
        String url = KomponenUi.urlGaya();
        if (url != null) {
            root.getStylesheets().add(url);
        }
    }

    private VBox buatSidebar() {
        VBox sidebar = new VBox(JARAK_NAVIGASI,
                KomponenUi.label("WISATA", "brand-title"),
                KomponenUi.label("Informasi Destinasi", "brand-subtitle"));
        sidebar.getChildren().add(jarak());
        buatTombol(Halaman.DASHBOARD, "Dashboard", sidebar);
        buatTombol(Halaman.DESTINASI, "Destinasi", sidebar);
        buatTombol(Halaman.REKOMENDASI, "Rekomendasi", sidebar);

        Region pengisi = new Region();
        VBox.setVgrow(pengisi, Priority.ALWAYS);
        sidebar.getChildren().addAll(pengisi, KomponenUi.label("Aplikasi Informasi Destinasi Wisata", "brand-footer"));
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(LEBAR_SIDEBAR);
        sidebar.setMinWidth(LEBAR_SIDEBAR);
        return sidebar;
    }

    private Region jarak() {
        Region jarak = new Region();
        jarak.setMinHeight(JARAK_SIDEBAR_ATAS);
        return jarak;
    }

    private void buatTombol(Halaman tujuan, String teks, VBox sidebar) {
        ToggleButton tombol = new ToggleButton(teks);
        tombol.setToggleGroup(kelompokNavigasi);
        tombol.setUserData(tujuan);
        tombol.setMaxWidth(Double.MAX_VALUE);
        tombol.getStyleClass().add("nav-button");
        tombolNavigasi.put(tujuan, tombol);
        sidebar.getChildren().add(tombol);
    }

    private StackPane buatKonten() {
        StackPane konten = new StackPane();
        konten.getChildren().addAll(halaman.values());
        konten.setPadding(new Insets(PADDING_KONTEN));
        return konten;
    }

    private void pasangNavigasi() {
        kelompokNavigasi.selectedToggleProperty().addListener((observasi, lama, baru) -> {
            if (baru == null) {
                if (lama != null) {
                    lama.setSelected(true);
                }
                return;
            }
            Halaman tujuan = (Halaman) baru.getUserData();
            tampilkanHalaman(tujuan);
            aksiHalaman.accept(tujuan);
        });
        tombolNavigasi.get(Halaman.DASHBOARD).setSelected(true);
    }

    private void tampilkanHalaman(Halaman tujuan) {
        halaman.forEach((kunci, node) -> {
            boolean aktif = kunci == tujuan;
            node.setVisible(aktif);
            node.setManaged(aktif);
        });
    }

    // ---------- Implementasi FiturView ----------

    @Override
    public void setOnHalamanDibuka(Consumer<Halaman> aksi) {
        aksiHalaman = aksi;
    }

    @Override
    public void tampilkanDashboard(StatistikDashboard statistik) {
        panelDashboard.tampilkan(statistik);
    }

    @Override
    public void setOnCariRekomendasi(Runnable aksi) {
        panelRekomendasi.setOnCari(aksi);
    }

    @Override
    public RekomendasiInput getRekomendasiInput() {
        return panelRekomendasi.getInput();
    }

    @Override
    public void tampilkanRekomendasi(List<Destinasi> hasil) {
        panelRekomendasi.tampilkan(hasil);
    }

    @Override
    public void setOnKirimUlasan(Runnable aksi) {
        panelDestinasi.setOnKirimUlasan(aksi);
    }

    @Override
    public UlasanInput getUlasanInput() {
        return panelDestinasi.getUlasanInput();
    }

    @Override
    public void bersihkanFormUlasan() {
        panelDestinasi.bersihkanFormUlasan();
    }

    @Override
    public void setOnFavorit(Runnable aksi) {
        panelDestinasi.setOnFavorit(aksi);
    }

    @Override
    public Optional<Destinasi> getDestinasiTerpilih() {
        return panelDestinasi.getDestinasiTerpilih();
    }

    @Override
    public void segarkanTampilan() {
        panelDestinasi.segarkanTampilan();
    }

    @Override
    public void tampilkanPesan(JenisPesan jenis, String judul, String pesan) {
        panelDestinasi.tampilkanPesan(jenis, judul, pesan);
    }
}
