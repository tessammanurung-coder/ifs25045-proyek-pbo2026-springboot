package org.delcom.ifs25045proyekpbo2026springboot.domain.repository;

import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.AiGeneratedPetCare;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCareAiRequest;
import org.delcom.ifs25045proyekpbo2026springboot.domain.exception.DomainException;

import java.util.List;

/**
 * Port layanan AI untuk menghasilkan perawatan dari instruksi bebas.
 */
public interface IPetCareAiService {

    /**
     * Menghasilkan daftar perawatan dari prompt teks bebas menggunakan model AI.
     *
     * @param prompt instruksi pengguna
     * @return daftar perawatan hasil generasi
     * @throws DomainException jika terjadi kegagalan komunikasi AI atau parsing
     */
    List<AiGeneratedPetCare> generatePetCares(String prompt) throws DomainException;

    /**
     * Menghasilkan rencana perawatan dari form terstruktur. Implementasi wajib memakai nama dan
     * jenis hewan persis seperti di {@code request}, dengan judul singkat (2-4 kata) dan jatuh tempo
     * yang disebar mulai besok pagi (lihat PetCareScheduler).
     */
    List<AiGeneratedPetCare> generatePetCares(PetCareAiRequest request) throws DomainException;
}
