package org.delcom.ifs25045proyekpbo2026springboot.domain.entity;

/** Tren berat badan dibanding timbangan sebelumnya. */
public enum WeightTrend {
    UP("Naik", "▲"),
    DOWN("Turun", "▼"),
    STABLE("Stabil", "▬"),
    UNKNOWN("Belum cukup data", "–");

    /** Selisih (kg) di bawah ini dianggap stabil. */
    public static final double STABLE_TOLERANCE_KG = 0.05;

    private final String label;
    private final String symbol;

    WeightTrend(String label, String symbol) {
        this.label = label;
        this.symbol = symbol;
    }

    public String label() {
        return label;
    }

    public String symbol() {
        return symbol;
    }

    /** Menentukan tren dari berat terbaru dan sebelumnya. */
    public static WeightTrend between(double previousKg, double latestKg) {
        double diff = latestKg - previousKg;
        if (Math.abs(diff) < STABLE_TOLERANCE_KG) {
            return STABLE;
        }
        return diff > 0 ? UP : DOWN;
    }
}
