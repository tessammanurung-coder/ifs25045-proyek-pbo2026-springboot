package org.delcom.ifs25045proyekpbo2026springboot.adapter.presenter;

import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCare;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Recurrence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PetCareCsvExporterTest {

    private static final LocalDateTime CREATED = LocalDateTime.of(2026, 12, 1, 8, 0);
    private PetCareCsvExporter exporter;

    @BeforeEach
    void setUp() {
        exporter = new PetCareCsvExporter(new PetCarePresenter());
    }

    @Test
    void headerOnlyForEmptyList() {
        assertEquals("ID,Nama Hewan,Jenis,Judul,Deskripsi,Jatuh Tempo,Pengulangan,Status,Tanggal Selesai,Durasi\r\n",
                exporter.toCsv(List.of()));
    }

    @Test
    void exportsAllColumnsForUnfinishedAndFinished() {
        PetCare open = new PetCare(1, 1, "Mimi", "Kucing", "Vaksin", "Suntik", null, false, CREATED, null,
                LocalDateTime.of(2026, 12, 20, 9, 0), Recurrence.WEEKLY);
        PetCare done = new PetCare(2, 1, "Rex", "Anjing", "Mandi", "", null, true, CREATED,
                CREATED.plusHours(26), null, Recurrence.NONE);

        String[] lines = exporter.toCsv(List.of(open, done)).split("\r\n");

        assertEquals(3, lines.length);
        assertEquals("1,Mimi,Kucing,Vaksin,Suntik,20/12/2026 09:00,Mingguan,Belum selesai,-,-", lines[1]);
        assertEquals("2,Rex,Anjing,Mandi,,-,Tidak berulang,Selesai,02/12/2026 10:00,1 hari 2 jam", lines[2]);
    }

    @Test
    void escapesCommasQuotesAndNewlines() {
        PetCare petCare = new PetCare(1, 1, "Mimi", "Kucing", "Vaksin, rabies", "Dia bilang \"ok\"\nlalu pulang",
                null, false, CREATED, null);
        String csv = exporter.toCsv(List.of(petCare));
        assertTrue(csv.contains("\"Vaksin, rabies\""));
        assertTrue(csv.contains("\"Dia bilang \"\"ok\"\"\nlalu pulang\""));
        assertEquals("\"baris1\nbaris2\"", PetCareCsvExporter.escape("baris1\nbaris2"));
        assertEquals("\"baris1\rbaris2\"", PetCareCsvExporter.escape("baris1\rbaris2"));
    }

    @Test
    void neutralizesSpreadsheetFormulas() {
        assertEquals("\"'=HYPERLINK(\"\"x\"\")\"", PetCareCsvExporter.escape("=HYPERLINK(\"x\")"));
        assertEquals("'+1+1", PetCareCsvExporter.escape("+1+1"));
        assertEquals("'@SUM(A1)", PetCareCsvExporter.escape("@SUM(A1)"));
        assertEquals("'-cmd", PetCareCsvExporter.escape("-cmd"));
        assertEquals("-", PetCareCsvExporter.escape("-"));
        assertEquals("-5", PetCareCsvExporter.escape("-5"));
        assertEquals("", PetCareCsvExporter.escape(null));
        assertEquals("biasa", PetCareCsvExporter.escape("biasa"));
    }

    @Test
    void bytesStartWithUtf8BomAndKeepNonAscii() {
        PetCare petCare = new PetCare(1, 1, "Mimi", "Kucing", "Perawatan bulu \u00e9", "", null, false, CREATED, null);
        byte[] bytes = exporter.toBytes(List.of(petCare));
        assertEquals((byte) 0xEF, bytes[0]);
        assertEquals((byte) 0xBB, bytes[1]);
        assertEquals((byte) 0xBF, bytes[2]);
        assertTrue(new String(bytes, StandardCharsets.UTF_8).contains("bulu \u00e9"));
    }
}
