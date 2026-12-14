package org.delcom.ifs25045proyekpbo2026springboot.domain.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SortOptionTest {

    @Test
    void sortsByTitleAscendingAndDescending() {
        List<PetCare> petCares = new ArrayList<>();
        petCares.add(new PetCare(1, 1, "Mimi", "Kucing", "Beta"));
        petCares.add(new PetCare(2, 1, "Mimi", "Kucing", "Alpha"));

        petCares.sort(SortOption.TITLE_ASC.comparator());
        assertEquals("Alpha", petCares.get(0).getTitle());

        petCares.sort(SortOption.TITLE_DESC.comparator());
        assertEquals("Beta", petCares.get(0).getTitle());
    }

    @Test
    void sortsByFinishedStatus() {
        List<PetCare> petCares = new ArrayList<>();
        petCares.add(new PetCare(1, 1, "Mimi", "Kucing", "A", "", null, false));
        petCares.add(new PetCare(2, 1, "Mimi", "Kucing", "B", "", null, true));

        petCares.sort(SortOption.FINISHED_FIRST.comparator());
        assertTrue(petCares.get(0).isFinished());
        assertFalse(petCares.get(1).isFinished());

        petCares.sort(SortOption.UNFINISHED_FIRST.comparator());
        assertFalse(petCares.get(0).isFinished());
        assertTrue(petCares.get(1).isFinished());
    }

    @Test
    void sortsByNewestAndOldest() {
        LocalDateTime older = LocalDateTime.of(2026, 1, 1, 8, 0);
        LocalDateTime newer = LocalDateTime.of(2026, 1, 2, 8, 0);

        List<PetCare> petCares = new ArrayList<>();
        petCares.add(new PetCare(1, 1, "Mimi", "Kucing", "Lama", "", null, false, older, null));
        petCares.add(new PetCare(2, 1, "Mimi", "Kucing", "Baru", "", null, false, newer, null));

        petCares.sort(SortOption.NEWEST_FIRST.comparator());
        assertEquals("Baru", petCares.get(0).getTitle());

        petCares.sort(SortOption.OLDEST_FIRST.comparator());
        assertEquals("Lama", petCares.get(0).getTitle());
    }

    @Test
    void labelsAreReadable() {
        assertEquals("Terbaru", SortOption.NEWEST_FIRST.label());
        assertEquals("Terlama", SortOption.OLDEST_FIRST.label());
        assertEquals("Judul A-Z", SortOption.TITLE_ASC.label());
        assertEquals("Judul Z-A", SortOption.TITLE_DESC.label());
        assertEquals("Selesai dulu", SortOption.FINISHED_FIRST.label());
        assertEquals("Belum selesai dulu", SortOption.UNFINISHED_FIRST.label());
    }

    @Test
    void sortsByNearestDueDateWithNullsLast() {
        PetCare none = new PetCare(1, 1, "A", "B", "Tanpa");
        PetCare far = new PetCare(2, 1, "A", "B", "Jauh");
        far.changeDueDate(LocalDateTime.of(2026, 12, 30, 9, 0));
        PetCare near = new PetCare(3, 1, "A", "B", "Dekat");
        near.changeDueDate(LocalDateTime.of(2026, 12, 10, 9, 0));

        List<PetCare> petCares = new ArrayList<>(List.of(none, far, near));
        petCares.sort(SortOption.DUE_DATE_ASC.comparator());
        assertEquals("Dekat", petCares.get(0).getTitle());
        assertEquals("Jauh", petCares.get(1).getTitle());
        assertEquals("Tanpa", petCares.get(2).getTitle());
        assertEquals("Jatuh tempo terdekat", SortOption.DUE_DATE_ASC.label());
    }
}
