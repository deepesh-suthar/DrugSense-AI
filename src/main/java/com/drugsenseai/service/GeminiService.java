package com.drugsenseai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Service
public class GeminiService {

    private final String geminiApiKey;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String geminiApiUrl;

    public GeminiService(@Value("${gemini.api.key}") String geminiApiKey) {
        this.geminiApiKey = geminiApiKey;
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
        // The final fix is to use a model name that is on your list
        this.geminiApiUrl = "https://generativelanguage.googleapis.com/v1/models/gemini-2.5-flash:generateContent?key=" + this.geminiApiKey;
    }

    public String generateResponse(String prompt) {
        if (prompt == null || prompt.isBlank()) {
            return "";
        }

        try {
            String escapedPrompt = prompt.replace("\"", "\\\"");
            String requestBody = String.format("""
                {
                  "contents": [{
                    "parts":[{
                      "text": "%s"
                    }]
                  }]
                }
                """, escapedPrompt);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(geminiApiUrl))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                return "Error from Gemini API: " + response.body();
            }

            JsonNode root = objectMapper.readTree(response.body());

            if (root.has("candidates") && root.get("candidates").isArray() && !root.get("candidates").isEmpty()) {
                JsonNode firstCandidate = root.get("candidates").get(0);
                JsonNode parts = firstCandidate.path("content").path("parts");
                if (parts.isArray() && !parts.isEmpty()) {
                    return parts.get(0).path("text").asText().trim();
                }
            }

            if (root.has("promptFeedback") && root.get("promptFeedback").has("blockReason")) {
                return "Response blocked by safety settings: " + root.get("promptFeedback").get("blockReason").asText();
            }

            return "No content generated or response was blocked.";

        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            return "Error while calling Gemini API: " + e.getMessage();
        }
    }
}