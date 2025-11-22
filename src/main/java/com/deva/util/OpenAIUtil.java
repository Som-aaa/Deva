package com.deva.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Utility class to view and format OpenAI API requests and responses.
 * This helps with debugging and understanding what is being sent to OpenAI.
 */
@Component
public class OpenAIUtil {
    
    private final ObjectMapper mapper;
    
    public OpenAIUtil() {
        this.mapper = new ObjectMapper();
        this.mapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    /**
     * Formats and prints the complete request payload that will be sent to OpenAI.
     * 
     * @param model The model name (e.g., "gpt-4o-mini")
     * @param systemPrompt The system prompt
     * @param userMessage The user message
     * @param temperature Temperature setting
     * @param maxTokens Max tokens setting
     */
    public void printRequestPayload(String model, String systemPrompt, String userMessage, 
                                   double temperature, int maxTokens) {
        try {
            Map<String, Object> payload = buildPayload(model, systemPrompt, userMessage, temperature, maxTokens);
            String json = mapper.writeValueAsString(payload);
            
            System.out.println("\n" + "=".repeat(80));
            System.out.println("OPENAI API REQUEST PAYLOAD:");
            System.out.println("=".repeat(80));
            System.out.println(json);
            System.out.println("=".repeat(80) + "\n");
        } catch (Exception e) {
            System.err.println("Error formatting request payload: " + e.getMessage());
        }
    }

    /**
     * Builds the request payload map that will be sent to OpenAI.
     * 
     * @param model The model name
     * @param systemPrompt The system prompt
     * @param userMessage The user message
     * @param temperature Temperature setting
     * @param maxTokens Max tokens setting
     * @return Map representing the request payload
     */
    public Map<String, Object> buildPayload(String model, String systemPrompt, String userMessage,
                                            double temperature, int maxTokens) {
        Map<String, Object> payload = new java.util.HashMap<>();
        payload.put("model", model);
        
        List<Map<String, String>> messages = new java.util.ArrayList<>();
        
        Map<String, String> systemMsg = new java.util.HashMap<>();
        systemMsg.put("role", "system");
        systemMsg.put("content", systemPrompt);
        messages.add(systemMsg);
        
        Map<String, String> userMsg = new java.util.HashMap<>();
        userMsg.put("role", "user");
        userMsg.put("content", userMessage);
        messages.add(userMsg);
        
        payload.put("messages", messages);
        payload.put("temperature", temperature);
        payload.put("max_tokens", maxTokens);
        
        return payload;
    }

    /**
     * Gets a formatted string representation of the request payload.
     * 
     * @param model The model name
     * @param systemPrompt The system prompt
     * @param userMessage The user message
     * @param temperature Temperature setting
     * @param maxTokens Max tokens setting
     * @return Formatted JSON string
     */
    public String getFormattedRequestPayload(String model, String systemPrompt, String userMessage,
                                            double temperature, int maxTokens) {
        try {
            Map<String, Object> payload = buildPayload(model, systemPrompt, userMessage, temperature, maxTokens);
            return mapper.writeValueAsString(payload);
        } catch (Exception e) {
            return "Error formatting payload: " + e.getMessage();
        }
    }

    /**
     * Prints just the system prompt that will be sent to OpenAI.
     * 
     * @param systemPrompt The system prompt
     */
    public void printSystemPrompt(String systemPrompt) {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("SYSTEM PROMPT BEING SENT TO OPENAI:");
        System.out.println("=".repeat(80));
        System.out.println(systemPrompt);
        System.out.println("=".repeat(80) + "\n");
    }

    /**
     * Prints the user message that will be sent to OpenAI.
     * 
     * @param userMessage The user message
     */
    public void printUserMessage(String userMessage) {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("USER MESSAGE BEING SENT TO OPENAI:");
        System.out.println("=".repeat(80));
        System.out.println(userMessage);
        System.out.println("=".repeat(80) + "\n");
    }

    /**
     * Prints a summary of the request (without full payload).
     * 
     * @param model The model name
     * @param systemPromptLength Length of system prompt
     * @param userMessageLength Length of user message
     * @param temperature Temperature setting
     * @param maxTokens Max tokens setting
     */
    public void printRequestSummary(String model, int systemPromptLength, int userMessageLength,
                                   double temperature, int maxTokens) {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("OPENAI API REQUEST SUMMARY:");
        System.out.println("=".repeat(80));
        System.out.println("Model: " + model);
        System.out.println("System Prompt Length: " + systemPromptLength + " characters");
        System.out.println("User Message Length: " + userMessageLength + " characters");
        System.out.println("Temperature: " + temperature);
        System.out.println("Max Tokens: " + maxTokens);
        System.out.println("=".repeat(80) + "\n");
    }

    /**
     * Formats and prints the response from OpenAI.
     * 
     * @param responseBody The raw response body from OpenAI
     */
    public void printResponse(String responseBody) {
        try {
            Object json = mapper.readValue(responseBody, Object.class);
            String formatted = mapper.writeValueAsString(json);
            
            System.out.println("\n" + "=".repeat(80));
            System.out.println("OPENAI API RESPONSE:");
            System.out.println("=".repeat(80));
            System.out.println(formatted);
            System.out.println("=".repeat(80) + "\n");
        } catch (Exception e) {
            System.out.println("\n" + "=".repeat(80));
            System.out.println("OPENAI API RESPONSE (RAW):");
            System.out.println("=".repeat(80));
            System.out.println(responseBody);
            System.out.println("=".repeat(80) + "\n");
        }
    }
}

