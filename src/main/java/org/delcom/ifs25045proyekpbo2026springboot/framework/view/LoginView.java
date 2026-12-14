package org.delcom.ifs25045proyekpbo2026springboot.framework.view;

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.User;
import org.delcom.ifs25045proyekpbo2026springboot.domain.exception.ValidationException;
import org.delcom.ifs25045proyekpbo2026springboot.domain.repository.IUserRepository;
import org.delcom.ifs25045proyekpbo2026springboot.framework.auth.AuthSession;
import org.delcom.ifs25045proyekpbo2026springboot.usecase.AuthUseCase;

@Route("login")
@PageTitle("Login")
public class LoginView extends VerticalLayout {

    public LoginView(AuthUseCase authUseCase, IUserRepository userRepository) {
        if (AuthSession.currentUser(userRepository).isPresent()) {
            UI.getCurrent().navigate(PetCareView.class);
            return;
        }

        setWidth("100vw");
        setMinHeight("100vh");
        setPadding(false);
        setSpacing(false);
        setJustifyContentMode(JustifyContentMode.CENTER);
        setAlignItems(Alignment.CENTER);
        addClassName("pc-auth");
        add(CozyArt.authScene());

        TextField username = new TextField("Username");
        PasswordField password = new PasswordField("Password");
        setInnerInputId(username, "login-username");
        setInnerInputId(password, "login-password");
        username.setWidthFull();
        password.setWidthFull();
        // Agar nilai sudah sampai server sebelum Enter memicu submit.
        username.setValueChangeMode(ValueChangeMode.EAGER);
        password.setValueChangeMode(ValueChangeMode.EAGER);

        ProgressBar loadingBar = new ProgressBar();
        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.setWidthFull();

        Button loginButton = new Button("Masuk");
        loginButton.setId("login-submit");

        Runnable submit = () -> {
            loadingBar.setVisible(true);
            loginButton.setEnabled(false);
            try {
                User user = authUseCase.login(username.getValue(), password.getValue());
                AuthSession.login(user);
                UI.getCurrent().navigate(PetCareView.class);
            } catch (ValidationException ex) {
                loadingBar.setVisible(false);
                loginButton.setEnabled(true);
                Notification n = Notification.show(ex.getMessage(), 4000, Notification.Position.BOTTOM_START);
                n.addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        };

        loginButton.addClickListener(event -> submit.run());
        loginButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        loginButton.setWidthFull();
        loginButton.getStyle().set("margin-top", "0.85rem");
        loginButton.getStyle().set("cursor", "pointer");
        username.addKeyUpListener(Key.ENTER, event -> submit.run());
        password.addKeyUpListener(Key.ENTER, event -> submit.run());

        H1 title = new H1("Selamat Datang Kembali!");

        Paragraph subtitle = new Paragraph("Masuk untuk merawat sahabat berbulumu");
        subtitle.addClassName("pc-auth-sub");

        RouterLink registerLink = new RouterLink("Belum punya akun? Daftar", RegisterView.class);
        registerLink.getStyle()
                .set("align-self", "flex-end")
                .set("text-align", "right")
                .set("cursor", "pointer");

        Div badge = new Div(CozyArt.paw(14, "currentColor"), new Span("Pet Care Sanctuary"));
        badge.addClassName("pc-badge-sanctuary");
        Div head = new Div(CozyArt.cat(76), badge, title);
        head.addClassName("pc-auth-head");

        VerticalLayout form = new VerticalLayout(
                head,
                subtitle,
                username,
                password,
                loadingBar,
                loginButton,
                registerLink);
        form.setPadding(false);
        form.setSpacing(false);
        form.setWidthFull();
        form.getStyle().set("gap", "0.45rem");
        username.getStyle().set("margin", "0");
        password.getStyle().set("margin", "0");

        Div card = new Div(form);
        card.addClassName("pc-auth-card");

        add(card);
    }

    private void setInnerInputId(com.vaadin.flow.component.Component component, String id) {
        Runnable apply = () -> component.getElement().executeJs(
                "const applyId = () => {" +
                "  const input = this.inputElement || this.querySelector('input');" +
                "  if (input) {" +
                "    input.id = $0;" +
                "    const label = this.querySelector('label');" +
                "    if (label) label.setAttribute('for', $0);" +
                "    return true;" +
                "  }" +
                "  return false;" +
                "};" +
                "if (!applyId()) {" +
                "  if (this.updateComplete) { this.updateComplete.then(applyId); }" +
                "  const obs = new MutationObserver(() => { if (applyId()) obs.disconnect(); });" +
                "  obs.observe(this, { childList: true, subtree: true });" +
                "}", id);

        apply.run();
        component.addAttachListener(event -> apply.run());
    }
}
