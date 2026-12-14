package org.delcom.ifs25045proyekpbo2026springboot.domain.strategy;

/** Strategi umum untuk kelinci dan hewan lainnya dengan bobot seimbang. */
public class GeneralPetScoreStrategy extends AbstractPetCareScoreStrategy {

    @Override
    protected double completionWeight() {
        return 0.50;
    }

    @Override
    protected double onTimeWeight() {
        return 0.50;
    }

    @Override
    protected double overduePenalty() {
        return 5;
    }

    @Override
    protected int baselineScore() {
        return 70;
    }

    @Override
    public String getCareAdvice(int score) {
        if (score >= 85) {
            return "Hewan peliharaanmu terawat sangat baik. Pertahankan kebiasaan perawatan ini.";
        }
        if (score >= 70) {
            return "Perawatan sudah baik. Periksa makanan, air, dan kebersihan kandang secara rutin.";
        }
        if (score >= 50) {
            return "Beberapa perawatan tertunda. Selesaikan jadwal yang terlewat secepatnya.";
        }
        return "Banyak perawatan terlewat. Atur ulang jadwal dan konsultasikan ke dokter hewan.";
    }
}
