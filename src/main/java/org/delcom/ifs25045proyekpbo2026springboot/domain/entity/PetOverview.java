package org.delcom.ifs25045proyekpbo2026springboot.domain.entity;

/** Ringkasan satu hewan untuk kartu profil: skor kesehatan, saran, berat terakhir, dan tren. */
public record PetOverview(
        Pet pet,
        int healthScore,
        String healthStatus,
        String careAdvice,
        PetWeightLog latestWeight,
        WeightTrend trend
) {
}
