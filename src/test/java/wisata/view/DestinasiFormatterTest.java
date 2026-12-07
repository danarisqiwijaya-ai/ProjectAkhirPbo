package wisata.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import wisata.model.Destinasi;
import wisata.model.DestinasiBudaya;

/** Pengujian pemformat teks tampilan. */
class DestinasiFormatterTest {

    @Test
    void hargaNolMenjadiGratis() {
        assertEquals("Gratis", DestinasiFormatter.formatHarga(0));
    }

    @Test
    void hargaDiformatDenganTitikPemisahRibuan() {
        assertEquals("Rp 35.000", DestinasiFormatter.formatHarga(35000));
        assertEquals("Rp 1.250.000", DestinasiFormatter.formatHarga(1250000));
        assertEquals("Rp 500", DestinasiFormatter.formatHarga(500));
    }

    @Test
    void hargaInputTanpaNolDiBelakang() {
        assertEquals("35000", DestinasiFormatter.formatHargaInput(35000));
        assertEquals("0", DestinasiFormatter.formatHargaInput(0));
        assertEquals("1500.5", DestinasiFormatter.formatHargaInput(1500.5));
    }

    @Test
    void detailMemuatSemuaInformasiDenganLabelKategori() {
        Destinasi d = new DestinasiBudaya("Candi", "Magelang", 50000, "06.30 - 17.00", "Stupa");
        String detail = DestinasiFormatter.formatDetail(d);
        assertTrue(detail.contains("Candi"));
        assertTrue(detail.contains("Magelang"));
        assertTrue(detail.contains("Budaya"));
        assertTrue(detail.contains("Rp 50.000"));
        assertTrue(detail.contains("06.30 - 17.00"));
        assertTrue(detail.contains("Peninggalan Utama"));
        assertTrue(detail.contains("Stupa"));
        assertEquals(6, detail.split("\n").length);
    }
}
