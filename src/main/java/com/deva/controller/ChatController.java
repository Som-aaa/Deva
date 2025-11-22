package com.deva.controller;

import com.deva.model.ApiResponse;
import com.deva.model.ImageAnalysisRequest;
import com.deva.model.MessageRequest;
import com.deva.model.SeverityRequest;
import com.deva.service.ImageAnalysisService;
import com.deva.service.OpenAIService;
import com.deva.service.PlacesService;
import com.deva.service.RemedyService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ChatController {

    private final OpenAIService openAIService;
    private final PlacesService placesService;
    private final RemedyService remedyService;
    private final ImageAnalysisService imageAnalysisService;

    public ChatController(OpenAIService openAIService, PlacesService placesService, 
                         RemedyService remedyService, ImageAnalysisService imageAnalysisService) {
        this.openAIService = openAIService;
        this.placesService = placesService;
        this.remedyService = remedyService;
        this.imageAnalysisService = imageAnalysisService;
    }

    @PostMapping("/message")
    public ResponseEntity<ApiResponse> message(@RequestBody MessageRequest req) {
        // forward to OpenAI wrapper (system prompt added inside service)
        String reply = openAIService.chatReply(req.getSessionId(), req.getMessage(), req.getGeo());
        ApiResponse resp = new ApiResponse(reply);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/severity")
    public ResponseEntity<ApiResponse> severity(@RequestBody SeverityRequest req) {
        int rating = req.getRating();
        String category;
        // Updated severity categories: 1-2 Minor, 3-5 Medium, 6-7 Major, 8-10 Emergency
        if (rating <= 2) category = "Minor";
        else if (rating <= 5) category = "Medium";
        else if (rating <= 7) category = "Major";
        else category = "Emergency";

        String guidance;
        switch (category) {
            case "Minor": 
                guidance = "This sounds minor. Monitor symptoms and seek care if they worsen."; 
                break;
            case "Medium": 
                // For medium severity (3-5), provide basic remedies with some tablets if age is provided
                if (req.getAge() != null && req.getAge() > 0 && req.getSymptom() != null && !req.getSymptom().trim().isEmpty()) {
                    String remedies = remedyService.getBasicRemedies(req.getSymptom(), req.getAge());
                    guidance = "This is a moderate concern. Consider consulting a doctor soon.\n\n" + remedies;
                } else {
                    guidance = "This is a moderate concern. Consider consulting a doctor soon. If you'd like general wellness suggestions, please provide your age and the symptom you're experiencing.";
                }
                break;
            case "Major": 
                // For major severity (6-7), provide full detailed remedies if age is provided
                if (req.getAge() != null && req.getAge() > 0 && req.getSymptom() != null && !req.getSymptom().trim().isEmpty()) {
                    String remedies = remedyService.getFullRemedies(req.getSymptom(), req.getAge());
                    guidance = "This is a significant concern. Please schedule an appointment quickly.\n\n" + remedies;
                } else {
                    guidance = "This is a significant concern. Please schedule an appointment quickly. If you'd like detailed wellness suggestions, please provide your age and the symptom you're experiencing.";
                }
                break;
            default: 
                guidance = "This sounds like an emergency. Please go to the nearest hospital immediately."; 
                break;
        }

        ApiResponse resp = new ApiResponse(guidance);

        if ("Emergency".equals(category)) {
            // fetch nearby hospitals (geo optional)
            List<?> hospitals = placesService.findNearbyHospitals(req.getGeoLat(), req.getGeoLon());
            resp.setExtra(hospitals);
        }

        resp.setCategory(category);
        return ResponseEntity.ok(resp);
    }
    
    /**
     * Endpoint to get remedies when age is provided after severity rating
     */
    @PostMapping("/remedies")
    public ResponseEntity<ApiResponse> getRemedies(@RequestBody Map<String, Object> request) {
        String symptom = (String) request.get("symptom");
        Integer age = null;
        if (request.get("age") instanceof Number) {
            age = ((Number) request.get("age")).intValue();
        }
        
        if (symptom == null || symptom.trim().isEmpty() || age == null || age <= 0) {
            ApiResponse resp = new ApiResponse("Please provide both symptom and age to receive wellness suggestions.");
            return ResponseEntity.ok(resp);
        }
        
        String remedies = remedyService.getFormattedRemedies(symptom, age);
        ApiResponse resp = new ApiResponse("Here are some general wellness suggestions:\n\n" + remedies);
        return ResponseEntity.ok(resp);
    }
    
    /**
     * Endpoint to analyze medication tablet images
     */
    @PostMapping("/analyze-image")
    public ResponseEntity<ApiResponse> analyzeImage(@RequestBody ImageAnalysisRequest request) {
        if (request.getImageBase64() == null || request.getImageBase64().trim().isEmpty()) {
            ApiResponse resp = new ApiResponse("Please provide an image to analyze.");
            return ResponseEntity.badRequest().body(resp);
        }
        
        String analysis = imageAnalysisService.analyzeMedicationImage(request.getImageBase64());
        ApiResponse resp = new ApiResponse(analysis);
        return ResponseEntity.ok(resp);
    }
}
