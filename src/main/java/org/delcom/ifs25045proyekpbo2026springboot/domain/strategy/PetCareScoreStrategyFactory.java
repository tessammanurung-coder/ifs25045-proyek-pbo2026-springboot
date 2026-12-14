package org.delcom.ifs25045proyekpbo2026springboot.domain.strategy;

import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetSpecies;

/** Memilih strategi skor berdasarkan spesies hewan. */
public final class PetCareScoreStrategyFactory {

    private static final PetCareScoreStrategy CAT = new CatCareScoreStrategy();
    private static final PetCareScoreStrategy DOG = new DogCareScoreStrategy();
    private static final PetCareScoreStrategy GENERAL = new GeneralPetScoreStrategy();

    private PetCareScoreStrategyFactory() {
    }

    public static PetCareScoreStrategy forSpecies(PetSpecies species) {
        if (species == null) {
            return GENERAL;
        }
        return switch (species) {
            case CAT -> CAT;
            case DOG -> DOG;
            case RABBIT, OTHER -> GENERAL;
        };
    }
}
