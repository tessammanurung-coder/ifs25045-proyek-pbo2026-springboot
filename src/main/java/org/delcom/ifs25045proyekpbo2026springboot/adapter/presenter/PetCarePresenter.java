package org.delcom.ifs25045proyekpbo2026springboot.adapter.presenter;

import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCare;

import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Presenter yang memformat data dari use case menjadi teks siap tampil.
 * Memisahkan logika tampilan dari entity, use case, dan view sehingga
 * format output bisa diubah tanpa menyentuh domain.
 */
public class PetCarePresenter {

    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /** Memformat satu perawatan menjadi baris teks untuk ditampilkan. */
    public String format(PetCare petCare) {
        String status = petCare.isFinished() ? "[Selesai]" : "[Belum Selesai]";
        return String.format(
                "[%d] %s (%s) | %s | Dibuat: %s | Selesai: %s | Durasi: %s",
                petCare.getId(),
                petCare.getTitle(),
                formatPet(petCare),
                status,
                formatCreatedAt(petCare),
                formatFinishedAt(petCare),
                formatDuration(petCare)
        );
    }

    /** Memformat identitas hewan: "Nama, Jenis"; bagian kosong dilewati, "-" jika keduanya kosong. */
    public String formatPet(PetCare petCare) {
        String name = petCare.getPetName();
        String type = petCare.getPetType();
        if (name.isBlank() && type.isBlank()) {
            return "-";
        }
        if (type.isBlank()) {
            return name;
        }
        if (name.isBlank()) {
            return type;
        }
        return name + ", " + type;
    }

    /** Memformat tanggal dibuat. */
    public String formatCreatedAt(PetCare petCare) {
        return petCare.getCreatedAt().format(DATE_TIME_FORMAT);
    }

    /** Memformat tanggal selesai; "-" jika belum selesai. */
    public String formatFinishedAt(PetCare petCare) {
        if (petCare.getFinishedAt() == null) {
            return "-";
        }
        return petCare.getFinishedAt().format(DATE_TIME_FORMAT);
    }

    /** Memformat jatuh tempo; "-" jika tidak ada. */
    public String formatDueDate(PetCare petCare) {
        if (petCare.getDueDate() == null) {
            return "-";
        }
        return petCare.getDueDate().format(DATE_TIME_FORMAT);
    }

    /** Label pengulangan, mis. "Mingguan" atau "Tidak berulang". */
    public String formatRecurrence(PetCare petCare) {
        return petCare.getRecurrence().label();
    }

    /** Status jatuh tempo: Selesai, Terlambat, Hari ini, Terjadwal, atau "-" jika tanpa jatuh tempo. */
    public String formatDueStatus(PetCare petCare) {
        if (petCare.getDueDate() == null) {
            return "-";
        }
        if (petCare.isFinished()) {
            return "Selesai";
        }
        if (petCare.isOverdue()) {
            return "Terlambat";
        }
        if (petCare.isDueToday()) {
            return "Hari ini";
        }
        return "Terjadwal";
    }

    /** Status penyelesaian: "Selesai" atau "Belum selesai". */
    public String formatStatus(PetCare petCare) {
        return petCare.isFinished() ? "Selesai" : "Belum selesai";
    }

    /** Memformat rentang waktu dibuat → selesai. */
    public String formatDuration(PetCare petCare) {
        return petCare.duration()
                .map(this::formatDurationValue)
                .orElse("-");
    }

    private String formatDurationValue(Duration duration) {
        long totalMinutes = Math.max(duration.toMinutes(), 0);
        if (totalMinutes < 1) {
            return "< 1 menit";
        }

        long days = totalMinutes / (24 * 60);
        long hours = (totalMinutes % (24 * 60)) / 60;
        long minutes = totalMinutes % 60;

        StringBuilder builder = new StringBuilder();
        if (days > 0) {
            builder.append(days).append(" hari");
        }
        if (hours > 0) {
            if (!builder.isEmpty()) {
                builder.append(' ');
            }
            builder.append(hours).append(" jam");
        }
        if (minutes > 0) {
            if (!builder.isEmpty()) {
                builder.append(' ');
            }
            builder.append(minutes).append(" menit");
        }
        return builder.toString();
    }

    /**
     * Memformat daftar perawatan menjadi teks multi-baris.
     * Mengembalikan pesan kosong jika list tidak berisi data.
     */
    public String formatList(List<PetCare> petCares, String header, String emptyMessage) {
        StringBuilder builder = new StringBuilder(header);
        if (petCares.isEmpty()) {
            builder.append('\n').append(emptyMessage);
            return builder.toString();
        }
        String body = petCares.stream()
                .map(this::format)
                .collect(Collectors.joining("\n"));
        builder.append('\n').append(body);
        return builder.toString();
    }

    /** Memformat daftar semua perawatan. */
    public String showPetCares(List<PetCare> petCares) {
        return formatList(petCares, "Daftar Perawatan Hewan:", "- Data perawatan belum tersedia!");
    }

    /** Memformat hasil pencarian berdasarkan kata kunci. */
    public String showSearchResults(List<PetCare> petCares, String keyword) {
        return formatList(petCares, "Hasil Pencarian: \"" + keyword + "\"", "- Perawatan tidak ditemukan!");
    }

    /** Memformat daftar perawatan yang sudah diurutkan. */
    public String showSortedPetCares(List<PetCare> petCares) {
        return formatList(petCares, "Daftar Perawatan Hewan (Terurut):", "- Data perawatan belum tersedia!");
    }

    /** Pesan sukses setelah menambah perawatan. */
    public String showAddSuccess(PetCare petCare) {
        return "Berhasil menambah perawatan: " + format(petCare);
    }

    /** Pesan sukses setelah menghapus perawatan. */
    public String showRemoveSuccess() {
        return "Berhasil menghapus perawatan.";
    }

    /** Pesan gagal saat menghapus perawatan. */
    public String showRemoveFailed(int id) {
        return String.format("[!] Gagal menghapus perawatan dengan ID: %d.", id);
    }

    /** Pesan sukses setelah mengubah perawatan. */
    public String showUpdateSuccess() {
        return "Berhasil mengubah perawatan.";
    }

    /** Pesan gagal saat mengubah perawatan. */
    public String showUpdateFailed(int id) {
        return String.format("[!] Gagal mengubah perawatan dengan ID: %d.", id);
    }

    /** Pesan saat pilihan tidak dikenali. */
    public String showInvalidChoice() {
        return "[!] Pilihan tidak dimengerti.";
    }

    /** Pesan saat ID yang dimasukkan tidak valid. */
    public String showInvalidId() {
        return "[!] ID tidak valid!";
    }

    /** Pesan saat opsi pengurutan tidak valid. */
    public String showInvalidSortOption() {
        return "[!] Pilihan tidak valid!";
    }

    /** Pesan saat input status selesai tidak valid. */
    public String showInvalidFinishedStatus() {
        return "[!] Pilihan status selesai tidak valid (gunakan y/n)!";
    }

    /** Pesan validasi umum dari domain. */
    public String showValidationError(String message) {
        return "[!] " + message;
    }
}
