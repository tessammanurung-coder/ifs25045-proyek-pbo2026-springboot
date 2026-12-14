package org.delcom.ifs25045proyekpbo2026springboot.domain.entity;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Entity inti yang merepresentasikan satu jadwal/catatan perawatan hewan peliharaan.
 * Berada di layer domain — tidak bergantung pada framework maupun penyimpanan.
 */
public class PetCare {
    /** ID unik, tidak boleh diubah setelah dibuat. */
    private final int id;

    /** Pemilik catatan perawatan. */
    private final int userId;

    /** Nama hewan peliharaan (mis. "Mimi"). */
    private String petName;

    /** Jenis hewan peliharaan (mis. "Kucing Persia"). */
    private String petType;

    /** Judul perawatan (mis. "Vaksin pertama"). */
    private String title;

    /** Deskripsi perawatan. */
    private String description;

    /** Path relatif foto hewan / cover (opsional). */
    private String coverPath;

    /** Status penyelesaian: true = selesai. */
    private boolean finished;

    /** Waktu dibuat. */
    private final LocalDateTime createdAt;

    /** Waktu ditandai selesai; null jika belum selesai. */
    private LocalDateTime finishedAt;

    /** Target waktu perawatan (opsional). */
    private LocalDateTime dueDate;

    /** Pola pengulangan jadwal; default {@link Recurrence#NONE}. */
    private Recurrence recurrence;

    /** ID profil hewan (opsional); data lama hanya memakai petName/petType. */
    private Integer petId;

    /** Membuat perawatan baru dengan status belum selesai. */
    public PetCare(int id, int userId, String petName, String petType, String title) {
        this(id, userId, petName, petType, title, "", null, false);
    }

    /** Membuat perawatan baru dengan deskripsi. */
    public PetCare(int id, int userId, String petName, String petType, String title, String description) {
        this(id, userId, petName, petType, title, description, null, false);
    }

    /** Membuat perawatan dengan status selesai yang sudah ditentukan. */
    public PetCare(
            int id,
            int userId,
            String petName,
            String petType,
            String title,
            String description,
            String coverPath,
            boolean finished
    ) {
        this(
                id,
                userId,
                petName,
                petType,
                title,
                description,
                coverPath,
                finished,
                LocalDateTime.now(),
                finished ? LocalDateTime.now() : null
        );
    }

    /** Membuat perawatan dengan waktu dibuat dan selesai yang sudah ditentukan. */
    public PetCare(
            int id,
            int userId,
            String petName,
            String petType,
            String title,
            String description,
            String coverPath,
            boolean finished,
            LocalDateTime createdAt,
            LocalDateTime finishedAt
    ) {
        this(id, userId, petName, petType, title, description, coverPath, finished,
                createdAt, finishedAt, null, Recurrence.NONE);
    }

    /** Membuat perawatan lengkap, termasuk tanggal jatuh tempo dan pengulangan. */
    public PetCare(
            int id,
            int userId,
            String petName,
            String petType,
            String title,
            String description,
            String coverPath,
            boolean finished,
            LocalDateTime createdAt,
            LocalDateTime finishedAt,
            LocalDateTime dueDate,
            Recurrence recurrence
    ) {
        this(id, userId, petName, petType, title, description, coverPath, finished,
                createdAt, finishedAt, dueDate, recurrence, null);
    }

    /** Membuat perawatan lengkap, termasuk relasi ke profil hewan. */
    public PetCare(
            int id,
            int userId,
            String petName,
            String petType,
            String title,
            String description,
            String coverPath,
            boolean finished,
            LocalDateTime createdAt,
            LocalDateTime finishedAt,
            LocalDateTime dueDate,
            Recurrence recurrence,
            Integer petId
    ) {
        this.id = id;
        this.userId = userId;
        this.petName = petName == null ? "" : petName;
        this.petType = petType == null ? "" : petType;
        this.title = title;
        this.description = description == null ? "" : description;
        this.coverPath = coverPath;
        this.finished = finished;
        this.createdAt = createdAt;
        this.finishedAt = finishedAt;
        this.dueDate = dueDate;
        this.recurrence = recurrence == null ? Recurrence.NONE : recurrence;
        this.petId = petId;
    }

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public String getPetName() {
        return petName;
    }

    public String getPetType() {
        return petType;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getCoverPath() {
        return coverPath;
    }

    public boolean isFinished() {
        return finished;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getFinishedAt() {
        return finishedAt;
    }

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public Recurrence getRecurrence() {
        return recurrence;
    }

    public Integer getPetId() {
        return petId;
    }

    /** Terlambat: belum selesai, punya jatuh tempo, dan jatuh tempo sudah lewat. */
    public boolean isOverdue() {
        return isOverdue(LocalDateTime.now());
    }

    /** Versi {@link #isOverdue()} dengan waktu acuan eksplisit (memudahkan pengujian). */
    public boolean isOverdue(LocalDateTime now) {
        return !finished && dueDate != null && dueDate.isBefore(now);
    }

    /** Jatuh tempo hari ini: belum selesai dan tanggal jatuh temponya hari ini. */
    public boolean isDueToday() {
        return isDueToday(LocalDateTime.now());
    }

    /** Versi {@link #isDueToday()} dengan waktu acuan eksplisit. */
    public boolean isDueToday(LocalDateTime now) {
        return !finished && dueDate != null && dueDate.toLocalDate().equals(LocalDate.from(now));
    }

    /**
     * Menghitung rentang waktu dari dibuat sampai selesai.
     * Kosong jika perawatan belum selesai.
     */
    public Optional<Duration> duration() {
        if (finishedAt == null) {
            return Optional.empty();
        }
        return Optional.of(Duration.between(createdAt, finishedAt));
    }

    public void changePetName(String petName) {
        this.petName = petName == null ? "" : petName;
    }

    public void changePetType(String petType) {
        this.petType = petType == null ? "" : petType;
    }

    public void changeTitle(String title) {
        this.title = title;
    }

    public void changeDescription(String description) {
        this.description = description == null ? "" : description;
    }

    public void changeCoverPath(String coverPath) {
        this.coverPath = coverPath;
    }

    /** Mengubah jatuh tempo; null berarti tanpa jatuh tempo. */
    public void changeDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
    }

    /** Mengaitkan ke profil hewan; null melepas kaitan. */
    public void changePetId(Integer petId) {
        this.petId = petId;
    }

    /** Mengubah pengulangan; null dianggap {@link Recurrence#NONE}. */
    public void changeRecurrence(Recurrence recurrence) {
        this.recurrence = recurrence == null ? Recurrence.NONE : recurrence;
    }

    /** Mengubah status selesai dan memperbarui tanggal selesai. */
    public void changeFinished(boolean finished) {
        this.finished = finished;
        if (finished) {
            if (this.finishedAt == null) {
                this.finishedAt = LocalDateTime.now();
            }
        } else {
            this.finishedAt = null;
        }
    }
}
