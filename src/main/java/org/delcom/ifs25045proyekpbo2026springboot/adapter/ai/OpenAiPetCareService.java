package org.delcom.ifs25045proyekpbo2026springboot.adapter.ai;

import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.AiGeneratedPetCare;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCareAiRequest;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCareScheduler;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Recurrence;
import org.delcom.ifs25045proyekpbo2026springboot.domain.exception.DomainException;
import org.delcom.ifs25045proyekpbo2026springboot.domain.exception.ValidationException;
import org.delcom.ifs25045proyekpbo2026springboot.domain.repository.IPetCareAiService;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Implementasi IPetCareAiService yang memanggil endpoint OpenAI-compatible HTTP API.
 */
public class OpenAiPetCareService implements IPetCareAiService {

    private final String endpoint;
    private final String apiKey;
    private final String model;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public OpenAiPetCareService(String endpoint, String apiKey, String model) {
        this(endpoint, apiKey, model, HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build(), new ObjectMapper());
    }

    public OpenAiPetCareService(String endpoint, String apiKey, String model, HttpClient httpClient, ObjectMapper objectMapper) {
        this.endpoint = endpoint;
        this.apiKey = apiKey;
        this.model = model;
        this.httpClient = httpClient;
        this.objectMapper = objectMapper;
    }

    @Override
    public List<AiGeneratedPetCare> generatePetCares(String prompt) throws DomainException {
        if (prompt == null || prompt.isBlank()) {
            throw new ValidationException("Prompt instruksi tidak boleh kosong");
        }
        String body = call(buildFreeTextBody(prompt.trim()));
        return parseAiResponse(body, null);
    }

    @Override
    public List<AiGeneratedPetCare> generatePetCares(PetCareAiRequest request) throws DomainException {
        if (request == null || request.petName().isEmpty()) {
            throw new ValidationException("Nama hewan tidak boleh kosong");
        }
        if (request.petType().isEmpty()) {
            throw new ValidationException("Jenis / ras hewan tidak boleh kosong");
        }
        String body = call(buildStructuredBody(request));
        return parseAiResponse(body, request);
    }

    private String call(String requestJson) throws DomainException {
        if (endpoint == null || endpoint.isBlank()) {
            throw new ValidationException("Konfigurasi OPENAI_ENDPOINT belum diatur");
        }
        if (apiKey == null || apiKey.isBlank()) {
            throw new ValidationException("Konfigurasi OPENAI_KEY belum diatur");
        }

        String targetUrl = normalizeEndpoint(endpoint.trim());

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(targetUrl))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey.trim())
                .timeout(Duration.ofSeconds(60))
                .POST(HttpRequest.BodyPublishers.ofString(requestJson))
                .build();

        HttpResponse<String> response;
        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new DomainException("Pemanggilan API AI terinterupsi: " + e.getMessage());
        } catch (IOException e) {
            throw new DomainException("Gagal menghubungi server AI: " + e.getMessage());
        }

        if (response.statusCode() != 200) {
            throw new DomainException("Layanan AI mengembalikan error (" + response.statusCode() + "): " + response.body());
        }
        return response.body();
    }

    private String normalizeEndpoint(String ep) {
        String base = ep.endsWith("/") ? ep.substring(0, ep.length() - 1) : ep;
        if (base.endsWith("/chat/completions")) {
            return base;
        }
        return base + "/chat/completions";
    }

    private String buildFreeTextBody(String prompt) throws DomainException {
        String systemInstruction = "Anda adalah asisten perawatan hewan peliharaan yang cerdas. "
                + "Tugas Anda adalah menyusun daftar rencana/jadwal perawatan hewan berdasarkan instruksi pengguna. "
                + "Kembalikan HANYA JSON array valid tanpa markdown formatting atau teks tambahan. "
                + "Setiap elemen array wajib berupa objek dengan key 'petName' (nama atau sebutan hewan), "
                + "'petType' (jenis/ras hewan), 'title' (judul singkat 2-4 kata), "
                + "'description' (penjelasan rinci perawatan, termasuk waktu/frekuensi) "
                + "dan 'recurrence' (salah satu dari NONE, DAILY, WEEKLY, MONTHLY; NONE jika tidak berulang). "
                + "Contoh format: [{\"petName\":\"Kucing Persia\",\"petType\":\"Kucing\","
                + "\"title\":\"Vaksin Pertama\",\"description\":\"Berikan vaksin F3 pada usia 8-9 minggu\","
                + "\"recurrence\":\"NONE\"}]";
        return buildPayload(systemInstruction, prompt);
    }

    private String buildStructuredBody(PetCareAiRequest request) throws DomainException {
        String systemInstruction = "Anda adalah asisten perawatan hewan peliharaan yang cerdas. "
                + "Susun 3 sampai 5 rencana perawatan untuk SATU hewan sesuai data pengguna. "
                + "Kembalikan HANYA JSON array valid tanpa markdown formatting atau teks tambahan. "
                + "Setiap elemen berupa objek dengan key 'title' (judul SINGKAT dan padat, maksimal 2 sampai 4 kata), "
                + "'description' (penjelasan rinci: apa yang dilakukan, takaran/frekuensi, dan tips; semua detail "
                + "taruh di sini, bukan di judul) dan 'recurrence' (salah satu dari NONE, DAILY, WEEKLY, MONTHLY). "
                + "Jangan menyertakan tanggal; jadwal ditentukan oleh sistem. "
                + "Contoh: [{\"title\":\"Sikat Bulu\",\"description\":\"Sikat bulu 5 menit setiap pagi agar tidak kusut\","
                + "\"recurrence\":\"DAILY\"}]";
        return buildPayload(systemInstruction, request.toPromptText());
    }

    private String buildPayload(String systemInstruction, String userContent) throws DomainException {
        try {
            String selectedModel = (model == null || model.isBlank()) ? "gpt-4o-mini" : model.trim();
            Map<String, Object> payload = Map.of(
                    "model", selectedModel,
                    "messages", List.of(
                            Map.of("role", "system", "content", systemInstruction),
                            Map.of("role", "user", "content", userContent)
                    ),
                    "temperature", 0.7
            );
            return objectMapper.writeValueAsString(payload);
        } catch (Exception e) {
            throw new DomainException("Gagal menyusun request AI: " + e.getMessage());
        }
    }

    private List<AiGeneratedPetCare> parseAiResponse(String responseBody, PetCareAiRequest request)
            throws DomainException {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode choices = root.get("choices");
            if (choices == null || choices.isEmpty()) {
                throw new DomainException("Respon AI tidak memiliki pilihan (choices)");
            }

            JsonNode message = choices.get(0).get("message");
            if (message == null || message.get("content") == null) {
                throw new DomainException("Konten respon AI kosong");
            }

            String content = message.get("content").asText().trim();
            content = stripMarkdownCodeFence(content);

            JsonNode arrayNode = objectMapper.readTree(content);
            if (!arrayNode.isArray()) {
                throw new DomainException("Format konten respon AI bukan merupakan JSON array");
            }

            List<AiGeneratedPetCare> result = new ArrayList<>();
            for (JsonNode item : arrayNode) {
                JsonNode titleNode = item.get("title");
                if (titleNode == null || titleNode.asText().isBlank()) {
                    continue;
                }
                String title = shortenTitle(titleNode.asText().trim());
                // Jadwal disebar bertahap mulai besok pukul 08:00 agar tidak langsung terlambat.
                LocalDateTime dueDate = PetCareScheduler.dueDateForIndex(result.size());
                String petName = request == null ? textOf(item, "petName") : request.petName();
                String petType = request == null ? textOf(item, "petType") : request.petType();
                result.add(new AiGeneratedPetCare(
                        petName,
                        petType,
                        title,
                        textOf(item, "description"),
                        dueDate,
                        Recurrence.parse(textOf(item, "recurrence"))));
            }

            if (result.isEmpty()) {
                throw new DomainException("AI tidak menghasilkan rencana perawatan yang valid");
            }

            return result;
        } catch (DomainException e) {
            throw e;
        } catch (Exception e) {
            throw new DomainException("Gagal memproses respon dari AI: " + e.getMessage());
        }
    }

    private String textOf(JsonNode item, String field) {
        JsonNode node = item.get(field);
        return (node == null) ? "" : node.asText().trim();
    }

    /** Judul dipangkas menjadi maksimal 4 kata agar tetap singkat. */
    static String shortenTitle(String title) {
        String[] words = title.trim().split("\\s+");
        if (words.length <= 4) {
            return title.trim();
        }
        return String.join(" ", java.util.Arrays.copyOfRange(words, 0, 4));
    }

    private String stripMarkdownCodeFence(String text) {
        String trimmed = text.trim();
        if (trimmed.startsWith("```")) {
            int firstNewline = trimmed.indexOf('\n');
            trimmed = (firstNewline != -1) ? trimmed.substring(firstNewline + 1) : trimmed.substring(3);
            if (trimmed.endsWith("```")) {
                trimmed = trimmed.substring(0, trimmed.length() - 3);
            }
        }
        return trimmed.trim();
    }
}
