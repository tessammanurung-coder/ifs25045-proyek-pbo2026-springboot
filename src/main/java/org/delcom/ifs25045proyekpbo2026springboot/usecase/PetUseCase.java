package org.delcom.ifs25045proyekpbo2026springboot.usecase;

import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Pet;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCare;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetMedicalCard;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetOverview;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetSpecies;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetWeightLog;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.WeightTrend;
import org.delcom.ifs25045proyekpbo2026springboot.domain.exception.EntityNotFoundException;
import org.delcom.ifs25045proyekpbo2026springboot.domain.exception.ValidationException;
import org.delcom.ifs25045proyekpbo2026springboot.domain.repository.IPetCareRepository;
import org.delcom.ifs25045proyekpbo2026springboot.domain.repository.IPetRepository;
import org.delcom.ifs25045proyekpbo2026springboot.domain.strategy.PetCareScoreStrategy;
import org.delcom.ifs25045proyekpbo2026springboot.domain.strategy.PetCareScoreStrategyFactory;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Use case profil hewan peliharaan: CRUD milik pengguna, log berat badan, tren,
 * skor kesehatan (via Strategy per spesies), dan kartu medis darurat.
 */
public class PetUseCase {

    /** Batas atas berat badan yang masuk akal (kg). */
    public static final double MAX_WEIGHT_KG = 200;

    private final IPetRepository petRepository;
    private final IPetCareRepository petCareRepository;

    public PetUseCase(IPetRepository petRepository, IPetCareRepository petCareRepository) {
        this.petRepository = petRepository;
        this.petCareRepository = petCareRepository;
    }

    /** Semua hewan milik pengguna, diurutkan berdasarkan nama. */
    public List<Pet> getPetsByUser(int userId) {
        return petRepository.findByUserId(userId).stream()
                .sorted(Comparator.comparing(Pet::getName, String.CASE_INSENSITIVE_ORDER).thenComparing(Pet::getId))
                .toList();
    }

    public Pet getPetForUser(int userId, int petId) throws EntityNotFoundException, ValidationException {
        return requireOwnedPet(userId, petId);
    }

    public Pet addPet(
            int userId,
            String name,
            PetSpecies species,
            String breed,
            LocalDate birthDate,
            String allergies,
            String emergencyVetContact
    ) throws ValidationException {
        validatePet(name, birthDate);
        return petRepository.save(userId, name.trim(), species == null ? PetSpecies.OTHER : species,
                clean(breed), birthDate, clean(allergies), clean(emergencyVetContact));
    }

    /**
     * Mengubah profil hewan. Semua field dasar diganti sesuai nilai yang diberikan
     * ({@code birthDate == null} menghapus tanggal lahir). {@code photoPath == null} berarti foto
     * tidak diubah, kecuali {@code clearPhoto=true}.
     */
    public void updatePetForUser(
            int userId,
            int petId,
            String name,
            PetSpecies species,
            String breed,
            LocalDate birthDate,
            String allergies,
            String emergencyVetContact,
            String photoPath,
            boolean clearPhoto
    ) throws EntityNotFoundException, ValidationException {
        Pet pet = requireOwnedPet(userId, petId);
        validatePet(name, birthDate);
        pet.changeName(name.trim());
        pet.changeSpecies(species);
        pet.changeBreed(clean(breed));
        pet.changeBirthDate(birthDate);
        pet.changeAllergies(clean(allergies));
        pet.changeEmergencyVetContact(clean(emergencyVetContact));
        if (clearPhoto) {
            pet.changePhotoPath(null);
        } else if (photoPath != null) {
            pet.changePhotoPath(photoPath);
        }
        petRepository.update(pet);
    }

    /** Menghapus hewan beserta log berat badannya; perawatan terkait tidak dihapus, hanya dilepas dari hewan. */
    public void removePetForUser(int userId, int petId) throws EntityNotFoundException, ValidationException {
        Pet pet = requireOwnedPet(userId, petId);
        for (PetCare care : petCareRepository.findByUserId(userId)) {
            if (care.getPetId() != null && care.getPetId() == pet.getId()) {
                care.changePetId(null);
                petCareRepository.update(care);
            }
        }
        petRepository.deleteWeightLogsByPetId(pet.getId());
        petRepository.deleteById(pet.getId());
    }

    // ---------------------------------------------------------------- berat badan

    public PetWeightLog addWeightLog(int userId, int petId, Double weightKg, LocalDate recordedAt, String notes)
            throws EntityNotFoundException, ValidationException {
        requireOwnedPet(userId, petId);
        if (weightKg == null || weightKg.isNaN() || weightKg <= 0 || weightKg > MAX_WEIGHT_KG) {
            throw new ValidationException("Berat badan harus lebih dari 0 dan maksimal 200 kg");
        }
        if (recordedAt == null) {
            throw new ValidationException("Tanggal penimbangan tidak boleh kosong");
        }
        if (recordedAt.isAfter(LocalDate.now())) {
            throw new ValidationException("Tanggal penimbangan tidak boleh di masa depan");
        }
        return petRepository.saveWeightLog(petId, weightKg, recordedAt, clean(notes));
    }

    /** Riwayat berat badan, terbaru di atas. */
    public List<PetWeightLog> getWeightLogs(int userId, int petId)
            throws EntityNotFoundException, ValidationException {
        requireOwnedPet(userId, petId);
        return sortedLogs(petId);
    }

    public void removeWeightLogForUser(int userId, int petId, int logId)
            throws EntityNotFoundException, ValidationException {
        requireOwnedPet(userId, petId);
        boolean belongs = petRepository.findWeightLogsByPetId(petId).stream().anyMatch(log -> log.getId() == logId);
        if (!belongs || !petRepository.deleteWeightLog(logId)) {
            throw new EntityNotFoundException(logId);
        }
    }

    public Optional<PetWeightLog> getLatestWeight(int userId, int petId)
            throws EntityNotFoundException, ValidationException {
        requireOwnedPet(userId, petId);
        return sortedLogs(petId).stream().findFirst();
    }

    /** Tren berat: membandingkan timbangan terbaru dengan sebelumnya (naik/turun/stabil). */
    public WeightTrend getWeightTrend(int userId, int petId) throws EntityNotFoundException, ValidationException {
        requireOwnedPet(userId, petId);
        return trendOf(sortedLogs(petId));
    }

    // ---------------------------------------------------------------- skor kesehatan

    /** Perawatan milik hewan ini (via petId, atau data lama dengan nama hewan yang sama). */
    public List<PetCare> getCaresForPet(int userId, int petId) throws EntityNotFoundException, ValidationException {
        Pet pet = requireOwnedPet(userId, petId);
        return petCareRepository.findByUserId(userId).stream().filter(pet::matches).toList();
    }

    /** Skor kesehatan 0-100 sesuai strategi spesies hewan. */
    public int calculateHealthScore(int userId, int petId) throws EntityNotFoundException, ValidationException {
        Pet pet = requireOwnedPet(userId, petId);
        return strategyFor(pet).calculateHealthScore(caresOf(pet));
    }

    public PetOverview getOverviewForUser(int userId, int petId) throws EntityNotFoundException, ValidationException {
        return buildOverview(requireOwnedPet(userId, petId));
    }

    public List<PetOverview> getOverviewsByUser(int userId) {
        return getPetsByUser(userId).stream().map(this::buildOverview).toList();
    }

    // ---------------------------------------------------------------- kartu medis

    /** Kartu medis darurat: identitas, umur, berat terakhir, alergi, kontak dokter, dan perawatan selesai. */
    public PetMedicalCard getMedicalCardForUser(int userId, int petId)
            throws EntityNotFoundException, ValidationException {
        Pet pet = requireOwnedPet(userId, petId);
        List<PetCare> finished = caresOf(pet).stream()
                .filter(PetCare::isFinished)
                .sorted(Comparator.comparing(PetCare::getFinishedAt,
                        Comparator.nullsLast(Comparator.<java.time.LocalDateTime>reverseOrder())))
                .toList();
        return new PetMedicalCard(pet, pet.getAgeLabel(), sortedLogs(pet.getId()).stream().findFirst().orElse(null),
                finished);
    }

    // ---------------------------------------------------------------- internal

    private PetOverview buildOverview(Pet pet) {
        PetCareScoreStrategy strategy = strategyFor(pet);
        int score = strategy.calculateHealthScore(caresOf(pet));
        List<PetWeightLog> logs = sortedLogs(pet.getId());
        return new PetOverview(pet, score, strategy.getStatusLabel(score), strategy.getCareAdvice(score),
                logs.isEmpty() ? null : logs.get(0), trendOf(logs));
    }

    private PetCareScoreStrategy strategyFor(Pet pet) {
        return PetCareScoreStrategyFactory.forSpecies(pet.getSpecies());
    }

    private List<PetCare> caresOf(Pet pet) {
        return petCareRepository.findByUserId(pet.getUserId()).stream().filter(pet::matches).toList();
    }

    private List<PetWeightLog> sortedLogs(int petId) {
        return petRepository.findWeightLogsByPetId(petId).stream()
                .sorted(Comparator.comparing(PetWeightLog::getRecordedAt).reversed()
                        .thenComparing(Comparator.comparingInt(PetWeightLog::getId).reversed()))
                .toList();
    }

    private WeightTrend trendOf(List<PetWeightLog> newestFirst) {
        if (newestFirst.size() < 2) {
            return WeightTrend.UNKNOWN;
        }
        return WeightTrend.between(newestFirst.get(1).getWeightKg(), newestFirst.get(0).getWeightKg());
    }

    private Pet requireOwnedPet(int userId, int petId) throws EntityNotFoundException, ValidationException {
        Optional<Pet> found = petRepository.findById(petId);
        if (found.isEmpty()) {
            throw new EntityNotFoundException(petId);
        }
        if (found.get().getUserId() != userId) {
            throw new ValidationException("Data hewan peliharaan bukan milik pengguna ini");
        }
        return found.get();
    }

    private void validatePet(String name, LocalDate birthDate) throws ValidationException {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Nama hewan peliharaan tidak boleh kosong");
        }
        if (birthDate != null && birthDate.isAfter(LocalDate.now())) {
            throw new ValidationException("Tanggal lahir tidak boleh di masa depan");
        }
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }
}
