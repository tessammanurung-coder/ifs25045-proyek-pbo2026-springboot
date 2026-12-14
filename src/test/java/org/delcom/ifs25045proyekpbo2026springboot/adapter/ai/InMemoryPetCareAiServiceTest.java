package org.delcom.ifs25045proyekpbo2026springboot.adapter.ai;

import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCareAiRequest;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Recurrence;
import java.time.LocalDateTime;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.AiGeneratedPetCare;
import org.delcom.ifs25045proyekpbo2026springboot.domain.exception.DomainException;
import org.delcom.ifs25045proyekpbo2026springboot.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InMemoryPetCareAiServiceTest {

    @Test
    void generatesDefaultPetCares() throws Exception {
        InMemoryPetCareAiService service = new InMemoryPetCareAiService();
        List<AiGeneratedPetCare> items = service.generatePetCares("Ujian");
        assertEquals(2, items.size());
        assertEquals("Rencana AI 1: Ujian", items.get(0).title());
        assertEquals("Kucing", items.get(0).petType());
    }

    @Test
    void usesCannedResponsesWhenProvided() throws Exception {
        InMemoryPetCareAiService service = new InMemoryPetCareAiService(List.of(
                new AiGeneratedPetCare("Mimi", "Kucing", "Custom 1", "Desc 1")
        ));
        service.addCannedResponse("Rex", "Anjing", "Custom 2", "Desc 2");

        List<AiGeneratedPetCare> items = service.generatePetCares("Any prompt");
        assertEquals(2, items.size());
        assertEquals("Custom 1", items.get(0).title());
        assertEquals("Custom 2", items.get(1).title());
        assertEquals("Rex", items.get(1).petName());
    }

    @Test
    void handlesNullCannedListConstructor() throws Exception {
        InMemoryPetCareAiService service = new InMemoryPetCareAiService(null);
        assertEquals(2, service.generatePetCares("Test").size());
    }

    @Test
    void rejectsBlankPrompt() {
        InMemoryPetCareAiService service = new InMemoryPetCareAiService();
        assertThrows(ValidationException.class, () -> service.generatePetCares((String) null));
        assertThrows(ValidationException.class, () -> service.generatePetCares("   "));
    }

    @Test
    void simulatesFailure() {
        InMemoryPetCareAiService service = new InMemoryPetCareAiService();
        service.setSimulateFailure(true);
        assertThrows(DomainException.class, () -> service.generatePetCares("Test"));
        assertThrows(DomainException.class, () -> service.generatePetCares(new PetCareAiRequest("A", "B", "", "")));
    }

    @Test
    void defaultResponsesSuggestDueDateAndRecurrence() throws Exception {
        List<AiGeneratedPetCare> items = new InMemoryPetCareAiService().generatePetCares("Jadwal kucing");
        assertEquals(Recurrence.WEEKLY, items.get(0).recurrence());
        org.junit.jupiter.api.Assertions.assertNotNull(items.get(0).dueDate());
        org.junit.jupiter.api.Assertions.assertNotNull(items.get(1).dueDate());
    }

    @Test
    void cannedResponseCanCarryDueDateAndRecurrence() throws Exception {
        InMemoryPetCareAiService service = new InMemoryPetCareAiService();
        LocalDateTime due = LocalDateTime.of(2026, 12, 20, 9, 0);
        service.addCannedResponse("Mimi", "Kucing", "Vaksin", "D", due, Recurrence.DAILY);
        List<AiGeneratedPetCare> items = service.generatePetCares("apa saja");
        assertEquals(due, items.get(0).dueDate());
        assertEquals(Recurrence.DAILY, items.get(0).recurrence());
    }

    @Test
    void structuredRequestUsesExactNameTypeShortTitlesAndSpreadSchedule() throws Exception {
        InMemoryPetCareAiService service = new InMemoryPetCareAiService();
        List<AiGeneratedPetCare> items = service.generatePetCares(
                new PetCareAiRequest("Mochi", "Kucing Persia", "3 bulan", "Grooming"));

        assertEquals(4, items.size());
        java.time.LocalDate tomorrow = java.time.LocalDate.now().plusDays(1);
        assertEquals(tomorrow.atTime(8, 0), items.get(0).dueDate());
        assertEquals(tomorrow.plusDays(1).atTime(8, 0), items.get(1).dueDate());
        assertEquals(tomorrow.plusDays(3).atTime(8, 0), items.get(2).dueDate());
        assertEquals(tomorrow.plusDays(7).atTime(8, 0), items.get(3).dueDate());
        for (AiGeneratedPetCare item : items) {
            assertEquals("Mochi", item.petName());
            assertEquals("Kucing Persia", item.petType());
            org.junit.jupiter.api.Assertions.assertTrue(item.title().split("\\s+").length <= 4);
            org.junit.jupiter.api.Assertions.assertTrue(item.description().contains("Mochi"));
        }
        org.junit.jupiter.api.Assertions.assertTrue(items.get(0).description().contains("3 bulan"));
        org.junit.jupiter.api.Assertions.assertTrue(items.get(0).description().contains("Grooming"));

        org.junit.jupiter.api.Assertions.assertFalse(
                service.generatePetCares(new PetCareAiRequest("A", "B", "", "")).isEmpty());
        org.junit.jupiter.api.Assertions.assertThrows(
                org.delcom.ifs25045proyekpbo2026springboot.domain.exception.ValidationException.class,
                () -> service.generatePetCares(new PetCareAiRequest("", "B", "", "")));
        org.junit.jupiter.api.Assertions.assertThrows(
                org.delcom.ifs25045proyekpbo2026springboot.domain.exception.ValidationException.class,
                () -> service.generatePetCares(new PetCareAiRequest("A", "", "", "")));
        org.junit.jupiter.api.Assertions.assertThrows(
                org.delcom.ifs25045proyekpbo2026springboot.domain.exception.ValidationException.class,
                () -> service.generatePetCares((PetCareAiRequest) null));
    }
}
