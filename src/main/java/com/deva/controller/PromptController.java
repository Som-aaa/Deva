package com.deva.controller;

import com.deva.util.PromptUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * REST Controller to view the prompt being used by Deva.
 * Useful for debugging and verifying the prompt configuration.
 */
@RestController
@RequestMapping("/api/prompt")
public class PromptController {
    
    private final PromptUtil promptUtil;
    
    public PromptController(PromptUtil promptUtil) {
        this.promptUtil = promptUtil;
    }

    /**
     * GET /api/prompt
     * Returns the current master prompt being used.
     */
    @GetMapping
    public ResponseEntity<Map<String, String>> getPrompt() {
        Map<String, String> response = new HashMap<>();
        response.put("prompt", promptUtil.getMasterPrompt());
        response.put("source", "PromptUtil");
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/prompt/formatted
     * Returns the prompt with line numbers for easier reading.
     */
    @GetMapping("/formatted")
    public ResponseEntity<Map<String, String>> getFormattedPrompt() {
        Map<String, String> response = new HashMap<>();
        response.put("prompt", promptUtil.getFormattedPrompt());
        response.put("source", "PromptUtil (formatted)");
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/prompt/default
     * Returns the default prompt (fallback).
     */
    @GetMapping("/default")
    public ResponseEntity<Map<String, String>> getDefaultPrompt() {
        Map<String, String> response = new HashMap<>();
        response.put("prompt", promptUtil.getDefaultPrompt());
        response.put("source", "Default (hardcoded)");
        return ResponseEntity.ok(response);
    }
}

