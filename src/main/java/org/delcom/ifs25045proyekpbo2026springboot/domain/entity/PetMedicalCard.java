package org.delcom.ifs25045proyekpbo2026springboot.domain.entity;

import java.util.List;

/** Data kartu medis darurat satu halaman untuk ditunjukkan ke dokter hewan. */
public record PetMedicalCard(
        Pet pet,
        String ageLabel,
        PetWeightLog latestWeight,
        List<PetCare> finishedCares
) {
    public PetMedicalCard {
        finishedCares = finishedCares == null ? List.of() : List.copyOf(finishedCares);
    }
}
