package com.deva.service;

import com.deva.util.OpenAIUtil;
import com.deva.util.PromptUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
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
public class OpenAIService {
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();
    private final String apiUrl;
    private final String apiKey;
    private final String model;
    private final double temperature;
    private final int maxTokens;
    private final PromptUtil promptUtil;
    private final OpenAIUtil openAIUtil;
    private final ConversationService conversationService;
    private final boolean debugMode;

    public OpenAIService(
            PromptUtil promptUtil, 
            OpenAIUtil openAIUtil,
            ConversationService conversationService,
            @Value("${openai.api.key}") String apiKey,
            @Value("${openai.api.url}") String apiUrl,
            @Value("${openai.api.model}") String model,
            @Value("${openai.api.temperature:0.7}") double temperature,
            @Value("${openai.api.max-tokens:500}") int maxTokens,
            @Value("${deva.debug:false}") boolean debugMode) {
        this.promptUtil = promptUtil;
        this.openAIUtil = openAIUtil;
        this.conversationService = conversationService;
        this.apiKey = apiKey;
        this.apiUrl = apiUrl;
        this.model = model;
        this.temperature = temperature;
        this.maxTokens = maxTokens;
        this.debugMode = debugMode;
        
        if (debugMode) {
            System.out.println("🔍 DEBUG MODE ENABLED - OpenAI requests will be logged");
            System.out.println("📝 Configuration loaded from application.properties");
            System.out.println("   API URL: " + apiUrl);
            System.out.println("   Model: " + model);
            System.out.println("   Temperature: " + temperature);
            System.out.println("   Max Tokens: " + maxTokens);
        }
    }

    public String chatReply(String sessionId, String userMessage, Map<String, Object> geo) {
        if (apiKey == null || apiKey.isBlank() || apiKey.contains("YOUR_OPENAI_API_KEY_HERE")) {
            return "OpenAI API key not configured. Please set the OPENAI_API_KEY environment variable or configure it in application.properties. See SECURITY.md for instructions.";
        }

        try {
            // Get the master prompt from PromptUtil
            String systemPrompt = promptUtil.getMasterPrompt();
            
            // Add user message to conversation history
            conversationService.addMessage(sessionId, "user", userMessage);
            
            // Build messages array with system prompt and conversation history
            List<Map<String, String>> messages = new ArrayList<>();
            
            // Add system prompt
            Map<String, String> systemMsg = new HashMap<>();
            systemMsg.put("role", "system");
            systemMsg.put("content", systemPrompt);
            messages.add(systemMsg);
            
            // Add conversation history (all previous messages)
            List<Map<String, String>> history = conversationService.getUserMessages(sessionId);
            messages.addAll(history);
            
            // Debug logging if enabled
            if (debugMode) {
                openAIUtil.printSystemPrompt(systemPrompt);
                openAIUtil.printUserMessage(userMessage);
                System.out.println("📚 Conversation history: " + history.size() + " previous messages");
            }
            
            // Build payload with conversation history
            Map<String, Object> payload = new HashMap<>();
            payload.put("model", model);
            payload.put("messages", messages);
            payload.put("temperature", temperature);
            payload.put("max_tokens", maxTokens);
            
            String body = mapper.writeValueAsString(payload);
            
            if (debugMode) {
                System.out.println("📤 Request payload: " + body.substring(0, Math.min(500, body.length())) + "...");
            }

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .timeout(Duration.ofSeconds(30))
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> res = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            
            // Debug logging for response if enabled
            if (debugMode) {
                openAIUtil.printResponse(res.body());
            }
            
            if (res.statusCode() >= 200 && res.statusCode() < 300) {
                JsonNode root = mapper.readTree(res.body());
                JsonNode choices = root.path("choices");
                if (choices.isArray() && choices.size() > 0) {
                    JsonNode choice = choices.get(0);
                    JsonNode message = choice.path("message");
                    if (message != null && message.has("content")) {
                        String content = message.path("content").asText();
                        
                        // Add assistant response to conversation history
                        conversationService.addMessage(sessionId, "assistant", content);
                        
                        if (debugMode) {
                            System.out.println("✅ Extracted response: " + content.substring(0, Math.min(100, content.length())) + "...");
                        }
                        return content;
                    }
                }
                return "I apologize, but I didn't receive a proper response. Please try again.";
            } else {
                String errorBody = res.body();
                return "OpenAI API error: " + res.statusCode() + ". " + 
                       (errorBody != null && errorBody.length() > 200 
                        ? errorBody.substring(0, 200) 
                        : errorBody);
            }
        } catch (IOException e) {
            return "Error communicating with OpenAI service: " + e.getMessage();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "Request was interrupted. Please try again.";
        } catch (Exception e) {
            return "Unexpected error: " + e.getMessage();
        }
    }
}
