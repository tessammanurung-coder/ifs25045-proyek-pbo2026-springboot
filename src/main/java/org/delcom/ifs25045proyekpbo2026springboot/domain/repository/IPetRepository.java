package org.delcom.ifs25045proyekpbo2026springboot.domain.repository;

import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Pet;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetSpecies;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetWeightLog;

import java.time.LocalDate;
import java.util.List;

/**
 * Port repository profil hewan beserta log berat badannya.
 */
public interface IPetRepository extends IRepository<Pet, Integer> {

    /** Menyimpan hewan baru untuk pengguna tertentu. */
    Pet save(int userId, String name, PetSpecies species, String breed, LocalDate birthDate,
             String allergies, String emergencyVetContact);

    /** Mengambil semua hewan milik satu pengguna. */
    List<Pet> findByUserId(int userId);

    /** Menyimpan catatan berat badan baru. */
    PetWeightLog saveWeightLog(int petId, Double weightKg, LocalDate recordedAt, String notes);

    /** Mengambil semua catatan berat badan satu hewan (urutan bebas). */
    List<PetWeightLog> findWeightLogsByPetId(int petId);

    /** Menghapus satu catatan berat badan. */
    boolean deleteWeightLog(int logId);

    /** Menghapus semua catatan berat badan satu hewan. */
    void deleteWeightLogsByPetId(int petId);
}
