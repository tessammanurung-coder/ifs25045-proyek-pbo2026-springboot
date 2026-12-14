package org.delcom.ifs25045proyekpbo2026springboot.domain.strategy;

/** Anjing: ketepatan waktu lebih berat (jalan rutin, vaksin) dan penalti keterlambatan lebih besar. */
public class DogCareScoreStrategy extends AbstractPetCareScoreStrategy {

    @Override
    protected double completionWeight() {
        return 0.40;
    }

    @Override
    protected double onTimeWeight() {
        return 0.60;
    }

    @Override
    protected double overduePenalty() {
        return 9;
    }

    @Override
    protected int baselineScore() {
        return 75;
    }

    @Override
    public String getCareAdvice(int score) {
        if (score >= 85) {
            return "Anjingmu sangat terawat. Lanjutkan jalan rutin dan jadwal vaksin tepat waktu.";
        }
        if (score >= 70) {
            return "Perawatan anjing sudah baik. Jaga konsistensi jam jalan dan pemberian obat.";
        }
        if (score >= 50) {
            return "Ada jadwal anjing yang terlambat. Prioritaskan vaksin dan obat cacing yang tertunda.";
        }
        return "Banyak jadwal anjing terlambat. Segera lakukan perawatan dan konsultasikan ke dokter hewan.";
    }
}
