package org.delcom.ifs25045proyekpbo2026springboot.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import org.delcom.ifs25045proyekpbo2026springboot.adapter.presenter.PetCarePresenter;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCare;

/**
 * Badge status jatuh tempo: merah lembut (terlambat), kuning hangat (hari ini),
 * hijau lembut (terjadwal/selesai), atau "-" jika tanpa jatuh tempo.
 */
final class DueBadge {

    private DueBadge() {
    }

    static Component create(PetCare petCare, PetCarePresenter presenter) {
        if (petCare.getDueDate() == null) {
            return new Span("-");
        }

        String tone;
        if (petCare.isFinished()) {
            tone = "pc-badge-scheduled";
        } else if (petCare.isOverdue()) {
            tone = "pc-badge-overdue";
        } else if (petCare.isDueToday()) {
            tone = "pc-badge-today";
        } else {
            tone = "pc-badge-scheduled";
        }

        Span badge = new Span(presenter.formatDueStatus(petCare));
        badge.addClassNames("pc-badge", tone);

        Span date = new Span(presenter.formatDueDate(petCare));
        date.getStyle().set("font-size", "0.82rem");

        Div box = new Div(badge, date);
        if (petCare.getRecurrence().isRepeating()) {
            Span repeat = new Span("Ulang " + presenter.formatRecurrence(petCare).toLowerCase());
            repeat.addClassName("pc-due-repeat");
            box.add(repeat);
        }
        box.addClassName("pc-due");
        return box;
    }
}
