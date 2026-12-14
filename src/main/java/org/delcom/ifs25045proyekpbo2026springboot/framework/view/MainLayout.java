package org.delcom.ifs25045proyekpbo2026springboot.framework.view;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.ComponentUtil;
import com.vaadin.flow.component.DetachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.contextmenu.ContextMenu;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.AfterNavigationObserver;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.shared.Registration;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCare;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.ReminderSummary;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.User;
import org.delcom.ifs25045proyekpbo2026springboot.domain.repository.IUserRepository;
import org.delcom.ifs25045proyekpbo2026springboot.framework.auth.AuthSession;
import org.delcom.ifs25045proyekpbo2026springboot.usecase.PetCareUseCase;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Layout utama untuk halaman yang memerlukan login.
 */
public class MainLayout extends AppLayout implements BeforeEnterObserver, AfterNavigationObserver {

    private static final DateTimeFormatter REMINDER_TIME_FORMAT = DateTimeFormatter.ofPattern("dd/MM HH:mm");
    private static final int MAX_REMINDER_ITEMS = 8;

    private final IUserRepository userRepository;
    private final PetCareUseCase petCareUseCase;
    private final Div bell = new Div();
    private final Span bellCount = new Span("0");
    private ContextMenu bellMenu;
    private Registration reminderRegistration;
    private final List<NavEntry> navEntries = new ArrayList<>();
    private final Image headerAvatarImage = new Image();
    private final Span headerAvatarInitial = new Span();
    private final Div headerAvatar = new Div();

    private record NavEntry(RouterLink link, String pathPrefix) {
    }

    public MainLayout(IUserRepository userRepository, PetCareUseCase petCareUseCase) {
        this.userRepository = userRepository;
        this.petCareUseCase = petCareUseCase;
        setPrimarySection(Section.DRAWER);
        AuthSession.currentUser(userRepository);
        createHeader();
        createDrawer();
    }

    private void createHeader() {
        HorizontalLayout brandTitle = appBrandTitle("1.2rem", "28px");

        configureHeaderAvatar();
        refreshHeaderAvatar(AuthSession.currentUser().orElse(null));

        configureBell();

        HorizontalLayout header = new HorizontalLayout(new DrawerToggle(), brandTitle, bell, headerAvatar);
        header.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        header.expand(brandTitle);
        header.setWidthFull();
        header.setPadding(true);
        header.getStyle()
                .set("background", "#FAF7EE")
                .set("border-bottom", "1.5px solid #DFD7C5");
        addToNavbar(header);
    }

    private HorizontalLayout appBrandTitle(String fontSize, String iconSize) {
        Div logo = new Div(CozyArt.paw(25, "#FBF4DF"));
        logo.addClassName("pc-brand-logo");
        logo.setWidth(iconSize);
        logo.setHeight(iconSize);
        logo.getStyle()
                .set("display", "flex")
                .set("align-items", "center")
                .set("justify-content", "center")
                .set("box-sizing", "border-box")
                .set("padding", "2px")
                .set("border-radius", "10px")
                .set("background", "#5B745F")
                .set("box-shadow", "0 2px 0 #3F5846")
                .set("flex-shrink", "0");

        Span title = new Span("Pet Care");
        title.getStyle()
                .set("font-size", fontSize)
                .set("font-family", "var(--pc-head)")
                .set("font-weight", "700")
                .set("margin", "0")
                .set("color", "#2F4836")
                .set("line-height", "1.2");

        HorizontalLayout brand = new HorizontalLayout(logo, title);
        brand.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        brand.setSpacing(false);
        brand.setPadding(false);
        brand.getStyle().set("gap", "0.65rem");
        return brand;
    }

    private void configureHeaderAvatar() {
        headerAvatarImage.setWidth("40px");
        headerAvatarImage.setHeight("40px");
        headerAvatarImage.getStyle()
                .set("border-radius", "50%")
                .set("object-fit", "cover")
                .set("display", "block");

        headerAvatarInitial.getStyle()
                .set("width", "40px")
                .set("height", "40px")
                .set("border-radius", "50%")
                .set("display", "inline-flex")
                .set("align-items", "center")
                .set("justify-content", "center")
                .set("background", "#F6E7B4")
                .set("color", "#6B5318")
                .set("font-weight", "800")
                .set("font-size", "0.95rem");

        headerAvatar.removeAll();
        headerAvatar.add(headerAvatarInitial);
        headerAvatar.getStyle()
                .set("cursor", "pointer")
                .set("border", "2px solid #A8BF92")
                .set("border-radius", "50%")
                .set("overflow", "hidden")
                .set("width", "40px")
                .set("height", "40px")
                .set("flex-shrink", "0");
        headerAvatar.getElement().setAttribute("title", "Menu akun");

        ContextMenu accountMenu = new ContextMenu(headerAvatar);
        accountMenu.setOpenOnClick(true);

        AuthSession.currentUser().ifPresent(user -> {
            var identityItem = accountMenu.addItem(accountIdentity(user));
            identityItem.setEnabled(false);
            identityItem.getStyle().set("cursor", "default");
            var profileItem = accountMenu.addItem(menuItemContent(VaadinIcon.USER, "Profil", "#7A6F55", "#3D3522"), event ->
                    UI.getCurrent().navigate(ProfileView.class));
            profileItem.getStyle().set("cursor", "pointer");
            var logoutItem = accountMenu.addItem(menuItemContent(VaadinIcon.SIGN_OUT, "Keluar", "#B5532F", "#B5532F"), event -> {
                AuthSession.logout();
                // Full reload agar UI tidak blank setelah keluar dari MainLayout.
                UI.getCurrent().getPage().setLocation("login");
            });
            logoutItem.getStyle().set("cursor", "pointer");
        });
    }

    private void configureBell() {
        bell.addClassName("pc-bell");
        bell.getElement().setAttribute("title", "Pengingat jadwal");
        bell.getElement().setAttribute("role", "button");
        bell.getElement().setAttribute("aria-label", "Pengingat jadwal perawatan");
        bellCount.addClassName("pc-bell-count");
        bell.add(CozyArt.bell(20, "currentColor"), bellCount);

        bellMenu = new ContextMenu(bell);
        bellMenu.setOpenOnClick(true);
        refreshReminders();
    }

    /** Memuat ulang angka lencana dan daftar singkat jadwal terlambat / jatuh tempo hari ini. */
    private void refreshReminders() {
        bellMenu.removeAll();
        ReminderSummary summary = AuthSession.currentUser()
                .map(user -> petCareUseCase.getReminderSummaryForUser(user.getId()))
                .orElse(ReminderSummary.empty());

        int total = summary.total();
        bellCount.setText(total > 99 ? "99+" : String.valueOf(total));
        bellCount.setVisible(total > 0);

        if (total == 0) {
            var empty = bellMenu.addItem(reminderLine("Tidak ada pengingat", "Semua jadwal aman terkendali."));
            empty.setEnabled(false);
            return;
        }

        int shown = 0;
        for (PetCare petCare : summary.overdue()) {
            if (shown++ >= MAX_REMINDER_ITEMS) {
                break;
            }
            addReminderItem(petCare, "Terlambat");
        }
        for (PetCare petCare : summary.dueToday()) {
            if (shown++ >= MAX_REMINDER_ITEMS) {
                break;
            }
            addReminderItem(petCare, "Hari ini");
        }
        if (total > MAX_REMINDER_ITEMS) {
            var more = bellMenu.addItem(reminderLine("Lihat semua jadwal", "Ada " + (total - MAX_REMINDER_ITEMS) + " pengingat lainnya"),
                    event -> UI.getCurrent().navigate(PetCareView.class));
            more.getStyle().set("cursor", "pointer");
        }
    }

    private void addReminderItem(PetCare petCare, String statusLabel) {
        String pet = petCare.getPetName().isBlank() ? "" : petCare.getPetName() + ", ";
        String meta = statusLabel + ", " + pet + petCare.getDueDate().format(REMINDER_TIME_FORMAT);
        var item = bellMenu.addItem(reminderLine(petCare.getTitle(), meta),
                event -> UI.getCurrent().navigate(PetCareView.class));
        item.getStyle().set("cursor", "pointer");
    }

    private Div reminderLine(String title, String meta) {
        Span titleSpan = new Span(title);
        titleSpan.addClassName("pc-reminder-title");
        Span metaSpan = new Span(meta);
        metaSpan.addClassName("pc-reminder-meta");
        Div line = new Div(titleSpan, metaSpan);
        line.addClassName("pc-reminder-item");
        return line;
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        reminderRegistration = ComponentUtil.addListener(
                attachEvent.getUI(), RemindersChangedEvent.class, event -> refreshReminders());
    }

    @Override
    protected void onDetach(DetachEvent detachEvent) {
        if (reminderRegistration != null) {
            reminderRegistration.remove();
            reminderRegistration = null;
        }
        super.onDetach(detachEvent);
    }

    private VerticalLayout accountIdentity(User user) {
        Span username = new Span(user.getUsername());
        username.getStyle()
                .set("display", "block")
                .set("font-weight", "700")
                .set("font-size", "0.95rem")
                .set("color", "#2F4836")
                .set("margin", "0");

        Span role = new Span(user.getRole().name());
        role.getStyle()
                .set("display", "block")
                .set("margin-top", "0.15rem")
                .set("font-size", "0.75rem")
                .set("font-weight", "600")
                .set("letter-spacing", "0.02em")
                .set("color", "#4C7C59");

        VerticalLayout identity = new VerticalLayout(username, role);
        identity.setPadding(false);
        identity.setSpacing(false);
        identity.setMargin(false);
        identity.getStyle()
                .set("gap", "0")
                .set("padding", "0.15rem 0")
                .set("min-width", "8rem");
        return identity;
    }

    private HorizontalLayout menuItemContent(VaadinIcon iconType, String label, String iconColor, String textColor) {
        Icon icon = iconType.create();
        icon.setSize("1rem");
        icon.getStyle()
                .set("color", iconColor)
                .set("flex-shrink", "0")
                .set("margin", "0");

        Span text = new Span(label);
        text.getStyle()
                .set("color", textColor)
                .set("font-weight", "600")
                .set("margin", "0");

        HorizontalLayout content = new HorizontalLayout(icon, text);
        content.setAlignItems(FlexComponent.Alignment.CENTER);
        content.setJustifyContentMode(FlexComponent.JustifyContentMode.START);
        content.setSpacing(false);
        content.setPadding(false);
        content.setMargin(false);
        content.setWidth(null);
        content.getStyle()
                .set("gap", "0.5rem")
                .set("margin", "0")
                .set("padding", "0")
                .set("justify-content", "flex-start")
                .set("display", "inline-flex");
        return content;
    }

    private void refreshHeaderAvatar(User user) {
        if (user == null) {
            headerAvatarInitial.setText("?");
            headerAvatar.removeAll();
            headerAvatar.add(headerAvatarInitial);
            return;
        }

        String initial = user.getFullName() == null || user.getFullName().isBlank()
                ? user.getUsername().substring(0, 1).toUpperCase()
                : user.getFullName().substring(0, 1).toUpperCase();
        headerAvatarInitial.setText(initial);

        headerAvatar.removeAll();
        if (user.getPhotoPath() != null && !user.getPhotoPath().isBlank()) {
            headerAvatarImage.setSrc("/uploads/" + user.getPhotoPath() + "?t=" + System.currentTimeMillis());
            headerAvatarImage.setAlt(user.getFullName());
            headerAvatar.add(headerAvatarImage);
        } else {
            headerAvatar.add(headerAvatarInitial);
        }
    }

    private void createDrawer() {
        VerticalLayout drawer = new VerticalLayout();
        drawer.setSizeFull();
        drawer.setPadding(false);
        drawer.setSpacing(false);
        drawer.addClassName("pc-drawer");

        Div signboard = new Div(CozyArt.signboardIcon(), new Span("Pet Care"), CozyArt.leaf(18, "#BFD6A8"));
        signboard.addClassName("pc-signboard");

        VerticalLayout menu = new VerticalLayout();
        menu.setPadding(true);
        menu.setSpacing(false);
        menu.getStyle().set("gap", "0.4rem").set("padding-top", "0.75rem");

        menu.add(navItem("Perawatan Saya", PetCareView.class, "", CozyArt.paw(25, "currentColor")));
        menu.add(navItem("Asisten AI", AiAssistantView.class, "ai-assistant", vaadinIcon(VaadinIcon.MAGIC)));
        menu.add(navItem("Hewan Peliharaan Saya", PetsView.class, "pets", vaadinIcon(VaadinIcon.HEART)));
        menu.add(navItem("Profil", ProfileView.class, "profile", CozyArt.leaf(25, "currentColor")));

        AuthSession.currentUser()
                .filter(User::isAdmin)
                .ifPresent(user -> menu.add(navItem("Daftar Pengguna", UsersView.class, "users", usersIcon())));

        Div tip = new Div();
        tip.addClassName("pc-tip");
        Span tipTitle = new Span("✨ Tips Hari Ini");
        tipTitle.addClassName("pc-tip-title");
        Span tipText = new Span(CozyArt.randomTip());
        tipText.addClassName("pc-tip-text");
        tip.add(tipTitle, tipText);

        drawer.add(signboard, menu, tip);
        drawer.expand(menu);
        addToDrawer(drawer);
    }

    private Icon usersIcon() {
        return vaadinIcon(VaadinIcon.USERS);
    }

    private Icon vaadinIcon(VaadinIcon type) {
        Icon icon = type.create();
        icon.getStyle().set("color", "currentColor");
        return icon;
    }

    private RouterLink navItem(
            String label,
            Class<? extends Component> view,
            String pathPrefix,
            Component icon
    ) {
        int iconSize = 25;
        if (icon instanceof Icon vaadinIcon) {
            iconSize = 20;
            vaadinIcon.setSize(iconSize + "px");
        }
        icon.getElement().getStyle()
                .set("width", iconSize + "px")
                .set("height", iconSize + "px")
                .set("flex-shrink", "0");

        Span text = new Span(label);
        text.getStyle()
                .set("font-size", "0.95rem")
                .set("font-weight", "700")
                .set("color", "inherit");

        Div content = new Div(icon, text);
        content.addClassName("pc-nav-row");

        RouterLink link = new RouterLink();
        link.setRoute(view);
        link.add(content);
        link.addClassName("pc-nav-link");
        link.getElement().setAttribute("data-active", "false");

        navEntries.add(new NavEntry(link, pathPrefix));
        return link;
    }

    private void highlightActive(String path) {
        String normalized = path == null ? "" : path;
        if (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }

        for (NavEntry entry : navEntries) {
            boolean active;
            if (entry.pathPrefix().isEmpty()) {
                active = normalized.isEmpty();
            } else {
                active = normalized.equals(entry.pathPrefix())
                        || normalized.startsWith(entry.pathPrefix() + "/");
            }
            // Highlight Daftar Pengguna juga saat melihat perawatan user lain.
            if ("users".equals(entry.pathPrefix()) && normalized.startsWith("user-pet-cares")) {
                active = true;
            }

            // Gaya kapsul aktif/hover diatur di styles.css (.pc-nav-link[data-active]).
            entry.link().getElement().setAttribute("data-active", active ? "true" : "false");
        }
    }

    @Override
    public void afterNavigation(AfterNavigationEvent event) {
        highlightActive(event.getLocation().getPath());
        refreshReminders();
        refreshHeaderAvatar(AuthSession.currentUser(userRepository).orElse(null));
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (AuthSession.currentUser(userRepository).isEmpty()) {
            event.forwardTo(LoginView.class);
        }
    }
}
