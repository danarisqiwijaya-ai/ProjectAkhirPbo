package wisata.view;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Pengujian format rating, bintang, dan tanggal. */
class DestinasiFormatterRatingTest {

    @Test
    void ratingTanpaUlasan() {
        assertEquals("Belum ada ulasan", DestinasiFormatter.formatRating(0, 0));
        assertEquals("-", DestinasiFormatter.formatRatingSingkat(0, 0));
    }

    @Test
    void ratingDenganUlasan() {
        assertEquals("\u2605 4.5 (2 ulasan)", DestinasiFormatter.formatRating(4.5, 2));
        assertEquals("\u2605 4.3", DestinasiFormatter.formatRatingSingkat(4.333, 3));
    }

    @Test
    void bintangDibatasiPadaRentang() {
        assertEquals("\u2605\u2605\u2605\u2605\u2606", DestinasiFormatter.formatBintang(4));
        assertEquals("\u2606\u2606\u2606\u2606\u2606", DestinasiFormatter.formatBintang(0));
        assertEquals("\u2605\u2605\u2605\u2605\u2605", DestinasiFormatter.formatBintang(9));
        assertEquals("\u2606\u2606\u2606\u2606\u2606", DestinasiFormatter.formatBintang(-3));
    }

    @Test
    void tanggalDiformatHariBulanTahun() {
        assertEquals("05/12/2026", DestinasiFormatter.formatTanggal(LocalDate.of(2026, 12, 5)));
    }
}
