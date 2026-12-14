package org.delcom.ifs25045proyekpbo2026springboot.domain.repository;

import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCare;

import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Recurrence;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Port spesifik PetCare yang memperluas generic {@link IRepository}.
 * Menambahkan pembuatan perawatan baru dengan penomoran ID otomatis.
 */
public interface IPetCareRepository extends IRepository<PetCare, Integer> {
    /** Menyimpan perawatan baru untuk pengguna tertentu. */
    default PetCare save(int userId, String petName, String petType, String title, String description) {
        return save(userId, petName, petType, title, description, null, Recurrence.NONE);
    }

    /** Menyimpan perawatan baru lengkap dengan jatuh tempo (opsional) dan pengulangan. */
    default PetCare save(int userId, String petName, String petType, String title, String description,
                         LocalDateTime dueDate, Recurrence recurrence) {
        return save(userId, null, petName, petType, title, description, dueDate, recurrence);
    }

    /** Menyimpan perawatan baru yang dapat dikaitkan ke profil hewan ({@code petId} opsional). */
    PetCare save(int userId, Integer petId, String petName, String petType, String title, String description,
                 LocalDateTime dueDate, Recurrence recurrence);

    /** Mengambil semua perawatan milik satu pengguna. */
    List<PetCare> findByUserId(int userId);
}
