package org.delcom.ifs25045proyekpbo2026springboot.framework.view;

import com.github.mvysny.kaributesting.v10.MockVaadin;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import org.delcom.ifs25045proyekpbo2026springboot.adapter.repository.PetCareRepository;
import org.delcom.ifs25045proyekpbo2026springboot.adapter.repository.PetRepository;
import org.delcom.ifs25045proyekpbo2026springboot.adapter.storage.FileStorage;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Pet;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCare;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetSpecies;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Recurrence;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Role;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.User;
import org.delcom.ifs25045proyekpbo2026springboot.framework.auth.AuthSession;
import org.delcom.ifs25045proyekpbo2026springboot.usecase.PetCareUseCase;
import org.delcom.ifs25045proyekpbo2026springboot.usecase.PetUseCase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static com.github.mvysny.kaributesting.v10.LocatorJ._click;
import static com.github.mvysny.kaributesting.v10.LocatorJ._find;
import static com.github.mvysny.kaributesting.v10.LocatorJ._get;
import static com.github.mvysny.kaributesting.v10.LocatorJ._setValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PetsViewTest {

    private static final int USER_ID = 1;

    @TempDir
    Path tempDir;

    private PetRepository petRepository;
    private PetCareRepository petCareRepository;
    private PetUseCase petUseCase;

    @BeforeEach
    void setUp() {
        petRepository = new PetRepository();
        petCareRepository = new PetCareRepository();
        petUseCase = new PetUseCase(petRepository, petCareRepository);
        MockVaadin.setup();
        AuthSession.login(new User(USER_ID, "andi", "hash", "Andi", Role.USER, null));
    }

    @AfterEach
    void tearDown() {
        AuthSession.logout();
        MockVaadin.tearDown();
    }

    private void showView() {
        UI.getCurrent().removeAll();
        UI.getCurrent().add(new PetsView(petUseCase, new FileStorage(tempDir.toString())));
    }

    private void click(String caption) {
        _click(_get(Button.class, spec -> spec.withCaption(caption)));
    }

    private void clickIn(Dialog dialog, String caption) {
        _click(_get(dialog, Button.class, spec -> spec.withCaption(caption)));
    }

    @Test
    void emptyStateOffersToRegisterFirstPet() {
        showView();
        assertTrue(_find(H3.class).isEmpty());
        click("Daftarkan Hewan Peliharaan Pertama");
        Dialog dialog = _get(Dialog.class);
        assertTrue(dialog.getClassNames().contains("petcare-form-dialog"));
    }

    @Test
    void addsEditsAndDeletesPetThroughDialogs() {
        showView();
        click("Tambah Hewan Peliharaan");
        Dialog addDialog = _get(Dialog.class);
        _setValue(_get(addDialog, TextField.class, spec -> spec.withLabel("Nama Hewan")), "Mochi");
        @SuppressWarnings("unchecked")
        ComboBox<PetSpecies> species = _get(addDialog, ComboBox.class, spec -> spec.withLabel("Jenis Hewan"));
        _setValue(species, PetSpecies.CAT);
        _setValue(_get(addDialog, TextField.class, spec -> spec.withLabel("Ras / Breed")), "Persia");
        clickIn(addDialog, "Simpan");

        assertEquals(1, petUseCase.getPetsByUser(USER_ID).size());
        assertEquals("Mochi", _get(H3.class).getText());
        assertNull(petUseCase.getPetsByUser(USER_ID).get(0).getPhotoPath());

        click("Ubah");
        Dialog editDialog = _get(Dialog.class);
        TextField name = _get(editDialog, TextField.class, spec -> spec.withLabel("Nama Hewan"));
        assertEquals("Mochi", name.getValue());
        _setValue(name, "Mochi Baru");
        clickIn(editDialog, "Simpan");
        assertEquals("Mochi Baru", petUseCase.getPetsByUser(USER_ID).get(0).getName());

        click("Hapus");
        clickIn(_get(Dialog.class), "Hapus Hewan Peliharaan");
        assertTrue(petUseCase.getPetsByUser(USER_ID).isEmpty());
    }

    @Test
    void invalidPetNameKeepsDialogOpenAndShowsError() {
        showView();
        click("Tambah Hewan Peliharaan");
        Dialog dialog = _get(Dialog.class);
        clickIn(dialog, "Simpan");
        assertTrue(petUseCase.getPetsByUser(USER_ID).isEmpty());
        assertTrue(dialog.isOpened());
    }

    @Test
    void repositoryFailureWithoutPhotoReenablesSaveButton() {
        PetRepository failingRepository = new PetRepository() {
            @Override
            public Pet save(int userId, String name, PetSpecies species, String breed, LocalDate birthDate,
                            String allergies, String emergencyVetContact) {
                throw new IllegalStateException("Gagal menyimpan hewan");
            }
        };
        petUseCase = new PetUseCase(failingRepository, petCareRepository);
        showView();
        click("Tambah Hewan Peliharaan");
        Dialog dialog = _get(Dialog.class);
        _setValue(_get(dialog, TextField.class, spec -> spec.withLabel("Nama Hewan")), "Mochi");
        Button saveButton = _get(dialog, Button.class, spec -> spec.withCaption("Simpan"));

        _click(saveButton);

        assertTrue(dialog.isOpened());
        assertTrue(saveButton.isEnabled());
        assertTrue(_find(dialog, ProgressBar.class).isEmpty());
    }

    @Test
    void showsScoreWeightTrendAndAllergiesOnCard() throws Exception {
        Pet mochi = petUseCase.addPet(USER_ID, "Mochi", PetSpecies.CAT, "Persia",
                LocalDate.now().minusMonths(5), "Ayam", "Klinik Sehat 0812");
        petUseCase.addWeightLog(USER_ID, mochi.getId(), 3.0, LocalDate.now().minusDays(7), "");
        petUseCase.addWeightLog(USER_ID, mochi.getId(), 3.4, LocalDate.now(), "");
        showView();

        String text = _find(Span.class).stream().map(Span::getText).reduce("", (a, b) -> a + "|" + b);
        assertTrue(text.contains("75/100 Sehat"));
        assertTrue(text.contains("3,4 kg"));
        assertTrue(text.contains("Naik"));
        assertTrue(text.contains("Alergi/pantangan: Ayam"));
        assertTrue(text.contains("5 bulan"));
    }

    @Test
    void recordsWeightFromDialog() throws Exception {
        petUseCase.addPet(USER_ID, "Mochi", PetSpecies.CAT, "", null, "", "");
        showView();

        click("Catat Berat Badan");
        Dialog dialog = _get(Dialog.class);
        _setValue(_get(dialog, NumberField.class), 4.2);
        clickIn(dialog, "Simpan Berat");

        int petId = petUseCase.getPetsByUser(USER_ID).get(0).getId();
        assertEquals(1, petUseCase.getWeightLogs(USER_ID, petId).size());
        assertEquals(4.2, petUseCase.getWeightLogs(USER_ID, petId).get(0).getWeightKg().doubleValue());

        // nilai tidak valid ditolak dan tidak menambah riwayat
        _setValue(_get(dialog, NumberField.class), 0.0);
        clickIn(dialog, "Simpan Berat");
        assertEquals(1, petUseCase.getWeightLogs(USER_ID, petId).size());
        clickIn(dialog, "Tutup");
    }

    @Test
    void medicalCardShowsEmergencyInformationAndFinishedCares() throws Exception {
        Pet mochi = petUseCase.addPet(USER_ID, "Mochi", PetSpecies.CAT, "Persia", null, "Ayam", "Klinik Sehat 0812");
        PetCareUseCase careUseCase = new PetCareUseCase(petCareRepository, petRepository);
        PetCare vaccine = careUseCase.addPetCare(USER_ID, mochi.getId(), "Mochi", "K", "Vaksin F3", "",
                LocalDateTime.now().plusDays(1), Recurrence.NONE);
        careUseCase.updatePetCareForUser(USER_ID, vaccine.getId(), null, null, null, null, true, null, false);
        showView();

        click("Kartu Medis Darurat");
        Dialog dialog = _get(Dialog.class);
        String text = _find(dialog, Span.class).stream().map(Span::getText).reduce("", (a, b) -> a + "|" + b);
        assertTrue(text.contains("KARTU MEDIS DARURAT"));
        assertTrue(text.contains("Mochi"));
        assertTrue(text.contains("Ayam"));
        assertTrue(text.contains("Klinik Sehat 0812"));
        assertTrue(text.contains("Vaksin F3"));
        clickIn(dialog, "Tutup");
    }
}
