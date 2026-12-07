package wisata.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Repository palsu di memori untuk pengujian; dapat dipaksa gagal. */
class FakeRepository implements DestinasiRepository {

    List<Destinasi> isi;
    boolean gagalMuat;
    boolean gagalSimpan;
    int jumlahSimpan;

    FakeRepository() {
        this.isi = null;
    }

    FakeRepository(List<Destinasi> isiAwal) {
        this.isi = new ArrayList<>(isiAwal);
    }

    @Override
    public Optional<List<Destinasi>> muat() throws PenyimpananException {
        if (gagalMuat) {
            throw new PenyimpananException("muat gagal");
        }
        return Optional.ofNullable(isi == null ? null : new ArrayList<>(isi));
    }

    @Override
    public void simpan(List<Destinasi> daftar) throws PenyimpananException {
        if (gagalSimpan) {
            throw new PenyimpananException("simpan gagal");
        }
        jumlahSimpan++;
        isi = new ArrayList<>(daftar);
    }
}
