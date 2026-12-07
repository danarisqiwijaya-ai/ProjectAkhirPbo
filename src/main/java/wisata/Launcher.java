package wisata;

/**
 * Launcher terpisah (tidak extends Application) agar JavaFX dapat dijalankan dari
 * IDE maupun JAR tanpa error "JavaFX runtime components are missing".
 */
public class Launcher {

    private Launcher() {
        // Hanya berisi method main.
    }

    /**
     * Titik masuk program; meneruskan ke {@link MainApp#main(String[])}.
     *
     * @param args argumen baris perintah
     */
    public static void main(String[] args) {
        MainApp.main(args);
    }
}
