package org.delcom.ifs25045proyekpbo2026springboot.domain.strategy;

import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCare;

import java.util.List;

/**
 * Strategy penilaian skor kesehatan (0-100) berdasarkan ketepatan waktu dan kelengkapan perawatan.
 * Tiap jenis hewan punya bobot dan saran sendiri.
 */
public interface PetCareScoreStrategy {

    /** Menghitung skor kesehatan 0-100 dari daftar perawatan satu hewan. */
    int calculateHealthScore(List<PetCare> cares);

    /** Saran perawatan singkat sesuai skor. */
    String getCareAdvice(int score);

    /** Label kondisi untuk lencana. */
    default String getStatusLabel(int score) {
        if (score >= 85) {
            return "Sangat Sehat";
        }
        if (score >= 70) {
            return "Sehat";
        }
        if (score >= 50) {
            return "Perlu Perhatian";
        }
        return "Butuh Perawatan";
    }
}
