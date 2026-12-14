package org.delcom.ifs25045proyekpbo2026springboot.domain.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;

/**
 * Profil hewan peliharaan milik satu pengguna.
 */
public class Pet {
    private final int id;
    private final int userId;
    private String name;
    private PetSpecies species;
    private String breed;
    private LocalDate birthDate;
    private String allergies;
    private String emergencyVetContact;
    private String photoPath;
    private final LocalDateTime createdAt;

    public Pet(int id, int userId, String name, PetSpecies species, String breed, LocalDate birthDate,
               String allergies, String emergencyVetContact, String photoPath, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.name = name == null ? "" : name;
        this.species = species == null ? PetSpecies.OTHER : species;
        this.breed = breed == null ? "" : breed;
        this.birthDate = birthDate;
        this.allergies = allergies == null ? "" : allergies;
        this.emergencyVetContact = emergencyVetContact == null ? "" : emergencyVetContact;
        this.photoPath = photoPath;
        this.createdAt = createdAt == null ? LocalDateTime.now() : createdAt;
    }

    public Pet(int id, int userId, String name, PetSpecies species, String breed, LocalDate birthDate) {
        this(id, userId, name, species, breed, birthDate, "", "", null, LocalDateTime.now());
    }

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public PetSpecies getSpecies() {
        return species;
    }

    public String getBreed() {
        return breed;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public String getAllergies() {
        return allergies;
    }

    public String getEmergencyVetContact() {
        return emergencyVetContact;
    }

    public String getPhotoPath() {
        return photoPath;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /** Umur otomatis dari tanggal lahir, mis. "2 tahun 3 bulan", "5 bulan", atau "Kurang dari 1 bulan". */
    public String getAgeLabel() {
        return getAgeLabel(LocalDate.now());
    }

    /** Versi {@link #getAgeLabel()} dengan tanggal acuan eksplisit. */
    public String getAgeLabel(LocalDate today) {
        if (birthDate == null || birthDate.isAfter(today)) {
            return "Umur belum diketahui";
        }
        Period period = Period.between(birthDate, today);
        int years = period.getYears();
        int months = period.getMonths();
        if (years == 0 && months == 0) {
            return "Kurang dari 1 bulan";
        }
        if (years == 0) {
            return months + " bulan";
        }
        if (months == 0) {
            return years + " tahun";
        }
        return years + " tahun " + months + " bulan";
    }

    /** Teks jenis untuk mengisi form: ras jika ada, selain itu label spesies (mis. "Kucing Persia"/"Kucing"). */
    public String getDisplayType() {
        return breed.isBlank() ? species.label() : breed;
    }

    /**
     * Apakah perawatan ini milik hewan ini: sama petId, atau data lama tanpa petId
     * yang nama hewannya sama (case-insensitive).
     */
    public boolean matches(PetCare petCare) {
        if (petCare.getUserId() != userId) {
            return false;
        }
        if (petCare.getPetId() != null) {
            return petCare.getPetId() == id;
        }
        return !name.isBlank() && name.equalsIgnoreCase(petCare.getPetName());
    }

    public void changeName(String name) {
        this.name = name == null ? "" : name;
    }

    public void changeSpecies(PetSpecies species) {
        this.species = species == null ? PetSpecies.OTHER : species;
    }

    public void changeBreed(String breed) {
        this.breed = breed == null ? "" : breed;
    }

    public void changeBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public void changeAllergies(String allergies) {
        this.allergies = allergies == null ? "" : allergies;
    }

    public void changeEmergencyVetContact(String emergencyVetContact) {
        this.emergencyVetContact = emergencyVetContact == null ? "" : emergencyVetContact;
    }

    public void changePhotoPath(String photoPath) {
        this.photoPath = photoPath;
    }
}
