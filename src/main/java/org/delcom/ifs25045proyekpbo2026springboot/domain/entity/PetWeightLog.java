package org.delcom.ifs25045proyekpbo2026springboot.domain.entity;

import java.time.LocalDate;

/** Satu catatan timbangan berat badan hewan. */
public class PetWeightLog {
    private final int id;
    private final int petId;
    private final Double weightKg;
    private final LocalDate recordedAt;
    private final String notes;

    public PetWeightLog(int id, int petId, Double weightKg, LocalDate recordedAt, String notes) {
        this.id = id;
        this.petId = petId;
        this.weightKg = weightKg;
        this.recordedAt = recordedAt;
        this.notes = notes == null ? "" : notes;
    }

    public int getId() {
        return id;
    }

    public int getPetId() {
        return petId;
    }

    public Double getWeightKg() {
        return weightKg;
    }

    public LocalDate getRecordedAt() {
        return recordedAt;
    }

    public String getNotes() {
        return notes;
    }
}
