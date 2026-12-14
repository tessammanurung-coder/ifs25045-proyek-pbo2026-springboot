package org.delcom.ifs25045proyekpbo2026springboot.domain.strategy;

import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCare;

import java.util.List;

/**
 * Kerangka perhitungan skor (Template Method). Subclass hanya menentukan bobot dan saran.
 *
 * <p>Skor = bobotKelengkapan x (selesai / (selesai + terlambat)) x 100
 * + bobotKetepatan x (selesai tepat waktu / selesai) x 100 - penalti x jumlahTerlambat.
 * Jadwal belum selesai yang belum jatuh tempo tidak dihitung.
 */
abstract class AbstractPetCareScoreStrategy implements PetCareScoreStrategy {

    protected abstract double completionWeight();

    protected abstract double onTimeWeight();

    protected abstract double overduePenalty();

    protected abstract int baselineScore();

    @Override
    public int calculateHealthScore(List<PetCare> cares) {
        if (cares == null || cares.isEmpty()) {
            return baselineScore();
        }
        int finished = 0;
        int onTime = 0;
        int overdue = 0;
        for (PetCare care : cares) {
            if (care.isFinished()) {
                finished++;
                if (care.getDueDate() == null || care.getFinishedAt() == null
                        || !care.getFinishedAt().isAfter(care.getDueDate())) {
                    onTime++;
                }
            } else if (care.isOverdue()) {
                overdue++;
            }
        }
        int relevant = finished + overdue;
        if (relevant == 0) {
            return baselineScore();
        }
        double completion = (double) finished / relevant;
        double timeliness = finished == 0 ? 0 : (double) onTime / finished;
        double raw = completionWeight() * completion * 100
                + onTimeWeight() * timeliness * 100
                - overduePenalty() * overdue;
        return (int) Math.max(0, Math.min(100, Math.round(raw)));
    }
}
