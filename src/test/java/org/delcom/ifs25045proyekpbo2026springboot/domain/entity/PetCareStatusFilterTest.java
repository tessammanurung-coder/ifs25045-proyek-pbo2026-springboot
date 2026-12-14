package org.delcom.ifs25045proyekpbo2026springboot.domain.entity;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PetCareStatusFilterTest {

    @Test
    void matchesByStatus() {
        PetCare open = new PetCare(1, 1, "Mimi", "Kucing", "Open", "", null, false);
        PetCare done = new PetCare(2, 1, "Mimi", "Kucing", "Done", "", null, true);

        assertTrue(PetCareStatusFilter.ALL.matches(open));
        assertTrue(PetCareStatusFilter.ALL.matches(done));
        assertTrue(PetCareStatusFilter.UNFINISHED.matches(open));
        assertFalse(PetCareStatusFilter.UNFINISHED.matches(done));
        assertTrue(PetCareStatusFilter.FINISHED.matches(done));
        assertFalse(PetCareStatusFilter.FINISHED.matches(open));
    }

    @Test
    void labelsAreReadable() {
        assertEquals("Semua status", PetCareStatusFilter.ALL.label());
        assertEquals("Belum selesai", PetCareStatusFilter.UNFINISHED.label());
        assertEquals("Sudah selesai", PetCareStatusFilter.FINISHED.label());
    }

    @Test
    void matchesOverdueAndDueToday() {
        PetCare overdue = new PetCare(1, 1, "Mimi", "Kucing", "Telat");
        overdue.changeDueDate(LocalDateTime.now().minusDays(2));
        PetCare today = new PetCare(2, 1, "Mimi", "Kucing", "Hari ini");
        today.changeDueDate(java.time.LocalDate.now().atTime(23, 59, 59));
        PetCare future = new PetCare(3, 1, "Mimi", "Kucing", "Nanti");
        future.changeDueDate(LocalDateTime.now().plusDays(3));
        PetCare none = new PetCare(4, 1, "Mimi", "Kucing", "Tanpa");

        assertTrue(PetCareStatusFilter.OVERDUE.matches(overdue));
        assertFalse(PetCareStatusFilter.OVERDUE.matches(today));
        assertFalse(PetCareStatusFilter.OVERDUE.matches(future));
        assertFalse(PetCareStatusFilter.OVERDUE.matches(none));
        assertTrue(PetCareStatusFilter.DUE_TODAY.matches(today));
        assertFalse(PetCareStatusFilter.DUE_TODAY.matches(future));
        assertFalse(PetCareStatusFilter.DUE_TODAY.matches(none));

        overdue.changeFinished(true);
        assertFalse(PetCareStatusFilter.OVERDUE.matches(overdue));
        assertEquals("Terlambat", PetCareStatusFilter.OVERDUE.label());
        assertEquals("Jatuh tempo hari ini", PetCareStatusFilter.DUE_TODAY.label());
    }
}
