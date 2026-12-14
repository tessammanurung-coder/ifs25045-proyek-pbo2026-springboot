package org.delcom.ifs25045proyekpbo2026springboot.adapter.repository;

import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Recurrence;
import java.time.LocalDateTime;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCare;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PetCareRepositoryTest {

    private PetCareRepository repository;

    @BeforeEach
    void setUp() {
        repository = new PetCareRepository();
    }

    @Test
    void saveAssignsIncrementalIds() {
        PetCare first = repository.save(1, "Mimi", "Kucing", "Satu", "d1");
        PetCare second = repository.save(1, "Rex", "Anjing", "Dua", "d2");

        assertEquals(1, first.getId());
        assertEquals(2, second.getId());
        assertEquals("Mimi", first.getPetName());
        assertEquals("Anjing", second.getPetType());
        assertEquals(2, repository.findAll().size());
        assertEquals(2, repository.findByUserId(1).size());
        assertTrue(repository.findByUserId(2).isEmpty());
    }

    @Test
    void findByIdAndDelete() {
        PetCare petCare = repository.save(1, "Mimi", "Kucing", "Hapus saya", "");

        Optional<PetCare> found = repository.findById(petCare.getId());
        assertTrue(found.isPresent());
        assertEquals("Hapus saya", found.get().getTitle());

        assertTrue(repository.deleteById(petCare.getId()));
        assertFalse(repository.deleteById(petCare.getId()));
        assertTrue(repository.findById(petCare.getId()).isEmpty());
    }

    @Test
    void findByPredicateAndUpdateNoOp() {
        repository.save(1, "Mimi", "Kucing", "Vaksin", "");
        repository.save(1, "Rex", "Anjing", "Grooming", "");

        List<PetCare> grooming = repository.findBy(petCare -> petCare.getTitle().contains("Grooming"));
        assertEquals(1, grooming.size());

        PetCare petCare = grooming.get(0);
        petCare.changeTitle("Grooming Bulanan");
        repository.update(petCare);

        assertEquals("Grooming Bulanan", repository.findById(petCare.getId()).orElseThrow().getTitle());
    }

    @Test
    void findAllReturnsDefensiveCopy() {
        repository.save(1, "Mimi", "Kucing", "A", "");
        List<PetCare> all = repository.findAll();
        all.clear();
        assertEquals(1, repository.findAll().size());
    }

    @Test
    void saveEntityDirectly() {
        PetCare entity = new PetCare(99, 1, "Mimi", "Kucing", "Manual");
        repository.save(entity);
        assertTrue(repository.findById(99).isPresent());
    }

    @Test
    void savesDueDateAndRecurrenceInMemory() {
        LocalDateTime due = LocalDateTime.of(2026, 12, 20, 9, 0);
        PetCare withDue = repository.save(1, "Mimi", "Kucing", "Vaksin", "d", due, Recurrence.MONTHLY);
        assertEquals(due, withDue.getDueDate());
        assertEquals(Recurrence.MONTHLY, withDue.getRecurrence());

        PetCare legacy = repository.save(1, "Rex", "Anjing", "Biasa", "d");
        assertEquals(null, legacy.getDueDate());
        assertEquals(Recurrence.NONE, legacy.getRecurrence());
        assertEquals(2, repository.findByUserId(1).size());
    }

    @Test
    void savesPetIdInMemory() {
        PetCare linked = repository.save(1, 5, "Mimi", "Kucing", "T", "d", null, Recurrence.NONE);
        assertEquals(5, linked.getPetId());
        assertEquals(null, repository.save(1, "Rex", "A", "T2", "d").getPetId());
    }
}
