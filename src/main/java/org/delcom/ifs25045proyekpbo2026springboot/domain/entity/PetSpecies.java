package org.delcom.ifs25045proyekpbo2026springboot.domain.entity;

import java.util.Locale;

/** Jenis (spesies) hewan peliharaan yang didukung. */
public enum PetSpecies {
    CAT("Kucing"),
    DOG("Anjing"),
    RABBIT("Kelinci"),
    OTHER("Lainnya");

    private final String label;

    PetSpecies(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    /** Mengubah teks (nama enum atau label Indonesia) menjadi spesies; tak dikenal menjadi OTHER. */
    public static PetSpecies parse(String value) {
        if (value == null || value.isBlank()) {
            return OTHER;
        }
        String text = value.trim();
        for (PetSpecies species : values()) {
            if (species.name().equalsIgnoreCase(text) || species.label.equalsIgnoreCase(text)) {
                return species;
            }
        }
        String lower = text.toLowerCase(Locale.ROOT);
        if (lower.contains("kucing")) {
            return CAT;
        }
        if (lower.contains("anjing")) {
            return DOG;
        }
        if (lower.contains("kelinci")) {
            return RABBIT;
        }
        return OTHER;
    }
}
