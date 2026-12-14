package org.delcom.ifs25045proyekpbo2026springboot.adapter.ai;

import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.AiGeneratedPetCare;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCareAiRequest;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCareScheduler;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Recurrence;
import org.delcom.ifs25045proyekpbo2026springboot.domain.exception.DomainException;
import org.delcom.ifs25045proyekpbo2026springboot.domain.exception.ValidationException;
import org.delcom.ifs25045proyekpbo2026springboot.domain.repository.IPetCareAiService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementasi in-memory IPetCareAiService untuk pengujian unit deterministik tanpa jaringan.
 */
public class InMemoryPetCareAiService implements IPetCareAiService {

    private final List<AiGeneratedPetCare> cannedResponses = new ArrayList<>();
    private boolean simulateFailure = false;

    public InMemoryPetCareAiService() {
    }

    public InMemoryPetCareAiService(List<AiGeneratedPetCare> defaultResponses) {
        if (defaultResponses != null) {
            this.cannedResponses.addAll(defaultResponses);
        }
    }

    public void setSimulateFailure(boolean simulateFailure) {
        this.simulateFailure = simulateFailure;
    }

    public void addCannedResponse(String petName, String petType, String title, String description) {
        this.cannedResponses.add(new AiGeneratedPetCare(petName, petType, title, description));
    }

    public void addCannedResponse(String petName, String petType, String title, String description,
                                  LocalDateTime dueDate, Recurrence recurrence) {
        this.cannedResponses.add(new AiGeneratedPetCare(petName, petType, title, description, dueDate, recurrence));
    }

    @Override
    public List<AiGeneratedPetCare> generatePetCares(String prompt) throws DomainException {
        if (prompt == null || prompt.trim().isEmpty()) {
            throw new ValidationException("Prompt instruksi tidak boleh kosong");
        }
        if (simulateFailure) {
            throw new DomainException("Simulasi kegagalan layanan AI");
        }
        if (!cannedResponses.isEmpty()) {
            return new ArrayList<>(cannedResponses);
        }
        String text = prompt.trim();
        return List.of(
                new AiGeneratedPetCare("Hewan AI", "Kucing", "Rencana AI 1: " + text,
                        "Deskripsi perawatan pertama yang di-generate dari prompt",
                        PetCareScheduler.dueDateForIndex(0), Recurrence.WEEKLY),
                new AiGeneratedPetCare("Hewan AI", "Kucing", "Rencana AI 2: " + text,
                        "Deskripsi perawatan kedua yang di-generate dari prompt",
                        PetCareScheduler.dueDateForIndex(1), Recurrence.NONE)
        );
    }

    @Override
    public List<AiGeneratedPetCare> generatePetCares(PetCareAiRequest request) throws DomainException {
        if (request == null || request.petName().isEmpty()) {
            throw new ValidationException("Nama hewan tidak boleh kosong");
        }
        if (request.petType().isEmpty()) {
            throw new ValidationException("Jenis / ras hewan tidak boleh kosong");
        }
        if (simulateFailure) {
            throw new DomainException("Simulasi kegagalan layanan AI");
        }
        String name = request.petName();
        String type = request.petType();
        String context = request.ageNote().isEmpty() ? "" : " (" + request.ageNote() + ")";
        String focus = request.focus().isEmpty() ? "perawatan umum" : request.focus();
        String[][] plans = {
                {"Perawatan Harian", "Pastikan " + name + " (" + type + ")" + context + " mendapat makanan, air bersih, "
                        + "dan waktu bermain yang cukup. Fokus: " + focus + "."},
                {"Grooming Rutin", "Sikat bulu dan bersihkan area mata serta telinga " + name + " agar tetap sehat."},
                {"Cek Kesehatan", "Periksa berat badan dan nafsu makan " + name + ", lalu catat perubahan yang terlihat."},
                {"Jadwal Vaksin", "Konsultasikan jadwal vaksin dan vitamin " + name + " ke dokter hewan."}
        };
        Recurrence[] recurrences = {Recurrence.DAILY, Recurrence.WEEKLY, Recurrence.MONTHLY, Recurrence.NONE};
        List<AiGeneratedPetCare> result = new ArrayList<>();
        for (int i = 0; i < plans.length; i++) {
            result.add(new AiGeneratedPetCare(name, type, plans[i][0], plans[i][1],
                    PetCareScheduler.dueDateForIndex(i), recurrences[i]));
        }
        return result;
    }
}
