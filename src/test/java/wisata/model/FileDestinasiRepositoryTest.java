package wisata.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Pengujian penyimpanan berkas dengan folder sementara. */
class FileDestinasiRepositoryTest {

    @Test
    void berkasBelumAdaMengembalikanKosong(@TempDir Path folder) throws PenyimpananException {
        FileDestinasiRepository repo = new FileDestinasiRepository(folder.resolve("tidak-ada.dat"));
        assertTrue(repo.muat().isEmpty());
    }

    @Test
    void simpanLaluMuatMengembalikanDataSama(@TempDir Path folder) throws PenyimpananException {
        FileDestinasiRepository repo = new FileDestinasiRepository(folder.resolve("data.dat"));
        repo.simpan(List.of(
                new DestinasiAlam("A", "L", 0, "J", "I"),
                new DestinasiBudaya("B", "M", 1500.5, "K", "P")));

        List<Destinasi> hasil = repo.muat().orElseThrow();
        assertEquals(2, hasil.size());
        assertEquals("A", hasil.get(0).getNama());
        assertEquals(KategoriDestinasi.BUDAYA, hasil.get(1).getKategori());
        assertEquals(1500.5, hasil.get(1).getHargaTiket(), 0.0001);
    }

    @Test
    void daftarKosongBisaDisimpanDanDimuat(@TempDir Path folder) throws PenyimpananException {
        FileDestinasiRepository repo = new FileDestinasiRepository(folder.resolve("kosong.dat"));
        repo.simpan(List.of());
        assertTrue(repo.muat().orElseThrow().isEmpty());
    }

    @Test
    void berkasRusakMelemparPenyimpananException(@TempDir Path folder) throws IOException {
        Path rusak = folder.resolve("rusak.dat");
        Files.writeString(rusak, "ini bukan data serialisasi");
        FileDestinasiRepository repo = new FileDestinasiRepository(rusak);
        assertThrows(PenyimpananException.class, repo::muat);
    }

    @Test
    void simpanKeLokasiTidakBisaDitulisMelemparException(@TempDir Path folder) throws IOException {
        Path berkasBiasa = folder.resolve("berkas.txt");
        Files.writeString(berkasBiasa, "x");
        FileDestinasiRepository repo = new FileDestinasiRepository(berkasBiasa.resolve("anak.dat"));
        assertThrows(PenyimpananException.class, () -> repo.simpan(List.of()));
    }
}
