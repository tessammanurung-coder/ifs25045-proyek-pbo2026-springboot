package org.delcom.ifs25045proyekpbo2026springboot.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.AiGeneratedPetCare;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Pet;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCareAiRequest;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Recurrence;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.User;
import org.delcom.ifs25045proyekpbo2026springboot.domain.exception.DomainException;
import org.delcom.ifs25045proyekpbo2026springboot.domain.exception.ValidationException;
import org.delcom.ifs25045proyekpbo2026springboot.framework.auth.AuthSession;
import org.delcom.ifs25045proyekpbo2026springboot.usecase.PetCareAiUseCase;
import org.delcom.ifs25045proyekpbo2026springboot.usecase.PetUseCase;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Halaman Asisten AI: form terstruktur, pratinjau rencana yang bisa disesuaikan,
 * lalu menyimpan rencana terpilih ke daftar perawatan.
 */
@Route(value = "ai-assistant", layout = MainLayout.class)
@PageTitle("Asisten AI")
public class AiAssistantView extends VerticalLayout {

    private static final String[] FOCUS_CHIPS = {
            "Perawatan Harian", "Grooming & Kebersihan", "Jadwal Vaksin & Vitamin"
    };

    private final PetCareAiUseCase aiUseCase;
    private final PetUseCase petUseCase;

    private final ComboBox<Pet> petBox = new ComboBox<>("Pilih dari Profil Hewan Peliharaan (opsional)");
    private final TextField nameField = new TextField("Nama Hewan");
    private final TextField typeField = new TextField("Jenis / Ras Hewan");
    private final TextField ageField = new TextField("Umur / Kondisi Khusus");
    private final TextArea focusArea = new TextArea("Fokus Perawatan / Catatan");
    private final Button generateButton = new Button("Proses AI", VaadinIcon.MAGIC.create());
    private final ProgressBar loadingBar = new ProgressBar();
    private final Grid<Draft> previewGrid = new Grid<>();
    private final Button saveButton = new Button("Simpan Terpilih ke Perawatan Saya", VaadinIcon.CHECK.create());
    private final Button viewCaresButton = new Button("Lihat Perawatan Saya", VaadinIcon.ARROW_RIGHT.create());
    private final Div previewCard = new Div();
    private final List<Draft> drafts = new ArrayList<>();

    public AiAssistantView(PetCareAiUseCase aiUseCase, PetUseCase petUseCase) {
        this.aiUseCase = aiUseCase;
        this.petUseCase = petUseCase;

        setSizeFull();
        setPadding(false);
        setSpacing(true);
        getStyle()
                .set("background", "transparent")
                .set("padding", "0.75rem")
                .set("overflow-y", "auto")
                .set("box-sizing", "border-box");

        H1 title = new H1("Asisten AI");
        Span hello = new Span("Ceritakan tentang hewan peliharaanmu, AI akan menyusun jadwal perawatannya.");
        hello.addClassName("pc-banner-hello");
        Div bannerText = new Div(title, hello);
        bannerText.addClassName("pc-banner-text");
        Div banner = CozyArt.petCareBanner(bannerText);
        banner.setWidthFull();

        Div formCard = buildFormCard();
        buildPreviewCard();

        add(banner, formCard, previewCard);
    }

    private Div buildFormCard() {
        petBox.setItems(petUseCase.getPetsByUser(requireUser().getId()));
        petBox.setItemLabelGenerator(Pet::getName);
        petBox.setClearButtonVisible(true);
        petBox.setPlaceholder("Pilih hewan peliharaan untuk mengisi otomatis");
        petBox.addValueChangeListener(event -> {
            Pet pet = event.getValue();
            if (pet != null) {
                nameField.setValue(pet.getName());
                typeField.setValue(pet.getDisplayType());
                ageField.setValue(pet.getBirthDate() == null ? "" : pet.getAgeLabel());
            }
        });

        nameField.setPlaceholder("Contoh: Mochi");
        nameField.setRequiredIndicatorVisible(true);
        typeField.setPlaceholder("Contoh: Kucing Persia");
        typeField.setRequiredIndicatorVisible(true);
        ageField.setPlaceholder("Contoh: 3 bulan, baru adopsi");
        focusArea.setPlaceholder("Contoh: bulu mudah kusut, nafsu makan menurun...");
        focusArea.setMinHeight("100px");
        focusArea.setWidthFull();

        FormLayout form = new FormLayout(petBox, nameField, typeField, ageField);
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("640px", 2));
        form.setWidthFull();
        form.setColspan(petBox, 2);

        HorizontalLayout chips = new HorizontalLayout();
        chips.setSpacing(true);
        chips.getStyle().set("flex-wrap", "wrap");
        for (String label : FOCUS_CHIPS) {
            Button chip = new Button(label, event -> appendFocus(label));
            chip.addClassName("pc-chip");
            chip.addThemeVariants(ButtonVariant.LUMO_SMALL);
            chips.add(chip);
        }

        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);

        generateButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        generateButton.getStyle().set("cursor", "pointer");
        generateButton.addClickListener(event -> startGeneration());

        HorizontalLayout actions = new HorizontalLayout(generateButton);
        actions.setWidthFull();
        actions.setJustifyContentMode(JustifyContentMode.END);

        VerticalLayout content = new VerticalLayout(form, focusArea, chips, loadingBar, actions);
        content.setPadding(false);
        content.setSpacing(true);

        Div card = new Div(content);
        card.addClassName("pc-card");
        return card;
    }

    private void buildPreviewCard() {
        previewGrid.addComponentColumn(draft -> {
                    Checkbox checkbox = new Checkbox(draft.selected);
                    checkbox.addValueChangeListener(event -> draft.selected = event.getValue());
                    return checkbox;
                })
                .setHeader("Pilih").setKey("pilih").setAutoWidth(true).setFlexGrow(0);
        previewGrid.addColumn(draft -> draft.item.title()).setHeader("Judul").setKey("judul").setAutoWidth(true);
        previewGrid.addColumn(draft -> draft.item.description()).setHeader("Deskripsi").setKey("deskripsi")
                .setFlexGrow(2).setWidth("16rem");
        previewGrid.addComponentColumn(draft -> {
                    DateTimePicker picker = new DateTimePicker();
                    picker.setLocale(java.util.Locale.forLanguageTag("id-ID"));
                    picker.setValue(draft.dueDate);
                    picker.addValueChangeListener(event -> draft.dueDate = event.getValue());
                    return picker;
                })
                .setHeader("Tanggal Jatuh Tempo").setKey("dueDate").setAutoWidth(true).setFlexGrow(0);
        previewGrid.addComponentColumn(draft -> {
                    ComboBox<Recurrence> box = new ComboBox<>();
                    box.setItems(Recurrence.values());
                    box.setItemLabelGenerator(Recurrence::label);
                    box.setAllowCustomValue(false);
                    box.setValue(draft.recurrence);
                    box.setWidth("10rem");
                    box.addValueChangeListener(event ->
                            draft.recurrence = event.getValue() == null ? Recurrence.NONE : event.getValue());
                    return box;
                })
                .setHeader("Pengulangan").setKey("recurrence").setAutoWidth(true).setFlexGrow(0);
        previewGrid.setWidthFull();
        previewGrid.setHeight("340px");
        GridStyles.apply(previewGrid);

        Span heading = new Span("Pratinjau Rencana Perawatan");
        heading.getStyle()
                .set("font-family", "var(--pc-head)")
                .set("font-weight", "700")
                .set("font-size", "1.15rem")
                .set("color", "#2F4836");
        Span hint = new Span("Centang rencana yang ingin disimpan, lalu sesuaikan tanggal dan pengulangannya.");
        hint.getStyle().set("font-size", "0.875rem").set("color", "#7A6F55");

        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        saveButton.getStyle().set("cursor", "pointer");
        saveButton.addClickListener(event -> saveSelected());

        viewCaresButton.setVisible(false);
        viewCaresButton.getStyle().set("cursor", "pointer");
        viewCaresButton.addClickListener(event -> UI.getCurrent().navigate(PetCareView.class));

        HorizontalLayout actions = new HorizontalLayout(viewCaresButton, saveButton);
        actions.setWidthFull();
        actions.setJustifyContentMode(JustifyContentMode.END);

        VerticalLayout content = new VerticalLayout(heading, hint, previewGrid, actions);
        content.setPadding(false);
        content.setSpacing(true);
        previewCard.add(content);
        previewCard.addClassName("pc-card");
        previewCard.setVisible(false);
    }

    private void appendFocus(String label) {
        String current = focusArea.getValue() == null ? "" : focusArea.getValue().trim();
        if (current.isEmpty()) {
            focusArea.setValue(label);
        } else if (!current.contains(label)) {
            focusArea.setValue(current + ", " + label);
        }
    }

    private PetCareAiRequest currentRequest() {
        return new PetCareAiRequest(nameField.getValue(), typeField.getValue(), ageField.getValue(), focusArea.getValue());
    }

    private void startGeneration() {
        PetCareAiRequest request = currentRequest();
        if (request.petName().isEmpty()) {
            nameField.setInvalid(true);
            nameField.setErrorMessage("Nama hewan wajib diisi");
            showError("Nama hewan wajib diisi");
            return;
        }
        if (request.petType().isEmpty()) {
            typeField.setInvalid(true);
            typeField.setErrorMessage("Jenis / ras hewan wajib diisi");
            showError("Jenis / ras hewan wajib diisi");
            return;
        }
        nameField.setInvalid(false);
        typeField.setInvalid(false);

        UI ui = UI.getCurrent();
        setBusy(true);
        ui.setPollInterval(400);
        CompletableFuture.supplyAsync(() -> {
            try {
                return aiUseCase.generatePetCares(request);
            } catch (DomainException ex) {
                throw new RuntimeException(ex);
            }
        }).whenComplete((result, error) -> ui.access(() -> {
            try {
                if (error != null) {
                    Throwable cause = error.getCause() != null ? error.getCause() : error;
                    showError("Gagal menghasilkan konten AI: " + cause.getMessage());
                    return;
                }
                showDrafts(result);
                showSuccess("AI berhasil menghasilkan " + result.size() + " rencana perawatan");
            } finally {
                setBusy(false);
                ui.setPollInterval(-1);
            }
        }));
    }

    /** Menampilkan hasil AI di pratinjau (semua terpilih secara default). */
    void showDrafts(List<AiGeneratedPetCare> items) {
        drafts.clear();
        for (AiGeneratedPetCare item : items) {
            drafts.add(new Draft(item));
        }
        previewGrid.setItems(drafts);
        previewCard.setVisible(!drafts.isEmpty());
        saveButton.setEnabled(!drafts.isEmpty());
        viewCaresButton.setVisible(false);
    }

    private void saveSelected() {
        List<AiGeneratedPetCare> selected = new ArrayList<>();
        for (Draft draft : drafts) {
            if (draft.selected) {
                AiGeneratedPetCare item = draft.item;
                selected.add(new AiGeneratedPetCare(item.petName(), item.petType(), item.title(),
                        item.description(), draft.dueDate, draft.recurrence));
            }
        }
        if (selected.isEmpty()) {
            showError("Pilih minimal satu rencana perawatan");
            return;
        }
        try {
            Pet pet = petBox.getValue();
            aiUseCase.saveGeneratedPetCares(requireUser().getId(), pet == null ? null : pet.getId(), selected);
            showSuccess("Berhasil menambahkan " + selected.size() + " perawatan dari AI");
            drafts.clear();
            previewGrid.setItems(drafts);
            saveButton.setEnabled(false);
            viewCaresButton.setVisible(true);
        } catch (ValidationException ex) {
            showError("Validasi gagal: " + ex.getMessage());
        }
    }

    private void setBusy(boolean busy) {
        loadingBar.setVisible(busy);
        generateButton.setEnabled(!busy);
        generateButton.setText(busy ? "Memproses..." : "Proses AI");
        nameField.setReadOnly(busy);
        typeField.setReadOnly(busy);
        ageField.setReadOnly(busy);
        focusArea.setReadOnly(busy);
    }

    private User requireUser() {
        return AuthSession.currentUser().orElseThrow(() -> new IllegalStateException("Pengguna belum login"));
    }

    private void showSuccess(String message) {
        Notification.show(message, 3000, Notification.Position.BOTTOM_START)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void showError(String message) {
        Notification.show(message, 4000, Notification.Position.BOTTOM_START)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
    }

    /** Baris pratinjau yang bisa disesuaikan pengguna sebelum disimpan. */
    private static final class Draft {
        private boolean selected = true;
        private final AiGeneratedPetCare item;
        private LocalDateTime dueDate;
        private Recurrence recurrence;

        private Draft(AiGeneratedPetCare item) {
            this.item = item;
            this.dueDate = item.dueDate();
            this.recurrence = item.recurrence();
        }
    }
}
