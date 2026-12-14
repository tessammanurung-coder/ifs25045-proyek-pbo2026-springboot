package org.delcom.ifs25045proyekpbo2026springboot.domain.entity;

import java.util.Comparator;

/**
 * Kriteria pengurutan perawatan.
 * Setiap opsi membawa comparator-nya sendiri sehingga logika pengurutan
 * terpusat di domain, bukan tersebar sebagai angka ajaib di view/use case.
 */
public enum SortOption {
    /** Perawatan terbaru (createdAt / id terbesar) di atas. */
    NEWEST_FIRST(Comparator
            .comparing(PetCare::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(PetCare::getId)
            .reversed()),

    /** Perawatan terlama di atas. */
    OLDEST_FIRST(Comparator
            .comparing(PetCare::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(PetCare::getId)),

    /** Urutkan judul dari A ke Z (case-insensitive). */
    TITLE_ASC(Comparator.comparing(PetCare::getTitle, String.CASE_INSENSITIVE_ORDER)),

    /** Urutkan judul dari Z ke A (case-insensitive). */
    TITLE_DESC(Comparator.comparing(PetCare::getTitle, String.CASE_INSENSITIVE_ORDER).reversed()),

    /** Tampilkan perawatan selesai terlebih dahulu, lalu yang terbaru. */
    FINISHED_FIRST(Comparator.comparing(PetCare::isFinished).reversed()
            .thenComparing(PetCare::getId, Comparator.reverseOrder())),

    /** Tampilkan perawatan belum selesai terlebih dahulu, lalu yang terbaru. */
    UNFINISHED_FIRST(Comparator.comparing(PetCare::isFinished)
            .thenComparing(PetCare::getId, Comparator.reverseOrder())),

    /** Jatuh tempo terdekat di atas; perawatan tanpa jatuh tempo di paling bawah. */
    DUE_DATE_ASC(Comparator
            .comparing(PetCare::getDueDate, Comparator.nullsLast(Comparator.<java.time.LocalDateTime>naturalOrder()))
            .thenComparing(PetCare::getId));

    /** Comparator yang digunakan untuk mengurutkan daftar perawatan. */
    private final Comparator<PetCare> comparator;

    SortOption(Comparator<PetCare> comparator) {
        this.comparator = comparator;
    }

    /** Mengembalikan comparator yang sesuai dengan opsi ini. */
    public Comparator<PetCare> comparator() {
        return comparator;
    }

    /** Label singkat untuk ditampilkan di UI. */
    public String label() {
        return switch (this) {
            case NEWEST_FIRST -> "Terbaru";
            case OLDEST_FIRST -> "Terlama";
            case TITLE_ASC -> "Judul A-Z";
            case TITLE_DESC -> "Judul Z-A";
            case FINISHED_FIRST -> "Selesai dulu";
            case UNFINISHED_FIRST -> "Belum selesai dulu";
            case DUE_DATE_ASC -> "Jatuh tempo terdekat";
        };
    }
}
