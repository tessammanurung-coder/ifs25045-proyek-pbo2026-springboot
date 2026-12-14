package org.delcom.ifs25045proyekpbo2026springboot.domain.entity;

/**
 * Filter status selesai perawatan untuk daftar yang ditampilkan di UI.
 */
public enum PetCareStatusFilter {
    ALL,
    UNFINISHED,
    FINISHED,
    OVERDUE,
    DUE_TODAY;

    public String label() {
        return switch (this) {
            case ALL -> "Semua status";
            case UNFINISHED -> "Belum selesai";
            case FINISHED -> "Sudah selesai";
            case OVERDUE -> "Terlambat";
            case DUE_TODAY -> "Jatuh tempo hari ini";
        };
    }

    public boolean matches(PetCare petCare) {
        return switch (this) {
            case ALL -> true;
            case UNFINISHED -> !petCare.isFinished();
            case FINISHED -> petCare.isFinished();
            case OVERDUE -> petCare.isOverdue();
            case DUE_TODAY -> petCare.isDueToday();
        };
    }
}
