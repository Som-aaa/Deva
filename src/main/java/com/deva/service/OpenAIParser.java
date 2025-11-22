package com.deva.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Service
public class OpenAIParser {
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();
    private final String apiUrl;
    private final String apiKey;
    private final String model;
    private final String systemPrompt;

    public OpenAIParser() {
        this.apiUrl = System.getenv().getOrDefault("OPENAI_API_URL", "https://api.openai.com/v1/chat/completions");
        this.apiKey = System.getenv("OPENAI_API_KEY");
        this.model = System.getenv().getOrDefault("OPENAI_MODEL", "gpt-4o-mini");
        this.systemPrompt = loadSystemPrompt();
    }

    private String loadSystemPrompt() {
        try (InputStream is = getClass().getResourceAsStream("/openai_prompt.txt")) {
            if (is == null) return "You are Deva, a healthcare chatbot. Be empathetic, concise, and do not provide medical diagnoses or treatments.";
            try (BufferedReader r = new BufferedReader(new InputStreamReader(is))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = r.readLine()) != null) {
                    sb.append(line).append('\n');
                }
                return sb.toString().trim();
            }
        } catch (IOException e) {
            return "You are Deva, a healthcare chatbot. Be empathetic, concise, and do not provide medical diagnoses or treatments.";
        }
    }

    public String sendMessage(String sessionId, String userMessage, Map<String, Object> geo) {
        if (apiKey == null || apiKey.isBlank()) return "OpenAI API key not configured. Please set OPENAI_API_KEY environment variable.";

        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("model", model);

            // build messages array: system + user
            Map<String, String> sys = new HashMap<>();
            sys.put("role", "system");
            sys.put("content", systemPrompt);

            Map<String, String> user = new HashMap<>();
            user.put("role", "user");
            user.put("content", userMessage);

            Object[] messages = new Object[]{sys, user};
            payload.put("messages", messages);

            String body = mapper.writeValueAsString(payload);

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .timeout(Duration.ofSeconds(30))
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> res = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() >= 200 && res.statusCode() < 300) {
                JsonNode root = mapper.readTree(res.body());
                JsonNode choice = root.path("choices");
                if (choice.isArray() && choice.size() > 0) {
                    JsonNode msg = choice.get(0).path("message");
                    if (!msg.isMissingNode()) return msg.path("content").asText();
                }
                return "(no reply from AI)";
            } else {
                return "OpenAI API error: " + res.statusCode() + " - " + res.body();
            }
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            return "Error calling OpenAI: " + e.getMessage();
        }
    }

    /**
     * Utility to attempt to parse AI reply as JSON and return the JsonNode, or null.
     */
    public JsonNode tryParseJson(String text) {
        try {
            return mapper.readTree(text);
        } catch (IOException e) {
            return null;
        }
    }

    public String getSystemPrompt() { return systemPrompt; }
}
