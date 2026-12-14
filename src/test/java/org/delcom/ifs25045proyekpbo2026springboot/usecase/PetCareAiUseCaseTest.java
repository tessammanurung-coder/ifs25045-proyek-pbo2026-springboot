package org.delcom.ifs25045proyekpbo2026springboot.usecase;

import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetSpecies;
import org.delcom.ifs25045proyekpbo2026springboot.adapter.repository.PetRepository;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCareAiRequest;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Recurrence;
import java.time.LocalDateTime;
import org.delcom.ifs25045proyekpbo2026springboot.adapter.ai.InMemoryPetCareAiService;
import org.delcom.ifs25045proyekpbo2026springboot.adapter.repository.PetCareRepository;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.AiGeneratedPetCare;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCare;
import org.delcom.ifs25045proyekpbo2026springboot.domain.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PetCareAiUseCaseTest {

    private InMemoryPetCareAiService aiService;
    private PetCareRepository petCareRepository;
    private PetCareAiUseCase useCase;

    @BeforeEach
    void setUp() {
        aiService = new InMemoryPetCareAiService();
        petCareRepository = new PetCareRepository();
        useCase = new PetCareAiUseCase(aiService, petCareRepository);
    }

    @Test
    void generatePetCaresReturnsList() throws Exception {
        List<AiGeneratedPetCare> result = useCase.generatePetCares("Jadwal perawatan kucing Persia umur 3 bulan");
        assertFalse(result.isEmpty());
        assertEquals(2, result.size());
    }

    @Test
    void generatePetCaresRejectsBlankPrompt() {
        assertThrows(ValidationException.class, () -> useCase.generatePetCares((String) null));
        assertThrows(ValidationException.class, () -> useCase.generatePetCares("   "));
    }

    @Test
    void saveGeneratedPetCaresPersistsToRepository() throws Exception {
        List<AiGeneratedPetCare> items = List.of(
                new AiGeneratedPetCare("Mimi", "Kucing Persia", "Vaksin 1", "Deskripsi 1"),
                new AiGeneratedPetCare("Mimi", "Kucing Persia", "Obat cacing", "Deskripsi 2")
        );

        List<PetCare> saved = useCase.saveGeneratedPetCares(1, items);
        assertEquals(2, saved.size());
        assertEquals(2, petCareRepository.findByUserId(1).size());
        assertEquals("Mimi", saved.get(0).getPetName());
        assertEquals("Kucing Persia", saved.get(0).getPetType());

        // Jika PetRepository tidak dipasang, petId diabaikan tanpa validasi kepemilikan hewan.
        List<PetCare> savedWithoutPetRepo = useCase.saveGeneratedPetCares(1, 99, items);
        assertEquals(2, savedWithoutPetRepo.size());
        assertEquals(99, savedWithoutPetRepo.get(0).getPetId());
    }

    @Test
    void saveGeneratedPetCaresRejectsEmptyOrNullItems() {
        assertThrows(ValidationException.class, () -> useCase.saveGeneratedPetCares(1, null));
        assertThrows(ValidationException.class, () -> useCase.saveGeneratedPetCares(1, Collections.emptyList()));
    }

    @Test
    void saveGeneratedPetCaresKeepsSuggestedDueDateAndRecurrence() throws Exception {
        LocalDateTime due = LocalDateTime.of(2026, 12, 20, 9, 0);
        List<PetCare> saved = useCase.saveGeneratedPetCares(1, List.of(
                new AiGeneratedPetCare("Mimi", "Kucing", "Vaksin", "D", due, Recurrence.MONTHLY),
                new AiGeneratedPetCare("Mimi", "Kucing", "Biasa", "D")));

        assertEquals(due, saved.get(0).getDueDate());
        assertEquals(Recurrence.MONTHLY, saved.get(0).getRecurrence());
        assertEquals(null, saved.get(1).getDueDate());
        assertEquals(Recurrence.NONE, saved.get(1).getRecurrence());
    }

    @Test
    void structuredGenerationValidatesAndSavesWithPetLink() throws Exception {
        PetRepository pets = new PetRepository();
        org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Pet mine = pets.save(1, "Mochi", PetSpecies.CAT, "", null, "", "");
        org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Pet others = pets.save(2, "Lain", PetSpecies.DOG, "", null, "", "");
        org.delcom.ifs25045proyekpbo2026springboot.adapter.repository.PetCareRepository careRepo =
                new org.delcom.ifs25045proyekpbo2026springboot.adapter.repository.PetCareRepository();
        PetCareAiUseCase aiUseCase = new PetCareAiUseCase(
                new org.delcom.ifs25045proyekpbo2026springboot.adapter.ai.InMemoryPetCareAiService(), careRepo, pets);

        assertThrows(ValidationException.class, () -> aiUseCase.generatePetCares(new PetCareAiRequest(" ", "Kucing", "", "")));
        assertThrows(ValidationException.class, () -> aiUseCase.generatePetCares(new PetCareAiRequest("Mochi", "", "", "")));
        assertThrows(ValidationException.class, () -> aiUseCase.generatePetCares((PetCareAiRequest) null));

        List<AiGeneratedPetCare> generated = aiUseCase.generatePetCares(new PetCareAiRequest("Mochi", "Kucing", "", ""));
        List<PetCare> saved = aiUseCase.saveGeneratedPetCares(1, mine.getId(), generated);
        assertEquals(generated.size(), saved.size());
        assertEquals(mine.getId(), saved.get(0).getPetId());
        assertEquals("Mochi", saved.get(0).getPetName());

        assertThrows(ValidationException.class, () -> aiUseCase.saveGeneratedPetCares(1, others.getId(), generated));
        assertThrows(ValidationException.class, () -> aiUseCase.saveGeneratedPetCares(1, 999, generated));
    }
}
