package org.delcom.ifs25045proyekpbo2026springboot.domain.entity;

import java.time.LocalDateTime;
import java.util.Locale;

/**
 * Pola pengulangan jadwal perawatan.
 */
public enum Recurrence {
    NONE("Tidak berulang"),
    DAILY("Harian"),
    WEEKLY("Mingguan"),
    MONTHLY("Bulanan");

    private final String label;

    Recurrence(String label) {
        this.label = label;
    }

    /** Label singkat untuk UI. */
    public String label() {
        return label;
    }

    /** True jika jadwal ini perlu dibuatkan siklus berikutnya. */
    public boolean isRepeating() {
        return this != NONE;
    }

    /** Menghitung waktu siklus berikutnya dari waktu dasar. NONE mengembalikan waktu dasar apa adanya. */
    public LocalDateTime next(LocalDateTime base) {
        return switch (this) {
            case NONE -> base;
            case DAILY -> base.plusDays(1);
            case WEEKLY -> base.plusWeeks(1);
            case MONTHLY -> base.plusMonths(1);
        };
    }

    /** Mengubah teks (mis. dari DB atau AI) menjadi enum; nilai kosong/tak dikenal menjadi NONE. */
    public static Recurrence parse(String value) {
        if (value == null || value.isBlank()) {
            return NONE;
        }
        try {
            return valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return NONE;
        }
    }
}
