package org.delcom.ifs25045proyekpbo2026springboot.framework.view;

import com.github.mvysny.kaributesting.v10.MockVaadin;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridSortOrder;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.provider.SortDirection;
import org.delcom.ifs25045proyekpbo2026springboot.adapter.repository.PetRepository;
import org.delcom.ifs25045proyekpbo2026springboot.adapter.presenter.PetCarePresenter;
import org.delcom.ifs25045proyekpbo2026springboot.adapter.repository.PetCareRepository;
import org.delcom.ifs25045proyekpbo2026springboot.adapter.storage.FileStorage;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Recurrence;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Role;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCare;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.User;
import org.delcom.ifs25045proyekpbo2026springboot.domain.exception.EntityNotFoundException;
import org.delcom.ifs25045proyekpbo2026springboot.domain.exception.ValidationException;
import org.delcom.ifs25045proyekpbo2026springboot.framework.auth.AuthSession;
import org.delcom.ifs25045proyekpbo2026springboot.usecase.PetUseCase;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Pet;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetSpecies;
import org.delcom.ifs25045proyekpbo2026springboot.usecase.PetCareUseCase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import static com.github.mvysny.kaributesting.v10.GridKt._doubleClickItem;
import static com.github.mvysny.kaributesting.v10.GridKt._getCellComponent;
import static com.github.mvysny.kaributesting.v10.LocatorJ._click;
import static com.github.mvysny.kaributesting.v10.LocatorJ._get;
import static com.github.mvysny.kaributesting.v10.LocatorJ._setValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static com.github.mvysny.kaributesting.v10.LocatorJ._find;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.spy;

class PetCareViewTest {

    private static final int USER_ID = 1;

    @TempDir
    Path tempDir;

    private PetCareUseCase useCase;
    private PetCareRepository petCareRepository;
    private PetRepository petRepository;
    private PetUseCase petUseCase;

    @BeforeEach
    void setUp() {
        petCareRepository = new PetCareRepository();
        petRepository = new PetRepository();
        petUseCase = new PetUseCase(petRepository, petCareRepository);
        useCase = spy(new PetCareUseCase(petCareRepository, petRepository));
        MockVaadin.setup();
        AuthSession.login(new User(USER_ID, "andi", "hash", "Andi", Role.USER, null));
        UI.getCurrent().add(new PetCareView(useCase, new PetCarePresenter(), new FileStorage(tempDir.toString()), petUseCase));
    }

    @AfterEach
    void tearDown() {
        AuthSession.logout();
        MockVaadin.tearDown();
    }

    @Test
    void addSearchSortEditDeleteAndToggleFlow() throws Exception {
        assertTrue(_get(Paragraph.class).getText().contains("Data perawatan belum tersedia"));

        clickButton("Tambah");
        Dialog addDialog = _get(Dialog.class);
        _setValue(field(addDialog, "Nama Hewan"), "Mimi");
        _setValue(field(addDialog, "Jenis Hewan"), "Kucing Persia");
        _setValue(field(addDialog, "Judul"), "Vaksin Rabies");
        _setValue(_get(addDialog, TextArea.class), "Deskripsi satu");
        clickDialogButton(addDialog, "Simpan");
        assertEquals(1, useCase.getPetCaresByUser(USER_ID).size());
        assertEquals("Daftar Perawatan · Terbaru", _get(Paragraph.class).getText());

        clickButton("Tambah");
        Dialog addDialog2 = _get(Dialog.class);
        _setValue(field(addDialog2, "Nama Hewan"), "Zeta");
        _setValue(field(addDialog2, "Judul"), "Zeta Task");
        clickDialogButton(addDialog2, "Simpan");

        TextField searchField = _get(TextField.class, spec -> spec.withPlaceholder("Cari judul / nama hewan..."));
        _setValue(searchField, "tidakada");
        clickButton("Cari");
        assertTrue(_get(Paragraph.class).getText().contains("Perawatan tidak ditemukan"));

        _setValue(searchField, "Rabies");
        clickButton("Cari");
        assertEquals("Hasil: \"Rabies\" · Terbaru", _get(Paragraph.class).getText());

        @SuppressWarnings("unchecked")
        Grid<PetCare> grid = _get(Grid.class);
        assertEquals(1, grid.getListDataView().getItemCount());

        clickButton("Muat Ulang");
        assertEquals(2, grid.getListDataView().getItemCount());
        assertEquals("Daftar Perawatan · Terbaru", _get(Paragraph.class).getText());

        grid.sort(List.of(new GridSortOrder<>(grid.getColumnByKey("title"), SortDirection.DESCENDING)));
        List<PetCare> sortedDesc = grid.getListDataView().getItems().toList();
        assertEquals("Zeta Task", sortedDesc.get(0).getTitle());

        grid.sort(List.of(new GridSortOrder<>(grid.getColumnByKey("title"), SortDirection.ASCENDING)));
        List<PetCare> sortedAsc = grid.getListDataView().getItems().toList();
        assertEquals("Vaksin Rabies", sortedAsc.get(0).getTitle());

        grid.sort(List.of(new GridSortOrder<>(grid.getColumnByKey("petName"), SortDirection.ASCENDING)));
        grid.sort(List.of(new GridSortOrder<>(grid.getColumnByKey("selesai"), SortDirection.DESCENDING)));

        int belajarRow = indexOfTitle(grid, "Vaksin Rabies");
        _doubleClickItem(grid, belajarRow);
        Dialog editDialog = _get(Dialog.class);
        _setValue(field(editDialog, "Judul"), "Vaksin Rabies Updated");
        clickDialogButton(editDialog, "Simpan");

        assertTrue(useCase.getPetCaresByUser(USER_ID).stream()
                .anyMatch(petCare -> petCare.getTitle().contains("Updated")));

        int updatedRow = indexOfTitle(grid, "Vaksin Rabies Updated");
        Checkbox finishedCheckbox = (Checkbox) _getCellComponent(grid, updatedRow, "selesai");
        _setValue(finishedCheckbox, true);
        assertTrue(useCase.getPetCaresByUser(USER_ID).stream().anyMatch(PetCare::isFinished));
        assertSummary("2", "1", "1");

        int finishedRow = indexOfTitle(grid, "Vaksin Rabies Updated");
        HorizontalLayout actions = (HorizontalLayout) _getCellComponent(grid, finishedRow, "tindakan");
        _click(_get(actions, Button.class, spec -> spec.withCaption("Hapus")));
        Dialog deleteDialog = _get(Dialog.class);
        clickDialogButton(deleteDialog, "Hapus");
        assertEquals(1, useCase.getPetCaresByUser(USER_ID).size());
        assertSummary("1", "0", "1");
    }

    @Test
    void initialPageAllowsVerticalScrolling() {
        PetCareView view = _get(PetCareView.class);
        assertEquals("auto", view.getStyle().get("overflow-y"));

        @SuppressWarnings("unchecked")
        Grid<PetCare> grid = _get(Grid.class);
        assertEquals("60vh", grid.getHeight());
    }

    @Test
    void bannerShowsTodayInIndonesianAndWeatherStatus() {
        String today = LocalDate.now()
                .format(DateTimeFormatter.ofPattern("EEEE, d MMM yyyy", Locale.forLanguageTag("id-ID")));
        List<String> bannerTexts = _find(Span.class).stream().map(Span::getText).toList();

        assertTrue(bannerTexts.contains(today));
        assertTrue(bannerTexts.contains("🌿 Hari yang cerah untuk merawat hewanmu"));
    }

    @Test
    void handlesValidationCancelBlankSearchAndDeleteCancel() throws Exception {
        clickButton("Tambah");
        Dialog addDialog = _get(Dialog.class);
        _setValue(field(addDialog, "Nama Hewan"), "Mimi");
        _setValue(field(addDialog, "Judul"), " ");
        clickDialogButton(addDialog, "Simpan");
        assertTrue(useCase.getPetCaresByUser(USER_ID).isEmpty());
        clickDialogButton(addDialog, "Batal");

        TextField searchField = _get(TextField.class, spec -> spec.withPlaceholder("Cari judul / nama hewan..."));
        _setValue(searchField, "   ");
        clickButton("Cari");
        assertTrue(_get(Paragraph.class).getText().contains("Data perawatan belum tersedia"));

        useCase.addPetCare(USER_ID, "Mimi", "Kucing", "Ada", "Desc");
        clickButton("Muat Ulang");

        @SuppressWarnings("unchecked")
        Grid<PetCare> grid = _get(Grid.class);
        _doubleClickItem(grid, 0);

        Dialog editDialog = _get(Dialog.class);
        _setValue(field(editDialog, "Judul"), " ");
        clickDialogButton(editDialog, "Simpan");
        clickDialogButton(editDialog, "Batal");

        HorizontalLayout actions = (HorizontalLayout) _getCellComponent(grid, 0, "tindakan");
        _click(_get(actions, Button.class, spec -> spec.withCaption("Hapus")));
        Dialog deleteDialog = _get(Dialog.class);
        clickDialogButton(deleteDialog, "Batal");
        assertEquals(1, useCase.getPetCaresByUser(USER_ID).size());
    }

    @Test
    void handlesNotFoundOnEditDeleteAndToggle() throws Exception {
        useCase.addPetCare(USER_ID, "Mimi", "Kucing", "Temp", "");
        clickButton("Muat Ulang");

        PetCare selected = useCase.getPetCaresByUser(USER_ID).get(0);

        @SuppressWarnings("unchecked")
        Grid<PetCare> grid = _get(Grid.class);

        doThrow(new EntityNotFoundException(selected.getId()))
                .when(useCase).removePetCareForUser(USER_ID, selected.getId());
        HorizontalLayout actions = (HorizontalLayout) _getCellComponent(grid, 0, "tindakan");
        _click(_get(actions, Button.class, spec -> spec.withCaption("Hapus")));
        Dialog deleteDialog = _get(Dialog.class);
        clickDialogButton(deleteDialog, "Hapus");

        doThrow(new EntityNotFoundException(selected.getId()))
                .when(useCase).updatePetCareForUser(eq(USER_ID), eq(selected.getId()), anyString(), anyString(), anyString(), anyString(), isNull(), isNull(), eq(false),
                        any(), any(), anyBoolean(), any(), anyBoolean());
        _doubleClickItem(grid, 0);
        Dialog editDialog = _get(Dialog.class);
        clickDialogButton(editDialog, "Simpan");
        clickDialogButton(editDialog, "Batal");

        doThrow(new EntityNotFoundException(selected.getId()))
                .when(useCase).updatePetCareForUser(eq(USER_ID), eq(selected.getId()), isNull(), isNull(), isNull(), isNull(), anyBoolean(), isNull(), eq(false));
        Checkbox finishedCheckbox = (Checkbox) _getCellComponent(grid, 0, "selesai");
        _setValue(finishedCheckbox, true);

        doThrow(new ValidationException("judul kosong"))
                .when(useCase).updatePetCareForUser(eq(USER_ID), eq(selected.getId()), isNull(), isNull(), isNull(), isNull(), anyBoolean(), isNull(), eq(false));
        _setValue(finishedCheckbox, false);

        doThrow(new ValidationException("bukan milik"))
                .when(useCase).removePetCareForUser(anyInt(), anyInt());
        _click(_get(actions, Button.class, spec -> spec.withCaption("Hapus")));
        Dialog deleteDialog2 = _get(Dialog.class);
        clickDialogButton(deleteDialog2, "Hapus");
    }

    @Test
    void opensEditDialogFromButtonAndAiDialog() throws Exception {
        useCase.addPetCare(USER_ID, "Mimi", "Kucing", "Ada", "Desc");
        clickButton("Muat Ulang");

        @SuppressWarnings("unchecked")
        Grid<PetCare> grid = _get(Grid.class);
        HorizontalLayout actions = (HorizontalLayout) _getCellComponent(grid, 0, "tindakan");
        _click(_get(actions, Button.class, spec -> spec.withCaption("Ubah")));
        Dialog editDialog = _get(Dialog.class);
        assertEquals("Mimi", field(editDialog, "Nama Hewan").getValue());
        assertEquals("Kucing", field(editDialog, "Jenis Hewan").getValue());
        clickDialogButton(editDialog, "Batal");

        // Generate AI kini menjadi pintasan ke halaman Asisten AI (navigasi), bukan dialog lagi.
        assertTrue(_find(Button.class, spec -> spec.withCaption("Generate AI")).size() == 1);
    }

    private int indexOfTitle(Grid<PetCare> grid, String title) {
        List<PetCare> items = grid.getListDataView().getItems().toList();
        for (int i = 0; i < items.size(); i++) {
            if (title.equals(items.get(i).getTitle())) {
                return i;
            }
        }
        throw new AssertionError("Perawatan tidak ditemukan: " + title);
    }

    private void assertSummary(String total, String finished, String unfinished) {
        PetCareView view = _get(PetCareView.class);
        HorizontalLayout summary = findFirst(view, HorizontalLayout.class);
        List<String> values = summary.getChildren()
                .map(card -> ((Div) card).getChildren()
                        .skip(1)
                        .map(component -> ((Span) component).getText())
                        .findFirst()
                        .orElse(""))
                .toList();
        assertEquals(List.of(total, finished, unfinished), values);
    }

    private <T extends com.vaadin.flow.component.Component> T findFirst(
            com.vaadin.flow.component.Component root,
            Class<T> type
    ) {
        T found = findFirstOrNull(root, type);
        if (found == null) {
            throw new java.util.NoSuchElementException(type.getSimpleName() + " not found");
        }
        return found;
    }

    private <T extends com.vaadin.flow.component.Component> T findFirstOrNull(
            com.vaadin.flow.component.Component root,
            Class<T> type
    ) {
        if (type.isInstance(root)) {
            return type.cast(root);
        }
        return root.getChildren()
                .map(child -> findFirstOrNull(child, type))
                .filter(java.util.Objects::nonNull)
                .findFirst()
                .orElse(null);
    }

    private TextField field(Dialog dialog, String label) {
        return _get(dialog, TextField.class, spec -> spec.withLabel(label));
    }

    private void clickButton(String caption) {
        _click(_get(Button.class, spec -> spec.withCaption(caption)));
    }

    private void clickDialogButton(Dialog dialog, String caption) {
        _click(_get(dialog, Button.class, spec -> spec.withCaption(caption)));
    }

    @Test
    void savesDueDateAndRecurrenceFromAddAndEditDialogs() throws Exception {
        LocalDateTime due = LocalDateTime.now().plusDays(2).withSecond(0).withNano(0);

        clickButton("Tambah");
        Dialog addDialog = _get(Dialog.class);
        _setValue(field(addDialog, "Nama Hewan"), "Mimi");
        _setValue(field(addDialog, "Judul"), "Vaksin");
        _setValue(_get(addDialog, DateTimePicker.class), due);
        @SuppressWarnings("unchecked")
        ComboBox<Recurrence> recurrenceBox = _get(addDialog, ComboBox.class, spec -> spec.withLabel("Pengulangan"));
        assertEquals(Recurrence.NONE, recurrenceBox.getValue());
        _setValue(recurrenceBox, Recurrence.WEEKLY);
        clickDialogButton(addDialog, "Simpan");

        PetCare saved = useCase.getPetCaresByUser(USER_ID).get(0);
        assertEquals(due, saved.getDueDate());
        assertEquals(Recurrence.WEEKLY, saved.getRecurrence());

        @SuppressWarnings("unchecked")
        Grid<PetCare> grid = _get(Grid.class);
        _doubleClickItem(grid, 0);
        Dialog editDialog = _get(Dialog.class);
        assertEquals(due, _get(editDialog, DateTimePicker.class).getValue());
        @SuppressWarnings("unchecked")
        ComboBox<Recurrence> editBox = _get(editDialog, ComboBox.class, spec -> spec.withLabel("Pengulangan"));
        assertEquals(Recurrence.WEEKLY, editBox.getValue());

        _setValue(_get(editDialog, DateTimePicker.class), null);
        _setValue(editBox, Recurrence.DAILY);
        clickDialogButton(editDialog, "Simpan");

        PetCare edited = useCase.getPetCaresByUser(USER_ID).get(0);
        assertEquals(null, edited.getDueDate());
        assertEquals(Recurrence.DAILY, edited.getRecurrence());
    }

    @Test
    void showsReminderBannerOnlyWhenThereAreOverdueOrDueTodaySchedules() throws Exception {
        assertTrue(_find(Div.class, spec -> spec.withClasses("pc-reminder")).isEmpty());

        useCase.addPetCare(USER_ID, "Mimi", "Kucing", "Besok", "", LocalDateTime.now().plusDays(1), Recurrence.NONE);
        clickButton("Muat Ulang");
        assertTrue(_find(Div.class, spec -> spec.withClasses("pc-reminder")).isEmpty());

        useCase.addPetCare(USER_ID, "Mimi", "Kucing", "Telat", "", LocalDateTime.now().minusDays(1), Recurrence.NONE);
        clickButton("Muat Ulang");
        assertTrue(_get(Span.class, spec -> spec.withClasses("pc-reminder-text")).getText()
                .contains("1 jadwal perawatan yang terlambat"));

        clickButton("Lihat jadwal");
        assertEquals("Daftar Perawatan · Terlambat · Jatuh tempo terdekat", _get(Paragraph.class).getText());
        @SuppressWarnings("unchecked")
        Grid<PetCare> grid = _get(Grid.class);
        assertEquals(1, grid.getListDataView().getItemCount());
        assertEquals("Telat", grid.getListDataView().getItems().toList().get(0).getTitle());
    }

    @Test
    void reminderMessageDescribesOverdueAndDueToday() {
        PetCare a = new PetCare(1, 1, "A", "B", "T");
        PetCare b = new PetCare(2, 1, "A", "B", "T");
        assertEquals("Ada 1 jadwal terlambat dan 1 jadwal jatuh tempo hari ini.",
                PetCareView.reminderMessage(new org.delcom.ifs25045proyekpbo2026springboot.domain.entity.ReminderSummary(List.of(a), List.of(b))));
        assertEquals("Ada 1 jadwal perawatan yang terlambat.",
                PetCareView.reminderMessage(new org.delcom.ifs25045proyekpbo2026springboot.domain.entity.ReminderSummary(List.of(a), List.of())));
        assertEquals("Ada 1 jadwal perawatan jatuh tempo hari ini.",
                PetCareView.reminderMessage(new org.delcom.ifs25045proyekpbo2026springboot.domain.entity.ReminderSummary(List.of(), List.of(b))));
        assertEquals("", PetCareView.reminderMessage(org.delcom.ifs25045proyekpbo2026springboot.domain.entity.ReminderSummary.empty()));
    }

    @Test
    void gridDueColumnRendersBadgeAndSortsByDueDate() throws Exception {
        useCase.addPetCare(USER_ID, "A", "K", "Tanpa", "");
        useCase.addPetCare(USER_ID, "A", "K", "Telat", "", LocalDateTime.now().minusDays(1), Recurrence.DAILY);
        useCase.addPetCare(USER_ID, "A", "K", "Nanti", "", LocalDateTime.now().plusDays(5), Recurrence.NONE);
        clickButton("Muat Ulang");

        @SuppressWarnings("unchecked")
        Grid<PetCare> grid = _get(Grid.class);
        grid.sort(List.of(new GridSortOrder<>(grid.getColumnByKey("dueDate"), SortDirection.ASCENDING)));
        List<PetCare> asc = grid.getListDataView().getItems().toList();
        assertEquals("Telat", asc.get(0).getTitle());
        assertEquals("Nanti", asc.get(1).getTitle());
        assertEquals("Tanpa", asc.get(2).getTitle());
        grid.sort(List.of(new GridSortOrder<>(grid.getColumnByKey("dueDate"), SortDirection.DESCENDING)));

        int overdueRow = indexOfTitle(grid, "Telat");
        Div overdueCell = (Div) _getCellComponent(grid, overdueRow, "dueDate");
        Span badge = (Span) overdueCell.getChildren().findFirst().orElseThrow();
        assertEquals("Terlambat", badge.getText());
        assertTrue(badge.getClassNames().contains("pc-badge-overdue"));

        int noneRow = indexOfTitle(grid, "Tanpa");
        assertEquals("-", ((Span) _getCellComponent(grid, noneRow, "dueDate")).getText());
    }

    @Test
    void finishingRecurringCareCreatesNextCycleFromGrid() throws Exception {
        LocalDateTime due = LocalDateTime.now().plusDays(1).withSecond(0).withNano(0);
        useCase.addPetCare(USER_ID, "Mimi", "Kucing", "Obat harian", "", due, Recurrence.DAILY);
        clickButton("Muat Ulang");

        @SuppressWarnings("unchecked")
        Grid<PetCare> grid = _get(Grid.class);
        Checkbox finished = (Checkbox) _getCellComponent(grid, 0, "selesai");
        _setValue(finished, true);

        List<PetCare> all = useCase.getPetCaresByUser(USER_ID);
        assertEquals(2, all.size());
        assertTrue(all.stream().anyMatch(petCare -> !petCare.isFinished() && due.plusDays(1).equals(petCare.getDueDate())));
        assertEquals(2, grid.getListDataView().getItemCount());
    }

    @Test
    void exportsCsvOfCurrentlyFilteredResults() throws Exception {
        useCase.addPetCare(USER_ID, "Mimi", "Kucing", "Vaksin", "Suntik", LocalDateTime.of(2026, 12, 20, 9, 0), Recurrence.WEEKLY);
        useCase.addPetCare(USER_ID, "Rex", "Anjing", "Mandi", "");
        clickButton("Muat Ulang");

        PetCareView view = _get(PetCareView.class);
        String all = view.buildCsv();
        assertTrue(all.startsWith("ID,Nama Hewan,Jenis,Judul,Deskripsi,Jatuh Tempo,Pengulangan,Status,Tanggal Selesai,Durasi"));
        assertTrue(all.contains("Mimi"));
        assertTrue(all.contains("Rex"));
        assertTrue(all.contains("20/12/2026 09:00,Mingguan,Belum selesai"));

        TextField searchField = _get(TextField.class, spec -> spec.withPlaceholder("Cari judul / nama hewan..."));
        _setValue(searchField, "Mimi");
        clickButton("Cari");
        String filtered = view.buildCsv();
        assertTrue(filtered.contains("Mimi"));
        assertTrue(!filtered.contains("Rex"));

        clickButton("Ekspor CSV");

        _setValue(searchField, "tidakada");
        clickButton("Cari");
        assertTrue(!view.buildCsv().contains("Mimi"));
        clickButton("Ekspor CSV");
    }

    @Test
    void choosingPetAutoFillsFormAndLinksCareToPet() throws Exception {
        Pet mochi = petUseCase.addPet(USER_ID, "Mochi", PetSpecies.CAT, "Persia", null, "", "");

        clickButton("Tambah");
        Dialog addDialog = _get(Dialog.class);
        @SuppressWarnings("unchecked")
        ComboBox<Pet> petBox = _get(addDialog, ComboBox.class, spec -> spec.withLabel("Pilih Hewan Peliharaan"));
        _setValue(petBox, mochi);
        assertEquals("Mochi", field(addDialog, "Nama Hewan").getValue());
        assertEquals("Persia", field(addDialog, "Jenis Hewan").getValue());

        _setValue(field(addDialog, "Judul"), "Sikat Bulu");
        clickDialogButton(addDialog, "Simpan");

        PetCare saved = useCase.getPetCaresByUser(USER_ID).get(0);
        assertEquals(mochi.getId(), saved.getPetId());
        assertEquals("Mochi", saved.getPetName());

        @SuppressWarnings("unchecked")
        Grid<PetCare> grid = _get(Grid.class);
        _doubleClickItem(grid, 0);
        Dialog editDialog = _get(Dialog.class);
        @SuppressWarnings("unchecked")
        ComboBox<Pet> editPetBox = _get(editDialog, ComboBox.class, spec -> spec.withLabel("Pilih Hewan Peliharaan"));
        assertEquals(mochi, editPetBox.getValue());

        editPetBox.clear();
        clickDialogButton(editDialog, "Simpan");
        assertEquals(null, useCase.getPetCaresByUser(USER_ID).get(0).getPetId());
    }

    @Test
    void petFilterNarrowsListToSelectedPet() throws Exception {
        Pet mochi = petUseCase.addPet(USER_ID, "Mochi", PetSpecies.CAT, "", null, "", "");
        Pet rex = petUseCase.addPet(USER_ID, "Rex", PetSpecies.DOG, "", null, "", "");
        useCase.addPetCare(USER_ID, mochi.getId(), "Mochi", "Kucing", "Untuk Mochi", "", null, Recurrence.NONE);
        useCase.addPetCare(USER_ID, rex.getId(), "Rex", "Anjing", "Untuk Rex", "", null, Recurrence.NONE);
        clickButton("Muat Ulang");

        @SuppressWarnings("unchecked")
        Grid<PetCare> grid = _get(Grid.class);
        assertEquals(2, grid.getListDataView().getItemCount());

        @SuppressWarnings("unchecked")
        ComboBox<Pet> filter = (ComboBox<Pet>) _find(ComboBox.class).stream()
                .filter(box -> "Semua Hewan Peliharaan".equals(box.getPlaceholder()))
                .findFirst().orElseThrow();
        _setValue(filter, rex);
        assertEquals(1, grid.getListDataView().getItemCount());
        assertEquals("Untuk Rex", grid.getListDataView().getItems().toList().get(0).getTitle());
        assertTrue(_get(Paragraph.class).getText().contains("Rex"));

        filter.clear();
        assertEquals(2, grid.getListDataView().getItemCount());
    }

    @Test
    void addDialogKeepsFooterOutsideScrollableBody() {
        clickButton("Tambah");
        Dialog dialog = _get(Dialog.class);
        assertTrue(dialog.getClassNames().contains("petcare-form-dialog"));
        assertEquals("90vh", dialog.getMaxHeight());
        assertEquals("540px", dialog.getWidth());
        assertEquals("94vw", dialog.getMaxWidth());
        assertEquals(1, _find(dialog, com.vaadin.flow.component.orderedlayout.Scroller.class).size());
        assertEquals(1, _find(dialog, Button.class, spec -> spec.withCaption("Simpan")).size());
        // Tombol Simpan tidak berada di dalam Scroller, sehingga tetap terlihat saat isi form di-scroll.
        com.vaadin.flow.component.orderedlayout.Scroller scroller =
                _get(dialog, com.vaadin.flow.component.orderedlayout.Scroller.class);
        assertTrue(_find(scroller, Button.class, spec -> spec.withCaption("Simpan")).isEmpty());
    }
}
