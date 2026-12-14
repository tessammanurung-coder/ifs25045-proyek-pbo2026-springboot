package org.delcom.ifs25045proyekpbo2026springboot.adapter.presenter;

import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCare;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Mengubah daftar perawatan menjadi teks CSV (RFC 4180) untuk diunduh.
 * Sel yang diawali karakter rumus spreadsheet diberi awalan apostrof agar tidak dieksekusi Excel/Sheets.
 */
public class PetCareCsvExporter {

    public static final String[] HEADERS = {
            "ID", "Nama Hewan", "Jenis", "Judul", "Deskripsi", "Jatuh Tempo",
            "Pengulangan", "Status", "Tanggal Selesai", "Durasi"
    };

    private static final String NEW_LINE = "\r\n";
    private static final String UTF8_BOM = "\uFEFF";

    private final PetCarePresenter presenter;

    public PetCareCsvExporter(PetCarePresenter presenter) {
        this.presenter = presenter;
    }

    /** Membuat isi CSV (tanpa BOM) lengkap dengan baris header. */
    public String toCsv(List<PetCare> petCares) {
        StringBuilder builder = new StringBuilder();
        appendRow(builder, HEADERS);
        for (PetCare petCare : petCares) {
            appendRow(builder,
                    String.valueOf(petCare.getId()),
                    petCare.getPetName(),
                    petCare.getPetType(),
                    petCare.getTitle(),
                    petCare.getDescription(),
                    presenter.formatDueDate(petCare),
                    presenter.formatRecurrence(petCare),
                    presenter.formatStatus(petCare),
                    presenter.formatFinishedAt(petCare),
                    presenter.formatDuration(petCare));
        }
        return builder.toString();
    }

    /** Byte UTF-8 dengan BOM supaya Excel membaca huruf non-ASCII dengan benar. */
    public byte[] toBytes(List<PetCare> petCares) {
        return (UTF8_BOM + toCsv(petCares)).getBytes(StandardCharsets.UTF_8);
    }

    private static void appendRow(StringBuilder builder, String... cells) {
        for (int i = 0; i < cells.length; i++) {
            if (i > 0) {
                builder.append(',');
            }
            builder.append(escape(cells[i]));
        }
        builder.append(NEW_LINE);
    }

    static String escape(String value) {
        String text = value == null ? "" : value;
        if (!text.isEmpty() && "=+-@\t\r".indexOf(text.charAt(0)) >= 0 && !text.equals("-") && !isPlainNumber(text)) {
            text = "'" + text;
        }
        if (text.contains(",") || text.contains("\"") || text.contains("\n") || text.contains("\r")) {
            return "\"" + text.replace("\"", "\"\"") + "\"";
        }
        return text;
    }

    private static boolean isPlainNumber(String text) {
        return text.matches("-?\\d+(\\.\\d+)?");
    }
}
