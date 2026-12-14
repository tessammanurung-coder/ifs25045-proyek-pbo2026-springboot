package org.delcom.ifs25045proyekpbo2026springboot.domain.strategy;

/** Kucing: kelengkapan perawatan (grooming, vaksin) sedikit lebih penting daripada ketepatan jam. */
public class CatCareScoreStrategy extends AbstractPetCareScoreStrategy {

    @Override
    protected double completionWeight() {
        return 0.55;
    }

    @Override
    protected double onTimeWeight() {
        return 0.45;
    }

    @Override
    protected double overduePenalty() {
        return 6;
    }

    @Override
    protected int baselineScore() {
        return 75;
    }

    @Override
    public String getCareAdvice(int score) {
        if (score >= 85) {
            return "Kucingmu terawat sangat baik. Pertahankan rutinitas sikat bulu dan cek litter box.";
        }
        if (score >= 70) {
            return "Perawatan kucing sudah baik. Pastikan vaksin dan obat cacing tetap sesuai jadwal.";
        }
        if (score >= 50) {
            return "Beberapa perawatan kucing tertunda. Selesaikan grooming dan jadwal vaksin yang terlewat.";
        }
        return "Banyak perawatan kucing terlewat. Segera atur ulang jadwal dan hubungi dokter hewan bila perlu.";
    }
}
