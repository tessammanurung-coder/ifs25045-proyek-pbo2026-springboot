package org.delcom.ifs25045proyekpbo2026springboot.framework.view;

import com.vaadin.flow.component.ComponentEvent;
import com.vaadin.flow.component.UI;

/**
 * Dipicu saat data perawatan berubah agar lonceng pengingat di {@link MainLayout} ikut diperbarui.
 */
public class RemindersChangedEvent extends ComponentEvent<UI> {

    public RemindersChangedEvent(UI source) {
        super(source, false);
    }
}
