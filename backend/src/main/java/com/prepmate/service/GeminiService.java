package com.prepmate.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class GeminiService {

    private static final Logger log = LoggerFactory.getLogger(GeminiService.class);

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String apiKey;
    private final String model;

    public GeminiService(
            ObjectMapper objectMapper,
            @Value("${app.gemini.api-key:}") String apiKey,
            @Value("${app.gemini.model:gemini-3.5-flash-lite}") String model
    ) {
        this.restClient = RestClient.create("https://generativelanguage.googleapis.com");
        this.objectMapper = objectMapper;
        this.apiKey = apiKey;
        this.model = model;
    }

    public String generateText(String prompt) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "GEMINI_API_KEY is not configured on the backend server. "
                            + "Set GEMINI_API_KEY in your environment variables to enable AI features."
            );
        }

        Map<String, Object> body = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(Map.of("text", prompt)))
                )
        );

        Set<String> candidateModels = new LinkedHashSet<>();
        candidateModels.add(model);
        candidateModels.add("gemini-flash-lite-latest");
        candidateModels.add("gemini-flash-latest");
        candidateModels.add("gemini-3.1-flash-lite");
        candidateModels.add("gemini-3.5-flash");

        String lastError = "Gemini API request failed.";

        for (String targetModel : candidateModels) {
            try {
                String raw = restClient.post()
                        .uri("/v1beta/models/{model}:generateContent", targetModel)
                        .header("x-goog-api-key", apiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(body)
                        .retrieve()
                        .body(String.class);

                JsonNode root = objectMapper.readTree(raw);
                JsonNode textNode = root.path("candidates").path(0)
                        .path("content").path("parts").path(0).path("text");
                String text = textNode.asString("");
                if (!textNode.isMissingNode() && !text.isBlank()) {
                    return text;
                }
                lastError = "Gemini API returned an empty response.";
            } catch (RestClientResponseException ex) {
                int status = ex.getStatusCode().value();
                String detail = extractGoogleErrorMessage(ex.getResponseBodyAsString(), ex.getStatusText());
                log.warn("Gemini model {} returned HTTP {}: {}", targetModel, status, detail);
                lastError = "Gemini API error (" + status + "): " + detail;

                // Retry with next real Gemini model only on transient capacity/rate-limit or model availability errors
                if (status != 503 && status != 429 && status != 404) {
                    throw new IllegalStateException(lastError);
                }
            } catch (Exception ex) {
                log.error("Gemini API call error on model {}", targetModel, ex);
                throw new IllegalStateException("Unable to reach Gemini API: " + ex.getMessage());
            }
        }

        throw new IllegalStateException(lastError);
    }

    private String extractGoogleErrorMessage(String rawBody, String fallback) {
        try {
            if (rawBody != null && !rawBody.isBlank()) {
                JsonNode err = objectMapper.readTree(rawBody).path("error").path("message");
                String msg = err.asString("");
                if (!msg.isBlank()) {
                    return msg;
                }
            }
        } catch (Exception ignored) {}
        return fallback != null ? fallback : "Unknown error";
    }
}
