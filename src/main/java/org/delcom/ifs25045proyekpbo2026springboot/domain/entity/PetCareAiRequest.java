package org.delcom.ifs25045proyekpbo2026springboot.domain.entity;

/**
 * Masukan terstruktur untuk Asisten AI. Nama dan jenis hewan dipakai persis seperti input pengguna.
 */
public record PetCareAiRequest(String petName, String petType, String ageNote, String focus) {

    public PetCareAiRequest {
        petName = petName == null ? "" : petName.trim();
        petType = petType == null ? "" : petType.trim();
        ageNote = ageNote == null ? "" : ageNote.trim();
        focus = focus == null ? "" : focus.trim();
    }

    /** Teks pesan pengguna yang dikirim ke model AI. */
    public String toPromptText() {
        StringBuilder builder = new StringBuilder();
        builder.append("Nama hewan: ").append(petName).append('\n');
        builder.append("Jenis/ras hewan: ").append(petType).append('\n');
        if (!ageNote.isEmpty()) {
            builder.append("Umur/kondisi khusus: ").append(ageNote).append('\n');
        }
        builder.append("Fokus perawatan: ").append(focus.isEmpty() ? "Perawatan umum" : focus);
        return builder.toString();
    }
}
