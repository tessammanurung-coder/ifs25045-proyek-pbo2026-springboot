package org.delcom.ifs25045proyekpbo2026springboot.domain.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PetTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 9);

    private Pet petBornOn(LocalDate birthDate) {
        return new Pet(1, 7, "Mochi", PetSpecies.CAT, "Persia", birthDate);
    }

    @Test
    void ageLabelIsComputedAutomatically() {
        assertEquals("2 tahun 3 bulan", petBornOn(LocalDate.of(2024, 9, 1)).getAgeLabel(TODAY));
        assertEquals("2 tahun", petBornOn(LocalDate.of(2024, 12, 9)).getAgeLabel(TODAY));
        assertEquals("5 bulan", petBornOn(LocalDate.of(2026, 7, 9)).getAgeLabel(TODAY));
        assertEquals("Kurang dari 1 bulan", petBornOn(LocalDate.of(2026, 12, 1)).getAgeLabel(TODAY));
        assertEquals("Umur belum diketahui", petBornOn(null).getAgeLabel(TODAY));
        assertEquals("Umur belum diketahui", petBornOn(TODAY.plusDays(1)).getAgeLabel(TODAY));
        assertEquals("Umur belum diketahui", petBornOn(null).getAgeLabel());
    }

    @Test
    void defaultsAndMutators() {
        Pet pet = new Pet(1, 7, null, null, null, null, null, null, null, null);
        assertEquals("", pet.getName());
        assertEquals(PetSpecies.OTHER, pet.getSpecies());
        assertEquals("", pet.getBreed());
        assertEquals("", pet.getAllergies());
        assertEquals("", pet.getEmergencyVetContact());
        assertNull(pet.getPhotoPath());
        assertTrue(pet.getCreatedAt() != null);

        pet.changeName("Mochi");
        pet.changeSpecies(PetSpecies.DOG);
        pet.changeBreed("Corgi");
        pet.changeBirthDate(TODAY);
        pet.changeAllergies("Ayam");
        pet.changeEmergencyVetContact("Klinik Sehat 0812");
        pet.changePhotoPath("anabul/a.png");
        assertEquals("Mochi", pet.getName());
        assertEquals(PetSpecies.DOG, pet.getSpecies());
        assertEquals("Corgi", pet.getBreed());
        assertEquals(TODAY, pet.getBirthDate());
        assertEquals("Ayam", pet.getAllergies());
        assertEquals("Klinik Sehat 0812", pet.getEmergencyVetContact());
        assertEquals("anabul/a.png", pet.getPhotoPath());
        assertEquals(1, pet.getId());
        assertEquals(7, pet.getUserId());

        pet.changeName(null);
        pet.changeSpecies(null);
        pet.changeBreed(null);
        pet.changeAllergies(null);
        pet.changeEmergencyVetContact(null);
        assertEquals("", pet.getName());
        assertEquals(PetSpecies.OTHER, pet.getSpecies());
        assertEquals("", pet.getBreed());
    }

    @Test
    void displayTypeUsesBreedOrSpeciesLabel() {
        assertEquals("Persia", petBornOn(null).getDisplayType());
        assertEquals("Kucing", new Pet(1, 7, "Mochi", PetSpecies.CAT, "", null).getDisplayType());
    }

    @Test
    void matchesCareByPetIdOrLegacyNameForSameUser() {
        Pet pet = petBornOn(null);
        LocalDateTime now = LocalDateTime.now();

        PetCare byId = new PetCare(1, 7, "Apa saja", "x", "t", "", null, false, now, null, null, Recurrence.NONE, 1);
        PetCare otherPetId = new PetCare(2, 7, "Mochi", "x", "t", "", null, false, now, null, null, Recurrence.NONE, 99);
        PetCare legacyByName = new PetCare(3, 7, "mochi", "x", "t", "", null, false, now, null, null, Recurrence.NONE, null);
        PetCare legacyOtherName = new PetCare(4, 7, "Rex", "x", "t", "", null, false, now, null, null, Recurrence.NONE, null);
        PetCare otherUser = new PetCare(5, 8, "Mochi", "x", "t", "", null, false, now, null, null, Recurrence.NONE, 1);

        assertTrue(pet.matches(byId));
        assertFalse(pet.matches(otherPetId));
        assertTrue(pet.matches(legacyByName));
        assertFalse(pet.matches(legacyOtherName));
        assertFalse(pet.matches(otherUser));
        assertFalse(new Pet(1, 7, "", PetSpecies.CAT, "", null).matches(
                new PetCare(6, 7, "", "x", "t", "", null, false, now, null, null, Recurrence.NONE, null)));
    }

    @Test
    void speciesParseAndWeightTrend() {
        assertEquals(PetSpecies.CAT, PetSpecies.parse("cat"));
        assertEquals(PetSpecies.DOG, PetSpecies.parse("Anjing"));
        assertEquals(PetSpecies.DOG, PetSpecies.parse("Anjing Corgi"));
        assertEquals(PetSpecies.RABBIT, PetSpecies.parse("kelinci kecil"));
        assertEquals(PetSpecies.CAT, PetSpecies.parse("Kucing Persia"));
        assertEquals(PetSpecies.OTHER, PetSpecies.parse("burung"));
        assertEquals(PetSpecies.OTHER, PetSpecies.parse("   "));
        assertEquals(PetSpecies.OTHER, PetSpecies.parse(null));
        assertEquals("Kelinci", PetSpecies.RABBIT.label());

        assertEquals(WeightTrend.UP, WeightTrend.between(4.0, 4.3));
        assertEquals(WeightTrend.DOWN, WeightTrend.between(4.3, 4.0));
        assertEquals(WeightTrend.STABLE, WeightTrend.between(4.0, 4.02));
        assertEquals("Naik", WeightTrend.UP.label());
        assertEquals("▼", WeightTrend.DOWN.symbol());
    }

    @Test
    void schedulerSpreadsDueDatesFromTomorrowMorning() {
        LocalDate today = LocalDate.of(2026, 12, 9);
        LocalDate tomorrow = today.plusDays(1);
        assertEquals(tomorrow.atTime(8, 0), PetCareScheduler.dueDateForIndex(0, today));
        assertEquals(tomorrow.plusDays(1).atTime(8, 0), PetCareScheduler.dueDateForIndex(1, today));
        assertEquals(tomorrow.plusDays(3).atTime(8, 0), PetCareScheduler.dueDateForIndex(2, today));
        assertEquals(tomorrow.plusDays(7).atTime(8, 0), PetCareScheduler.dueDateForIndex(3, today));
        assertEquals(tomorrow.plusDays(14).atTime(8, 0), PetCareScheduler.dueDateForIndex(4, today));
        assertEquals(tomorrow.atTime(8, 0), PetCareScheduler.dueDateForIndex(-5, today));
        assertTrue(PetCareScheduler.dueDateForIndex(0).isAfter(LocalDateTime.now()));
    }

    @Test
    void petCareCarriesPetId() {
        PetCare care = new PetCare(1, 7, "Mochi", "Kucing", "t");
        assertNull(care.getPetId());
        care.changePetId(3);
        assertEquals(3, care.getPetId());
        care.changePetId(null);
        assertNull(care.getPetId());
    }

    @Test
    void aiRequestBuildsPromptText() {
        PetCareAiRequest request = new PetCareAiRequest(" Mochi ", "Kucing Persia", "3 bulan", "");
        assertEquals("Mochi", request.petName());
        String text = request.toPromptText();
        assertTrue(text.contains("Nama hewan: Mochi"));
        assertTrue(text.contains("Jenis/ras hewan: Kucing Persia"));
        assertTrue(text.contains("Umur/kondisi khusus: 3 bulan"));
        assertTrue(text.contains("Fokus perawatan: Perawatan umum"));
        assertFalse(new PetCareAiRequest(null, null, null, "Grooming").toPromptText().contains("Umur"));
        assertTrue(new PetCareAiRequest("Mochi", "Kucing", null, null).toPromptText().contains("Perawatan umum"));
    }

    @Test
    void reminderAndMedicalCardRecordsAreImmutable() {
        PetMedicalCard card = new PetMedicalCard(petBornOn(null), "-", null, null);
        assertTrue(card.finishedCares().isEmpty());
        ReminderSummary emptyFromNull = new ReminderSummary(null, null);
        assertEquals(0, emptyFromNull.total());
    }
}
