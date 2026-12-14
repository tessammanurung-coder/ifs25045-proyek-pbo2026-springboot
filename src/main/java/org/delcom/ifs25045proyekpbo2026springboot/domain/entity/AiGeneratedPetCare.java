package org.delcom.ifs25045proyekpbo2026springboot.domain.entity;

import java.time.LocalDateTime;

/**
 * Representasi rencana perawatan hewan hasil generasi AI sebelum disimpan ke basis data.
 * {@code dueDate} dan {@code recurrence} adalah saran AI dan bersifat opsional.
 */
public record AiGeneratedPetCare(
        String petName,
        String petType,
        String title,
        String description,
        LocalDateTime dueDate,
        Recurrence recurrence
) {

    public AiGeneratedPetCare {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Judul perawatan tidak boleh kosong");
        }
        title = title.trim();
        petName = (petName == null) ? "" : petName.trim();
        petType = (petType == null) ? "" : petType.trim();
        description = (description == null) ? "" : description.trim();
        recurrence = (recurrence == null) ? Recurrence.NONE : recurrence;
    }

    /** Rencana tanpa saran jatuh tempo maupun pengulangan. */
    public AiGeneratedPetCare(String petName, String petType, String title, String description) {
        this(petName, petType, title, description, null, Recurrence.NONE);
    }
}
