package org.delcom.ifs25045proyekpbo2026springboot.domain.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecurrenceTest {

    private final LocalDateTime base = LocalDateTime.of(2026, 1, 31, 9, 0);

    @Test
    void computesNextOccurrence() {
        assertEquals(base, Recurrence.NONE.next(base));
        assertEquals(base.plusDays(1), Recurrence.DAILY.next(base));
        assertEquals(base.plusWeeks(1), Recurrence.WEEKLY.next(base));
        assertEquals(LocalDateTime.of(2026, 2, 28, 9, 0), Recurrence.MONTHLY.next(base));
    }

    @Test
    void parsesLeniently() {
        assertEquals(Recurrence.WEEKLY, Recurrence.parse(" weekly "));
        assertEquals(Recurrence.DAILY, Recurrence.parse("DAILY"));
        assertEquals(Recurrence.NONE, Recurrence.parse(null));
        assertEquals(Recurrence.NONE, Recurrence.parse("  "));
        assertEquals(Recurrence.NONE, Recurrence.parse("YEARLY"));
    }

    @Test
    void labelsAndRepeatingFlag() {
        assertEquals("Tidak berulang", Recurrence.NONE.label());
        assertEquals("Harian", Recurrence.DAILY.label());
        assertEquals("Mingguan", Recurrence.WEEKLY.label());
        assertEquals("Bulanan", Recurrence.MONTHLY.label());
        assertFalse(Recurrence.NONE.isRepeating());
        assertTrue(Recurrence.MONTHLY.isRepeating());
    }
}
