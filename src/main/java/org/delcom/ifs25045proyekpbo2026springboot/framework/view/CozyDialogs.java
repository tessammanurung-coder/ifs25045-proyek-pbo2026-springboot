package org.delcom.ifs25045proyekpbo2026springboot.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.progressbar.ProgressBar;

/**
 * Cangkang dialog bergaya Cozy: header dan footer tombol tetap diam, hanya isi form yang bisa di-scroll,
 * sehingga tombol Simpan selalu terlihat di layar kecil.
 */
final class CozyDialogs {

    enum Tone {
        PRIMARY,
        DANGER
    }

    private CozyDialogs() {
    }

    static void build(
            Dialog dialog,
            String title,
            Tone tone,
            ProgressBar loadingBar,
            Component bodyContent,
            Button... footerButtons
    ) {
        dialog.setWidth("540px");
        dialog.setMaxWidth("94vw");
        dialog.setMaxHeight("90vh");
        dialog.setResizable(false);
        dialog.addClassName("petcare-form-dialog");

        String headerBackground = tone == Tone.DANGER ? "#B5532F" : "#2F4836";

        Span headerTitle = new Span(title);
        headerTitle.getStyle()
                .set("margin", "0")
                .set("color", "#F7F3E8")
                .set("font-family", "var(--pc-head)")
                .set("font-size", "1.15rem")
                .set("font-weight", "700")
                .set("line-height", "1.4");

        Div header = new Div(headerTitle);
        header.getStyle()
                .set("background", headerBackground)
                .set("padding", "1rem 1.5rem")
                .set("box-sizing", "border-box")
                .set("width", "100%")
                .set("flex-shrink", "0");

        loadingBar.setIndeterminate(true);
        loadingBar.getStyle().set("margin", "0").set("height", "4px").set("flex-shrink", "0");

        Scroller scroller = new Scroller(bodyContent);
        scroller.setScrollDirection(Scroller.ScrollDirection.VERTICAL);
        scroller.addClassName("pc-dialog-scroller");
        scroller.getStyle()
                .set("background", "#FAF7EE")
                .set("padding", "1.25rem 1.5rem")
                .set("box-sizing", "border-box")
                .set("width", "100%")
                .set("flex", "1 1 auto")
                .set("min-height", "0")
                .set("max-height", "calc(88vh - 135px)");

        Div footer = new Div();
        footer.addClassName("pc-dialog-footer");
        footer.getStyle()
                .set("display", "flex")
                .set("justify-content", "flex-end")
                .set("align-items", "center")
                .set("gap", "0.75rem")
                .set("background", "#F3EDE0")
                .set("border-top", "1.5px solid #DFD7C5")
                .set("padding", "0.85rem 1.5rem 1.1rem")
                .set("box-sizing", "border-box")
                .set("width", "100%")
                .set("flex-shrink", "0");
        for (Button button : footerButtons) {
            button.getStyle().set("cursor", "pointer");
        }
        footer.add(footerButtons);

        Div shell = new Div(header, loadingBar, scroller, footer);
        shell.getStyle()
                .set("display", "flex")
                .set("flex-direction", "column")
                .set("width", "100%")
                .set("max-height", "90vh")
                .set("overflow", "hidden")
                .set("border-radius", "20px")
                .set("background", "#FAF7EE");

        dialog.removeAll();
        dialog.add(shell);
        removeOverlayPadding(dialog);
    }

    private static void removeOverlayPadding(Dialog dialog) {
        dialog.addOpenedChangeListener(event -> {
            if (event.isOpened()) {
                dialog.getElement().executeJs("""
                        const overlay = this.$.overlay;
                        if (!overlay || !overlay.shadowRoot) {
                          return;
                        }
                        const content = overlay.shadowRoot.querySelector('[part="content"]');
                        if (content) {
                          content.style.padding = '0';
                          content.style.overflow = 'visible';
                          content.style.maxHeight = 'none';
                        }
                        const overlayPart = overlay.shadowRoot.querySelector('[part="overlay"]');
                        if (overlayPart) {
                          overlayPart.style.padding = '0';
                          overlayPart.style.overflow = 'hidden';
                        }
                        """);
            }
        });
    }
}
