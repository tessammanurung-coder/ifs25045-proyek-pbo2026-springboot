package org.delcom.ifs25045proyekpbo2026springboot.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.server.streams.UploadHandler;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25045proyekpbo2026springboot.adapter.storage.FileStorage;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Pet;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCare;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetMedicalCard;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetOverview;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetSpecies;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetWeightLog;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.User;
import org.delcom.ifs25045proyekpbo2026springboot.domain.exception.DomainException;
import org.delcom.ifs25045proyekpbo2026springboot.framework.auth.AuthSession;
import org.delcom.ifs25045proyekpbo2026springboot.usecase.PetUseCase;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Halaman "Hewan Peliharaan Saya": kartu profil hewan, skor kesehatan, catatan berat badan, dan kartu medis darurat.
 */
@Route(value = "pets", layout = MainLayout.class)
@PageTitle("Hewan Peliharaan Saya")
public class PetsView extends VerticalLayout {

    private static final Locale ID = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final PetUseCase petUseCase;
    private final FileStorage fileStorage;
    private final Div petGrid = new Div();

    public PetsView(PetUseCase petUseCase, FileStorage fileStorage) {
        this.petUseCase = petUseCase;
        this.fileStorage = fileStorage;

        setSizeFull();
        setPadding(false);
        setSpacing(true);
        getStyle()
                .set("background", "transparent")
                .set("padding", "0.75rem")
                .set("overflow-y", "auto")
                .set("box-sizing", "border-box");

        H1 title = new H1("Hewan Peliharaan Saya");
        Span hello = new Span("Profil, berat badan, dan kesehatan hewan peliharaanmu dalam satu tempat.");
        hello.addClassName("pc-banner-hello");
        Div bannerText = new Div(title, hello);
        bannerText.addClassName("pc-banner-text");
        Div banner = CozyArt.petCareBanner(bannerText);
        banner.setWidthFull();

        Button addButton = new Button("Tambah Hewan Peliharaan", VaadinIcon.PLUS.create(), event -> openPetDialog(null));
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.getStyle().set("cursor", "pointer");
        HorizontalLayout toolbar = new HorizontalLayout(addButton);
        toolbar.setWidthFull();
        toolbar.setJustifyContentMode(JustifyContentMode.END);

        petGrid.addClassName("pc-pet-grid");
        petGrid.setWidthFull();

        add(banner, toolbar, petGrid);
        refresh();
    }

    // ------------------------------------------------------------------ daftar kartu

    private void refresh() {
        petGrid.removeAll();
        List<PetOverview> overviews = petUseCase.getOverviewsByUser(requireUser().getId());
        if (overviews.isEmpty()) {
            petGrid.add(buildEmptyState());
            return;
        }
        for (PetOverview overview : overviews) {
            petGrid.add(buildCard(overview));
        }
    }

    private Component buildEmptyState() {
        Span title = new Span("Belum ada hewan peliharaan");
        title.addClassName("pc-empty-title");
        Span hint = new Span("Daftarkan hewan peliharaanmu untuk mulai mencatat berat badan dan skor kesehatannya.");
        Button cta = new Button("Daftarkan Hewan Peliharaan Pertama", VaadinIcon.HEART.create(), event -> openPetDialog(null));
        cta.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Div empty = new Div(CozyArt.sleepingPet(), title, hint, cta);
        empty.addClassNames("pc-card", "pc-empty");
        empty.getStyle().set("grid-column", "1 / -1");
        return empty;
    }

    private Component buildCard(PetOverview overview) {
        Pet pet = overview.pet();

        Div avatar = new Div();
        avatar.addClassName("pc-pet-avatar");
        if (pet.getPhotoPath() != null && !pet.getPhotoPath().isBlank()) {
            Image image = new Image("/uploads/" + pet.getPhotoPath(), pet.getName());
            image.getStyle().set("width", "100%").set("height", "100%").set("object-fit", "cover");
            avatar.add(image);
        } else {
            avatar.add(new Span(pet.getName().isBlank() ? "?" : pet.getName().substring(0, 1).toUpperCase(ID)));
        }

        H3 name = new H3(pet.getName());
        name.getStyle().set("margin", "0");
        Span breed = new Span(pet.getSpecies().label() + (pet.getBreed().isBlank() ? "" : ", " + pet.getBreed()));
        breed.getStyle().set("color", "#7A6F55").set("font-weight", "700");
        Span age = new Span(pet.getAgeLabel());
        age.getStyle().set("font-size", "0.85rem").set("color", "#7A6F55");
        Div identity = new Div(name, breed, age);
        identity.getStyle().set("display", "flex").set("flex-direction", "column").set("gap", "0.1rem");

        Div header = new Div(avatar, identity);
        header.getStyle().set("display", "flex").set("align-items", "center").set("gap", "0.9rem");

        Span score = new Span(overview.healthScore() + "/100 " + overview.healthStatus());
        score.addClassNames("pc-badge", healthClass(overview.healthScore()));
        score.getElement().setAttribute("title", "Skor Kesehatan");
        Span advice = new Span(overview.careAdvice());
        advice.getStyle().set("font-size", "0.82rem").set("color", "#7A6F55");

        Div weight = new Div(new Span(weightText(overview)));
        weight.getStyle().set("font-weight", "700");

        Span allergy = new Span(pet.getAllergies().isBlank()
                ? "Tidak ada catatan alergi"
                : "Alergi/pantangan: " + pet.getAllergies());
        allergy.getStyle().set("font-size", "0.85rem")
                .set("color", pet.getAllergies().isBlank() ? "#7A6F55" : "#8A2F17");

        Button weightButton = new Button("Catat Berat Badan", VaadinIcon.SCALE.create(), event -> openWeightDialog(pet));
        weightButton.addClassName("pc-pet-weight-button");
        Button medicalButton = new Button("Kartu Medis Darurat", VaadinIcon.MEDAL.create(), event -> openMedicalDialog(pet));
        medicalButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button editButton = new Button("Ubah", VaadinIcon.EDIT.create(), event -> openPetDialog(pet));
        editButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
        Button deleteButton = new Button("Hapus", VaadinIcon.TRASH.create(), event -> openDeleteDialog(pet));
        deleteButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR);
        for (Button button : List.of(weightButton, medicalButton, editButton, deleteButton)) {
            button.getStyle().set("cursor", "pointer");
        }

        Div actions = new Div(weightButton, medicalButton);
        actions.getStyle().set("display", "flex").set("flex-wrap", "wrap").set("gap", "0.5rem");
        Div minor = new Div(editButton, deleteButton);
        minor.getStyle().set("display", "flex").set("justify-content", "flex-end").set("gap", "0.25rem");

        Div card = new Div(header, new Div(score), advice, weight, allergy, actions, minor);
        card.addClassNames("pc-card", "pc-pet-card");
        card.getStyle().set("display", "flex").set("flex-direction", "column").set("gap", "0.65rem");
        return card;
    }

    private static String healthClass(int score) {
        if (score >= 70) {
            return "pc-badge-done";
        }
        if (score >= 50) {
            return "pc-badge-today";
        }
        return "pc-badge-overdue";
    }

    private static String weightText(PetOverview overview) {
        PetWeightLog latest = overview.latestWeight();
        if (latest == null) {
            return "Berat badan belum dicatat";
        }
        String text = "Berat terakhir: " + formatKg(latest.getWeightKg()) + " (" + latest.getRecordedAt().format(DATE_FORMAT) + ")";
        if (overview.trend() != null && overview.trend() != org.delcom.ifs25045proyekpbo2026springboot.domain.entity.WeightTrend.UNKNOWN) {
            text += "  " + overview.trend().symbol() + " " + overview.trend().label();
        }
        return text;
    }

    private static String formatKg(Double kg) {
        return String.format(ID, "%.1f kg", kg);
    }

    // ------------------------------------------------------------------ dialog tambah/ubah

    private void openPetDialog(Pet existing) {
        TextField nameField = new TextField("Nama Hewan");
        nameField.setWidthFull();
        ComboBox<PetSpecies> speciesBox = new ComboBox<>("Jenis Hewan");
        speciesBox.setItems(PetSpecies.values());
        speciesBox.setItemLabelGenerator(PetSpecies::label);
        speciesBox.setAllowCustomValue(false);
        speciesBox.setWidthFull();
        TextField breedField = new TextField("Ras / Breed");
        breedField.setPlaceholder("Contoh: Persia");
        breedField.setWidthFull();
        DatePicker birthPicker = new DatePicker("Tanggal Lahir");
        birthPicker.setLocale(ID);
        birthPicker.setMax(LocalDate.now());
        birthPicker.setWidthFull();
        TextArea allergyArea = new TextArea("Catatan Alergi / Pantangan");
        allergyArea.setWidthFull();
        TextField vetField = new TextField("Kontak Dokter / Klinik Hewan");
        vetField.setPlaceholder("Nama klinik dan nomor telepon");
        vetField.setWidthFull();

        if (existing != null) {
            nameField.setValue(existing.getName());
            speciesBox.setValue(existing.getSpecies());
            breedField.setValue(existing.getBreed());
            birthPicker.setValue(existing.getBirthDate());
            allergyArea.setValue(existing.getAllergies());
            vetField.setValue(existing.getEmergencyVetContact());
        } else {
            speciesBox.setValue(PetSpecies.CAT);
        }

        AtomicReference<String> pendingName = new AtomicReference<>();
        AtomicReference<byte[]> pendingData = new AtomicReference<>();
        Upload upload = new Upload(UploadHandler.inMemory((metadata, data) -> {
            pendingName.set(metadata.fileName());
            pendingData.set(data);
        }));
        upload.setAcceptedMimeTypes("image/png", "image/jpeg", "image/webp");
        upload.setAcceptedFileExtensions(".png", ".jpg", ".jpeg", ".webp");
        upload.setMaxFiles(1);
        Span uploadHint = new Span(existing == null ? "Foto hewan peliharaan (opsional)" : "Ganti foto hewan peliharaan (opsional)");

        Dialog dialog = new Dialog();
        ProgressBar loadingBar = new ProgressBar();
        loadingBar.setVisible(false);

        Button saveButton = new Button("Simpan", VaadinIcon.CHECK.create());
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        saveButton.addClickListener(event -> {
            loadingBar.setVisible(true);
            saveButton.setEnabled(false);
            try {
                User user = requireUser();
                String photoPath = null;
                if (pendingName.get() != null && !pendingName.get().isBlank() && pendingData.get() != null) {
                    photoPath = fileStorage.store("anabul", pendingName.get(), new ByteArrayInputStream(pendingData.get()));
                }
                if (existing == null) {
                    Pet created = petUseCase.addPet(user.getId(), nameField.getValue(), speciesBox.getValue(),
                            breedField.getValue(), birthPicker.getValue(), allergyArea.getValue(), vetField.getValue());
                    if (photoPath != null) {
                        petUseCase.updatePetForUser(user.getId(), created.getId(), created.getName(), created.getSpecies(),
                                created.getBreed(), created.getBirthDate(), created.getAllergies(),
                                created.getEmergencyVetContact(), photoPath, false);
                    }
                    showSuccess("Hewan peliharaan " + created.getName() + " berhasil ditambahkan");
                } else {
                    petUseCase.updatePetForUser(user.getId(), existing.getId(), nameField.getValue(),
                            speciesBox.getValue(), breedField.getValue(), birthPicker.getValue(),
                            allergyArea.getValue(), vetField.getValue(), photoPath, false);
                    showSuccess("Profil hewan peliharaan berhasil diubah");
                }
                dialog.close();
                refresh();
            } catch (DomainException | IOException ex) {
                loadingBar.setVisible(false);
                saveButton.setEnabled(true);
                showError(ex.getMessage());
            } catch (IllegalStateException ex) {
                loadingBar.setVisible(false);
                saveButton.setEnabled(true);
                showError("Gagal menyimpan data hewan peliharaan: " + ex.getMessage());
            }
        });
        Button cancelButton = new Button("Batal", VaadinIcon.CLOSE.create(), event -> dialog.close());

        VerticalLayout body = new VerticalLayout(nameField, speciesBox, breedField, birthPicker, allergyArea,
                vetField, uploadHint, upload);
        body.setPadding(false);
        body.setSpacing(true);
        CozyDialogs.build(dialog, existing == null ? "Menambah Hewan Peliharaan" : "Mengubah Hewan Peliharaan",
                CozyDialogs.Tone.PRIMARY, loadingBar, body, cancelButton, saveButton);
        dialog.open();
    }

    // ------------------------------------------------------------------ dialog hapus

    private void openDeleteDialog(Pet pet) {
        Paragraph message = new Paragraph("Yakin ingin menghapus profil " + pet.getName()
                + "? Riwayat berat badan ikut terhapus, sedangkan jadwal perawatannya tetap tersimpan.");
        message.getStyle().set("margin", "0");
        Dialog dialog = new Dialog();
        ProgressBar loadingBar = new ProgressBar();
        loadingBar.setVisible(false);
        Button confirm = new Button("Hapus Hewan Peliharaan", VaadinIcon.TRASH.create());
        confirm.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        confirm.addClickListener(event -> {
            try {
                petUseCase.removePetForUser(requireUser().getId(), pet.getId());
                showSuccess("Profil hewan peliharaan dihapus");
            } catch (DomainException ex) {
                showError(ex.getMessage());
            }
            dialog.close();
            refresh();
        });
        Button cancel = new Button("Batal", VaadinIcon.CLOSE.create(), event -> dialog.close());
        CozyDialogs.build(dialog, "Menghapus Hewan Peliharaan", CozyDialogs.Tone.DANGER, loadingBar, message, cancel, confirm);
        dialog.open();
    }

    // ------------------------------------------------------------------ dialog berat badan

    private void openWeightDialog(Pet pet) {
        NumberField weightField = new NumberField("Berat Badan (kg)");
        weightField.setStep(0.1);
        weightField.setMin(0);
        weightField.setStepButtonsVisible(true);
        weightField.setWidthFull();
        DatePicker datePicker = new DatePicker("Tanggal Penimbangan");
        datePicker.setLocale(ID);
        datePicker.setMax(LocalDate.now());
        datePicker.setValue(LocalDate.now());
        datePicker.setWidthFull();
        TextField notesField = new TextField("Catatan (opsional)");
        notesField.setWidthFull();

        Grid<PetWeightLog> history = new Grid<>();
        history.addColumn(log -> log.getRecordedAt().format(DATE_FORMAT)).setHeader("Tanggal").setAutoWidth(true);
        history.addColumn(log -> formatKg(log.getWeightKg())).setHeader("Berat").setAutoWidth(true);
        history.addColumn(PetWeightLog::getNotes).setHeader("Catatan").setFlexGrow(1);
        history.addComponentColumn(log -> {
            Button delete = new Button(VaadinIcon.TRASH.create());
            delete.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR);
            delete.getElement().setAttribute("aria-label", "Hapus catatan berat badan");
            delete.addClickListener(event -> {
                try {
                    petUseCase.removeWeightLogForUser(requireUser().getId(), pet.getId(), log.getId());
                    reloadHistory(history, pet);
                    refresh();
                } catch (DomainException ex) {
                    showError(ex.getMessage());
                }
            });
            return delete;
        }).setHeader("").setAutoWidth(true).setFlexGrow(0);
        history.setHeight("220px");
        history.setWidthFull();
        GridStyles.apply(history);
        reloadHistory(history, pet);

        Dialog dialog = new Dialog();
        ProgressBar loadingBar = new ProgressBar();
        loadingBar.setVisible(false);

        Button saveButton = new Button("Simpan Berat", VaadinIcon.CHECK.create());
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        saveButton.addClickListener(event -> {
            try {
                petUseCase.addWeightLog(requireUser().getId(), pet.getId(), weightField.getValue(),
                        datePicker.getValue(), notesField.getValue());
                showSuccess("Berat badan " + pet.getName() + " tersimpan");
                weightField.clear();
                notesField.clear();
                reloadHistory(history, pet);
                refresh();
            } catch (DomainException ex) {
                showError(ex.getMessage());
            }
        });
        Button closeButton = new Button("Tutup", VaadinIcon.CLOSE.create(), event -> dialog.close());

        Span historyTitle = new Span("Riwayat Berat Badan");
        historyTitle.getStyle().set("font-weight", "800").set("color", "#2F4836");
        VerticalLayout body = new VerticalLayout(weightField, datePicker, notesField, historyTitle, history);
        body.setPadding(false);
        body.setSpacing(true);
        CozyDialogs.build(dialog, "Catat Berat Badan " + pet.getName(), CozyDialogs.Tone.PRIMARY, loadingBar,
                body, closeButton, saveButton);
        dialog.open();
    }

    private void reloadHistory(Grid<PetWeightLog> history, Pet pet) {
        try {
            history.setItems(petUseCase.getWeightLogs(requireUser().getId(), pet.getId()));
        } catch (DomainException ex) {
            showError(ex.getMessage());
        }
    }

    // ------------------------------------------------------------------ kartu medis

    private void openMedicalDialog(Pet pet) {
        PetMedicalCard card;
        try {
            card = petUseCase.getMedicalCardForUser(requireUser().getId(), pet.getId());
        } catch (DomainException ex) {
            showError(ex.getMessage());
            return;
        }

        Div sheet = new Div();
        sheet.addClassName("pc-medical");
        Span heading = new Span("KARTU MEDIS DARURAT");
        heading.addClassName("pc-medical-heading");
        sheet.add(heading);
        sheet.add(row("Nama", pet.getName()));
        sheet.add(row("Jenis", pet.getSpecies().label() + (pet.getBreed().isBlank() ? "" : ", " + pet.getBreed())));
        sheet.add(row("Umur", card.ageLabel()));
        sheet.add(row("Berat terakhir", card.latestWeight() == null
                ? "Belum dicatat"
                : formatKg(card.latestWeight().getWeightKg()) + " (" + card.latestWeight().getRecordedAt().format(DATE_FORMAT) + ")"));

        Div allergy = row("Alergi / Pantangan", pet.getAllergies().isBlank() ? "Tidak ada catatan" : pet.getAllergies());
        if (!pet.getAllergies().isBlank()) {
            allergy.addClassName("pc-medical-alert");
        }
        sheet.add(allergy);
        sheet.add(row("Kontak Dokter Hewan", pet.getEmergencyVetContact().isBlank()
                ? "Belum diisi" : pet.getEmergencyVetContact()));

        Span historyTitle = new Span("Riwayat Perawatan dan Vaksinasi Selesai");
        historyTitle.addClassName("pc-medical-section");
        sheet.add(historyTitle);
        if (card.finishedCares().isEmpty()) {
            sheet.add(new Span("Belum ada perawatan yang tercatat selesai."));
        } else {
            for (PetCare care : card.finishedCares()) {
                String date = care.getFinishedAt() == null ? "-" : care.getFinishedAt().toLocalDate().format(DATE_FORMAT);
                Div item = new Div(new Span(care.getTitle()), new Span(date));
                item.addClassName("pc-medical-history");
                sheet.add(item);
            }
        }

        Dialog dialog = new Dialog();
        ProgressBar loadingBar = new ProgressBar();
        loadingBar.setVisible(false);
        Button close = new Button("Tutup", VaadinIcon.CLOSE.create(), event -> dialog.close());
        CozyDialogs.build(dialog, "Kartu Medis " + pet.getName(), CozyDialogs.Tone.PRIMARY, loadingBar, sheet, close);
        dialog.open();
    }

    private static Div row(String label, String value) {
        Span labelSpan = new Span(label);
        labelSpan.addClassName("pc-medical-label");
        Span valueSpan = new Span(value);
        valueSpan.addClassName("pc-medical-value");
        Div row = new Div(labelSpan, valueSpan);
        row.addClassName("pc-medical-row");
        return row;
    }

    // ------------------------------------------------------------------ util

    private User requireUser() {
        return AuthSession.currentUser().orElseThrow();
    }

    private void showSuccess(String message) {
        Notification.show(message, 3000, Notification.Position.BOTTOM_START)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void showError(String message) {
        Notification.show(message, 4000, Notification.Position.BOTTOM_START)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}
