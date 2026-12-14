package org.delcom.ifs25045proyekpbo2026springboot.usecase;

import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.AiGeneratedPetCare;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Pet;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCare;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCareAiRequest;
import org.delcom.ifs25045proyekpbo2026springboot.domain.exception.DomainException;
import org.delcom.ifs25045proyekpbo2026springboot.domain.exception.ValidationException;
import org.delcom.ifs25045proyekpbo2026springboot.domain.repository.IPetCareAiService;
import org.delcom.ifs25045proyekpbo2026springboot.domain.repository.IPetCareRepository;
import org.delcom.ifs25045proyekpbo2026springboot.domain.repository.IPetRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * Use case yang menangani pembuatan rencana perawatan hewan menggunakan AI.
 */
public class PetCareAiUseCase {

    private final IPetCareAiService aiService;
    private final IPetCareRepository petCareRepository;

    private final IPetRepository petRepository;

    public PetCareAiUseCase(IPetCareAiService aiService, IPetCareRepository petCareRepository) {
        this(aiService, petCareRepository, null);
    }

    public PetCareAiUseCase(IPetCareAiService aiService, IPetCareRepository petCareRepository,
                            IPetRepository petRepository) {
        this.aiService = aiService;
        this.petCareRepository = petCareRepository;
        this.petRepository = petRepository;
    }

    /**
     * Meminta AI menyusun rencana dari form terstruktur. Nama dan jenis hewan wajib diisi
     * dan dipakai persis pada hasil.
     */
    public List<AiGeneratedPetCare> generatePetCares(PetCareAiRequest request) throws DomainException {
        if (request == null || request.petName().isEmpty()) {
            throw new ValidationException("Nama hewan tidak boleh kosong");
        }
        if (request.petType().isEmpty()) {
            throw new ValidationException("Jenis / ras hewan tidak boleh kosong");
        }
        return aiService.generatePetCares(request);
    }

    /**
     * Meminta AI menghasilkan daftar rencana perawatan berdasarkan prompt bebas,
     * mis. "Jadwal perawatan kucing Persia umur 3 bulan".
     *
     * @param prompt instruksi dari pengguna
     * @return daftar rencana perawatan hasil generasi
     * @throws DomainException jika validasi prompt gagal atau AI bermasalah
     */
    public List<AiGeneratedPetCare> generatePetCares(String prompt) throws DomainException {
        if (prompt == null || prompt.trim().isEmpty()) {
            throw new ValidationException("Prompt instruksi tidak boleh kosong");
        }
        return aiService.generatePetCares(prompt.trim());
    }

    /**
     * Menyimpan daftar rencana perawatan hasil generasi AI untuk pengguna tertentu.
     *
     * @param userId ID pengguna pemilik
     * @param items  daftar rencana yang akan disimpan
     * @return daftar entitas yang berhasil disimpan
     * @throws ValidationException jika daftar item kosong
     */
    public List<PetCare> saveGeneratedPetCares(int userId, List<AiGeneratedPetCare> items)
            throws ValidationException {
        return saveGeneratedPetCares(userId, null, items);
    }

    /** Menyimpan hasil generate dan mengaitkannya ke profil hewan milik pengguna (opsional). */
    public List<PetCare> saveGeneratedPetCares(int userId, Integer petId, List<AiGeneratedPetCare> items)
            throws ValidationException {
        if (items == null || items.isEmpty()) {
            throw new ValidationException("Daftar perawatan hasil generate tidak boleh kosong");
        }
        if (petId != null && petRepository != null) {
            Pet pet = petRepository.findById(petId)
                    .orElseThrow(() -> new ValidationException("Hewan peliharaan tidak ditemukan"));
            if (pet.getUserId() != userId) {
                throw new ValidationException("Hewan peliharaan bukan milik pengguna ini");
            }
        }
        List<PetCare> saved = new ArrayList<>();
        for (AiGeneratedPetCare item : items) {
            saved.add(petCareRepository.save(
                    userId, petId, item.petName(), item.petType(), item.title(), item.description(),
                    item.dueDate(), item.recurrence()));
        }
        return saved;
    }
}
