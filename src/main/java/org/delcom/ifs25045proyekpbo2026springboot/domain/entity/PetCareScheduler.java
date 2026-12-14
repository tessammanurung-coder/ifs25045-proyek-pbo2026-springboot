package org.delcom.ifs25045proyekpbo2026springboot.domain.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Menyebarkan jatuh tempo rencana perawatan hasil AI secara bertahap, dimulai besok pukul 08:00
 * lalu +1, +3, dan +7 hari berikutnya, supaya jadwal baru tidak langsung berstatus terlambat.
 */
public final class PetCareScheduler {

    private static final int[] OFFSET_DAYS = {0, 1, 3, 7};

    private PetCareScheduler() {
    }

    public static LocalDateTime dueDateForIndex(int index) {
        return dueDateForIndex(index, LocalDate.now());
    }

    public static LocalDateTime dueDateForIndex(int index, LocalDate today) {
        int safeIndex = Math.max(index, 0);
        int offset = safeIndex < OFFSET_DAYS.length
                ? OFFSET_DAYS[safeIndex]
                : 7 + 7 * (safeIndex - OFFSET_DAYS.length + 1);
        return today.plusDays(1).atTime(8, 0).plusDays(offset);
    }
}
