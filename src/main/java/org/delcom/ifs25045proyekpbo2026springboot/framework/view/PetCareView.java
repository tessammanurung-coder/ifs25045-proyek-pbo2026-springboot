package org.delcom.ifs25045proyekpbo2026springboot.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.ComponentUtil;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.streams.UploadHandler;
import org.delcom.ifs25045proyekpbo2026springboot.adapter.presenter.PetCareCsvExporter;
import org.delcom.ifs25045proyekpbo2026springboot.adapter.presenter.PetCarePresenter;
import org.delcom.ifs25045proyekpbo2026springboot.adapter.storage.FileStorage;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.AiGeneratedPetCare;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.SortOption;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Pet;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCare;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCareStatusFilter;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Recurrence;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.ReminderSummary;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.User;
import org.delcom.ifs25045proyekpbo2026springboot.domain.exception.DomainException;
import org.delcom.ifs25045proyekpbo2026springboot.domain.exception.EntityNotFoundException;
import org.delcom.ifs25045proyekpbo2026springboot.domain.exception.ValidationException;
import org.delcom.ifs25045proyekpbo2026springboot.framework.auth.AuthSession;
import org.delcom.ifs25045proyekpbo2026springboot.usecase.PetCareAiUseCase;
import org.delcom.ifs25045proyekpbo2026springboot.usecase.PetCareUseCase;
import org.delcom.ifs25045proyekpbo2026springboot.usecase.PetUseCase;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Tampilan web Vaadin perawatan hewan peliharaan milik pengguna yang sedang login.
 */
@Route(value = "", layout = MainLayout.class)
@PageTitle("Perawatan Hewan")
public class PetCareView extends VerticalLayout {

    private final PetCareUseCase petCareUseCase;
    private final PetCarePresenter presenter;
    private final FileStorage fileStorage;
    private final PetUseCase petUseCase;
    private final ComboBox<Pet> petFilter = new ComboBox<>();
    private boolean refreshing;
    private final PetCareCsvExporter csvExporter;
    private static final DateTimeFormatter PREVIEW_DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter BANNER_DATE_FORMAT =
            DateTimeFormatter.ofPattern("EEEE, d MMM yyyy", Locale.forLanguageTag("id-ID"));

    private final Grid<PetCare> grid = new Grid<>(PetCare.class, false);
    private final TextField searchField = new TextField();
    private final Select<PetCareStatusFilter> statusFilter = new Select<>();
    private final Select<SortOption> sortSelect = new Select<>();
    private final Paragraph statusLabel = new Paragraph();
    private final Span emptyState = new Span("- Data perawatan belum tersedia!");
    private final Span emptyTitle = new Span();
    private final Span emptyHint = new Span();
    private final Button emptyAddButton = new Button("Tambah Jadwal Perawatan", VaadinIcon.PLUS.create(), event -> openAddDialog());
    private final Anchor downloadAnchor = new Anchor();
    private final Div reminderBanner = new Div();
    private final Span reminderText = new Span();
    private List<PetCare> currentResults = new ArrayList<>();
    private final Span totalCount = new Span("0");
    private final Span finishedCount = new Span("0");
    private final Span unfinishedCount = new Span("0");

    public PetCareView(PetCareUseCase petCareUseCase, PetCarePresenter presenter, FileStorage fileStorage, PetUseCase petUseCase) {
        this.petCareUseCase = petCareUseCase;
        this.presenter = presenter;
        this.fileStorage = fileStorage;
        this.petUseCase = petUseCase;
        this.csvExporter = new PetCareCsvExporter(presenter);

        setSizeFull();
        setPadding(false);
        setSpacing(false);
        getStyle()
                .set("background", "transparent")
                .set("padding", "0.75rem")
                .set("overflow-y", "auto")
                .set("min-height", "0")
                .set("box-sizing", "border-box");

        H1 title = new H1("Perawatan Hewan Saya");
        Span greeting = new Span(greetingText());
        greeting.addClassName("pc-banner-hello");
        Div bannerText = new Div(title, greeting);
        bannerText.addClassName("pc-banner-text");
        Span bannerDate = new Span(LocalDate.now().format(BANNER_DATE_FORMAT));
        bannerDate.addClassName("pc-banner-date");
        Span bannerStatus = new Span("🌿 Hari yang cerah untuk merawat hewanmu");
        bannerStatus.addClassName("pc-banner-status");
        Div bannerMeta = new Div(bannerDate, bannerStatus);
        bannerMeta.addClassName("pc-banner-meta");
        Div banner = CozyArt.petCareBanner(new Div(bannerText, bannerMeta));

        statusLabel.getStyle()
                .set("margin", "0")
                .set("font-size", "0.875rem")
                .set("font-weight", "600")
                .set("color", "#7A6F55");

        configureGrid();
        configureToolbar();

        Div card = PageCard.wrap(false, banner, buildReminderBanner(), buildSummaryCards(), buildToolbar(), statusLabel, grid);
        add(card);

        // Anchor tersembunyi yang diklik lewat JS saat tombol "Ekspor CSV" ditekan.
        downloadAnchor.getElement().setAttribute("download", "");
        downloadAnchor.getElement().setAttribute("href", "#");
        downloadAnchor.getStyle().set("display", "none");
        add(downloadAnchor);
        refreshAll();
    }

    private User requireUser() {
        return AuthSession.currentUser().orElseThrow();
    }

    private HorizontalLayout buildSummaryCards() {
        HorizontalLayout summary = new HorizontalLayout(
                createSummaryCard("Jumlah Perawatan", totalCount, "pc-stat-honey", "paw", "#C99A2E"),
                createSummaryCard("Sudah Selesai", finishedCount, "pc-stat-mint", "leaf", "#4C7C59"),
                createSummaryCard("Belum Selesai", unfinishedCount, "pc-stat-peach", "bowl", "#C8704A")
        );
        summary.setWidthFull();
        summary.setSpacing(true);
        summary.addClassName("pc-care-summary");
        summary.getStyle().set("align-items", "stretch");
        return summary;
    }

    private Div createSummaryCard(
            String label,
            Span value,
            String toneClass,
            String iconKind,
            String iconColor
    ) {
        Span caption = new Span(label);
        caption.addClassName("pc-stat-label");
        value.addClassName("pc-stat-value");

        // Urutan anak penting: [0] label, [1] nilai, [2] ikon dekoratif.
        Div card = new Div(caption, value, CozyArt.statIcon(iconKind, iconColor));
        card.addClassNames("pc-stat", toneClass);
        return card;
    }

    private String greetingText() {
        String name = AuthSession.currentUser()
                .map(user -> user.getFullName() == null || user.getFullName().isBlank()
                        ? user.getUsername() : user.getFullName())
                .orElse("Sahabat");
        return "Halo, " + name + "! Yuk rawat sahabat berbulumu hari ini.";
    }

    private Div buildReminderBanner() {
        reminderText.addClassName("pc-reminder-text");
        Button viewButton = new Button("Lihat jadwal", event -> showReminderSchedules());
        viewButton.addThemeVariants(ButtonVariant.LUMO_SMALL);
        viewButton.getStyle().set("cursor", "pointer");
        reminderBanner.add(CozyArt.bell(20, "currentColor"), reminderText, viewButton);
        reminderBanner.addClassName("pc-reminder");
        reminderBanner.setVisible(false);
        return reminderBanner;
    }

    private void updateReminderBanner() {
        ReminderSummary summary = petCareUseCase.getReminderSummaryForUser(requireUser().getId());
        reminderBanner.setVisible(summary.hasReminders());
        if (summary.overdueCount() > 0) {
            reminderBanner.addClassName("has-overdue");
        } else {
            reminderBanner.removeClassName("has-overdue");
        }
        reminderText.setText(reminderMessage(summary));
    }

    static String reminderMessage(ReminderSummary summary) {
        if (summary.overdueCount() > 0 && summary.dueTodayCount() > 0) {
            return "Ada " + summary.overdueCount() + " jadwal terlambat dan "
                    + summary.dueTodayCount() + " jadwal jatuh tempo hari ini.";
        }
        if (summary.overdueCount() > 0) {
            return "Ada " + summary.overdueCount() + " jadwal perawatan yang terlambat.";
        }
        if (summary.dueTodayCount() > 0) {
            return "Ada " + summary.dueTodayCount() + " jadwal perawatan jatuh tempo hari ini.";
        }
        return "";
    }

    private void showReminderSchedules() {
        ReminderSummary summary = petCareUseCase.getReminderSummaryForUser(requireUser().getId());
        statusFilter.setValue(summary.overdueCount() > 0 ? PetCareStatusFilter.OVERDUE : PetCareStatusFilter.DUE_TODAY);
        sortSelect.setValue(SortOption.DUE_DATE_ASC);
        applyFilters();
    }

    /** CSV (tanpa BOM) dari daftar yang sedang tampil sesuai pencarian/filter/urutan aktif. */
    String buildCsv() {
        return csvExporter.toCsv(currentResults);
    }

    private void exportCsv() {
        if (currentResults.isEmpty()) {
            showError("Tidak ada data perawatan untuk diekspor");
            return;
        }
        byte[] data = csvExporter.toBytes(currentResults);
        StreamResource resource = new StreamResource(
                "perawatan-hewan-" + LocalDate.now() + ".csv", () -> new ByteArrayInputStream(data));
        resource.setContentType("text/csv;charset=UTF-8");
        downloadAnchor.setHref(resource);
        downloadAnchor.getElement().callJsFunction("click");
    }

    private void updateSummary(List<PetCare> petCares) {
        long finished = petCares.stream().filter(PetCare::isFinished).count();
        totalCount.setText(String.valueOf(petCares.size()));
        finishedCount.setText(String.valueOf(finished));
        unfinishedCount.setText(String.valueOf(petCares.size() - finished));
    }

    private void configureGrid() {
        grid.addComponentColumn(this::createCoverPreview)
                .setHeader("Foto")
                .setKey("cover")
                .setWidth("4.5rem")
                .setFlexGrow(0)
                .setSortable(false);

        grid.addComponentColumn(this::createPetSummary)
                .setHeader("Hewan Peliharaan")
                .setKey("petName")
                .setWidth("9rem")
                .setFlexGrow(0)
                .setSortable(true)
                .setComparator(Comparator.comparing(PetCare::getPetName, String.CASE_INSENSITIVE_ORDER));

        grid.addColumn(PetCare::getTitle)
                .setHeader("Judul")
                .setKey("title")
                .setWidth("10rem")
                .setFlexGrow(1)
                .setSortable(true)
                .setComparator(Comparator.comparing(PetCare::getTitle, String.CASE_INSENSITIVE_ORDER));

        grid.addColumn(petCare -> {
                    String description = petCare.getDescription();
                    if (description == null || description.isBlank()) {
                        return "-";
                    }
                    return description.length() > 64 ? description.substring(0, 64) + "..." : description;
                })
                .setHeader("Deskripsi")
                .setKey("description")
                .setWidth("14rem")
                .setFlexGrow(2)
                .setSortable(false);

        grid.addComponentColumn(petCare -> DueBadge.create(petCare, presenter))
                .setHeader("Jatuh Tempo")
                .setKey("dueDate")
                .setWidth("8.5rem")
                .setFlexGrow(0)
                .setSortable(true)
                .setComparator(Comparator.comparing(
                        PetCare::getDueDate,
                        Comparator.nullsLast(Comparator.naturalOrder())
                ));

        grid.addComponentColumn(this::createFinishedCheckbox)
                .setHeader("Selesai")
                .setKey("selesai")
                .setWidth("5rem")
                .setFlexGrow(0)
                .setSortable(true)
                .setComparator(Comparator.comparing(PetCare::isFinished));

        grid.addComponentColumn(this::createActionButtons)
                .setHeader("Tindakan")
                .setKey("tindakan")
                .setWidth("8rem")
                .setFlexGrow(0)
                .setSortable(false);

        grid.setEmptyStateComponent(buildEmptyState());
        grid.addItemDoubleClickListener(event -> openEditDialog(event.getItem()));
        grid.setWidthFull();
        grid.setHeight("60vh");
        GridStyles.apply(grid);
    }

    private Component buildEmptyState() {
        // emptyState tetap menjadi sumber teks (dipakai statusLabel), tapi tidak ditampilkan mentah.
        emptyState.setVisible(false);
        emptyTitle.addClassName("pc-empty-title");
        emptyHint.getStyle().set("max-width", "22rem");

        emptyAddButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        emptyAddButton.getStyle().set("cursor", "pointer").set("margin-top", "0.4rem");

        Div wrapper = new Div(CozyArt.sleepingPet(), emptyTitle, emptyHint, emptyAddButton, emptyState);
        wrapper.addClassName("pc-empty");
        syncEmptyDisplay();
        return wrapper;
    }

    private void setEmptyMessage(String text) {
        emptyState.setText(text);
        syncEmptyDisplay();
    }

    private void syncEmptyDisplay() {
        boolean noData = emptyState.getText().contains("belum tersedia");
        emptyTitle.setText(noData ? "Belum ada jadwal perawatan" : "Perawatan tidak ditemukan");
        emptyHint.setText(noData
                ? "Hewan peliharaanmu sedang menunggu jadwal perawatan. Tambahkan jadwal pertama supaya tidak ada yang terlewat."
                : "Coba kata kunci atau filter lain, ya.");
        emptyAddButton.setVisible(noData);
    }

    private Component createCoverPreview(PetCare petCare) {
        if (petCare.getCoverPath() == null || petCare.getCoverPath().isBlank()) {
            return new Span("-");
        }
        return ImagePreviewDialog.clickableThumbnail(
                "/uploads/" + petCare.getCoverPath(),
                "Foto Hewan",
                "48px"
        );
    }

    private Component createPetSummary(PetCare petCare) {
        Span name = new Span(displayOrDash(petCare.getPetName()));
        name.addClassName("pc-care-pet-name");
        Span type = new Span(displayOrDash(petCare.getPetType()));
        type.addClassName("pc-care-pet-type");
        Div summary = new Div(name, type);
        summary.addClassName("pc-care-pet");
        return summary;
    }

    private Checkbox createFinishedCheckbox(PetCare petCare) {
        Checkbox checkbox = new Checkbox();
        checkbox.setValue(petCare.isFinished());
        checkbox.addValueChangeListener(event -> toggleFinished(petCare, event.getValue()));
        return checkbox;
    }

    private HorizontalLayout createActionButtons(PetCare petCare) {
        Button editButton = new Button("Ubah", VaadinIcon.EDIT.create(), event -> openEditDialog(petCare));
        editButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
        editButton.getStyle().set("cursor", "pointer");

        Button deleteButton = new Button("Hapus", VaadinIcon.TRASH.create(), event -> openDeleteDialog(petCare));
        deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY_INLINE);
        deleteButton.getStyle().set("cursor", "pointer");
        return new HorizontalLayout(editButton, deleteButton);
    }

    private void configureToolbar() {
        searchField.setPlaceholder("Cari judul / nama hewan...");
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setWidthFull();
        searchField.addKeyPressListener(Key.ENTER, event -> applyFilters());
        searchField.addValueChangeListener(event -> {
            if (event.isFromClient() && (event.getValue() == null || event.getValue().isBlank())) {
                applyFilters();
            }
        });

        petFilter.setPlaceholder("Semua Hewan Peliharaan");
        petFilter.setItemLabelGenerator(Pet::getName);
        petFilter.setClearButtonVisible(true);
        petFilter.setWidth("12rem");
        petFilter.setAriaLabel("Filter hewan peliharaan");
        petFilter.addValueChangeListener(event -> {
            if (!refreshing) {
                applyFilters();
            }
        });

        statusFilter.setItems(PetCareStatusFilter.values());
        statusFilter.setItemLabelGenerator(PetCareStatusFilter::label);
        statusFilter.setValue(PetCareStatusFilter.ALL);
        statusFilter.setWidth("13rem");
        statusFilter.setAriaLabel("Filter status");
        statusFilter.addValueChangeListener(event -> {
            if (event.isFromClient()) {
                applyFilters();
            }
        });

        sortSelect.setItems(SortOption.values());
        sortSelect.setItemLabelGenerator(SortOption::label);
        sortSelect.setValue(SortOption.NEWEST_FIRST);
        sortSelect.setWidth("13rem");
        sortSelect.setAriaLabel("Urutan");
        sortSelect.addValueChangeListener(event -> {
            if (event.isFromClient()) {
                applyFilters();
            }
        });
    }

    private Div buildToolbar() {
        Button addButton = new Button("Tambah", VaadinIcon.PLUS.create(), event -> openAddDialog());
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.getStyle().set("cursor", "pointer");

        Button searchButton = new Button("Cari", VaadinIcon.SEARCH.create(), event -> applyFilters());
        searchButton.getStyle().set("cursor", "pointer");

        Button refreshButton = new Button("Muat Ulang", VaadinIcon.REFRESH.create(), event -> refreshAll());
        refreshButton.getStyle().set("cursor", "pointer");

        Button exportButton = new Button("Ekspor CSV", VaadinIcon.DOWNLOAD.create(), event -> exportCsv());
        exportButton.getStyle().set("cursor", "pointer");

        Button aiButton = new Button("Generate AI", VaadinIcon.MAGIC.create(),
                event -> UI.getCurrent().navigate(AiAssistantView.class));
        aiButton.addThemeVariants(ButtonVariant.LUMO_SUCCESS);
        aiButton.getStyle().set("cursor", "pointer");

        HorizontalLayout filters = new HorizontalLayout(searchField, petFilter, statusFilter, sortSelect, searchButton);
        filters.addClassName("pc-care-filters");
        filters.setWidthFull();
        filters.setAlignItems(Alignment.END);
        filters.setFlexGrow(1, searchField);

        HorizontalLayout actions = new HorizontalLayout(refreshButton, exportButton, aiButton, addButton);
        actions.addClassName("pc-care-actions");
        actions.setWidthFull();
        actions.setAlignItems(Alignment.CENTER);

        Div toolbar = new Div(filters, actions);
        toolbar.addClassName("pc-care-toolbar");
        return toolbar;
    }

    private void openAddDialog() {
        TextField petNameField = new TextField("Nama Hewan");
        TextField petTypeField = new TextField("Jenis Hewan");
        petTypeField.setPlaceholder("Contoh: Kucing Persia");
        TextField titleField = new TextField("Judul");
        TextArea descriptionField = new TextArea("Deskripsi");
        petNameField.setWidthFull();
        petTypeField.setWidthFull();
        titleField.setWidthFull();
        descriptionField.setWidthFull();

        DateTimePicker dueDatePicker = createDueDatePicker(null);
        ComboBox<Recurrence> recurrenceBox = createRecurrenceBox(Recurrence.NONE);
        ComboBox<Pet> petBox = createPetBox();
        autoFillFromPet(petBox, petNameField, petTypeField);

        AtomicReference<String> pendingCoverName = new AtomicReference<>();
        AtomicReference<byte[]> pendingCoverData = new AtomicReference<>();
        Upload upload = imageUpload(pendingCoverName, pendingCoverData);
        Span uploadHint = new Span("Foto hewan (opsional)");

        Dialog dialog = new Dialog();
        ProgressBar loadingBar = new ProgressBar();
        loadingBar.setVisible(false);

        Button saveButton = new Button("Simpan", VaadinIcon.CHECK.create());
        saveButton.addClickListener(event -> {
            loadingBar.setVisible(true);
            saveButton.setEnabled(false);
            try {
                User user = requireUser();
                PetCare created = petCareUseCase.addPetCare(
                        user.getId(),
                        idOf(petBox.getValue()),
                        petNameField.getValue(),
                        petTypeField.getValue(),
                        titleField.getValue(),
                        descriptionField.getValue(),
                        dueDatePicker.getValue(),
                        recurrenceBox.getValue());
                String filename = pendingCoverName.get();
                byte[] data = pendingCoverData.get();
                if (filename != null && !filename.isBlank() && data != null) {
                    String path = fileStorage.store("pets", filename, new ByteArrayInputStream(data));
                    petCareUseCase.updatePetCareForUser(
                            user.getId(), created.getId(), null, null, null, null, null, path, false);
                }
                showSuccess(presenter.showAddSuccess(created));
                dialog.close();
                refreshAll();
            } catch (ValidationException ex) {
                loadingBar.setVisible(false);
                saveButton.setEnabled(true);
                showError(presenter.showValidationError(ex.getMessage()));
            } catch (EntityNotFoundException | IOException ex) {
                loadingBar.setVisible(false);
                saveButton.setEnabled(true);
                showError(presenter.showValidationError(ex.getMessage()));
            }
        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelButton = new Button("Batal", VaadinIcon.CLOSE.create(), event -> dialog.close());
        VerticalLayout body = new VerticalLayout(petBox, petNameField, petTypeField, titleField, descriptionField,
                dueDatePicker, recurrenceBox, uploadHint, upload);
        body.setPadding(false);
        body.setSpacing(true);
        buildDialog(dialog, "Menambah Perawatan Hewan", CozyDialogs.Tone.PRIMARY, loadingBar, body, cancelButton, saveButton);
        dialog.open();
    }

    private void openEditDialog(PetCare petCare) {
        TextField petNameField = new TextField("Nama Hewan");
        petNameField.setValue(petCare.getPetName());
        TextField petTypeField = new TextField("Jenis Hewan");
        petTypeField.setPlaceholder("Contoh: Kucing Persia");
        petTypeField.setValue(petCare.getPetType());
        TextField titleField = new TextField("Judul");
        titleField.setValue(petCare.getTitle());
        TextArea descriptionField = new TextArea("Deskripsi");
        descriptionField.setValue(petCare.getDescription() == null ? "" : petCare.getDescription());
        petNameField.setWidthFull();
        petTypeField.setWidthFull();
        titleField.setWidthFull();
        descriptionField.setWidthFull();

        DateTimePicker dueDatePicker = createDueDatePicker(petCare.getDueDate());
        ComboBox<Recurrence> recurrenceBox = createRecurrenceBox(petCare.getRecurrence());
        ComboBox<Pet> petBox = createPetBox();
        if (petCare.getPetId() != null) {
            petUseCase.getPetsByUser(requireUser().getId()).stream()
                    .filter(pet -> pet.getId() == petCare.getPetId())
                    .findFirst()
                    .ifPresent(petBox::setValue);
        }
        autoFillFromPet(petBox, petNameField, petTypeField);

        AtomicReference<String> pendingCoverName = new AtomicReference<>();
        AtomicReference<byte[]> pendingCoverData = new AtomicReference<>();
        Upload upload = imageUpload(pendingCoverName, pendingCoverData);
        Span uploadHint = new Span("Ganti foto hewan (opsional)");

        Dialog dialog = new Dialog();
        ProgressBar loadingBar = new ProgressBar();
        loadingBar.setVisible(false);

        Button saveButton = new Button("Simpan", VaadinIcon.CHECK.create());
        saveButton.addClickListener(event -> {
            loadingBar.setVisible(true);
            saveButton.setEnabled(false);
            try {
                User user = requireUser();
                String coverPath = null;
                boolean clearCover = false;
                String filename = pendingCoverName.get();
                byte[] data = pendingCoverData.get();
                if (filename != null && !filename.isBlank() && data != null) {
                    coverPath = fileStorage.store("pets", filename, new ByteArrayInputStream(data));
                }
                petCareUseCase.updatePetCareForUser(
                        user.getId(),
                        petCare.getId(),
                        petNameField.getValue(),
                        petTypeField.getValue(),
                        titleField.getValue(),
                        descriptionField.getValue(),
                        null,
                        coverPath,
                        clearCover,
                        dueDatePicker.getValue(),
                        recurrenceBox.getValue(),
                        dueDatePicker.isEmpty(),
                        idOf(petBox.getValue()),
                        petBox.isEmpty()
                );
                showSuccess(presenter.showUpdateSuccess());
                dialog.close();
                refreshAll();
            } catch (EntityNotFoundException ex) {
                loadingBar.setVisible(false);
                saveButton.setEnabled(true);
                showError(presenter.showUpdateFailed(ex.getId()));
            } catch (ValidationException | IOException ex) {
                loadingBar.setVisible(false);
                saveButton.setEnabled(true);
                showError(presenter.showValidationError(ex.getMessage()));
            }
        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelButton = new Button("Batal", VaadinIcon.CLOSE.create(), event -> dialog.close());
        VerticalLayout body = new VerticalLayout(petBox, petNameField, petTypeField, titleField, descriptionField,
                dueDatePicker, recurrenceBox, uploadHint, upload);
        body.setPadding(false);
        body.setSpacing(true);
        buildDialog(dialog, "Mengubah Perawatan #" + petCare.getId(), CozyDialogs.Tone.PRIMARY, loadingBar, body, cancelButton, saveButton);
        dialog.open();
    }

    private DateTimePicker createDueDatePicker(java.time.LocalDateTime value) {
        DateTimePicker picker = new DateTimePicker("Tanggal Jatuh Tempo");
        picker.setLocale(Locale.forLanguageTag("id-ID"));
        picker.setWidthFull();
        picker.setValue(value);
        return picker;
    }

    private ComboBox<Recurrence> createRecurrenceBox(Recurrence value) {
        ComboBox<Recurrence> box = new ComboBox<>("Pengulangan");
        box.setItems(Recurrence.values());
        box.setItemLabelGenerator(Recurrence::label);
        box.setAllowCustomValue(false);
        box.setWidthFull();
        box.setValue(value == null ? Recurrence.NONE : value);
        return box;
    }

    private void openDeleteDialog(PetCare petCare) {
        Paragraph message = new Paragraph(
                "Yakin ingin menghapus perawatan \"" + petCare.getTitle() + "\" (ID " + petCare.getId() + ")?"
        );
        message.getStyle().set("margin", "0");

        Dialog dialog = new Dialog();
        ProgressBar loadingBar = new ProgressBar();
        loadingBar.setVisible(false);

        Button confirmButton = new Button("Hapus", VaadinIcon.TRASH.create());
        confirmButton.addClickListener(event -> {
            loadingBar.setVisible(true);
            confirmButton.setEnabled(false);
            deletePetCare(petCare);
            dialog.close();
        });
        confirmButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);

        Button cancelButton = new Button("Batal", VaadinIcon.CLOSE.create(), event -> dialog.close());
        buildDialog(dialog, "Menghapus Perawatan", CozyDialogs.Tone.DANGER, loadingBar, message, cancelButton, confirmButton);
        dialog.open();
    }

    private void buildDialog(
            Dialog dialog,
            String title,
            CozyDialogs.Tone tone,
            ProgressBar loadingBar,
            Component bodyContent,
            Button... footerButtons
    ) {
        CozyDialogs.build(dialog, title, tone, loadingBar, bodyContent, footerButtons);
    }

    private ComboBox<Pet> createPetBox() {
        ComboBox<Pet> box = new ComboBox<>("Pilih Hewan Peliharaan");
        box.setItems(petUseCase.getPetsByUser(requireUser().getId()));
        box.setItemLabelGenerator(Pet::getName);
        box.setPlaceholder("Opsional - isi otomatis dari profil");
        box.setClearButtonVisible(true);
        box.setWidthFull();
        return box;
    }

    private void autoFillFromPet(ComboBox<Pet> petBox, TextField petNameField, TextField petTypeField) {
        petBox.addValueChangeListener(event -> {
            Pet pet = event.getValue();
            if (pet != null) {
                petNameField.setValue(pet.getName());
                petTypeField.setValue(pet.getDisplayType());
            }
        });
    }

    private static Integer idOf(Pet pet) {
        return pet == null ? null : pet.getId();
    }

    private void toggleFinished(PetCare petCare, boolean finished) {
        try {
            Optional<PetCare> next = petCareUseCase.updatePetCareForUser(
                    requireUser().getId(), petCare.getId(), null, null, null, null, finished, null, false);
            String message = presenter.showUpdateSuccess();
            if (next != null && next.isPresent()) {
                message += " Jadwal berikutnya dibuat: " + presenter.formatDueDate(next.get()) + ".";
            }
            showSuccess(message);
            applyFilters();
        } catch (EntityNotFoundException ex) {
            showError(presenter.showUpdateFailed(ex.getId()));
            applyFilters();
        } catch (ValidationException ex) {
            showError(presenter.showValidationError(ex.getMessage()));
            applyFilters();
        }
    }

    private void deletePetCare(PetCare petCare) {
        try {
            petCareUseCase.removePetCareForUser(requireUser().getId(), petCare.getId());
            showSuccess(presenter.showRemoveSuccess());
            refreshAll();
        } catch (EntityNotFoundException ex) {
            showError(presenter.showRemoveFailed(ex.getId()));
        } catch (ValidationException ex) {
            showError(presenter.showValidationError(ex.getMessage()));
        }
    }

    private void applyFilters() {
        String keyword = searchField.getValue() == null ? "" : searchField.getValue().trim();
        PetCareStatusFilter status = statusFilter.getValue() == null ? PetCareStatusFilter.ALL : statusFilter.getValue();
        SortOption sort = sortSelect.getValue() == null ? SortOption.NEWEST_FIRST : sortSelect.getValue();

        Pet selectedPet = petFilter.getValue();
        List<PetCare> results = petCareUseCase.listPetCares(
                requireUser().getId(), keyword, status, sort, selectedPet == null ? null : selectedPet.getId());

        String title = "Daftar Perawatan";
        if (!keyword.isBlank()) {
            title = "Hasil: \"" + keyword + "\"";
        }
        if (status != PetCareStatusFilter.ALL) {
            title = title + " · " + status.label();
        }
        if (selectedPet != null) {
            title = title + " · " + selectedPet.getName();
        }
        title = title + " · " + sort.label();

        if (results.isEmpty()) {
            setEmptyMessage(keyword.isBlank() && status == PetCareStatusFilter.ALL && selectedPet == null
                    ? "- Data perawatan belum tersedia!"
                    : "- Perawatan tidak ditemukan!");
        } else {
            setEmptyMessage("- Data perawatan belum tersedia!");
        }
        refreshGrid(results, title);
    }

    private void refreshAll() {
        refreshing = true;
        try {
            searchField.clear();
            petFilter.setItems(petUseCase.getPetsByUser(requireUser().getId()));
            petFilter.clear();
            statusFilter.setValue(PetCareStatusFilter.ALL);
            sortSelect.setValue(SortOption.NEWEST_FIRST);
        } finally {
            refreshing = false;
        }
        setEmptyMessage("- Data perawatan belum tersedia!");
        applyFilters();
    }

    private void refreshGrid(List<PetCare> petCares, String title) {
        grid.setItems(petCares);
        currentResults = new ArrayList<>(petCares);
        updateSummary(petCareUseCase.getPetCaresByUser(requireUser().getId()));
        updateReminderBanner();
        UI ui = UI.getCurrent();
        if (ui != null) {
            ComponentUtil.fireEvent(ui, new RemindersChangedEvent(ui));
        }
        if (petCares.isEmpty()) {
            statusLabel.setText(title + " — " + emptyState.getText().replaceFirst("^- ", ""));
        } else {
            statusLabel.setText(title);
        }
    }

    private Upload imageUpload(AtomicReference<String> pendingName, AtomicReference<byte[]> pendingData) {
        Upload upload = new Upload(UploadHandler.inMemory((metadata, data) -> {
            pendingName.set(metadata.fileName());
            pendingData.set(data);
        }));
        upload.setAcceptedMimeTypes("image/png", "image/jpeg", "image/webp");
        upload.setAcceptedFileExtensions(".png", ".jpg", ".jpeg", ".webp");
        upload.setMaxFiles(1);
        return upload;
    }

    private static String displayOrDash(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    private void showSuccess(String message) {
        Notification notification = Notification.show(message, 3000, Notification.Position.BOTTOM_START);
        notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void showError(String message) {
        Notification notification = Notification.show(message, 4000, Notification.Position.BOTTOM_START);
        notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
    
}
