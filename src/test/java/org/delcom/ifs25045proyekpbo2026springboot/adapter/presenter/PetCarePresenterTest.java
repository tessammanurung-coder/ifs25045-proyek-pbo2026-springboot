package org.delcom.ifs25045proyekpbo2026springboot.adapter.presenter;

import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Recurrence;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCare;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PetCarePresenterTest {

    private static final LocalDateTime CREATED = LocalDateTime.of(2026, 11, 1, 8, 0);

    private PetCarePresenter presenter;

    @BeforeEach
    void setUp() {
        presenter = new PetCarePresenter();
    }

    private PetCare finishedAfter(int id, String title, LocalDateTime finishedAt) {
        return new PetCare(id, 1, "Mimi", "Kucing", title, "", null, true, CREATED, finishedAt);
    }

    @Test
    void formatFinishedAndUnfinishedIncludesPetAndDates() {
        PetCare unfinished = new PetCare(1, 1, "Mimi", "Kucing", "A", "", null, false, CREATED, null);
        String line = presenter.format(unfinished);
        assertTrue(line.contains("[1] A (Mimi, Kucing)"));
        assertTrue(line.contains("[Belum Selesai]"));
        assertTrue(line.contains("Dibuat: 01/11/2026 08:00"));
        assertTrue(line.contains("Selesai: -"));
        assertTrue(line.contains("Durasi: -"));

        PetCare finished = finishedAfter(2, "B", LocalDateTime.of(2026, 11, 1, 10, 15));
        String finishedLine = presenter.format(finished);
        assertTrue(finishedLine.contains("[Selesai]"));
        assertTrue(finishedLine.contains("Selesai: 01/11/2026 10:15"));
        assertTrue(finishedLine.contains("Durasi: 2 jam 15 menit"));
    }

    @Test
    void formatPetHandlesMissingNameOrType() {
        assertEquals("Mimi, Kucing", presenter.formatPet(new PetCare(1, 1, "Mimi", "Kucing", "A")));
        assertEquals("Mimi", presenter.formatPet(new PetCare(1, 1, "Mimi", "", "A")));
        assertEquals("Kucing", presenter.formatPet(new PetCare(1, 1, " ", "Kucing", "A")));
        assertEquals("-", presenter.formatPet(new PetCare(1, 1, "", " ", "A")));
    }

    @Test
    void formatDurationHandlesDaysHoursAndMinutes() {
        PetCare days = finishedAfter(1, "A", CREATED.plusDays(1).plusHours(2).plusMinutes(5));
        assertEquals("1 hari 2 jam 5 menit", presenter.formatDuration(days));

        assertEquals("3 jam", presenter.formatDuration(finishedAfter(2, "B", CREATED.plusHours(3))));
        assertEquals("7 menit", presenter.formatDuration(finishedAfter(3, "C", CREATED.plusMinutes(7))));
        assertEquals("< 1 menit", presenter.formatDuration(finishedAfter(4, "D", CREATED)));
        assertEquals("1 hari", presenter.formatDuration(finishedAfter(5, "E", CREATED.plusDays(1))));
    }

    @Test
    void formatListEmptyAndFilled() {
        String empty = presenter.formatList(List.of(), "Header:", "- kosong");
        assertEquals("Header:\n- kosong", empty);

        PetCare petCare = new PetCare(1, 1, "Mimi", "Kucing", "A", "", null, false, CREATED, null);
        String filled = presenter.formatList(List.of(petCare), "Header:", "- kosong");
        assertTrue(filled.contains("[1] A (Mimi, Kucing) | [Belum Selesai]"));
    }

    @Test
    void showMessages() {
        PetCare petCare = new PetCare(1, 1, "Mimi", "Kucing", "Vaksin", "", null, false, CREATED, null);
        assertTrue(presenter.showPetCares(List.of()).contains("belum tersedia"));
        assertTrue(presenter.showPetCares(List.of(petCare)).contains("Vaksin"));
        assertTrue(presenter.showSearchResults(List.of(), "x").contains("tidak ditemukan"));
        assertTrue(presenter.showSearchResults(List.of(petCare), "Vaksin").contains("Hasil Pencarian"));
        assertTrue(presenter.showSortedPetCares(List.of(petCare)).contains("Terurut"));
        assertTrue(presenter.showAddSuccess(petCare).contains("Berhasil menambah"));
        assertEquals("Berhasil menghapus perawatan.", presenter.showRemoveSuccess());
        assertEquals("[!] Gagal menghapus perawatan dengan ID: 9.", presenter.showRemoveFailed(9));
        assertEquals("Berhasil mengubah perawatan.", presenter.showUpdateSuccess());
        assertEquals("[!] Gagal mengubah perawatan dengan ID: 8.", presenter.showUpdateFailed(8));
        assertEquals("[!] Pilihan tidak dimengerti.", presenter.showInvalidChoice());
        assertEquals("[!] ID tidak valid!", presenter.showInvalidId());
        assertEquals("[!] Pilihan tidak valid!", presenter.showInvalidSortOption());
        assertTrue(presenter.showInvalidFinishedStatus().contains("y/n"));
        assertEquals("[!] judul kosong", presenter.showValidationError("judul kosong"));
    }

    @Test
    void formatsDueDateRecurrenceAndStatuses() {
        PetCare none = new PetCare(1, 1, "Mimi", "Kucing", "A", "", null, false, CREATED, null);
        assertEquals("-", presenter.formatDueDate(none));
        assertEquals("-", presenter.formatDueStatus(none));
        assertEquals("Tidak berulang", presenter.formatRecurrence(none));
        assertEquals("Belum selesai", presenter.formatStatus(none));

        PetCare overdue = new PetCare(2, 1, "Mimi", "Kucing", "B", "", null, false, CREATED, null,
                LocalDateTime.now().minusDays(1), Recurrence.WEEKLY);
        assertEquals("Terlambat", presenter.formatDueStatus(overdue));
        assertEquals("Mingguan", presenter.formatRecurrence(overdue));

        PetCare today = new PetCare(3, 1, "Mimi", "Kucing", "C", "", null, false, CREATED, null,
                java.time.LocalDate.now().atTime(23, 59, 59), Recurrence.NONE);
        assertEquals("Hari ini", presenter.formatDueStatus(today));

        PetCare future = new PetCare(4, 1, "Mimi", "Kucing", "D", "", null, false, CREATED, null,
                LocalDateTime.now().plusDays(4), Recurrence.NONE);
        assertEquals("Terjadwal", presenter.formatDueStatus(future));

        PetCare done = new PetCare(5, 1, "Mimi", "Kucing", "E", "", null, true, CREATED, CREATED.plusHours(1),
                LocalDateTime.of(2026, 12, 20, 9, 5), Recurrence.NONE);
        assertEquals("Selesai", presenter.formatDueStatus(done));
        assertEquals("Selesai", presenter.formatStatus(done));
        assertEquals("20/12/2026 09:05", presenter.formatDueDate(done));
    }
}
