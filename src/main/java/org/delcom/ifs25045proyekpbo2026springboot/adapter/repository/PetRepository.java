package org.delcom.ifs25045proyekpbo2026springboot.adapter.repository;

import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Pet;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetSpecies;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetWeightLog;
import org.delcom.ifs25045proyekpbo2026springboot.domain.repository.IPetRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementasi in-memory {@link IPetRepository} berbasis {@link InMemoryRepository}; dipakai pada unit test.
 */
public class PetRepository extends InMemoryRepository<Pet, Integer> implements IPetRepository {
    private final List<PetWeightLog> weightLogs = new ArrayList<>();
    private int petIdCounter = 0;
    private int logIdCounter = 0;

    public PetRepository() {
        super(Pet::getId);
    }

    @Override
    public Pet save(int userId, String name, PetSpecies species, String breed, LocalDate birthDate,
                    String allergies, String emergencyVetContact) {
        Pet pet = new Pet(++petIdCounter, userId, name, species, breed, birthDate,
                allergies, emergencyVetContact, null, LocalDateTime.now());
        return save(pet);
    }

    @Override
    public List<Pet> findByUserId(int userId) {
        return findBy(pet -> pet.getUserId() == userId);
    }

    @Override
    public PetWeightLog saveWeightLog(int petId, Double weightKg, LocalDate recordedAt, String notes) {
        PetWeightLog log = new PetWeightLog(++logIdCounter, petId, weightKg, recordedAt, notes);
        weightLogs.add(log);
        return log;
    }

    @Override
    public List<PetWeightLog> findWeightLogsByPetId(int petId) {
        return weightLogs.stream().filter(log -> log.getPetId() == petId).toList();
    }

    @Override
    public boolean deleteWeightLog(int logId) {
        return weightLogs.removeIf(log -> log.getId() == logId);
    }

    @Override
    public void deleteWeightLogsByPetId(int petId) {
        weightLogs.removeIf(log -> log.getPetId() == petId);
    }
}
