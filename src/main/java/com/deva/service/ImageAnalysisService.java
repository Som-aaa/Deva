package com.deva.service;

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
import java.util.*;

/**
 * Service to analyze medication tablet images using OpenAI Vision API.
 */
@Service
public class ImageAnalysisService {
    
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();
    private final String apiUrl;
    private final String apiKey;
    private final String visionModel;
    private final boolean debugMode;
    
    private static final String MEDICATION_ANALYSIS_PROMPT = 
        "You are a medication information assistant. Analyze this image of a medication tablet/package and extract the following information:\n\n" +
        "1. **Medication Name**: The brand name or generic name of the medication\n" +
        "2. **Active Ingredient(s)**: Main active ingredients listed\n" +
        "3. **Manufacturing Company**: Company name that manufactured the medication\n" +
        "4. **Dosage/Strength**: Dosage information (e.g., 500mg, 10mg)\n" +
        "5. **Usage/Indications**: What this medication is used for (purpose, conditions it treats)\n" +
        "6. **Manufacturing Date**: If visible on the package/tablet\n" +
        "7. **Expiry Date**: If visible on the package/tablet\n" +
        "8. **Dosage Instructions**: How to take it (if mentioned)\n" +
        "9. **Any Warnings or Precautions**: Important warnings if visible\n\n" +
        "Format your response clearly with each piece of information labeled. " +
        "If any information is not visible in the image, clearly state 'Not visible in image' for that item. " +
        "Be accurate and only report what you can actually see in the image.";

    public ImageAnalysisService(
            @Value("${openai.api.key}") String apiKey,
            @Value("${openai.api.url}") String apiUrl,
            @Value("${openai.api.vision-model:gpt-4o}") String visionModel,
            @Value("${deva.debug:false}") boolean debugMode) {
        this.apiKey = apiKey;
        this.apiUrl = apiUrl;
        this.visionModel = visionModel;
        this.debugMode = debugMode;
    }

    /**
     * Analyzes a medication image using OpenAI Vision API.
     * 
     * @param imageBase64 Base64 encoded image data
     * @return Formatted medication information
     */
    public String analyzeMedicationImage(String imageBase64) {
        if (apiKey == null || apiKey.isBlank() || apiKey.contains("YOUR_OPENAI_API_KEY_HERE")) {
            return "OpenAI API key not configured. Please set the OPENAI_API_KEY environment variable or configure it in application.properties. See SECURITY.md for instructions.";
        }

        try {
            // Build messages array with image
            List<Map<String, Object>> messages = new ArrayList<>();
            
            Map<String, Object> userMessage = new HashMap<>();
            List<Map<String, Object>> content = new ArrayList<>();
            
            // Add text content
            Map<String, Object> textContent = new HashMap<>();
            textContent.put("type", "text");
            textContent.put("text", MEDICATION_ANALYSIS_PROMPT);
            content.add(textContent);
            
            // Add image content
            Map<String, Object> imageContent = new HashMap<>();
            imageContent.put("type", "image_url");
            Map<String, String> imageUrl = new HashMap<>();
            imageUrl.put("url", "data:image/jpeg;base64," + imageBase64);
            imageContent.put("image_url", imageUrl);
            content.add(imageContent);
            
            userMessage.put("role", "user");
            userMessage.put("content", content);
            messages.add(userMessage);
            
            // Build payload
            Map<String, Object> payload = new HashMap<>();
            payload.put("model", visionModel);
            payload.put("messages", messages);
            payload.put("max_tokens", 1000);
            
            String body = mapper.writeValueAsString(payload);
            
            if (debugMode) {
                System.out.println("🔍 Analyzing medication image with Vision API...");
            }
            
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .timeout(Duration.ofSeconds(60))
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> res = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            
            if (res.statusCode() >= 200 && res.statusCode() < 300) {
                JsonNode root = mapper.readTree(res.body());
                JsonNode choices = root.path("choices");
                if (choices.isArray() && choices.size() > 0) {
                    JsonNode choice = choices.get(0);
                    JsonNode message = choice.path("message");
                    if (message != null && message.has("content")) {
                        String analysis = message.path("content").asText();
                        if (debugMode) {
                            System.out.println("✅ Image analysis completed");
                        }
                        return formatMedicationInfo(analysis);
                    }
                }
                return "I apologize, but I couldn't analyze the image. Please try again with a clearer image.";
            } else {
                String errorBody = res.body();
                return "Error analyzing image: " + res.statusCode() + ". " + 
                       (errorBody != null && errorBody.length() > 200 
                        ? errorBody.substring(0, 200) 
                        : errorBody);
            }
        } catch (IOException e) {
            return "Error communicating with image analysis service: " + e.getMessage();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "Request was interrupted. Please try again.";
        } catch (Exception e) {
            return "Unexpected error: " + e.getMessage();
        }
    }
    
    /**
     * Formats the medication information for better display.
     */
    private String formatMedicationInfo(String analysis) {
        // Add header
        StringBuilder formatted = new StringBuilder();
        formatted.append("📋 **Medication Information:**\n\n");
        formatted.append(analysis);
        formatted.append("\n\n⚠️ **Important:** This information is extracted from the image. ");
        formatted.append("Always verify with a healthcare professional before taking any medication. ");
        formatted.append("If you have questions about dosage, interactions, or usage, consult your doctor or pharmacist.");
        
        return formatted.toString();
    }
}

