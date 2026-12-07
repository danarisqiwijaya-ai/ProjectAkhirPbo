package wisata.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Logika bisnis pengelolaan destinasi: tambah, ubah, hapus, cari, dan filter.
 * Setiap perubahan langsung disimpan lewat {@link DestinasiRepository}; bila
 * penyimpanan gagal, perubahan dibatalkan sehingga memori dan penyimpanan tetap konsisten.
 */
public class DestinasiManager {

    private static final double HARGA_BROMO = 35_000;
    private static final double HARGA_BOROBUDUR = 50_000;
    private static final double HARGA_KERATON = 15_000;
    private static final double HARGA_DUFAN = 270_000;
    private static final double HARGA_GRATIS = 0;
    private static final int RATING_SANGAT_BAGUS = 5;
    private static final int RATING_BAGUS = 4;
    private static final int RATING_CUKUP = 3;
    private static final int JUMLAH_TERATAS = 3;

    private final DestinasiRepository repository;
    private final List<Destinasi> daftar = new ArrayList<>();
    private String peringatanAwal;

    /**
     * Membuat manager dan langsung memuat data dari repository. Bila belum ada data,
     * atau data gagal dibaca, manager memakai data awal bawaan.
     *
     * @param repository tempat data disimpan
     * @throws NullPointerException jika {@code repository} bernilai {@code null}
     */
    public DestinasiManager(DestinasiRepository repository) {
        this.repository = Objects.requireNonNull(repository, "repository");
        muatDataAwal();
    }

    /**
     * Mengambil seluruh destinasi.
     *
     * @return salinan daftar destinasi yang tidak dapat diubah
     */
    public List<Destinasi> getDaftar() {
        return Collections.unmodifiableList(new ArrayList<>(daftar));
    }

    /**
     * Mengambil pesan peringatan bila pemuatan data saat start gagal.
     *
     * @return pesan peringatan, atau kosong jika pemuatan berjalan lancar
     */
    public Optional<String> getPeringatanAwal() {
        return Optional.ofNullable(peringatanAwal);
    }

    /**
     * Menambah destinasi baru lalu menyimpannya.
     *
     * @param destinasi destinasi yang ditambahkan
     * @throws DataTidakValidException jika {@code destinasi} {@code null} atau namanya sudah dipakai
     * @throws PenyimpananException jika penyimpanan gagal (penambahan dibatalkan)
     */
    public void tambah(Destinasi destinasi) throws PenyimpananException {
        if (destinasi == null) {
            throw new DataTidakValidException("Destinasi tidak boleh kosong.");
        }
        pastikanNamaTersedia(destinasi.getNama(), null);
        daftar.add(destinasi);
        try {
            simpanDaftar();
        } catch (PenyimpananException e) {
            daftar.remove(destinasi);
            throw e;
        }
    }

    /**
     * Mengubah data sebuah destinasi lalu menyimpannya.
     *
     * @param target destinasi yang diubah
     * @param nama nama baru
     * @param lokasi lokasi baru
     * @param harga harga tiket baru
     * @param jam jam operasional baru
     * @param info informasi tambahan baru
     * @throws DataTidakValidException jika target tidak terdaftar, data tidak valid, atau nama bentrok
     * @throws PenyimpananException jika penyimpanan gagal (perubahan dibatalkan)
     */
    public void ubah(Destinasi target, String nama, String lokasi, double harga,
                     String jam, String info) throws PenyimpananException {
        if (target == null || !daftar.contains(target)) {
            throw new DataTidakValidException("Destinasi yang diubah tidak ditemukan.");
        }
        pastikanNamaTersedia(ValidasiData.teksWajib(nama, "Nama tempat"), target);

        String namaLama = target.getNama();
        String lokasiLama = target.getLokasi();
        double hargaLama = target.getHargaTiket();
        String jamLama = target.getJamOperasional();
        String infoLama = target.getInfoTambahan();

        target.perbarui(nama, lokasi, harga, jam, info);
        try {
            simpanDaftar();
        } catch (PenyimpananException e) {
            target.perbarui(namaLama, lokasiLama, hargaLama, jamLama, infoLama);
            throw e;
        }
    }

    /**
     * Menghapus destinasi lalu menyimpan perubahan.
     *
     * @param destinasi destinasi yang dihapus
     * @return {@code true} jika destinasi ditemukan dan dihapus, {@code false} jika tidak ada
     * @throws PenyimpananException jika penyimpanan gagal (penghapusan dibatalkan)
     */
    public boolean hapus(Destinasi destinasi) throws PenyimpananException {
        int posisi = daftar.indexOf(destinasi);
        if (posisi < 0) {
            return false;
        }
        daftar.remove(posisi);
        try {
            simpanDaftar();
        } catch (PenyimpananException e) {
            daftar.add(posisi, destinasi);
            throw e;
        }
        return true;
    }

    /**
     * Menambahkan ulasan pada sebuah destinasi lalu menyimpannya.
     *
     * @param destinasi destinasi yang diulas
     * @param ulasan ulasan baru
     * @throws DataTidakValidException jika destinasi tidak terdaftar atau ulasan {@code null}
     * @throws PenyimpananException jika penyimpanan gagal (ulasan dibatalkan)
     */
    public void tambahUlasan(Destinasi destinasi, Ulasan ulasan) throws PenyimpananException {
        if (destinasi == null || !daftar.contains(destinasi)) {
            throw new DataTidakValidException("Destinasi yang diulas tidak ditemukan.");
        }
        destinasi.tambahUlasan(ulasan);
        try {
            simpanDaftar();
        } catch (PenyimpananException e) {
            destinasi.hapusUlasan(ulasan);
            throw e;
        }
    }

    /**
     * Mengubah status favorit sebuah destinasi lalu menyimpannya.
     *
     * @param destinasi destinasi yang diubah
     * @param favorit status favorit baru
     * @throws DataTidakValidException jika destinasi tidak terdaftar
     * @throws PenyimpananException jika penyimpanan gagal (perubahan dibatalkan)
     */
    public void aturFavorit(Destinasi destinasi, boolean favorit) throws PenyimpananException {
        if (destinasi == null || !daftar.contains(destinasi)) {
            throw new DataTidakValidException("Destinasi tidak ditemukan.");
        }
        boolean statusLama = destinasi.isFavorit();
        destinasi.setFavorit(favorit);
        try {
            simpanDaftar();
        } catch (PenyimpananException e) {
            destinasi.setFavorit(statusLama);
            throw e;
        }
    }

    /**
     * Menyusun rekomendasi destinasi berdasarkan kategori, budget, dan favorit.
     *
     * @param kategori kategori yang diinginkan; {@code null} berarti semua
     * @param budgetMaks harga tiket maksimum dalam rupiah
     * @param hanyaFavorit {@code true} untuk hanya destinasi favorit
     * @return destinasi terbaik menurut rating dan ulasan, boleh kosong
     * @throws DataTidakValidException jika budget tidak valid
     */
    public List<Destinasi> rekomendasikan(KategoriDestinasi kategori, double budgetMaks,
                                          boolean hanyaFavorit) {
        return RekomendasiWisata.rekomendasikan(daftar, kategori, budgetMaks, hanyaFavorit);
    }

    /**
     * Menghitung statistik untuk dashboard.
     *
     * @return ringkasan data destinasi, favorit, rating, dan ulasan
     */
    public StatistikDashboard hitungStatistik() {
        Map<KategoriDestinasi, Integer> perKategori = new EnumMap<>(KategoriDestinasi.class);
        for (KategoriDestinasi kategori : KategoriDestinasi.values()) {
            perKategori.put(kategori, 0);
        }
        daftar.forEach(d -> perKategori.merge(d.getKategori(), 1, Integer::sum));

        double rataHarga = daftar.stream().mapToDouble(Destinasi::getHargaTiket).average().orElse(0);
        int gratis = (int) daftar.stream().filter(d -> d.getHargaTiket() == 0).count();
        int favorit = (int) daftar.stream().filter(Destinasi::isFavorit).count();
        int jumlahUlasan = daftar.stream().mapToInt(Destinasi::getJumlahUlasan).sum();
        double rataRating = daftar.stream().flatMap(d -> d.getUlasan().stream())
                .mapToInt(Ulasan::getRating).average().orElse(0);
        List<Destinasi> teratas = daftar.stream()
                .filter(d -> d.getJumlahUlasan() > 0)
                .sorted(RekomendasiWisata.urutanTerbaik())
                .limit(JUMLAH_TERATAS)
                .collect(Collectors.toList());

        return new StatistikDashboard(daftar.size(), perKategori, rataHarga, gratis, favorit,
                jumlahUlasan, rataRating, Collections.unmodifiableList(teratas));
    }

    /**
     * Mencari destinasi berdasarkan potongan nama dan/atau kategori.
     *
     * @param kataKunci potongan nama (tidak peka huruf besar/kecil); {@code null} atau kosong berarti semua
     * @param kategori kategori yang diinginkan; {@code null} berarti semua kategori
     * @return daftar destinasi yang cocok, boleh kosong
     */
    public List<Destinasi> cari(String kataKunci, KategoriDestinasi kategori) {
        String kunci = kataKunci == null ? "" : kataKunci.trim().toLowerCase(Locale.ROOT);
        return daftar.stream()
                .filter(d -> d.getNama().toLowerCase(Locale.ROOT).contains(kunci))
                .filter(d -> kategori == null || d.getKategori() == kategori)
                .collect(Collectors.toList());
    }

    private void pastikanNamaTersedia(String nama, Destinasi dikecualikan) {
        boolean sudahAda = daftar.stream()
                .filter(d -> d != dikecualikan)
                .anyMatch(d -> d.getNama().equalsIgnoreCase(nama.trim()));
        if (sudahAda) {
            throw new DataTidakValidException("Destinasi dengan nama '" + nama.trim() + "' sudah ada.");
        }
    }

    private void simpanDaftar() throws PenyimpananException {
        repository.simpan(new ArrayList<>(daftar));
    }

    private void muatDataAwal() {
        try {
            Optional<List<Destinasi>> tersimpan = repository.muat();
            if (tersimpan.isPresent()) {
                daftar.addAll(tersimpan.get());
                return;
            }
            isiDataBawaan();
            simpanDaftar();
        } catch (PenyimpananException e) {
            peringatanAwal = "Data tersimpan tidak dapat dipakai, memakai data awal. " + e.getMessage();
            daftar.clear();
            isiDataBawaan();
        }
    }

    private void isiDataBawaan() {
        Destinasi bromo = new DestinasiAlam("Gunung Bromo", "Jawa Timur", HARGA_BROMO,
                "00.00 - 24.00", "Melihat sunrise & trekking");
        Destinasi kuta = new DestinasiAlam("Pantai Kuta", "Bali", HARGA_GRATIS,
                "24 Jam", "Berselancar & menikmati sunset");
        Destinasi borobudur = new DestinasiBudaya("Candi Borobudur", "Magelang, Jawa Tengah",
                HARGA_BOROBUDUR, "06.30 - 17.00", "Stupa & relief Buddha");
        Destinasi keraton = new DestinasiBudaya("Keraton Yogyakarta", "Yogyakarta", HARGA_KERATON,
                "08.00 - 14.00", "Istana & museum kerajaan");
        Destinasi dufan = new DestinasiRekreasi("Dunia Fantasi", "Jakarta", HARGA_DUFAN,
                "10.00 - 20.00", "Wahana permainan & pertunjukan");

        bromo.tambahUlasan(new Ulasan("Rina", RATING_SANGAT_BAGUS, "Sunrise-nya luar biasa, wajib dicoba."));
        bromo.tambahUlasan(new Ulasan("Dodi", RATING_BAGUS, "Pemandangan indah, tapi udaranya sangat dingin."));
        kuta.tambahUlasan(new Ulasan("Sari", RATING_BAGUS, "Sunset cantik dan ombaknya cocok untuk belajar surfing."));
        borobudur.tambahUlasan(new Ulasan("Andi", RATING_SANGAT_BAGUS, "Candi megah dengan sejarah yang menarik."));
        borobudur.tambahUlasan(new Ulasan("Maya", RATING_SANGAT_BAGUS, "Datang pagi hari supaya tidak terlalu ramai."));
        keraton.tambahUlasan(new Ulasan("Budi", RATING_BAGUS, "Banyak koleksi bersejarah, pemandunya ramah."));
        dufan.tambahUlasan(new Ulasan("Tina", RATING_CUKUP, "Seru, tetapi antrean wahana cukup panjang."));
        bromo.setFavorit(true);
        borobudur.setFavorit(true);

        daftar.addAll(List.of(bromo, kuta, borobudur, keraton, dufan));
    }
}
