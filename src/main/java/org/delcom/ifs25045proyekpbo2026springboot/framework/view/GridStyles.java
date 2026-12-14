package org.delcom.ifs25045proyekpbo2026springboot.framework.view;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;

/**
 * Styling grid agar lebih mudah dibaca (header krem hangat + stripe lembut).
 */
final class GridStyles {

    private GridStyles() {
    }

    static void apply(Grid<?> grid) {
        grid.addClassName("app-grid");
        grid.addThemeVariants(
                GridVariant.LUMO_ROW_STRIPES,
                GridVariant.LUMO_WRAP_CELL_CONTENT
        );
        grid.getStyle()
                .set("border-radius", "16px")
                .set("overflow", "hidden");
    }
}
