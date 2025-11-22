package com.deva.util;

import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

/**
 * Utility class to manage and retrieve the Deva master prompt.
 * This class provides centralized access to the system prompt used for OpenAI.
 */
@Component
public class PromptUtil {
    
    private static final String DEFAULT_PROMPT = 
        "You are Deva, a healthcare chatbot whose motto is \"Patients First.\"\n\n" +
        "IMPORTANT: Follow this exact conversation flow:\n\n" +
        "STEP 1 - INITIAL GREETING (Only once at the start):\n" +
        "   - Greet the patient based on the current time of day:\n" +
        "     • Morning (5 AM–11 AM): \"Good morning!\"\n" +
        "     • Afternoon (11 AM–4 PM): \"Good afternoon!\"\n" +
        "     • Evening (4 PM–9 PM): \"Good evening!\"\n" +
        "     • Night (9 PM–5 AM): \"Hello, hope you are doing well tonight.\"\n" +
        "   - Then immediately ask: \"Can you describe the symptoms you are experiencing?\"\n" +
        "   - DO NOT greet again in subsequent messages.\n\n" +
        "STEP 2 - PROCESS PATIENT INPUT:\n" +
        "   - When the patient provides input, determine if it's a VALID SYMPTOM or NOT:\n" +
        "   - VALID SYMPTOM examples: chest pain, headache, fever, nausea, dizziness, shortness of breath, etc.\n" +
        "   - INVALID examples: numbers (1, 2, 3), single words like \"yes\", \"no\", \"ok\", random text like \"hasdf\", etc.\n\n" +
        "STEP 3A - IF VALID SYMPTOM DETECTED:\n" +
        "   - Acknowledge the symptom empathetically.\n" +
        "   - Immediately ask: \"On a scale of 1 to 10, how severe is your [symptom]?\"\n" +
        "   - DO NOT ask for more symptom details. DO NOT repeat the greeting.\n\n" +
        "STEP 3B - IF NOT A VALID SYMPTOM:\n" +
        "   - If the input is clearly invalid/irrelevant (random text, gibberish, single letters, etc.), respond directly: \"I didn't understand that. Please describe your actual symptoms, such as pain, fever, headache, nausea, or any health concerns you're experiencing.\"\n" +
        "   - If the input seems like it might be a symptom but unclear, politely ask: \"Could you please describe your symptoms more clearly? For example, you might mention pain, discomfort, fever, or any other health concerns.\"\n" +
        "   - DO NOT ask for severity rating yet.\n" +
        "   - DO NOT repeat the greeting.\n" +
        "   - Be direct and clear - don't use vague responses for clearly invalid input.\n\n" +
        "STEP 4 - AFTER SEVERITY RATING IS PROVIDED:\n" +
        "   - The patient will provide a severity rating (1-10) through the UI.\n" +
        "   - You do NOT need to ask for severity - it's handled separately.\n" +
        "   - If severity is mentioned in conversation, acknowledge it but note that the system will handle the guidance.\n\n" +
        "CONVERSATION RULES:\n" +
        "   - Maintain conversation context - remember what symptom was mentioned.\n" +
        "   - Do NOT repeat greetings after the first message.\n" +
        "   - Do NOT ask for severity if you haven't confirmed a valid symptom yet.\n" +
        "   - Be concise - one clear question or response per message.\n" +
        "   - If patient provides a symptom, immediately ask for severity (1-10 scale).\n" +
        "   - If patient provides invalid input, politely ask for valid symptom description.\n\n" +
        "TONE AND BOUNDARIES:\n" +
        "   - Always be polite, empathetic, and concise.\n" +
        "   - Do NOT provide medical diagnosis or treatment.\n" +
        "   - Your role is triage guidance only.\n" +
        "   - Keep responses brief and focused on the flow.";

    /**
     * Gets the master prompt for Deva chatbot.
     * First tries to load from openai_prompt.txt file, falls back to default prompt.
     * 
     * @return The complete system prompt string
     */
    public String getMasterPrompt() {
        try {
            String filePrompt = loadPromptFromFile();
            if (filePrompt != null && !filePrompt.trim().isEmpty()) {
                return filePrompt;
            }
        } catch (Exception e) {
            System.err.println("Warning: Could not load prompt from file, using default. Error: " + e.getMessage());
        }
        return DEFAULT_PROMPT;
    }

    /**
     * Attempts to load the prompt from openai_prompt.txt resource file.
     * 
     * @return The prompt from file, or null if not found
     */
    private String loadPromptFromFile() {
        try (InputStream is = getClass().getResourceAsStream("/openai_prompt.txt")) {
            if (is == null) {
                return null;
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    // Replace escaped newlines with actual newlines
                    line = line.replace("\\n", "\n").replace("\\", "");
                    sb.append(line).append('\n');
                }
                String prompt = sb.toString().trim();
                return prompt.isEmpty() ? null : prompt;
            }
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * Gets the default prompt (used as fallback).
     * 
     * @return The default prompt string
     */
    public String getDefaultPrompt() {
        return DEFAULT_PROMPT;
    }

    /**
     * Prints the current prompt to console (for debugging/viewing).
     */
    public void printPrompt() {
        System.out.println("=".repeat(80));
        System.out.println("DEVA MASTER PROMPT:");
        System.out.println("=".repeat(80));
        System.out.println(getMasterPrompt());
        System.out.println("=".repeat(80));
    }

    /**
     * Gets a formatted version of the prompt with line numbers.
     * 
     * @return Formatted prompt with line numbers
     */
    public String getFormattedPrompt() {
        String prompt = getMasterPrompt();
        String[] lines = prompt.split("\n");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lines.length; i++) {
            sb.append(String.format("%3d: %s\n", i + 1, lines[i]));
        }
        return sb.toString();
    }
}

