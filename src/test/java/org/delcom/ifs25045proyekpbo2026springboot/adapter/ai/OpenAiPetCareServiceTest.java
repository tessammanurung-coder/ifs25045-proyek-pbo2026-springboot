package org.delcom.ifs25045proyekpbo2026springboot.adapter.ai;

import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Recurrence;
import java.time.LocalDate;
import java.util.Map;
import com.sun.net.httpserver.HttpServer;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.AiGeneratedPetCare;
import org.delcom.ifs25045proyekpbo2026springboot.domain.exception.DomainException;
import org.delcom.ifs25045proyekpbo2026springboot.domain.exception.ValidationException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class OpenAiPetCareServiceTest {

    private HttpServer server;
    private String serverUrl;
    private String mockResponseBody;
    private int mockResponseCode;

    @BeforeEach
    void setUp() throws IOException {
        server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/chat/completions", exchange -> {
            byte[] bytes = mockResponseBody != null ? mockResponseBody.getBytes(StandardCharsets.UTF_8) : new byte[0];
            exchange.sendResponseHeaders(mockResponseCode, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });
        server.start();
        serverUrl = "http://localhost:" + server.getAddress().getPort();
        mockResponseCode = 200;
    }

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void generatesPetCaresSuccessfully() throws Exception {
        mockResponseBody = """
                {
                  "choices": [
                    {
                      "message": {
                        "content": "[{\\"title\\": \\"Belajar Testing\\", \\"description\\": \\"Membuat unit test Jacoco\\"}]"
                      }
                    }
                  ]
                }
                """;

        OpenAiPetCareService service = new OpenAiPetCareService(serverUrl, "valid-key", "test-model");
        List<AiGeneratedPetCare> petCares = service.generatePetCares("Rencana belajar");
        assertEquals(1, petCares.size());
        assertEquals("Belajar Testing", petCares.get(0).title());
        assertEquals("Membuat unit test Jacoco", petCares.get(0).description());
    }

    @Test
    void handlesMarkdownCodeFencesAndNullDescriptionAndFallbackModel() throws Exception {
        mockResponseBody = """
                {
                  "choices": [
                    {
                      "message": {
                        "content": "```json\\n[{\\"title\\": \\"Tugas 1\\"}, {}, {\\"title\\": \\"   \\"}, {\\"title\\": \\"Tugas 2\\", \\"description\\": \\"Ada deskripsi\\"}]\\n```"
                      }
                    }
                  ]
                }
                """;

        OpenAiPetCareService service = new OpenAiPetCareService(serverUrl + "/", "valid-key", "   ");
        List<AiGeneratedPetCare> petCares = service.generatePetCares("Rencana belajar");
        assertEquals(2, petCares.size());
        assertEquals("Tugas 1", petCares.get(0).title());
        assertEquals("", petCares.get(0).description());
        assertEquals("Tugas 2", petCares.get(1).title());
    }

    @Test
    void handlesCodeFenceWithoutNewlineAndWithoutClosingFence() throws Exception {
        mockResponseBody = """
                {
                  "choices": [
                    {
                      "message": {
                        "content": "```[{\\"title\\": \\"Tugas inline\\"}]"
                      }
                    }
                  ]
                }
                """;

        OpenAiPetCareService service = new OpenAiPetCareService(serverUrl, "valid-key", "model");
        List<AiGeneratedPetCare> petCares = service.generatePetCares("Rencana");
        assertEquals(1, petCares.size());
        assertEquals("Tugas inline", petCares.get(0).title());
    }

    @Test
    void handlesCodeFenceWithoutNewlineWithClosingFence() throws Exception {
        mockResponseBody = """
                {
                  "choices": [
                    {
                      "message": {
                        "content": "```[{\\"title\\": \\"Tugas inline 2\\"}]```"
                      }
                    }
                  ]
                }
                """;

        OpenAiPetCareService service = new OpenAiPetCareService(serverUrl, "valid-key", "model");
        List<AiGeneratedPetCare> petCares = service.generatePetCares("Rencana");
        assertEquals(1, petCares.size());
        assertEquals("Tugas inline 2", petCares.get(0).title());
    }

    @Test
    void handlesEndpointAlreadyEndingWithChatCompletions() throws Exception {
        mockResponseBody = """
                {
                  "choices": [
                    {
                      "message": {
                        "content": "[{\\"title\\": \\"PetCare 1\\", \\"description\\": \\"Desc 1\\"}]"
                      }
                    }
                  ]
                }
                """;

        OpenAiPetCareService service = new OpenAiPetCareService(serverUrl + "/chat/completions", "valid-key", null);
        List<AiGeneratedPetCare> petCares = service.generatePetCares("Rencana belajar");
        assertEquals(1, petCares.size());
    }

    @Test
    void parsesPetNameAndPetType() throws Exception {
        mockResponseBody = """
                {
                  "choices": [
                    {
                      "message": {
                        "content": "[{\\"petName\\": \\" Mimi \\", \\"petType\\": \\"Kucing Persia\\", \\"title\\": \\"Vaksin pertama\\", \\"description\\": \\"Usia 8 minggu\\"}]"
                      }
                    }
                  ]
                }
                """;

        OpenAiPetCareService service = new OpenAiPetCareService(serverUrl, "valid-key", "test-model");
        List<AiGeneratedPetCare> items = service.generatePetCares("Jadwal perawatan kucing Persia umur 3 bulan");
        assertEquals(1, items.size());
        assertEquals("Mimi", items.get(0).petName());
        assertEquals("Kucing Persia", items.get(0).petType());
        assertEquals("Vaksin pertama", items.get(0).title());
        assertEquals("Usia 8 minggu", items.get(0).description());
    }

    @Test
    void rejectsInvalidInputs() {
        OpenAiPetCareService service = new OpenAiPetCareService("http://localhost", "valid-key", "model");
        assertThrows(ValidationException.class, () -> service.generatePetCares((String) null));
        assertThrows(ValidationException.class, () -> service.generatePetCares("   "));

        OpenAiPetCareService nullEndpoint = new OpenAiPetCareService(null, "valid-key", "model");
        assertThrows(ValidationException.class, () -> nullEndpoint.generatePetCares("Prompt"));

        OpenAiPetCareService blankEndpoint = new OpenAiPetCareService("   ", "valid-key", "model");
        assertThrows(ValidationException.class, () -> blankEndpoint.generatePetCares("Prompt"));

        OpenAiPetCareService nullKey = new OpenAiPetCareService("http://localhost", null, "model");
        assertThrows(ValidationException.class, () -> nullKey.generatePetCares("Prompt"));

        OpenAiPetCareService blankKey = new OpenAiPetCareService("http://localhost", "   ", "model");
        assertThrows(ValidationException.class, () -> blankKey.generatePetCares("Prompt"));
    }

    @Test
    void throwsOnHttpError() {
        mockResponseCode = 500;
        mockResponseBody = "Internal Server Error";

        OpenAiPetCareService service = new OpenAiPetCareService(serverUrl, "valid-key", "test-model");
        DomainException ex = assertThrows(DomainException.class, () -> service.generatePetCares("Rencana"));
        assertNotNull(ex.getMessage());
    }

    @Test
    void throwsOnMissingChoicesOrEmptyContent() {
        OpenAiPetCareService service = new OpenAiPetCareService(serverUrl, "valid-key", "test-model");

        mockResponseBody = "{}";
        assertThrows(DomainException.class, () -> service.generatePetCares("Rencana"));

        mockResponseBody = "{\"choices\": []}";
        assertThrows(DomainException.class, () -> service.generatePetCares("Rencana"));

        mockResponseBody = "{\"choices\": [{}]}";
        assertThrows(DomainException.class, () -> service.generatePetCares("Rencana"));

        mockResponseBody = "{\"choices\": [{\"message\": {}}]}";
        assertThrows(DomainException.class, () -> service.generatePetCares("Rencana"));
    }

    @Test
    void throwsWhenContentIsNotJsonArrayOrEmptyResults() {
        OpenAiPetCareService service = new OpenAiPetCareService(serverUrl, "valid-key", "test-model");

        mockResponseBody = "{\"choices\": [{\"message\": {\"content\": \"{\\\"single\\\": 1}\"}}]}";
        assertThrows(DomainException.class, () -> service.generatePetCares("Rencana"));

        mockResponseBody = "{\"choices\": [{\"message\": {\"content\": \"[{\\\"title\\\": \\\"\\\"}]\"}}]}";
        assertThrows(DomainException.class, () -> service.generatePetCares("Rencana"));

        mockResponseBody = "{\"choices\": [{\"message\": {\"content\": \"invalid json syntax\"}}]}";
        assertThrows(DomainException.class, () -> service.generatePetCares("Rencana"));
    }

    @Test
    void handlesHttpClientExceptions() throws Exception {
        HttpClient mockClient = mock(HttpClient.class);
        when(mockClient.send(any(HttpRequest.class), any()))
                .thenThrow(new IOException("Connection refused"));

        OpenAiPetCareService service = new OpenAiPetCareService("http://localhost:1234", "key", "model", mockClient, new ObjectMapper());
        assertThrows(DomainException.class, () -> service.generatePetCares("Prompt"));

        when(mockClient.send(any(HttpRequest.class), any()))
                .thenThrow(new InterruptedException("Interrupted"));
        assertThrows(DomainException.class, () -> service.generatePetCares("Prompt"));
    }

    @Test
    void handlesSerializationError() {
        ObjectMapper mockMapper = mock(ObjectMapper.class);
        when(mockMapper.writeValueAsString(any())).thenThrow(new RuntimeException("Serialization failure"));

        OpenAiPetCareService service = new OpenAiPetCareService("http://localhost:1234", "key", "model", HttpClient.newHttpClient(), mockMapper);
        assertThrows(DomainException.class, () -> service.generatePetCares("Prompt"));
    }

    @Test
    void spreadsDueDatesFromTomorrowMorningAndParsesRecurrence() throws Exception {
        String content = "[{\"title\":\"A\",\"recurrence\":\"weekly\"},"
                + "{\"title\":\"B\",\"recurrence\":\"???\"},"
                + "{\"title\":\"C\",\"recurrence\":\"MONTHLY\"},"
                + "{\"title\":\"D\"},{\"title\":\"E\"}]";
        mockResponseBody = new ObjectMapper().writeValueAsString(
                Map.of("choices", List.of(Map.of("message", Map.of("content", content)))));

        OpenAiPetCareService service = new OpenAiPetCareService(serverUrl, "valid-key", "test-model");
        List<AiGeneratedPetCare> items = service.generatePetCares("Jadwal");

        assertEquals(5, items.size());
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        assertEquals(tomorrow.atTime(8, 0), items.get(0).dueDate());
        assertEquals(tomorrow.plusDays(1).atTime(8, 0), items.get(1).dueDate());
        assertEquals(tomorrow.plusDays(3).atTime(8, 0), items.get(2).dueDate());
        assertEquals(tomorrow.plusDays(7).atTime(8, 0), items.get(3).dueDate());
        assertEquals(tomorrow.plusDays(14).atTime(8, 0), items.get(4).dueDate());
        assertEquals(Recurrence.WEEKLY, items.get(0).recurrence());
        assertEquals(Recurrence.NONE, items.get(1).recurrence());
        assertEquals(Recurrence.MONTHLY, items.get(2).recurrence());
        assertTrue(items.stream().noneMatch(item -> item.dueDate().isBefore(java.time.LocalDateTime.now())));
    }

    @Test
    void structuredRequestKeepsUserPetNameAndTypeAndShortensTitles() throws Exception {
        String content = "[{\"petName\":\"Tebakan AI\",\"petType\":\"Hewan\","
                + "\"title\":\"Berikan makan dan minum tiga kali sehari\",\"description\":\"Detail panjang\","
                + "\"recurrence\":\"DAILY\"}]";
        mockResponseBody = new ObjectMapper().writeValueAsString(
                Map.of("choices", List.of(Map.of("message", Map.of("content", content)))));

        OpenAiPetCareService service = new OpenAiPetCareService(serverUrl, "valid-key", "test-model");
        List<AiGeneratedPetCare> items = service.generatePetCares(
                new org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCareAiRequest(
                        "Mochi", "Kucing Persia", "3 bulan", "Perawatan Harian"));

        assertEquals(1, items.size());
        assertEquals("Mochi", items.get(0).petName());
        assertEquals("Kucing Persia", items.get(0).petType());
        assertEquals("Berikan makan dan minum", items.get(0).title());
        assertEquals("Detail panjang", items.get(0).description());
        assertEquals(Recurrence.DAILY, items.get(0).recurrence());

        org.junit.jupiter.api.Assertions.assertThrows(
                org.delcom.ifs25045proyekpbo2026springboot.domain.exception.ValidationException.class,
                () -> service.generatePetCares(
                        new org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCareAiRequest("", "Kucing", "", "")));
        org.junit.jupiter.api.Assertions.assertThrows(
                org.delcom.ifs25045proyekpbo2026springboot.domain.exception.ValidationException.class,
                () -> service.generatePetCares(
                        new org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCareAiRequest("Mochi", " ", "", "")));
        org.junit.jupiter.api.Assertions.assertThrows(
                org.delcom.ifs25045proyekpbo2026springboot.domain.exception.ValidationException.class,
                () -> service.generatePetCares(
                        (org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCareAiRequest) null));
    }

    @Test
    void shortenTitleKeepsAtMostFourWords() {
        assertEquals("Sikat Bulu", OpenAiPetCareService.shortenTitle("Sikat Bulu"));
        assertEquals("a b c d", OpenAiPetCareService.shortenTitle("a b c d e f"));
    }
}
