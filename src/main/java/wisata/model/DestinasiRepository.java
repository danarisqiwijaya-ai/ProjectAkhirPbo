package wisata.model;

import java.util.List;
import java.util.Optional;

/**
 * Kontrak penyimpanan data destinasi. Dipisahkan dari {@link DestinasiManager}
 * agar logika bisnis tidak bergantung pada media penyimpanan tertentu.
 */
public interface DestinasiRepository {

    /**
     * Membaca seluruh destinasi yang tersimpan.
     *
     * @return daftar destinasi, atau {@link Optional#empty()} jika belum pernah ada data tersimpan
     * @throws PenyimpananException jika data ada tetapi gagal dibaca
     */
    Optional<List<Destinasi>> muat() throws PenyimpananException;

    /**
     * Menyimpan seluruh destinasi, menggantikan data yang tersimpan sebelumnya.
     *
     * @param daftar daftar destinasi yang akan disimpan
     * @throws PenyimpananException jika data gagal ditulis
     */
    void simpan(List<Destinasi> daftar) throws PenyimpananException;
}
