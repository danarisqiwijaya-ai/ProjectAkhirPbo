package wisata;

import java.nio.file.Path;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import wisata.controller.DestinasiController;
import wisata.controller.FiturController;
import wisata.model.DestinasiManager;
import wisata.model.FileDestinasiRepository;
import wisata.view.MainView;

/** Titik rakit aplikasi: membuat Model, View, dan Controller lalu menampilkan jendela. */
public class MainApp extends Application {

    private static final String NAMA_BERKAS_DATA = "data_destinasi.dat";
    private static final String JUDUL_JENDELA = "Informasi Destinasi Wisata";

    /**
     * Menyusun komponen MVC dan menampilkan jendela utama.
     *
     * @param stage jendela utama yang disediakan JavaFX
     */
    @Override
    public void start(Stage stage) {
        DestinasiManager manager = new DestinasiManager(
                new FileDestinasiRepository(Path.of(NAMA_BERKAS_DATA)));
        MainView view = new MainView();
        DestinasiController controller = new DestinasiController(manager, view.getPanelDestinasi());
        new FiturController(manager, view);

        stage.setTitle(JUDUL_JENDELA);
        stage.setMinWidth(MainView.LEBAR_MINIMUM);
        stage.setMinHeight(MainView.TINGGI_MINIMUM);
        stage.setScene(new Scene(view.getRoot(), MainView.LEBAR_JENDELA, MainView.TINGGI_JENDELA));
        stage.show();
        controller.tampilkanPeringatanAwal();
    }

    /**
     * Menjalankan aplikasi JavaFX.
     *
     * @param args argumen baris perintah (tidak dipakai)
     */
    public static void main(String[] args) {
        launch(args);
    }
}
