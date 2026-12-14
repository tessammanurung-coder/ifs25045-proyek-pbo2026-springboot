package org.delcom.ifs25045proyekpbo2026springboot.domain.entity;

import java.util.List;

/**
 * Ringkasan pengingat jadwal milik satu pengguna.
 * {@code dueToday} hanya berisi yang jatuh tempo hari ini dan belum lewat jamnya,
 * sehingga satu perawatan tidak dihitung dua kali bersama {@code overdue}.
 */
public record ReminderSummary(List<PetCare> overdue, List<PetCare> dueToday) {

    public ReminderSummary {
        overdue = overdue == null ? List.of() : List.copyOf(overdue);
        dueToday = dueToday == null ? List.of() : List.copyOf(dueToday);
    }

    public static ReminderSummary empty() {
        return new ReminderSummary(List.of(), List.of());
    }

    public int overdueCount() {
        return overdue.size();
    }

    public int dueTodayCount() {
        return dueToday.size();
    }

    public int total() {
        return overdue.size() + dueToday.size();
    }

    public boolean hasReminders() {
        return total() > 0;
    }
}
