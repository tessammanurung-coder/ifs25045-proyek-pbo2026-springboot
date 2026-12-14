package org.delcom.ifs25045proyekpbo2026springboot.framework.view;

import com.github.mvysny.kaributesting.v10.MockVaadin;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import org.delcom.ifs25045proyekpbo2026springboot.adapter.ai.InMemoryPetCareAiService;
import org.delcom.ifs25045proyekpbo2026springboot.adapter.repository.PetCareRepository;
import org.delcom.ifs25045proyekpbo2026springboot.adapter.repository.PetRepository;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.AiGeneratedPetCare;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Pet;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCare;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCareAiRequest;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetSpecies;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Recurrence;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Role;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.User;
import org.delcom.ifs25045proyekpbo2026springboot.framework.auth.AuthSession;
import org.delcom.ifs25045proyekpbo2026springboot.usecase.PetCareAiUseCase;
import org.delcom.ifs25045proyekpbo2026springboot.usecase.PetUseCase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static com.github.mvysny.kaributesting.v10.GridKt._getCellComponent;
import static com.github.mvysny.kaributesting.v10.LocatorJ._click;
import static com.github.mvysny.kaributesting.v10.LocatorJ._find;
import static com.github.mvysny.kaributesting.v10.LocatorJ._get;
import static com.github.mvysny.kaributesting.v10.LocatorJ._setValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AiAssistantViewTest {

    private static final int USER_ID = 1;

    private PetRepository petRepository;
    private PetCareRepository petCareRepository;
    private PetUseCase petUseCase;
    private AiAssistantView view;

    @BeforeEach
    void setUp() {
        petRepository = new PetRepository();
        petCareRepository = new PetCareRepository();
        petUseCase = new PetUseCase(petRepository, petCareRepository);
        PetCareAiUseCase aiUseCase = new PetCareAiUseCase(new InMemoryPetCareAiService(), petCareRepository, petRepository);
        MockVaadin.setup();
        AuthSession.login(new User(USER_ID, "andi", "hash", "Andi", Role.USER, null));
        view = new AiAssistantView(aiUseCase, petUseCase);
        UI.getCurrent().add(view);
    }

    @AfterEach
    void tearDown() {
        AuthSession.logout();
        MockVaadin.tearDown();
    }

    private TextField field(String label) {
        return _get(TextField.class, spec -> spec.withLabel(label));
    }

    private void click(String caption) {
        _click(_get(Button.class, spec -> spec.withCaption(caption)));
    }

    @Test
    void requiresNameAndTypeBeforeGenerating() {
        click("Proses AI");
        assertTrue(field("Nama Hewan").isInvalid());
        assertTrue(_find(Grid.class).isEmpty());

        _setValue(field("Nama Hewan"), "Mochi");
        click("Proses AI");
        assertTrue(field("Jenis / Ras Hewan").isInvalid());
        assertTrue(_find(Grid.class).isEmpty());
    }

    @Test
    void quickChipsAppendFocusWithoutDuplicates() {
        click("Perawatan Harian");
        click("Jadwal Vaksin & Vitamin");
        click("Perawatan Harian");
        TextArea focus = _get(TextArea.class, spec -> spec.withLabel("Fokus Perawatan / Catatan"));
        assertEquals("Perawatan Harian, Jadwal Vaksin & Vitamin", focus.getValue());
        assertTrue(_find(Button.class, spec -> spec.withCaption("Grooming & Kebersihan")).size() == 1);
    }

    @Test
    void choosingPetProfileAutoFillsNameTypeAndAge() throws Exception {
        Pet mochi = petUseCase.addPet(USER_ID, "Mochi", PetSpecies.CAT, "Persia", LocalDate.now().minusMonths(3), "", "");
        // view dibuat ulang agar daftar anabul terbaru ikut termuat
        UI.getCurrent().removeAll();
        PetCareAiUseCase aiUseCase = new PetCareAiUseCase(new InMemoryPetCareAiService(), petCareRepository, petRepository);
        UI.getCurrent().add(new AiAssistantView(aiUseCase, petUseCase));

        @SuppressWarnings("unchecked")
        ComboBox<Pet> petBox = _get(ComboBox.class, spec -> spec.withLabel("Pilih dari Profil Hewan Peliharaan (opsional)"));
        _setValue(petBox, mochi);

        assertEquals("Mochi", field("Nama Hewan").getValue());
        assertEquals("Persia", field("Jenis / Ras Hewan").getValue());
        assertEquals("3 bulan", field("Umur / Kondisi Khusus").getValue());
    }

    @Test
    void previewLetsUserSelectAdjustAndSaveChosenPlans() throws Exception {
        Pet mochi = petUseCase.addPet(USER_ID, "Mochi", PetSpecies.CAT, "", null, "", "");
        UI.getCurrent().removeAll();
        PetCareAiUseCase aiUseCase = new PetCareAiUseCase(new InMemoryPetCareAiService(), petCareRepository, petRepository);
        AiAssistantView freshView = new AiAssistantView(aiUseCase, petUseCase);
        UI.getCurrent().add(freshView);

        @SuppressWarnings("unchecked")
        ComboBox<Pet> petBox = _get(ComboBox.class, spec -> spec.withLabel("Pilih dari Profil Hewan Peliharaan (opsional)"));
        _setValue(petBox, mochi);

        List<AiGeneratedPetCare> generated = aiUseCase.generatePetCares(
                new PetCareAiRequest("Mochi", "Kucing", "", ""));
        freshView.showDrafts(generated);

        @SuppressWarnings("unchecked")
        Grid<Object> grid = _get(Grid.class);
        assertEquals(generated.size(), grid.getListDataView().getItemCount());

        // batalkan pilihan baris pertama dan ubah tanggal serta pengulangan baris kedua
        Checkbox first = (Checkbox) _getCellComponent(grid, 0, "pilih");
        _setValue(first, false);
        DateTimePicker picker = (DateTimePicker) _getCellComponent(grid, 1, "dueDate");
        LocalDateTime custom = LocalDateTime.now().plusDays(20).withSecond(0).withNano(0);
        _setValue(picker, custom);
        @SuppressWarnings("unchecked")
        ComboBox<Recurrence> box = (ComboBox<Recurrence>) _getCellComponent(grid, 1, "recurrence");
        _setValue(box, Recurrence.MONTHLY);

        click("Simpan Terpilih ke Perawatan Saya");

        List<PetCare> saved = petCareRepository.findByUserId(USER_ID);
        assertEquals(generated.size() - 1, saved.size());
        assertTrue(saved.stream().allMatch(care -> care.getPetId() != null && care.getPetId() == mochi.getId()));
        assertTrue(saved.stream().noneMatch(care -> care.getTitle().equals(generated.get(0).title())));
        PetCare adjusted = saved.stream()
                .filter(care -> care.getTitle().equals(generated.get(1).title())).findFirst().orElseThrow();
        assertEquals(custom, adjusted.getDueDate());
        assertEquals(Recurrence.MONTHLY, adjusted.getRecurrence());
        assertTrue(_get(Button.class, spec -> spec.withCaption("Lihat Perawatan Saya")).isVisible());
    }

    @Test
    void savingWithNothingSelectedSavesNothing() throws Exception {
        view.showDrafts(List.of(new AiGeneratedPetCare("Mochi", "Kucing", "Sikat Bulu", "d")));
        @SuppressWarnings("unchecked")
        Grid<Object> grid = _get(Grid.class);
        _setValue((Checkbox) _getCellComponent(grid, 0, "pilih"), false);
        click("Simpan Terpilih ke Perawatan Saya");
        assertTrue(petCareRepository.findByUserId(USER_ID).isEmpty());
    }
}
