package wisata.model;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Penyimpanan destinasi ke berkas biner menggunakan Java Serialization.
 */
public class FileDestinasiRepository implements DestinasiRepository {

    private final Path berkas;

    /**
     * Membuat repository yang memakai berkas tertentu.
     *
     * @param berkas lokasi berkas data
     */
    public FileDestinasiRepository(Path berkas) {
        this.berkas = berkas;
    }

    /**
     * {@inheritDoc}
     *
     * @throws PenyimpananException jika berkas rusak, formatnya tidak cocok, atau tidak terbaca
     */
    @Override
    public Optional<List<Destinasi>> muat() throws PenyimpananException {
        if (!Files.exists(berkas)) {
            return Optional.empty();
        }
        try (ObjectInputStream masuk = new ObjectInputStream(Files.newInputStream(berkas))) {
            Object isi = masuk.readObject();
            return Optional.of(salinDaftarValid(isi));
        } catch (IOException | ClassNotFoundException e) {
            throw new PenyimpananException("Berkas data tidak dapat dibaca: " + e.getMessage(), e);
        }
    }

    /**
     * {@inheritDoc}
     *
     * @throws PenyimpananException jika berkas tidak dapat ditulis
     */
    @Override
    public void simpan(List<Destinasi> daftar) throws PenyimpananException {
        try {
            Path folder = berkas.toAbsolutePath().getParent();
            if (folder != null) {
                Files.createDirectories(folder);
            }
            try (ObjectOutputStream keluar = new ObjectOutputStream(Files.newOutputStream(berkas))) {
                keluar.writeObject(new ArrayList<>(daftar));
            }
        } catch (IOException e) {
            throw new PenyimpananException("Data gagal disimpan: " + e.getMessage(), e);
        }
    }

    private static List<Destinasi> salinDaftarValid(Object isi) throws PenyimpananException {
        if (!(isi instanceof List<?> daftarMentah)) {
            throw new PenyimpananException("Isi berkas bukan daftar destinasi.");
        }
        List<Destinasi> hasil = new ArrayList<>();
        for (Object unsur : daftarMentah) {
            if (!(unsur instanceof Destinasi destinasi)) {
                throw new PenyimpananException("Berkas berisi data yang bukan destinasi.");
            }
            hasil.add(destinasi);
        }
        return hasil;
    }
}
