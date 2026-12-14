package org.delcom.ifs25045proyekpbo2026springboot.domain.entity;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AiGeneratedPetCareTest {

    @Test
    void createsValidAiGeneratedPetCare() {
        AiGeneratedPetCare item = new AiGeneratedPetCare(
                "  Mimi  ", "  Kucing Persia ", "  Vaksin pertama  ", "  Pada usia 8 minggu  ");
        assertEquals("Mimi", item.petName());
        assertEquals("Kucing Persia", item.petType());
        assertEquals("Vaksin pertama", item.title());
        assertEquals("Pada usia 8 minggu", item.description());
    }

    @Test
    void handlesNullOptionalFields() {
        AiGeneratedPetCare item = new AiGeneratedPetCare(null, null, "Tugas", null);
        assertEquals("", item.petName());
        assertEquals("", item.petType());
        assertEquals("Tugas", item.title());
        assertEquals("", item.description());
    }

    @Test
    void rejectsEmptyOrNullTitle() {
        assertThrows(IllegalArgumentException.class, () -> new AiGeneratedPetCare("a", "b", null, "desc"));
        assertThrows(IllegalArgumentException.class, () -> new AiGeneratedPetCare("a", "b", "   ", "desc"));
    }

    @Test
    void carriesDueDateAndRecurrenceWithSafeDefaults() {
        LocalDateTime due = LocalDateTime.of(2026, 12, 20, 9, 0);
        AiGeneratedPetCare item = new AiGeneratedPetCare("Mimi", "Kucing", "Vaksin", "Desc", due, Recurrence.MONTHLY);
        assertEquals(due, item.dueDate());
        assertEquals(Recurrence.MONTHLY, item.recurrence());

        AiGeneratedPetCare defaults = new AiGeneratedPetCare("Mimi", "Kucing", "Vaksin", "Desc");
        assertNull(defaults.dueDate());
        assertEquals(Recurrence.NONE, defaults.recurrence());

        AiGeneratedPetCare nullRecurrence = new AiGeneratedPetCare("a", "b", "t", "d", null, null);
        assertEquals(Recurrence.NONE, nullRecurrence.recurrence());
    }
}
