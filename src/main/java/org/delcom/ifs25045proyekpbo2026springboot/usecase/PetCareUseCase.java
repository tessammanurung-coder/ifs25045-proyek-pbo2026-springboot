package org.delcom.ifs25045proyekpbo2026springboot.usecase;

import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Pet;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCare;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCareStatusFilter;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Recurrence;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.ReminderSummary;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.SortOption;
import org.delcom.ifs25045proyekpbo2026springboot.domain.exception.EntityNotFoundException;
import org.delcom.ifs25045proyekpbo2026springboot.domain.exception.ValidationException;
import org.delcom.ifs25045proyekpbo2026springboot.domain.repository.IPetCareRepository;
import org.delcom.ifs25045proyekpbo2026springboot.domain.repository.IPetRepository;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Use case yang menangani logika bisnis perawatan hewan peliharaan.
 * Tidak melakukan I/O — hanya memproses data dan melempar checked exception
 * domain jika operasi tidak valid atau data tidak ditemukan.
 */
public class PetCareUseCase {
    /** Port repository yang di-inject dari luar (Dependency Inversion). */
    private final IPetCareRepository petCareRepository;

    /** Port repository hewan (opsional) untuk memvalidasi kepemilikan relasi ke profil hewan. */
    private final IPetRepository petRepository;

    public PetCareUseCase(IPetCareRepository petCareRepository) {
        this(petCareRepository, null);
    }

    public PetCareUseCase(IPetCareRepository petCareRepository, IPetRepository petRepository) {
        this.petCareRepository = petCareRepository;
        this.petRepository = petRepository;
    }

    /** Mengambil semua perawatan milik satu pengguna, terbaru di atas. */
    public List<PetCare> getPetCaresByUser(int userId) {
        return listPetCares(userId, null, PetCareStatusFilter.ALL, SortOption.NEWEST_FIRST);
    }

    /**
     * Mengambil perawatan pengguna dengan pencarian judul/nama hewan, filter status, dan urutan.
     * Keyword kosong/null diabaikan. Filter/sort null memakai default (semua + terbaru).
     */
    public List<PetCare> listPetCares(
            int userId,
            String keyword,
            PetCareStatusFilter statusFilter,
            SortOption sortOption
    ) {
        return listPetCares(userId, keyword, statusFilter, sortOption, null);
    }

    /** Sama seperti versi di atas, ditambah filter satu hewan ({@code petId == null} berarti semua hewan). */
    public List<PetCare> listPetCares(
            int userId,
            String keyword,
            PetCareStatusFilter statusFilter,
            SortOption sortOption,
            Integer petId
    ) {
        PetCareStatusFilter status = statusFilter == null ? PetCareStatusFilter.ALL : statusFilter;
        SortOption sort = sortOption == null ? SortOption.NEWEST_FIRST : sortOption;

        Stream<PetCare> stream = petCareRepository.findByUserId(userId).stream()
                .filter(status::matches);

        if (petId != null) {
            Pet pet = petRepository == null ? null : petRepository.findById(petId).orElse(null);
            if (pet != null && pet.getUserId() == userId) {
                stream = stream.filter(pet::matches);
            } else {
                stream = stream.filter(petCare -> petId.equals(petCare.getPetId()));
            }
        }

        if (keyword != null && !keyword.isBlank()) {
            String lowerKeyword = keyword.trim().toLowerCase();
            stream = stream.filter(petCare ->
                    petCare.getTitle().toLowerCase().contains(lowerKeyword)
                            || petCare.getPetName().toLowerCase().contains(lowerKeyword));
        }

        return stream.sorted(sort.comparator()).toList();
    }

    /** Mengambil semua perawatan yang tersedia (admin). */
    public List<PetCare> getAllPetCares() {
        return petCareRepository.findAll();
    }

    /** Menambahkan perawatan baru setelah validasi. Jenis hewan bersifat opsional. */
    public PetCare addPetCare(int userId, String petName, String petType, String title, String description)
            throws ValidationException {
        return addPetCare(userId, petName, petType, title, description, null, Recurrence.NONE);
    }

    /** Menambahkan perawatan baru lengkap dengan jatuh tempo (opsional) dan pengulangan. */
    public PetCare addPetCare(
            int userId,
            String petName,
            String petType,
            String title,
            String description,
            LocalDateTime dueDate,
            Recurrence recurrence
    ) throws ValidationException {
        return addPetCare(userId, null, petName, petType, title, description, dueDate, recurrence);
    }

    /** Menambahkan perawatan yang dikaitkan ke profil hewan milik pengguna ({@code petId} opsional). */
    public PetCare addPetCare(
            int userId,
            Integer petId,
            String petName,
            String petType,
            String title,
            String description,
            LocalDateTime dueDate,
            Recurrence recurrence
    ) throws ValidationException {
        if (petName == null || petName.trim().isEmpty()) {
            throw new ValidationException("Nama hewan tidak boleh kosong");
        }
        if (title == null || title.trim().isEmpty()) {
            throw new ValidationException("Judul perawatan tidak boleh kosong");
        }
        requirePetOwnedBy(userId, petId);
        String safeType = petType == null ? "" : petType.trim();
        String safeDescription = description == null ? "" : description.trim();
        return petCareRepository.save(userId, petId, petName.trim(), safeType, title.trim(), safeDescription,
                dueDate, recurrence == null ? Recurrence.NONE : recurrence);
    }

    /** Menghapus perawatan berdasarkan ID; melempar exception jika tidak ditemukan. */
    public void removePetCare(int id) throws EntityNotFoundException {
        boolean deleted = petCareRepository.deleteById(id);
        if (!deleted) {
            throw new EntityNotFoundException(id);
        }
    }

    /** Menghapus perawatan milik pengguna tertentu. */
    public void removePetCareForUser(int userId, int id) throws EntityNotFoundException, ValidationException {
        PetCare petCare = requireOwnedPetCare(userId, id);
        removePetCare(petCare.getId());
    }

    /**
     * Mengubah data perawatan. Parameter {@code null} berarti field tersebut tidak diubah
     * (kecuali {@code clearCover=true} untuk menghapus foto).
     */
    public Optional<PetCare> updatePetCare(
            int id,
            String petName,
            String petType,
            String title,
            String description,
            Boolean finished,
            String coverPath,
            boolean clearCover
    ) throws EntityNotFoundException, ValidationException {
        return updatePetCare(id, petName, petType, title, description, finished, coverPath, clearCover,
                null, null, false);
    }

    /**
     * Versi lengkap: selain field dasar juga mengubah jatuh tempo dan pengulangan.
     * {@code dueDate == null} berarti tidak diubah, kecuali {@code clearDueDate=true} (dihapus).
     *
     * @return perawatan siklus berikutnya jika penyelesaian memicu pengulangan, atau kosong
     */
    public Optional<PetCare> updatePetCare(
            int id,
            String petName,
            String petType,
            String title,
            String description,
            Boolean finished,
            String coverPath,
            boolean clearCover,
            LocalDateTime dueDate,
            Recurrence recurrence,
            boolean clearDueDate
    ) throws EntityNotFoundException, ValidationException {
        Optional<PetCare> found = petCareRepository.findById(id);
        if (found.isEmpty()) {
            throw new EntityNotFoundException(id);
        }
        return applyAndPersist(found.get(), petName, petType, title, description, finished,
                coverPath, clearCover, dueDate, recurrence, clearDueDate, null, false);
    }

    public Optional<PetCare> updatePetCareForUser(
            int userId,
            int id,
            String petName,
            String petType,
            String title,
            String description,
            Boolean finished,
            String coverPath,
            boolean clearCover
    ) throws EntityNotFoundException, ValidationException {
        return updatePetCareForUser(userId, id, petName, petType, title, description, finished,
                coverPath, clearCover, null, null, false);
    }

    /** Versi lengkap {@code updatePetCareForUser} (jatuh tempo + pengulangan); tetap memvalidasi kepemilikan. */
    public Optional<PetCare> updatePetCareForUser(
            int userId,
            int id,
            String petName,
            String petType,
            String title,
            String description,
            Boolean finished,
            String coverPath,
            boolean clearCover,
            LocalDateTime dueDate,
            Recurrence recurrence,
            boolean clearDueDate
    ) throws EntityNotFoundException, ValidationException {
        return updatePetCareForUser(userId, id, petName, petType, title, description, finished,
                coverPath, clearCover, dueDate, recurrence, clearDueDate, null, false);
    }

    /**
     * Versi paling lengkap: juga mengaitkan perawatan ke profil hewan.
     * {@code petId == null} berarti tidak diubah, kecuali {@code clearPet=true} (kaitan dilepas).
     * Hewan harus milik pengguna yang sama.
     */
    public Optional<PetCare> updatePetCareForUser(
            int userId,
            int id,
            String petName,
            String petType,
            String title,
            String description,
            Boolean finished,
            String coverPath,
            boolean clearCover,
            LocalDateTime dueDate,
            Recurrence recurrence,
            boolean clearDueDate,
            Integer petId,
            boolean clearPet
    ) throws EntityNotFoundException, ValidationException {
        PetCare petCare = requireOwnedPetCare(userId, id);
        return applyAndPersist(petCare, petName, petType, title, description, finished,
                coverPath, clearCover, dueDate, recurrence, clearDueDate, petId, clearPet);
    }

    /**
     * Menghitung pengingat milik pengguna: yang terlambat dan yang jatuh tempo hari ini
     * (yang sudah terlambat tidak dihitung ulang sebagai "hari ini").
     */
    public ReminderSummary getReminderSummaryForUser(int userId) {
        return getReminderSummaryForUser(userId, LocalDateTime.now());
    }

    /** Versi {@link #getReminderSummaryForUser(int)} dengan waktu acuan eksplisit. */
    public ReminderSummary getReminderSummaryForUser(int userId, LocalDateTime now) {
        Comparator<PetCare> byDue = Comparator.comparing(PetCare::getDueDate).thenComparing(PetCare::getId);
        List<PetCare> all = petCareRepository.findByUserId(userId);
        List<PetCare> overdue = all.stream().filter(petCare -> petCare.isOverdue(now)).sorted(byDue).toList();
        List<PetCare> today = all.stream()
                .filter(petCare -> petCare.isDueToday(now) && !petCare.isOverdue(now))
                .sorted(byDue)
                .toList();
        return new ReminderSummary(overdue, today);
    }

    /** Mencari perawatan pengguna berdasarkan judul/nama hewan (case-insensitive), terbaru di atas. */
    public List<PetCare> searchPetCares(int userId, String keyword) {
        return listPetCares(userId, keyword, PetCareStatusFilter.ALL, SortOption.NEWEST_FIRST);
    }

    /** Mengurutkan perawatan pengguna sesuai kriteria {@link SortOption} yang dipilih. */
    public List<PetCare> sortPetCares(int userId, SortOption option) {
        return listPetCares(userId, null, PetCareStatusFilter.ALL, option);
    }

    /** Memastikan hewan (jika diberikan) ada dan milik pengguna; dilewati bila repository hewan tidak dipasang. */
    private void requirePetOwnedBy(int userId, Integer petId) throws ValidationException {
        if (petId == null || petRepository == null) {
            return;
        }
        Optional<Pet> pet = petRepository.findById(petId);
        if (pet.isEmpty()) {
            throw new ValidationException("Hewan peliharaan tidak ditemukan");
        }
        if (pet.get().getUserId() != userId) {
            throw new ValidationException("Hewan peliharaan bukan milik pengguna ini");
        }
    }

    private PetCare requireOwnedPetCare(int userId, int id) throws EntityNotFoundException, ValidationException {
        Optional<PetCare> found = petCareRepository.findById(id);
        if (found.isEmpty()) {
            throw new EntityNotFoundException(id);
        }
        PetCare petCare = found.get();
        if (petCare.getUserId() != userId) {
            throw new ValidationException("Data perawatan bukan milik pengguna ini");
        }
        return petCare;
    }

    private Optional<PetCare> applyAndPersist(
            PetCare petCare,
            String petName,
            String petType,
            String title,
            String description,
            Boolean finished,
            String coverPath,
            boolean clearCover,
            LocalDateTime dueDate,
            Recurrence recurrence,
            boolean clearDueDate,
            Integer petId,
            boolean clearPet
    ) throws ValidationException {
        requirePetOwnedBy(petCare.getUserId(), petId);
        boolean justFinished = finished != null && finished && !petCare.isFinished();
        applyUpdates(petCare, petName, petType, title, description, finished, coverPath, clearCover);
        if (clearDueDate) {
            petCare.changeDueDate(null);
        } else if (dueDate != null) {
            petCare.changeDueDate(dueDate);
        }
        if (recurrence != null) {
            petCare.changeRecurrence(recurrence);
        }
        if (clearPet) {
            petCare.changePetId(null);
        } else if (petId != null) {
            petCare.changePetId(petId);
        }
        petCareRepository.update(petCare);

        if (justFinished && petCare.getRecurrence().isRepeating()) {
            return createNextOccurrence(petCare);
        }
        return Optional.empty();
    }

    /**
     * Membuat siklus berikutnya (belum selesai) dari dueDate sebelumnya, atau dari waktu sekarang
     * jika tidak punya jatuh tempo. Tidak membuat duplikat jika siklus yang sama sudah ada
     * (mis. centang selesai dibatalkan lalu dicentang lagi).
     */
    private Optional<PetCare> createNextOccurrence(PetCare done) {
        LocalDateTime base = done.getDueDate() != null ? done.getDueDate() : LocalDateTime.now();
        LocalDateTime nextDue = done.getRecurrence().next(base);

        boolean alreadyExists = petCareRepository.findByUserId(done.getUserId()).stream()
                .anyMatch(other -> other.getId() != done.getId()
                        && !other.isFinished()
                        && other.getRecurrence() == done.getRecurrence()
                        && other.getTitle().equals(done.getTitle())
                        && other.getPetName().equals(done.getPetName())
                        && nextDue.equals(other.getDueDate()));
        if (alreadyExists) {
            return Optional.empty();
        }

        PetCare next = petCareRepository.save(done.getUserId(), done.getPetId(), done.getPetName(), done.getPetType(),
                done.getTitle(), done.getDescription(), nextDue, done.getRecurrence());
        if (done.getCoverPath() != null) {
            next.changeCoverPath(done.getCoverPath());
            petCareRepository.update(next);
        }
        return Optional.of(next);
    }

    private void applyUpdates(
            PetCare petCare,
            String petName,
            String petType,
            String title,
            String description,
            Boolean finished,
            String coverPath,
            boolean clearCover
    ) throws ValidationException {
        // Validasi dulu sebelum ada mutasi agar objek tidak berubah setengah jalan.
        if (petName != null && petName.trim().isEmpty()) {
            throw new ValidationException("Nama hewan tidak boleh kosong");
        }
        if (title != null && title.trim().isEmpty()) {
            throw new ValidationException("Judul perawatan tidak boleh kosong");
        }
        if (petName != null) {
            petCare.changePetName(petName.trim());
        }
        if (petType != null) {
            petCare.changePetType(petType.trim());
        }
        if (title != null) {
            petCare.changeTitle(title.trim());
        }
        if (description != null) {
            petCare.changeDescription(description.trim());
        }
        if (finished != null) {
            petCare.changeFinished(finished);
        }
        if (clearCover) {
            petCare.changeCoverPath(null);
        } else if (coverPath != null) {
            petCare.changeCoverPath(coverPath);
        }
    }
}
