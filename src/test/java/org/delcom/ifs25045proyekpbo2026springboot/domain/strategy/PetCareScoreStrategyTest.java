package org.delcom.ifs25045proyekpbo2026springboot.domain.strategy;

import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCare;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetSpecies;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Recurrence;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PetCareScoreStrategyTest {

    private static final LocalDateTime BASE = LocalDateTime.now().minusDays(10).withNano(0);

    private PetCare finishedOnTime(int id) {
        return new PetCare(id, 1, "Mochi", "K", "t", "", null, true, BASE, BASE.plusHours(1),
                BASE.plusHours(2), Recurrence.NONE);
    }

    private PetCare finishedLate(int id) {
        return new PetCare(id, 1, "Mochi", "K", "t", "", null, true, BASE, BASE.plusDays(3),
                BASE.plusHours(2), Recurrence.NONE);
    }

    private PetCare overdue(int id) {
        return new PetCare(id, 1, "Mochi", "K", "t", "", null, false, BASE, null,
                LocalDateTime.now().minusDays(2), Recurrence.NONE);
    }

    private PetCare upcoming(int id) {
        return new PetCare(id, 1, "Mochi", "K", "t", "", null, false, BASE, null,
                LocalDateTime.now().plusDays(2), Recurrence.NONE);
    }

    @Test
    void factoryPicksStrategyBySpecies() {
        assertInstanceOf(CatCareScoreStrategy.class, PetCareScoreStrategyFactory.forSpecies(PetSpecies.CAT));
        assertInstanceOf(DogCareScoreStrategy.class, PetCareScoreStrategyFactory.forSpecies(PetSpecies.DOG));
        assertInstanceOf(GeneralPetScoreStrategy.class, PetCareScoreStrategyFactory.forSpecies(PetSpecies.RABBIT));
        assertInstanceOf(GeneralPetScoreStrategy.class, PetCareScoreStrategyFactory.forSpecies(PetSpecies.OTHER));
        assertInstanceOf(GeneralPetScoreStrategy.class, PetCareScoreStrategyFactory.forSpecies(null));
    }

    @Test
    void emptyOrOnlyFutureCaresGiveBaselineScore() {
        PetCareScoreStrategy cat = new CatCareScoreStrategy();
        PetCareScoreStrategy dog = new DogCareScoreStrategy();
        PetCareScoreStrategy general = new GeneralPetScoreStrategy();
        assertEquals(75, cat.calculateHealthScore(List.of()));
        assertEquals(75, dog.calculateHealthScore(null));
        assertEquals(70, general.calculateHealthScore(List.of()));
        assertEquals(75, cat.calculateHealthScore(List.of(upcoming(1))));
        assertEquals(70, general.calculateHealthScore(List.of(upcoming(1), upcoming(2))));
    }

    @Test
    void perfectCareScores100ForEveryStrategy() {
        List<PetCare> cares = List.of(finishedOnTime(1), finishedOnTime(2));
        assertEquals(100, new CatCareScoreStrategy().calculateHealthScore(cares));
        assertEquals(100, new DogCareScoreStrategy().calculateHealthScore(cares));
        assertEquals(100, new GeneralPetScoreStrategy().calculateHealthScore(cares));
    }

    @Test
    void weightsDifferBetweenSpecies() {
        // 2 selesai (1 tepat waktu, 1 terlambat) + 1 jadwal terlambat
        List<PetCare> cares = List.of(finishedOnTime(1), finishedLate(2), overdue(3));
        assertEquals(53, new CatCareScoreStrategy().calculateHealthScore(cares));
        assertEquals(48, new DogCareScoreStrategy().calculateHealthScore(cares));
        assertEquals(53, new GeneralPetScoreStrategy().calculateHealthScore(cares));
        assertNotEquals(new CatCareScoreStrategy().calculateHealthScore(cares),
                new DogCareScoreStrategy().calculateHealthScore(cares));
    }

    @Test
    void scoreIsClampedBetween0And100() {
        List<PetCare> allOverdue = List.of(overdue(1), overdue(2), overdue(3), overdue(4));
        assertEquals(0, new DogCareScoreStrategy().calculateHealthScore(allOverdue));
        assertEquals(0, new CatCareScoreStrategy().calculateHealthScore(allOverdue));
        int score = new GeneralPetScoreStrategy().calculateHealthScore(
                List.of(finishedOnTime(1), upcoming(2)));
        assertTrue(score >= 0 && score <= 100);
    }

    @Test
    void finishedWithoutDueDateOrFinishedAtCountsAsOnTime() {
        PetCare noDue = new PetCare(1, 1, "Mochi", "K", "t", "", null, true, BASE, BASE.plusDays(1),
                null, Recurrence.NONE);
        PetCare noFinishedAt = new PetCare(2, 1, "Mochi", "K", "t", "", null, true, BASE, null,
                BASE.plusHours(2), Recurrence.NONE);
        assertEquals(100, new DogCareScoreStrategy().calculateHealthScore(List.of(noDue, noFinishedAt)));
    }

    @Test
    void statusLabelsAndAdviceCoverAllTiers() {
        PetCareScoreStrategy[] strategies = {
                new CatCareScoreStrategy(), new DogCareScoreStrategy(), new GeneralPetScoreStrategy()};
        for (PetCareScoreStrategy strategy : strategies) {
            assertEquals("Sangat Sehat", strategy.getStatusLabel(90));
            assertEquals("Sehat", strategy.getStatusLabel(75));
            assertEquals("Perlu Perhatian", strategy.getStatusLabel(55));
            assertEquals("Butuh Perawatan", strategy.getStatusLabel(10));
            for (int score : new int[]{95, 75, 55, 10}) {
                assertTrue(!strategy.getCareAdvice(score).isBlank());
            }
            assertNotEquals(strategy.getCareAdvice(95), strategy.getCareAdvice(10));
        }
        assertTrue(new CatCareScoreStrategy().getCareAdvice(95).contains("Kucing"));
        assertTrue(new DogCareScoreStrategy().getCareAdvice(95).contains("njing"));
    }
}
