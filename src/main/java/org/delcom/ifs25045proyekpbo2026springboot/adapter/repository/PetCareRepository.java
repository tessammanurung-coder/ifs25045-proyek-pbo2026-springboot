package org.delcom.ifs25045proyekpbo2026springboot.adapter.repository;

import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCare;
import org.delcom.ifs25045proyekpbo2026springboot.domain.repository.IPetCareRepository;

import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Recurrence;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Implementasi repository petCare menggunakan basis generic {@link InMemoryRepository}.
 * Dipakai pada unit test; produksi memakai {@link JdbcPetCareRepository}.
 */
public class PetCareRepository extends InMemoryRepository<PetCare, Integer> implements IPetCareRepository {
    /** Penghitung ID otomatis, bertambah setiap kali perawatan baru disimpan. */
    private int idCounter = 0;

    public PetCareRepository() {
        super(PetCare::getId);
    }

    @Override
    public PetCare save(int userId, Integer petId, String petName, String petType, String title,
                        String description, LocalDateTime dueDate, Recurrence recurrence) {
        LocalDateTime now = LocalDateTime.now();
        PetCare petCare = new PetCare(nextId(), userId, petName, petType, title, description,
                null, false, now, null, dueDate, recurrence, petId);
        return save(petCare);
    }

    @Override
    public List<PetCare> findByUserId(int userId) {
        return findBy(petCare -> petCare.getUserId() == userId);
    }

    /** Menghasilkan ID unik berikutnya. */
    private int nextId() {
        return ++idCounter;
    }
}
