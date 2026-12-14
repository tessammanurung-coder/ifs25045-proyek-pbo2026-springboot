package org.delcom.ifs25045proyekpbo2026springboot.framework.view;

import com.vaadin.flow.component.page.LoadingIndicatorConfiguration;
import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.springframework.stereotype.Component;

/**
 * Konfigurasi indikator loading global untuk tindakan yang memerlukan waktu tunggu.
 */
@Component
public class LoadingIndicatorInitListener implements VaadinServiceInitListener {

    @Override
    public void serviceInit(ServiceInitEvent event) {
        // Diperbaiki di HTML awal agar sudah ada sebelum view selesai dirender.
        event.addIndexHtmlRequestListener(response -> {
            var document = response.getDocument();
            document.title("Pet Care");
            document.head().appendElement("meta")
                    .attr("name", "description")
                    .attr("content", "Pet Care: kelola hewan peliharaan dan jadwal perawatannya.");
            // Landmark <main> untuk seluruh halaman; id "outlet" tetap dipakai Vaadin.
            var outlet = document.getElementById("outlet");
            if (outlet != null) {
                outlet.tagName("main");
            }
            // Font dimuat tanpa menahan render pertama.
            document.head().appendElement("link")
                    .attr("rel", "stylesheet")
                    .attr("href", "https://fonts.googleapis.com/css2?family=Fraunces:opsz,wght@9..144,500;9..144,700&family=Nunito:wght@400;600;700;800&display=swap")
                    .attr("media", "print")
                    .attr("onload", "this.media='all'");
        });

        event.getSource().addUIInitListener(uiEvent -> {
            LoadingIndicatorConfiguration conf = uiEvent.getUI().getLoadingIndicatorConfiguration();
            conf.setApplyDefaultTheme(true);
            conf.setFirstDelay(150);
            conf.setSecondDelay(600);
            conf.setThirdDelay(1500);
        });
    }
}

