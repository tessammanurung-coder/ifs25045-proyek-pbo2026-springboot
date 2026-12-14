package org.delcom.ifs25045proyekpbo2026springboot.domain.entity;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PetCareTest {

    @Test
    void constructorDefaultsFinishedToFalse() {
        PetCare petCare = new PetCare(1, 10, "Mimi", "Kucing Persia", "Vaksin pertama");

        assertEquals(1, petCare.getId());
        assertEquals(10, petCare.getUserId());
        assertEquals("Mimi", petCare.getPetName());
        assertEquals("Kucing Persia", petCare.getPetType());
        assertEquals("Vaksin pertama", petCare.getTitle());
        assertEquals("", petCare.getDescription());
        assertNull(petCare.getCoverPath());
        assertFalse(petCare.isFinished());
        assertNotNull(petCare.getCreatedAt());
        assertNull(petCare.getFinishedAt());
        assertTrue(petCare.duration().isEmpty());
    }

    @Test
    void constructorWithDescriptionAndFinishedFlag() {
        PetCare withDesc = new PetCare(2, 10, "Rex", "Anjing", "Mandi", "Pakai sampo khusus");
        assertEquals("Pakai sampo khusus", withDesc.getDescription());

        LocalDateTime created = LocalDateTime.of(2026, 11, 1, 8, 0);
        PetCare nullFields = new PetCare(5, 10, null, null, "Judul", null, null, false, created, null);
        assertEquals("", nullFields.getDescription());
        assertEquals("", nullFields.getPetName());
        assertEquals("", nullFields.getPetType());

        PetCare done = new PetCare(3, 10, "Mimi", "Kucing", "Selesai", "Desc", "pets/a.png", true);
        assertTrue(done.isFinished());
        assertEquals("pets/a.png", done.getCoverPath());
        assertNotNull(done.getFinishedAt());
        assertTrue(done.duration().isPresent());
    }

    @Test
    void changeFieldsAndFinished() {
        LocalDateTime created = LocalDateTime.of(2026, 11, 1, 8, 0);
        PetCare petCare = new PetCare(3, 10, "Mimi", "Kucing", "Lama", "Awal", null, false, created, null);

        petCare.changePetName("Momo");
        petCare.changePetType("Kelinci");
        petCare.changeTitle("Baru");
        petCare.changeDescription("Baru deskripsi");
        petCare.changeCoverPath("pets/x.png");
        petCare.changeFinished(true);

        assertEquals("Momo", petCare.getPetName());
        assertEquals("Kelinci", petCare.getPetType());
        assertEquals("Baru", petCare.getTitle());
        assertEquals("Baru deskripsi", petCare.getDescription());
        assertEquals("pets/x.png", petCare.getCoverPath());
        assertTrue(petCare.isFinished());
        assertNotNull(petCare.getFinishedAt());
        assertTrue(petCare.duration().isPresent());

        LocalDateTime firstFinishedAt = petCare.getFinishedAt();
        petCare.changeFinished(true);
        assertEquals(firstFinishedAt, petCare.getFinishedAt());

        petCare.changeDescription(null);
        assertEquals("", petCare.getDescription());
        petCare.changePetName(null);
        assertEquals("", petCare.getPetName());
        petCare.changePetType(null);
        assertEquals("", petCare.getPetType());

        petCare.changeFinished(false);
        assertFalse(petCare.isFinished());
        assertNull(petCare.getFinishedAt());
        assertTrue(petCare.duration().isEmpty());
    }

    @Test
    void durationUsesCreatedAndFinishedAt() {
        LocalDateTime created = LocalDateTime.of(2026, 11, 1, 8, 0);
        LocalDateTime finished = LocalDateTime.of(2026, 11, 1, 10, 30);
        PetCare petCare = new PetCare(4, 10, "Mimi", "Kucing", "Durasi", "", null, true, created, finished);

        assertEquals(150, petCare.duration().orElseThrow().toMinutes());
    }

    @Test
    void dueDateAndRecurrenceDefaultsAndChange() {
        PetCare petCare = new PetCare(1, 1, "Mimi", "Kucing", "Vaksin");
        assertNull(petCare.getDueDate());
        assertEquals(Recurrence.NONE, petCare.getRecurrence());

        LocalDateTime due = LocalDateTime.of(2026, 12, 20, 9, 0);
        petCare.changeDueDate(due);
        petCare.changeRecurrence(Recurrence.WEEKLY);
        assertEquals(due, petCare.getDueDate());
        assertEquals(Recurrence.WEEKLY, petCare.getRecurrence());

        petCare.changeRecurrence(null);
        petCare.changeDueDate(null);
        assertEquals(Recurrence.NONE, petCare.getRecurrence());
        assertNull(petCare.getDueDate());

        PetCare full = new PetCare(2, 1, "Rex", "Anjing", "T", "", null, false,
                LocalDateTime.now(), null, due, null);
        assertEquals(due, full.getDueDate());
        assertEquals(Recurrence.NONE, full.getRecurrence());
    }

    @Test
    void overdueAndDueTodayUseReferenceTime() {
        LocalDateTime now = LocalDateTime.of(2026, 12, 8, 10, 0);
        PetCare noDue = new PetCare(1, 1, "A", "B", "T");
        assertFalse(noDue.isOverdue(now));
        assertFalse(noDue.isDueToday(now));

        PetCare past = new PetCare(2, 1, "A", "B", "T");
        past.changeDueDate(now.minusDays(1));
        assertTrue(past.isOverdue(now));
        assertFalse(past.isDueToday(now));

        PetCare earlierToday = new PetCare(3, 1, "A", "B", "T");
        earlierToday.changeDueDate(now.minusHours(2));
        assertTrue(earlierToday.isOverdue(now));
        assertTrue(earlierToday.isDueToday(now));

        PetCare laterToday = new PetCare(4, 1, "A", "B", "T");
        laterToday.changeDueDate(now.plusHours(3));
        assertFalse(laterToday.isOverdue(now));
        assertTrue(laterToday.isDueToday(now));

        PetCare future = new PetCare(5, 1, "A", "B", "T");
        future.changeDueDate(now.plusDays(2));
        assertFalse(future.isOverdue(now));
        assertFalse(future.isDueToday(now));

        past.changeFinished(true);
        laterToday.changeFinished(true);
        assertFalse(past.isOverdue(now));
        assertFalse(laterToday.isDueToday(now));
    }

    @Test
    void noArgOverdueAndDueTodayUseSystemClock() {
        PetCare overdue = new PetCare(1, 1, "A", "B", "T");
        overdue.changeDueDate(LocalDateTime.now().minusDays(1));
        assertTrue(overdue.isOverdue());

        PetCare today = new PetCare(2, 1, "A", "B", "T");
        today.changeDueDate(LocalDate.now().atTime(23, 59, 59));
        assertTrue(today.isDueToday());
    }
}
