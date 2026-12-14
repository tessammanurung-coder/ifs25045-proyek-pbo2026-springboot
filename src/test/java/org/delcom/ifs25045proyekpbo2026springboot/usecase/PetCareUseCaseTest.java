package org.delcom.ifs25045proyekpbo2026springboot.usecase;

import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.ReminderSummary;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Recurrence;
import java.util.Optional;
import java.time.LocalDateTime;
import org.delcom.ifs25045proyekpbo2026springboot.adapter.repository.PetCareRepository;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCare;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCareStatusFilter;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.SortOption;
import org.delcom.ifs25045proyekpbo2026springboot.domain.exception.EntityNotFoundException;
import org.delcom.ifs25045proyekpbo2026springboot.domain.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PetCareUseCaseTest {

    private static final int USER_A = 1;
    private static final int USER_B = 2;

    private PetCareUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new PetCareUseCase(new PetCareRepository());
    }

    @Test
    void addAndGetPetCaresByUser() throws ValidationException {
        PetCare petCare = useCase.addPetCare(USER_A, " Mimi ", " Kucing ", " Vaksin ", "Desc");
        assertEquals(1, petCare.getId());
        assertEquals(USER_A, petCare.getUserId());
        assertEquals("Mimi", petCare.getPetName());
        assertEquals("Kucing", petCare.getPetType());
        assertEquals("Vaksin", petCare.getTitle());
        assertEquals(1, useCase.getPetCaresByUser(USER_A).size());
        assertTrue(useCase.getPetCaresByUser(USER_B).isEmpty());
        assertEquals(1, useCase.getAllPetCares().size());
    }

    @Test
    void addPetCareValidation() throws Exception {
        assertThrows(ValidationException.class, () -> useCase.addPetCare(USER_A, null, "Kucing", "Judul", "x"));
        assertThrows(ValidationException.class, () -> useCase.addPetCare(USER_A, " ", "Kucing", "Judul", "x"));
        assertThrows(ValidationException.class, () -> useCase.addPetCare(USER_A, "Mimi", "Kucing", " ", "x"));
        assertThrows(ValidationException.class, () -> useCase.addPetCare(USER_A, "Mimi", "Kucing", null, null));

        PetCare minimal = useCase.addPetCare(USER_A, "Mimi", null, "Tanpa deskripsi", null);
        assertEquals("", minimal.getDescription());
        assertEquals("", minimal.getPetType());
    }

    @Test
    void removePetCareSuccessAndNotFound() throws Exception {
        PetCare petCare = useCase.addPetCare(USER_A, "Mimi", "Kucing", "Hapus", "");
        useCase.removePetCareForUser(USER_A, petCare.getId());
        assertTrue(useCase.getPetCaresByUser(USER_A).isEmpty());

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class, () -> useCase.removePetCare(99));
        assertEquals(99, ex.getId());
    }

    @Test
    void removePetCareRejectsOtherOwner() throws Exception {
        PetCare petCare = useCase.addPetCare(USER_A, "Mimi", "Kucing", "Milik A", "");
        assertThrows(ValidationException.class, () -> useCase.removePetCareForUser(USER_B, petCare.getId()));
    }

    @Test
    void updatePetCarePartialAndValidation() throws Exception {
        PetCare petCare = useCase.addPetCare(USER_A, "Mimi", "Kucing", "Lama", "Awal");

        useCase.updatePetCareForUser(USER_A, petCare.getId(), "Momo", "Kelinci", "Baru", "Desc baru", true, "pets/a.png", false);
        PetCare updated = useCase.getPetCaresByUser(USER_A).get(0);
        assertEquals("Momo", updated.getPetName());
        assertEquals("Kelinci", updated.getPetType());
        assertEquals("Baru", updated.getTitle());
        assertEquals("Desc baru", updated.getDescription());
        assertEquals("pets/a.png", updated.getCoverPath());
        assertTrue(updated.isFinished());

        useCase.updatePetCareForUser(USER_A, petCare.getId(), null, null, null, null, false, null, true);
        assertFalse(useCase.getPetCaresByUser(USER_A).get(0).isFinished());
        assertNull(useCase.getPetCaresByUser(USER_A).get(0).getCoverPath());

        useCase.updatePetCare(petCare.getId(), null, null, "Hanya Judul", null, null, null, false);
        assertEquals("Hanya Judul", useCase.getPetCaresByUser(USER_A).get(0).getTitle());
        assertEquals("Momo", useCase.getPetCaresByUser(USER_A).get(0).getPetName());

        useCase.updatePetCare(petCare.getId(), null, null, null, null, null, null, false);
        assertEquals("Hanya Judul", useCase.getPetCaresByUser(USER_A).get(0).getTitle());

        assertThrows(ValidationException.class, () ->
                useCase.updatePetCare(petCare.getId(), null, null, "  ", null, null, null, false));
        assertThrows(ValidationException.class, () ->
                useCase.updatePetCare(petCare.getId(), "  ", null, null, null, null, null, false));
        assertEquals("Momo", useCase.getPetCaresByUser(USER_A).get(0).getPetName());
        assertThrows(EntityNotFoundException.class, () ->
                useCase.updatePetCare(999, null, null, "X", null, null, null, false));
        assertThrows(ValidationException.class, () ->
                useCase.updatePetCareForUser(USER_B, petCare.getId(), null, null, "X", null, null, null, false));
        assertThrows(EntityNotFoundException.class, () ->
                useCase.updatePetCareForUser(USER_A, 999, null, null, "X", null, null, null, false));
        assertThrows(EntityNotFoundException.class, () ->
                useCase.removePetCareForUser(USER_A, 999));
    }

    @Test
    void searchAndSortPetCares() throws Exception {
        useCase.addPetCare(USER_A, "Mimi", "Kucing", "Alpha Vaksin", "");
        PetCare beta = useCase.addPetCare(USER_A, "Rex", "Anjing", "Beta Grooming", "");
        useCase.updatePetCareForUser(USER_A, beta.getId(), null, null, null, null, true, null, false);

        List<PetCare> byTitle = useCase.searchPetCares(USER_A, "alpha");
        assertEquals(1, byTitle.size());
        assertEquals("Alpha Vaksin", byTitle.get(0).getTitle());

        List<PetCare> byPetName = useCase.searchPetCares(USER_A, "REX");
        assertEquals(1, byPetName.size());
        assertEquals("Beta Grooming", byPetName.get(0).getTitle());

        assertTrue(useCase.searchPetCares(USER_A, "tidakada").isEmpty());

        List<PetCare> titleAsc = useCase.sortPetCares(USER_A, SortOption.TITLE_ASC);
        assertEquals("Alpha Vaksin", titleAsc.get(0).getTitle());

        List<PetCare> finishedFirst = useCase.sortPetCares(USER_A, SortOption.FINISHED_FIRST);
        assertTrue(finishedFirst.get(0).isFinished());
    }

    @Test
    void listPetCaresFiltersAndDefaultsToNewest() throws Exception {
        PetCare first = useCase.addPetCare(USER_A, "Mimi", "Kucing", "Pertama", "");
        PetCare second = useCase.addPetCare(USER_A, "Mimi", "Kucing", "Kedua", "");
        useCase.updatePetCareForUser(USER_A, first.getId(), null, null, null, null, true, null, false);

        List<PetCare> newest = useCase.getPetCaresByUser(USER_A);
        assertEquals(second.getId(), newest.get(0).getId());

        List<PetCare> unfinished = useCase.listPetCares(USER_A, null, PetCareStatusFilter.UNFINISHED, SortOption.NEWEST_FIRST);
        assertEquals(1, unfinished.size());
        assertEquals("Kedua", unfinished.get(0).getTitle());

        List<PetCare> finished = useCase.listPetCares(USER_A, null, PetCareStatusFilter.FINISHED, SortOption.NEWEST_FIRST);
        assertEquals(1, finished.size());
        assertTrue(finished.get(0).isFinished());

        List<PetCare> keywordUnfinished = useCase.listPetCares(USER_A, "ked", PetCareStatusFilter.UNFINISHED, SortOption.TITLE_ASC);
        assertEquals(1, keywordUnfinished.size());
        assertEquals("Kedua", keywordUnfinished.get(0).getTitle());

        List<PetCare> defaults = useCase.listPetCares(USER_A, null, null, null);
        assertEquals(second.getId(), defaults.get(0).getId());
        assertEquals(2, defaults.size());
    }

    @Test
    void addPetCareStoresDueDateAndRecurrence() throws Exception {
        LocalDateTime due = LocalDateTime.of(2026, 12, 20, 9, 0);
        PetCare petCare = useCase.addPetCare(USER_A, "Mimi", "Kucing", "Vaksin", "", due, Recurrence.MONTHLY);
        assertEquals(due, petCare.getDueDate());
        assertEquals(Recurrence.MONTHLY, petCare.getRecurrence());

        PetCare nullRecurrence = useCase.addPetCare(USER_A, "Mimi", "Kucing", "Lain", "", null, null);
        assertNull(nullRecurrence.getDueDate());
        assertEquals(Recurrence.NONE, nullRecurrence.getRecurrence());

        PetCare legacy = useCase.addPetCare(USER_A, "Mimi", "Kucing", "Lama", "");
        assertNull(legacy.getDueDate());
        assertEquals(Recurrence.NONE, legacy.getRecurrence());
    }

    @Test
    void updatesAndClearsDueDateWithOwnershipCheck() throws Exception {
        LocalDateTime due = LocalDateTime.of(2026, 12, 20, 9, 0);
        PetCare petCare = useCase.addPetCare(USER_A, "Mimi", "Kucing", "Vaksin", "");

        useCase.updatePetCareForUser(USER_A, petCare.getId(), null, null, null, null, null, null, false,
                due, Recurrence.WEEKLY, false);
        assertEquals(due, petCare.getDueDate());
        assertEquals(Recurrence.WEEKLY, petCare.getRecurrence());

        // null = tidak diubah
        useCase.updatePetCareForUser(USER_A, petCare.getId(), "Momo", null, null, null, null, null, false,
                null, null, false);
        assertEquals(due, petCare.getDueDate());
        assertEquals(Recurrence.WEEKLY, petCare.getRecurrence());

        useCase.updatePetCareForUser(USER_A, petCare.getId(), null, null, null, null, null, null, false,
                null, Recurrence.NONE, true);
        assertNull(petCare.getDueDate());
        assertEquals(Recurrence.NONE, petCare.getRecurrence());

        assertThrows(ValidationException.class, () -> useCase.updatePetCareForUser(
                USER_B, petCare.getId(), null, null, null, null, null, null, false, due, Recurrence.DAILY, false));
        assertThrows(EntityNotFoundException.class, () -> useCase.updatePetCare(
                999, null, null, null, null, null, null, false, due, Recurrence.DAILY, false));

        useCase.updatePetCare(petCare.getId(), null, null, null, null, null, null, false,
                due, Recurrence.DAILY, false);
        assertEquals(due, petCare.getDueDate());
    }

    @Test
    void finishingRecurringPetCareCreatesNextCycle() throws Exception {
        LocalDateTime due = LocalDateTime.of(2026, 12, 8, 9, 0);
        PetCare daily = useCase.addPetCare(USER_A, "Mimi", "Kucing", "Beri obat", "Pagi", due, Recurrence.DAILY);
        daily.changeCoverPath("pets/mimi.png");

        Optional<PetCare> next = useCase.updatePetCareForUser(
                USER_A, daily.getId(), null, null, null, null, true, null, false);

        assertTrue(next.isPresent());
        assertTrue(daily.isFinished());
        assertEquals(due.plusDays(1), next.get().getDueDate());
        assertEquals(Recurrence.DAILY, next.get().getRecurrence());
        assertFalse(next.get().isFinished());
        assertEquals("Beri obat", next.get().getTitle());
        assertEquals("Mimi", next.get().getPetName());
        assertEquals("Pagi", next.get().getDescription());
        assertEquals("pets/mimi.png", next.get().getCoverPath());
        assertEquals(USER_A, next.get().getUserId());
        assertEquals(2, useCase.getPetCaresByUser(USER_A).size());

        PetCare weekly = useCase.addPetCare(USER_A, "Rex", "Anjing", "Mandi", "", due, Recurrence.WEEKLY);
        assertEquals(due.plusWeeks(1), useCase.updatePetCareForUser(
                USER_A, weekly.getId(), null, null, null, null, true, null, false).orElseThrow().getDueDate());

        PetCare monthly = useCase.addPetCare(USER_A, "Rex", "Anjing", "Vaksin", "", due, Recurrence.MONTHLY);
        assertEquals(due.plusMonths(1), useCase.updatePetCare(
                monthly.getId(), null, null, null, null, true, null, false).orElseThrow().getDueDate());
    }

    @Test
    void recurringWithoutDueDateStartsFromNow() throws Exception {
        PetCare petCare = useCase.addPetCare(USER_A, "Mimi", "Kucing", "Sikat bulu", "", null, Recurrence.WEEKLY);
        LocalDateTime before = LocalDateTime.now();

        PetCare next = useCase.updatePetCareForUser(
                USER_A, petCare.getId(), null, null, null, null, true, null, false).orElseThrow();

        LocalDateTime expected = before.plusWeeks(1);
        assertTrue(!next.getDueDate().isBefore(expected.minusSeconds(5))
                && !next.getDueDate().isAfter(expected.plusSeconds(5)));
    }

    @Test
    void nonRecurringOrAlreadyFinishedDoesNotCreateNextCycle() throws Exception {
        LocalDateTime due = LocalDateTime.of(2026, 12, 8, 9, 0);
        PetCare once = useCase.addPetCare(USER_A, "Mimi", "Kucing", "Sekali", "", due, Recurrence.NONE);
        assertTrue(useCase.updatePetCareForUser(
                USER_A, once.getId(), null, null, null, null, true, null, false).isEmpty());
        assertEquals(1, useCase.getPetCaresByUser(USER_A).size());

        PetCare daily = useCase.addPetCare(USER_A, "Mimi", "Kucing", "Harian", "", due, Recurrence.DAILY);
        assertTrue(useCase.updatePetCareForUser(
                USER_A, daily.getId(), null, null, null, null, true, null, false).isPresent());
        // Sudah selesai: menyimpan ulang sebagai selesai bukan transisi pertama.
        assertTrue(useCase.updatePetCareForUser(
                USER_A, daily.getId(), "Momo", null, null, null, true, null, false).isEmpty());
        // Mengubah field lain tanpa finished tidak memicu apa-apa.
        assertTrue(useCase.updatePetCareForUser(
                USER_A, daily.getId(), "Momo", null, null, null, null, null, false).isEmpty());
        assertEquals(3, useCase.getPetCaresByUser(USER_A).size());
    }

    @Test
    void recheckingFinishedDoesNotDuplicateNextCycle() throws Exception {
        LocalDateTime due = LocalDateTime.of(2026, 12, 8, 9, 0);
        PetCare daily = useCase.addPetCare(USER_A, "Mimi", "Kucing", "Harian", "", due, Recurrence.DAILY);
        // Tambahkan jadwal terbuka lain yang tidak persis cocok (beda judul, beda nama, beda due date)
        useCase.addPetCare(USER_A, "Mimi", "Kucing", "Lain", "", due.plusDays(1), Recurrence.DAILY);
        useCase.addPetCare(USER_A, "Rex", "Anjing", "Harian", "", due.plusDays(1), Recurrence.DAILY);
        useCase.addPetCare(USER_A, "Mimi", "Kucing", "Harian", "", due.plusDays(5), Recurrence.DAILY);

        assertTrue(useCase.updatePetCareForUser(
                USER_A, daily.getId(), null, null, null, null, true, null, false).isPresent());
        useCase.updatePetCareForUser(USER_A, daily.getId(), null, null, null, null, false, null, false);
        assertTrue(useCase.updatePetCareForUser(
                USER_A, daily.getId(), null, null, null, null, true, null, false).isEmpty());
        assertEquals(5, useCase.getPetCaresByUser(USER_A).size());
    }

    @Test
    void worksWithoutPetRepositoryAttached() throws Exception {
        PetCare saved = useCase.addPetCare(USER_A, 42, "Mimi", "Kucing", "Mandiri", "", null, Recurrence.NONE);
        assertEquals(42, saved.getPetId());
        List<PetCare> filtered = useCase.listPetCares(
                USER_A, null, PetCareStatusFilter.ALL, SortOption.NEWEST_FIRST, 42);
        assertEquals(1, filtered.size());
        assertEquals(saved.getId(), filtered.get(0).getId());
    }

    @Test
    void reminderSummaryCountsOverdueAndDueTodayPerUser() throws Exception {
        LocalDateTime now = LocalDateTime.of(2026, 12, 8, 10, 0);
        PetCare overdue = useCase.addPetCare(USER_A, "A", "K", "Telat", "", now.minusDays(2), Recurrence.NONE);
        PetCare earlierToday = useCase.addPetCare(USER_A, "A", "K", "Pagi tadi", "", now.minusHours(1), Recurrence.NONE);
        PetCare laterToday = useCase.addPetCare(USER_A, "A", "K", "Nanti sore", "", now.plusHours(5), Recurrence.NONE);
        useCase.addPetCare(USER_A, "A", "K", "Besok", "", now.plusDays(1), Recurrence.NONE);
        useCase.addPetCare(USER_A, "A", "K", "Tanpa jadwal", "");
        PetCare done = useCase.addPetCare(USER_A, "A", "K", "Selesai", "", now.minusDays(5), Recurrence.NONE);
        useCase.updatePetCareForUser(USER_A, done.getId(), null, null, null, null, true, null, false);
        useCase.addPetCare(USER_B, "B", "K", "Milik B", "", now.minusDays(1), Recurrence.NONE);

        ReminderSummary summary = useCase.getReminderSummaryForUser(USER_A, now);

        assertEquals(2, summary.overdueCount());
        assertEquals(1, summary.dueTodayCount());
        assertEquals(3, summary.total());
        assertTrue(summary.hasReminders());
        assertEquals(overdue.getId(), summary.overdue().get(0).getId());
        assertEquals(earlierToday.getId(), summary.overdue().get(1).getId());
        assertEquals(laterToday.getId(), summary.dueToday().get(0).getId());

        assertFalse(useCase.getReminderSummaryForUser(999, now).hasReminders());
        assertEquals(0, ReminderSummary.empty().total());
        assertNotNull(useCase.getReminderSummaryForUser(USER_A));
    }

    @Test
    void listFiltersByOverdueDueTodayAndSortsByDueDate() throws Exception {
        PetCare overdue = useCase.addPetCare(USER_A, "A", "K", "Telat", "", LocalDateTime.now().minusDays(3), Recurrence.NONE);
        PetCare far = useCase.addPetCare(USER_A, "A", "K", "Jauh", "", LocalDateTime.now().plusDays(10), Recurrence.NONE);
        PetCare none = useCase.addPetCare(USER_A, "A", "K", "Tanpa", "");

        List<PetCare> overdueOnly = useCase.listPetCares(USER_A, null, PetCareStatusFilter.OVERDUE, SortOption.NEWEST_FIRST);
        assertEquals(1, overdueOnly.size());
        assertEquals(overdue.getId(), overdueOnly.get(0).getId());

        List<PetCare> sorted = useCase.listPetCares(USER_A, null, PetCareStatusFilter.ALL, SortOption.DUE_DATE_ASC);
        assertEquals(overdue.getId(), sorted.get(0).getId());
        assertEquals(far.getId(), sorted.get(1).getId());
        assertEquals(none.getId(), sorted.get(2).getId());
    }
}
