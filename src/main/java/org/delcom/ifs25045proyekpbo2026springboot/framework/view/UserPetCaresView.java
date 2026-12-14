package org.delcom.ifs25045proyekpbo2026springboot.framework.view;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25045proyekpbo2026springboot.adapter.presenter.PetCarePresenter;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCare;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.User;
import org.delcom.ifs25045proyekpbo2026springboot.domain.exception.EntityNotFoundException;
import org.delcom.ifs25045proyekpbo2026springboot.framework.auth.AuthSession;
import org.delcom.ifs25045proyekpbo2026springboot.usecase.PetCareUseCase;
import org.delcom.ifs25045proyekpbo2026springboot.usecase.UserUseCase;

@Route(value = "user-pet-cares", layout = MainLayout.class)
@PageTitle("Perawatan Hewan Pengguna")
public class UserPetCaresView extends VerticalLayout implements HasUrlParameter<Integer>, BeforeEnterObserver {

    private final UserUseCase userUseCase;
    private final PetCareUseCase petCareUseCase;
    private final PetCarePresenter presenter;
    private final Grid<PetCare> grid = new Grid<>(PetCare.class, false);
    private final H1 title = new H1("Perawatan Hewan Pengguna");
    private final Paragraph empty = new Paragraph("Belum ada data perawatan.");

    public UserPetCaresView(UserUseCase userUseCase, PetCareUseCase petCareUseCase, PetCarePresenter presenter) {
        this.userUseCase = userUseCase;
        this.petCareUseCase = petCareUseCase;
        this.presenter = presenter;

        setSizeFull();
        setPadding(true);
        setSpacing(false);
        getStyle().set("background", "transparent");

        title.getStyle().set("margin", "0");
        empty.getStyle().set("margin", "0").set("color", "#7A6F55");

        grid.addComponentColumn(petCare -> {
            if (petCare.getCoverPath() == null || petCare.getCoverPath().isBlank()) {
                return new Span("-");
            }
            return ImagePreviewDialog.clickableThumbnail(
                    "/uploads/" + petCare.getCoverPath(),
                    "Foto Hewan",
                    "48px"
            );
        }).setHeader("Foto").setAutoWidth(true);
        grid.addColumn(PetCare::getId).setHeader("ID").setAutoWidth(true);
        grid.addColumn(petCare -> displayOrDash(petCare.getPetName())).setHeader("Nama Hewan").setFlexGrow(1);
        grid.addColumn(petCare -> displayOrDash(petCare.getPetType())).setHeader("Jenis").setAutoWidth(true);
        grid.addColumn(PetCare::getTitle).setHeader("Judul").setFlexGrow(1);
        grid.addColumn(petCare -> {
            String description = petCare.getDescription();
            if (description == null || description.isBlank()) {
                return "-";
            }
            return description;
        }).setHeader("Deskripsi").setFlexGrow(1);
        grid.addComponentColumn(petCare -> DueBadge.create(petCare, presenter))
                .setHeader("Jatuh Tempo")
                .setKey("dueDate")
                .setAutoWidth(true)
                .setSortable(true)
                .setComparator(java.util.Comparator.comparing(
                        PetCare::getDueDate,
                        java.util.Comparator.nullsLast(java.util.Comparator.naturalOrder())));
        grid.addColumn(petCare -> petCare.isFinished() ? "Ya" : "Tidak").setHeader("Selesai").setAutoWidth(true);
        grid.addColumn(presenter::formatCreatedAt).setHeader("Dibuat").setAutoWidth(true);
        grid.setSizeFull();
        GridStyles.apply(grid);

        Div card = PageCard.wrap(title, empty, grid);
        add(card);
        expand(card);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User current = AuthSession.currentUser().orElse(null);
        if (current == null || !current.isAdmin()) {
            event.forwardTo(PetCareView.class);
        }
    }

    @Override
    public void setParameter(com.vaadin.flow.router.BeforeEvent event, Integer userId) {
        User current = AuthSession.currentUser().orElse(null);
        if (current == null || !current.isAdmin()) {
            return;
        }
        try {
            User owner = userUseCase.getUser(userId);
            title.setText("Perawatan hewan milik " + owner.getFullName() + " (@" + owner.getUsername() + ")");
            var petCares = petCareUseCase.getPetCaresByUser(userId);
            grid.setItems(petCares);
            empty.setVisible(petCares.isEmpty());
            grid.setVisible(!petCares.isEmpty());
        } catch (EntityNotFoundException ex) {
            event.forwardTo(UsersView.class);
        }
    }

    private static String displayOrDash(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }
}
