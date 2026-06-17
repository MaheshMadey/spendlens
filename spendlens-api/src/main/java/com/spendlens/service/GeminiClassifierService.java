package com.spendlens.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GeminiClassifierService {

    private static final Logger log = LoggerFactory.getLogger(GeminiClassifierService.class);
    private static final int BATCH_SIZE = 20;
    private static final String MODEL = "gemini-2.0-flash";

    private final String apiKey;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    private static final List<String> CATEGORIES = List.of(
            "Food & Dining", "Transport", "Shopping", "Bills & Utilities",
            "Entertainment", "Health & Wellness", "Education", "Travel",
            "Salary & Income", "Investments & Savings", "Other");

    public GeminiClassifierService(@Value("${gemini.api.key}") String apiKey) {
        this.apiKey = apiKey;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .build();
        this.objectMapper = new ObjectMapper();
    }

    public Map<String, String> classifyBatch(List<String> merchants) {
        Map<String, String> results = new HashMap<>();
        List<List<String>> batches = partition(merchants, BATCH_SIZE);

        for (List<String> batch : batches) {
            try {
                results.putAll(callGemini(batch));
            } catch (Exception e) {
                log.warn("Gemini classification failed for batch, using Other: {}", e.getMessage());
                batch.forEach(m -> results.put(m, "Other"));
            }
        }
        return results;
    }

    private Map<String, String> callGemini(List<String> merchants) throws Exception {
        String prompt = buildPrompt(merchants);
        String url = "https://generativelanguage.googleapis.com/v1beta/models/" + MODEL
                + ":generateContent?key=" + apiKey;

        Map<String, Object> body = Map.of(
                "contents", List.of(Map.of(
                        "parts", List.of(Map.of("text", prompt)))));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                .timeout(Duration.ofSeconds(30))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return parseGeminiResponse(response.body(), merchants);
    }

    private String buildPrompt(List<String> merchants) {
        String cats = String.join(", ", CATEGORIES);
        StringBuilder sb = new StringBuilder();
        sb.append("Classify each merchant into exactly one category from: [").append(cats).append("]\n");
        sb.append("Return JSON object mapping merchant name to category.\n");
        sb.append("Merchants:\n");
        for (int i = 0; i < merchants.size(); i++) {
            sb.append(i + 1).append(". ").append(merchants.get(i)).append("\n");
        }
        return sb.toString();
    }

    private Map<String, String> parseGeminiResponse(String responseBody, List<String> merchants) {
        Map<String, String> result = new HashMap<>();
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            String text = root.at("/candidates/0/content/parts/0/text").asText();
            int start = text.indexOf('{');
            int end = text.lastIndexOf('}');
            if (start >= 0 && end > start) {
                JsonNode json = objectMapper.readTree(text.substring(start, end + 1));
                json.fields().forEachRemaining(e -> {
                    String cat = e.getValue().asText();
                    if (CATEGORIES.contains(cat)) {
                        result.put(e.getKey(), cat);
                    }
                });
            }
        } catch (Exception e) {
            log.warn("Failed to parse Gemini response: {}", e.getMessage());
        }
        merchants.forEach(m -> result.putIfAbsent(m, "Other"));
        return result;
    }

    private <T> List<List<T>> partition(List<T> list, int size) {
        List<List<T>> partitions = new ArrayList<>();
        for (int i = 0; i < list.size(); i += size) {
            partitions.add(list.subList(i, Math.min(i + size, list.size())));
        }
        return partitions;
    }
}
