package wisata;

import java.nio.file.Path;
import java.util.Scanner;
import wisata.controller.DestinasiController;
import wisata.model.DestinasiManager;
import wisata.model.FileDestinasiRepository;
import wisata.view.ConsoleView;

/** Titik masuk versi terminal: memakai Model dan Controller yang sama dengan versi GUI. */
public class MainConsole {

    private static final String NAMA_BERKAS_DATA = "data_destinasi.dat";

    private MainConsole() {
        // Hanya berisi method main.
    }

    /**
     * Menjalankan aplikasi versi terminal.
     *
     * @param args argumen baris perintah (tidak dipakai)
     */
    public static void main(String[] args) {
        DestinasiManager manager = new DestinasiManager(
                new FileDestinasiRepository(Path.of(NAMA_BERKAS_DATA)));
        ConsoleView view = new ConsoleView(new Scanner(System.in), System.out);
        DestinasiController controller = new DestinasiController(manager, view);
        controller.tampilkanPeringatanAwal();
        view.jalankan();
    }
}
