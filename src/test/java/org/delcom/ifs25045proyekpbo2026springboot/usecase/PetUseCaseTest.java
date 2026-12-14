package org.delcom.ifs25045proyekpbo2026springboot.usecase;

import org.delcom.ifs25045proyekpbo2026springboot.adapter.repository.PetCareRepository;
import org.delcom.ifs25045proyekpbo2026springboot.adapter.repository.PetRepository;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Pet;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCare;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetMedicalCard;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetOverview;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetSpecies;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetWeightLog;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Recurrence;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.WeightTrend;
import org.delcom.ifs25045proyekpbo2026springboot.domain.exception.EntityNotFoundException;
import org.delcom.ifs25045proyekpbo2026springboot.domain.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PetUseCaseTest {

    private static final int USER_A = 1;
    private static final int USER_B = 2;

    private PetRepository petRepository;
    private PetCareRepository petCareRepository;
    private PetUseCase useCase;
    private PetCareUseCase careUseCase;

    @BeforeEach
    void setUp() {
        petRepository = new PetRepository();
        petCareRepository = new PetCareRepository();
        useCase = new PetUseCase(petRepository, petCareRepository);
        careUseCase = new PetCareUseCase(petCareRepository, petRepository);
    }

    private Pet addMochi() throws Exception {
        return useCase.addPet(USER_A, "  Mochi ", PetSpecies.CAT, " Persia ", LocalDate.now().minusMonths(3),
                " Ayam ", " Klinik Sehat ");
    }

    @Test
    void addsAndListsPetsPerUserSortedByName() throws Exception {
        useCase.addPet(USER_A, "Zeta", PetSpecies.DOG, null, null, null, null);
        Pet mochi = addMochi();
        useCase.addPet(USER_B, "Punya B", null, "", null, "", "");

        assertEquals("Mochi", mochi.getName());
        assertEquals("Persia", mochi.getBreed());
        assertEquals("Ayam", mochi.getAllergies());
        assertEquals("Klinik Sehat", mochi.getEmergencyVetContact());
        List<Pet> pets = useCase.getPetsByUser(USER_A);
        assertEquals(2, pets.size());
        assertEquals("Mochi", pets.get(0).getName());
        assertEquals("Zeta", pets.get(1).getName());
        assertEquals(PetSpecies.OTHER, useCase.getPetsByUser(USER_B).get(0).getSpecies());
    }

    @Test
    void validatesPetInput() {
        assertThrows(ValidationException.class,
                () -> useCase.addPet(USER_A, "  ", PetSpecies.CAT, "", null, "", ""));
        assertThrows(ValidationException.class,
                () -> useCase.addPet(USER_A, null, PetSpecies.CAT, "", null, "", ""));
        assertThrows(ValidationException.class,
                () -> useCase.addPet(USER_A, "Mochi", PetSpecies.CAT, "", LocalDate.now().plusDays(1), "", ""));
    }

    @Test
    void updatesPetWithOwnershipAndPhotoRules() throws Exception {
        Pet mochi = addMochi();

        useCase.updatePetForUser(USER_A, mochi.getId(), "Mochi Baru", PetSpecies.DOG, "Corgi", null,
                "Susu", "Klinik B", "anabul/a.png", false);
        Pet updated = useCase.getPetForUser(USER_A, mochi.getId());
        assertEquals("Mochi Baru", updated.getName());
        assertEquals(PetSpecies.DOG, updated.getSpecies());
        assertNull(updated.getBirthDate());
        assertEquals("anabul/a.png", updated.getPhotoPath());

        useCase.updatePetForUser(USER_A, mochi.getId(), "Mochi Baru", PetSpecies.DOG, "Corgi", null,
                "Susu", "Klinik B", null, false);
        assertEquals("anabul/a.png", useCase.getPetForUser(USER_A, mochi.getId()).getPhotoPath());
        useCase.updatePetForUser(USER_A, mochi.getId(), "Mochi Baru", PetSpecies.DOG, "Corgi", null,
                "Susu", "Klinik B", null, true);
        assertNull(useCase.getPetForUser(USER_A, mochi.getId()).getPhotoPath());

        assertThrows(ValidationException.class, () -> useCase.updatePetForUser(
                USER_B, mochi.getId(), "X", PetSpecies.CAT, "", null, "", "", null, false));
        assertThrows(ValidationException.class, () -> useCase.updatePetForUser(
                USER_A, mochi.getId(), " ", PetSpecies.CAT, "", null, "", "", null, false));
        assertThrows(EntityNotFoundException.class, () -> useCase.updatePetForUser(
                USER_A, 999, "X", PetSpecies.CAT, "", null, "", "", null, false));
        assertThrows(ValidationException.class, () -> useCase.getPetForUser(USER_B, mochi.getId()));
        assertThrows(EntityNotFoundException.class, () -> useCase.getPetForUser(USER_A, 999));
    }

    @Test
    void recordsWeightLogsAndComputesTrend() throws Exception {
        Pet mochi = addMochi();
        assertEquals(WeightTrend.UNKNOWN, useCase.getWeightTrend(USER_A, mochi.getId()));
        assertTrue(useCase.getLatestWeight(USER_A, mochi.getId()).isEmpty());

        useCase.addWeightLog(USER_A, mochi.getId(), 3.0, LocalDate.now().minusDays(20), " lahir ");
        assertEquals(WeightTrend.UNKNOWN, useCase.getWeightTrend(USER_A, mochi.getId()));
        useCase.addWeightLog(USER_A, mochi.getId(), 3.5, LocalDate.now().minusDays(10), "");
        assertEquals(WeightTrend.UP, useCase.getWeightTrend(USER_A, mochi.getId()));
        useCase.addWeightLog(USER_A, mochi.getId(), 3.2, LocalDate.now(), "");
        assertEquals(WeightTrend.DOWN, useCase.getWeightTrend(USER_A, mochi.getId()));
        PetWeightLog stable = useCase.addWeightLog(USER_A, mochi.getId(), 3.21, LocalDate.now(), "");
        assertEquals(WeightTrend.STABLE, useCase.getWeightTrend(USER_A, mochi.getId()));

        List<PetWeightLog> logs = useCase.getWeightLogs(USER_A, mochi.getId());
        assertEquals(4, logs.size());
        assertEquals(stable.getId(), logs.get(0).getId());
        assertEquals("lahir", logs.get(3).getNotes());
        assertEquals(3.21, useCase.getLatestWeight(USER_A, mochi.getId()).orElseThrow().getWeightKg().doubleValue());

        useCase.removeWeightLogForUser(USER_A, mochi.getId(), stable.getId());
        assertEquals(3, useCase.getWeightLogs(USER_A, mochi.getId()).size());
        assertThrows(EntityNotFoundException.class,
                () -> useCase.removeWeightLogForUser(USER_A, mochi.getId(), stable.getId()));
    }

    @Test
    void validatesWeightLogInputAndOwnership() throws Exception {
        Pet mochi = addMochi();
        int id = mochi.getId();
        assertThrows(ValidationException.class, () -> useCase.addWeightLog(USER_A, id, null, LocalDate.now(), ""));
        assertThrows(ValidationException.class, () -> useCase.addWeightLog(USER_A, id, 0.0, LocalDate.now(), ""));
        assertThrows(ValidationException.class, () -> useCase.addWeightLog(USER_A, id, -1.0, LocalDate.now(), ""));
        assertThrows(ValidationException.class, () -> useCase.addWeightLog(USER_A, id, 500.0, LocalDate.now(), ""));
        assertThrows(ValidationException.class, () -> useCase.addWeightLog(USER_A, id, Double.NaN, LocalDate.now(), ""));
        assertThrows(ValidationException.class, () -> useCase.addWeightLog(USER_A, id, 3.0, null, ""));
        assertThrows(ValidationException.class,
                () -> useCase.addWeightLog(USER_A, id, 3.0, LocalDate.now().plusDays(1), ""));
        assertThrows(ValidationException.class, () -> useCase.addWeightLog(USER_B, id, 3.0, LocalDate.now(), ""));
        assertThrows(ValidationException.class, () -> useCase.getWeightLogs(USER_B, id));
        assertThrows(ValidationException.class, () -> useCase.getWeightTrend(USER_B, id));
        assertThrows(ValidationException.class, () -> useCase.getLatestWeight(USER_B, id));

        PetWeightLog log = useCase.addWeightLog(USER_A, id, 3.0, LocalDate.now(), "");
        assertThrows(ValidationException.class, () -> useCase.removeWeightLogForUser(USER_B, id, log.getId()));
        Pet other = useCase.addPet(USER_A, "Lain", PetSpecies.CAT, "", null, "", "");
        assertThrows(EntityNotFoundException.class,
                () -> useCase.removeWeightLogForUser(USER_A, other.getId(), log.getId()));
    }

    @Test
    void healthScoreUsesSpeciesStrategyAndLegacyNameMatching() throws Exception {
        Pet cat = addMochi();
        Pet dog = useCase.addPet(USER_A, "Rex", PetSpecies.DOG, "", null, "", "");
        LocalDateTime past = LocalDateTime.now().minusDays(5);

        assertEquals(75, useCase.calculateHealthScore(USER_A, cat.getId()));
        assertEquals(75, useCase.calculateHealthScore(USER_A, dog.getId()));

        // 1 selesai tepat waktu (via petId) + 1 selesai terlambat (data lama, via nama) + 1 terlambat
        PetCare onTime = careUseCase.addPetCare(USER_A, cat.getId(), "Mochi", "K", "A", "", past, Recurrence.NONE);
        careUseCase.updatePetCareForUser(USER_A, onTime.getId(), null, null, null, null, true, null, false);
        PetCare late = careUseCase.addPetCare(USER_A, "mochi", "K", "B", "", past.minusDays(10), Recurrence.NONE);
        careUseCase.updatePetCareForUser(USER_A, late.getId(), null, null, null, null, true, null, false);
        careUseCase.addPetCare(USER_A, cat.getId(), "Mochi", "K", "C", "", past, Recurrence.NONE);
        careUseCase.addPetCare(USER_A, dog.getId(), "Rex", "A", "Milik Rex", "", null, Recurrence.NONE);

        assertEquals(3, useCase.getCaresForPet(USER_A, cat.getId()).size());
        assertEquals(1, useCase.getCaresForPet(USER_A, dog.getId()).size());
        int catScore = useCase.calculateHealthScore(USER_A, cat.getId());
        assertTrue(catScore > 0 && catScore < 100);
        assertThrows(ValidationException.class, () -> useCase.calculateHealthScore(USER_B, cat.getId()));
        assertThrows(ValidationException.class, () -> useCase.getCaresForPet(USER_B, cat.getId()));
    }

    @Test
    void overviewCombinesScoreWeightAndTrend() throws Exception {
        Pet mochi = addMochi();
        useCase.addWeightLog(USER_A, mochi.getId(), 3.0, LocalDate.now().minusDays(7), "");
        useCase.addWeightLog(USER_A, mochi.getId(), 3.4, LocalDate.now(), "");

        PetOverview overview = useCase.getOverviewForUser(USER_A, mochi.getId());
        assertEquals(75, overview.healthScore());
        assertEquals("Sehat", overview.healthStatus());
        assertFalse(overview.careAdvice().isBlank());
        assertEquals(3.4, overview.latestWeight().getWeightKg().doubleValue());
        assertEquals(WeightTrend.UP, overview.trend());

        useCase.addPet(USER_A, "Tanpa Berat", PetSpecies.RABBIT, "", null, "", "");
        List<PetOverview> overviews = useCase.getOverviewsByUser(USER_A);
        assertEquals(2, overviews.size());
        PetOverview noWeight = overviews.stream().filter(o -> o.pet().getName().equals("Tanpa Berat")).findFirst().orElseThrow();
        assertNull(noWeight.latestWeight());
        assertEquals(WeightTrend.UNKNOWN, noWeight.trend());
        assertEquals(70, noWeight.healthScore());
        assertThrows(ValidationException.class, () -> useCase.getOverviewForUser(USER_B, mochi.getId()));
    }

    @Test
    void medicalCardListsOnlyFinishedCaresNewestFirst() throws Exception {
        Pet mochi = addMochi();
        useCase.addWeightLog(USER_A, mochi.getId(), 3.3, LocalDate.now(), "");
        PetCare vaccine = careUseCase.addPetCare(USER_A, mochi.getId(), "Mochi", "K", "Vaksin F3", "", null, Recurrence.NONE);
        careUseCase.updatePetCareForUser(USER_A, vaccine.getId(), null, null, null, null, true, null, false);
        PetCare open = careUseCase.addPetCare(USER_A, mochi.getId(), "Mochi", "K", "Belum selesai", "", null, Recurrence.NONE);
        PetCare second = careUseCase.addPetCare(USER_A, mochi.getId(), "Mochi", "K", "Obat cacing", "", null, Recurrence.NONE);
        careUseCase.updatePetCareForUser(USER_A, second.getId(), null, null, null, null, true, null, false);
        second.getFinishedAt();

        PetMedicalCard card = useCase.getMedicalCardForUser(USER_A, mochi.getId());
        assertEquals("Mochi", card.pet().getName());
        assertEquals("3 bulan", card.ageLabel());
        assertEquals(3.3, card.latestWeight().getWeightKg().doubleValue());
        assertEquals(2, card.finishedCares().size());
        assertTrue(card.finishedCares().stream().noneMatch(c -> c.getId() == open.getId()));
        assertEquals("Ayam", card.pet().getAllergies());
        assertEquals("Klinik Sehat", card.pet().getEmergencyVetContact());

        Pet fresh = useCase.addPet(USER_A, "Baru", PetSpecies.CAT, "", null, "", "");
        assertNull(useCase.getMedicalCardForUser(USER_A, fresh.getId()).latestWeight());
        assertThrows(ValidationException.class, () -> useCase.getMedicalCardForUser(USER_B, mochi.getId()));
    }

    @Test
    void removingPetUnlinksCaresAndDeletesWeightLogs() throws Exception {
        Pet mochi = addMochi();
        Pet other = useCase.addPet(USER_A, "Rex", PetSpecies.DOG, "", null, "", "");
        useCase.addWeightLog(USER_A, mochi.getId(), 3.0, LocalDate.now(), "");
        useCase.addWeightLog(USER_A, other.getId(), 5.0, LocalDate.now(), "");
        PetCare care = careUseCase.addPetCare(USER_A, mochi.getId(), "Mochi", "K", "Jadwal", "", null, Recurrence.NONE);
        PetCare otherCare = careUseCase.addPetCare(USER_A, other.getId(), "Rex", "A", "Lain", "", null, Recurrence.NONE);
        PetCare legacyCare = careUseCase.addPetCare(USER_A, "Rex", "A", "Lama", "");

        assertThrows(ValidationException.class, () -> useCase.removePetForUser(USER_B, mochi.getId()));
        useCase.removePetForUser(USER_A, mochi.getId());

        assertEquals(1, useCase.getPetsByUser(USER_A).size());
        assertTrue(petRepository.findWeightLogsByPetId(mochi.getId()).isEmpty());
        assertEquals(1, petRepository.findWeightLogsByPetId(other.getId()).size());
        Optional<PetCare> kept = petCareRepository.findById(care.getId());
        assertTrue(kept.isPresent());
        assertNull(kept.get().getPetId());
        assertEquals(other.getId(), petCareRepository.findById(otherCare.getId()).orElseThrow().getPetId());
        assertNull(petCareRepository.findById(legacyCare.getId()).orElseThrow().getPetId());
        assertThrows(EntityNotFoundException.class, () -> useCase.removePetForUser(USER_A, mochi.getId()));
    }

    @Test
    void removeWeightLogThrowsWhenDeleteReturnsFalse() throws Exception {
        PetRepository stubRepo = new PetRepository() {
            @Override
            public boolean deleteWeightLog(int logId) {
                return false;
            }
        };
        PetUseCase stubUseCase = new PetUseCase(stubRepo, petCareRepository);
        Pet pet = stubUseCase.addPet(USER_A, "Mochi", PetSpecies.CAT, "", null, "", "");
        PetWeightLog log = stubUseCase.addWeightLog(USER_A, pet.getId(), 3.0, LocalDate.now(), "");

        assertThrows(EntityNotFoundException.class,
                () -> stubUseCase.removeWeightLogForUser(USER_A, pet.getId(), log.getId()));
    }

    @Test
    void petCareUseCaseValidatesPetOwnershipAndFiltersByPet() throws Exception {
        Pet mine = addMochi();
        Pet others = useCase.addPet(USER_B, "Punya B", PetSpecies.DOG, "", null, "", "");

        assertThrows(ValidationException.class, () -> careUseCase.addPetCare(
                USER_A, others.getId(), "X", "Y", "T", "", null, Recurrence.NONE));
        assertThrows(ValidationException.class, () -> careUseCase.addPetCare(
                USER_A, 999, "X", "Y", "T", "", null, Recurrence.NONE));

        PetCare linked = careUseCase.addPetCare(USER_A, mine.getId(), "Mochi", "K", "Terkait", "", null, Recurrence.NONE);
        PetCare legacy = careUseCase.addPetCare(USER_A, "Mochi", "K", "Lama", "");
        careUseCase.addPetCare(USER_A, "Rex", "A", "Lain", "");
        assertEquals(mine.getId(), linked.getPetId());

        assertThrows(ValidationException.class, () -> careUseCase.updatePetCareForUser(
                USER_A, legacy.getId(), null, null, null, null, null, null, false, null, null, false,
                others.getId(), false));

        careUseCase.updatePetCareForUser(USER_A, legacy.getId(), null, null, null, null, null, null, false,
                null, null, false, mine.getId(), false);
        assertEquals(mine.getId(), legacy.getPetId());
        careUseCase.updatePetCareForUser(USER_A, legacy.getId(), null, null, null, null, null, null, false,
                null, null, false, null, true);
        assertNull(legacy.getPetId());

        List<PetCare> filtered = careUseCase.listPetCares(USER_A, null,
                org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCareStatusFilter.ALL,
                org.delcom.ifs25045proyekpbo2026springboot.domain.entity.SortOption.NEWEST_FIRST, mine.getId());
        assertEquals(2, filtered.size()); // terkait + data lama dengan nama sama
        assertEquals(3, careUseCase.listPetCares(USER_A, null, null, null, null).size());
        // petId milik orang lain: tidak ada hasil untuk user A
        assertTrue(careUseCase.listPetCares(USER_A, null, null, null, others.getId()).isEmpty());
    }

    @Test
    void recurringCareKeepsPetLinkOnNextCycle() throws Exception {
        Pet mochi = addMochi();
        PetCare daily = careUseCase.addPetCare(USER_A, mochi.getId(), "Mochi", "K", "Harian", "",
                LocalDateTime.now().plusHours(1), Recurrence.DAILY);
        PetCare next = careUseCase.updatePetCareForUser(
                USER_A, daily.getId(), null, null, null, null, true, null, false).orElseThrow();
        assertEquals(mochi.getId(), next.getPetId());
    }
}
