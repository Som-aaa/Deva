package com.deva.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Service to provide age-appropriate general wellness guidance for medium severity symptoms.
 * These are general self-care suggestions, NOT medical treatments.
 */
@Service
public class RemedyService {
    
    /**
     * Gets age-appropriate general wellness suggestions based on symptom and age.
     * These are safe, general self-care tips, NOT medical treatments.
     * 
     * @param symptom The symptom described by the patient
     * @param age Patient's age
     * @return List of general wellness suggestions
     */
    public List<String> getAgeAppropriateRemedies(String symptom, int age) {
        List<String> remedies = new ArrayList<>();
        String symptomLower = symptom.toLowerCase();
        
        // Age categories
        boolean isChild = age < 18;
        boolean isSenior = age >= 65;
        
        // General wellness suggestions (NOT medical treatments)
        // These are safe, commonly recommended self-care practices
        
        if (symptomLower.contains("headache") || symptomLower.contains("head pain")) {
            remedies.add("Rest in a quiet, dark room");
            remedies.add("Apply a cool or warm compress to your forehead");
            remedies.add("Stay hydrated - drink plenty of water");
            if (isChild) {
                remedies.add("Ensure adequate sleep (8-10 hours for children)");
                remedies.add("Limit screen time if headache persists");
            } else if (isSenior) {
                remedies.add("Ensure adequate rest and avoid overexertion");
                remedies.add("Check if you're taking medications as prescribed");
            } else {
                remedies.add("Practice relaxation techniques like deep breathing");
                remedies.add("Ensure adequate sleep (7-9 hours)");
            }
        } else if (symptomLower.contains("fever") || symptomLower.contains("temperature")) {
            remedies.add("Stay hydrated - drink plenty of fluids (water, clear soups)");
            remedies.add("Rest and get adequate sleep");
            remedies.add("Dress in light, breathable clothing");
            if (isChild) {
                remedies.add("Monitor temperature regularly");
                remedies.add("Ensure child is comfortable and not overdressed");
            } else if (isSenior) {
                remedies.add("Monitor temperature and watch for signs of dehydration");
                remedies.add("Ensure adequate fluid intake");
            } else {
                remedies.add("Take lukewarm baths if comfortable");
                remedies.add("Avoid heavy physical activity");
            }
        } else if (symptomLower.contains("cough") || symptomLower.contains("throat")) {
            remedies.add("Stay hydrated - drink warm liquids like herbal tea or warm water with honey");
            remedies.add("Use a humidifier or take steamy showers");
            remedies.add("Gargle with warm salt water (if age-appropriate)");
            if (isChild) {
                remedies.add("Ensure child drinks plenty of fluids");
                remedies.add("Use a cool-mist humidifier in the room");
            } else if (isSenior) {
                remedies.add("Stay well-hydrated with warm liquids");
                remedies.add("Rest your voice and avoid irritants");
            } else {
                remedies.add("Honey and lemon in warm water (if not allergic)");
                remedies.add("Avoid smoking and secondhand smoke");
            }
        } else if (symptomLower.contains("nausea") || symptomLower.contains("stomach") || symptomLower.contains("vomit")) {
            remedies.add("Stay hydrated with small sips of water or clear fluids");
            remedies.add("Eat small, bland meals (crackers, toast, rice)");
            remedies.add("Avoid strong smells and heavy, greasy foods");
            if (isChild) {
                remedies.add("Offer small amounts of clear fluids frequently");
                remedies.add("Avoid forcing food - let appetite return naturally");
            } else if (isSenior) {
                remedies.add("Small, frequent meals with bland foods");
                remedies.add("Ensure adequate hydration with small sips");
            } else {
                remedies.add("Ginger tea or ginger candies may help (if not allergic)");
                remedies.add("Avoid lying down immediately after eating");
            }
        } else if (symptomLower.contains("pain") || symptomLower.contains("ache")) {
            remedies.add("Rest the affected area");
            remedies.add("Apply ice or heat as appropriate (ice for acute injuries, heat for muscle tension)");
            remedies.add("Gentle stretching if appropriate");
            if (isChild) {
                remedies.add("Ensure adequate rest");
                remedies.add("Comfort measures like warm baths");
            } else if (isSenior) {
                remedies.add("Gentle movement if tolerated");
                remedies.add("Ensure adequate rest");
            } else {
                remedies.add("Practice relaxation techniques");
                remedies.add("Ensure proper posture and ergonomics");
            }
        } else if (symptomLower.contains("dizziness") || symptomLower.contains("lightheaded")) {
            remedies.add("Sit or lie down immediately if feeling dizzy");
            remedies.add("Stay hydrated - drink plenty of water");
            remedies.add("Move slowly when changing positions");
            if (isChild) {
                remedies.add("Ensure child sits or lies down safely");
                remedies.add("Monitor for signs of dehydration");
            } else if (isSenior) {
                remedies.add("Move slowly and use support when standing");
                remedies.add("Ensure adequate hydration and nutrition");
            } else {
                remedies.add("Avoid sudden movements");
                remedies.add("Ensure adequate sleep and hydration");
            }
        } else {
            // General wellness suggestions for other symptoms
            remedies.add("Stay hydrated - drink plenty of water");
            remedies.add("Get adequate rest and sleep");
            remedies.add("Eat balanced, nutritious meals");
            if (isChild) {
                remedies.add("Ensure child gets adequate sleep and nutrition");
                remedies.add("Monitor symptoms and ensure comfort");
            } else if (isSenior) {
                remedies.add("Ensure adequate rest and nutrition");
                remedies.add("Monitor symptoms closely");
            } else {
                remedies.add("Practice stress management techniques");
                remedies.add("Maintain a healthy lifestyle with adequate sleep");
            }
        }
        
        // Add general wellness disclaimer
        remedies.add("⚠️ IMPORTANT: These are general wellness suggestions only. If symptoms persist, worsen, or you have concerns, please consult a healthcare professional.");
        
        return remedies;
    }
    
    /**
     * Gets age-appropriate OTC medication suggestions (common, safe options).
     * These are general suggestions only - patients should consult healthcare professionals.
     */
    public List<String> getAgeAppropriateMedications(String symptom, int age) {
        List<String> medications = new ArrayList<>();
        String symptomLower = symptom.toLowerCase();
        
        boolean isChild = age < 18;
        boolean isSenior = age >= 65;
        
        if (symptomLower.contains("headache") || symptomLower.contains("head pain")) {
            if (isChild) {
                medications.add("Paracetamol (Acetaminophen) - Follow age-appropriate dosing (consult package or healthcare provider)");
                medications.add("Ibuprofen (for children 6 months+) - Follow age-appropriate dosing");
            } else if (isSenior) {
                medications.add("Paracetamol (Acetaminophen) - 500-1000mg every 4-6 hours (max 4g/day), check for drug interactions");
                medications.add("Ibuprofen - 200-400mg every 4-6 hours (if no kidney/heart issues), take with food");
            } else {
                medications.add("Paracetamol (Acetaminophen) - 500-1000mg every 4-6 hours (max 4g/day)");
                medications.add("Ibuprofen - 200-400mg every 4-6 hours (take with food to avoid stomach upset)");
            }
        } else if (symptomLower.contains("fever") || symptomLower.contains("temperature")) {
            if (isChild) {
                medications.add("Paracetamol (Acetaminophen) - Follow age/weight-based dosing (consult package or healthcare provider)");
                medications.add("Ibuprofen (for children 6 months+) - Follow age/weight-based dosing");
            } else if (isSenior) {
                medications.add("Paracetamol (Acetaminophen) - 500-1000mg every 4-6 hours (max 4g/day), monitor for interactions");
                medications.add("Ibuprofen - 200-400mg every 4-6 hours (if no kidney/heart issues), take with food");
            } else {
                medications.add("Paracetamol (Acetaminophen) - 500-1000mg every 4-6 hours (max 4g/day)");
                medications.add("Ibuprofen - 200-400mg every 4-6 hours (take with food)");
            }
        } else if (symptomLower.contains("cough") || symptomLower.contains("throat")) {
            if (isChild) {
                medications.add("Honey (for children 1 year+) - 1-2 teaspoons as needed (do NOT give honey to infants under 1 year)");
                medications.add("Saline nasal drops/spray - For nasal congestion");
            } else if (isSenior) {
                medications.add("Honey and warm water - 1-2 teaspoons in warm water");
                medications.add("Lozenges (menthol or honey-based) - As needed for throat irritation");
                medications.add("Saline nasal spray - For nasal congestion");
            } else {
                medications.add("Honey and warm water - 1-2 teaspoons in warm water");
                medications.add("Lozenges (menthol or honey-based) - As needed for throat irritation");
                medications.add("Dextromethorphan (cough suppressant) - Follow package instructions");
            }
        } else if (symptomLower.contains("nausea") || symptomLower.contains("stomach") || symptomLower.contains("vomit")) {
            if (isChild) {
                medications.add("Oral rehydration solutions (ORS) - To prevent dehydration");
                medications.add("Consult healthcare provider before giving any anti-nausea medication to children");
            } else if (isSenior) {
                medications.add("Oral rehydration solutions (ORS) - To prevent dehydration");
                medications.add("Ginger supplements or ginger tea - May help with nausea (check for drug interactions)");
            } else {
                medications.add("Oral rehydration solutions (ORS) - To prevent dehydration");
                medications.add("Ginger supplements or ginger tea - May help with nausea");
                medications.add("Dimenhydrinate (motion sickness medication) - Follow package instructions if appropriate");
            }
        } else if (symptomLower.contains("pain") || symptomLower.contains("ache")) {
            if (isChild) {
                medications.add("Paracetamol (Acetaminophen) - Follow age-appropriate dosing");
                medications.add("Ibuprofen (for children 6 months+) - Follow age-appropriate dosing");
            } else if (isSenior) {
                medications.add("Paracetamol (Acetaminophen) - 500-1000mg every 4-6 hours (max 4g/day), check for interactions");
                medications.add("Topical pain relief (creams/gels) - For localized pain, apply as directed");
            } else {
                medications.add("Paracetamol (Acetaminophen) - 500-1000mg every 4-6 hours (max 4g/day)");
                medications.add("Ibuprofen - 200-400mg every 4-6 hours (take with food)");
                medications.add("Topical pain relief (creams/gels) - For localized pain, apply as directed");
            }
        } else if (symptomLower.contains("dizziness") || symptomLower.contains("lightheaded")) {
            medications.add("Oral rehydration solutions (ORS) - If dehydration is a concern");
            medications.add("Consult healthcare provider - Dizziness can have various causes and may need medical evaluation");
        } else {
            // General suggestions
            if (isChild) {
                medications.add("Paracetamol (Acetaminophen) - For general discomfort, follow age-appropriate dosing");
            } else {
                medications.add("Paracetamol (Acetaminophen) - 500-1000mg every 4-6 hours (max 4g/day) if appropriate");
            }
        }
        
        return medications;
    }
    
    /**
     * Gets basic remedies for medium severity (3-5) - smaller list with some tablets.
     */
    public String getBasicRemedies(String symptom, int age) {
        List<String> remedies = getAgeAppropriateRemedies(symptom, age);
        List<String> medications = getAgeAppropriateMedications(symptom, age);
        
        StringBuilder sb = new StringBuilder();
        sb.append("Here are some general wellness suggestions and common OTC medication options:\n\n");
        
        // Add 3-4 key wellness suggestions (smaller list)
        sb.append("📋 General Wellness Suggestions:\n");
        int remedyCount = Math.min(4, remedies.size() - 1); // Take first 4, exclude disclaimer
        for (int i = 0; i < remedyCount; i++) {
            sb.append("• ").append(remedies.get(i)).append("\n");
        }
        
        // Add 2-3 key medication options (some tablets)
        if (!medications.isEmpty()) {
            sb.append("\n💊 Common OTC Medication Options (Consult healthcare provider before use):\n");
            int medCount = Math.min(3, medications.size()); // Take first 3 medications
            for (int i = 0; i < medCount; i++) {
                sb.append("• ").append(medications.get(i)).append("\n");
            }
        }
        
        // Add basic disclaimers
        sb.append("\n⚠️ IMPORTANT: These are general wellness suggestions only. If symptoms persist, worsen, or you have concerns, please consult a healthcare professional.");
        sb.append("\n⚠️ Always read medication package instructions and check for allergies before use.");
        
        return sb.toString();
    }
    
    /**
     * Gets full detailed remedies for major severity (6-7) - complete list with all tablets and details.
     */
    public String getFullRemedies(String symptom, int age) {
        List<String> remedies = getAgeAppropriateRemedies(symptom, age);
        List<String> medications = getAgeAppropriateMedications(symptom, age);
        
        StringBuilder sb = new StringBuilder();
        sb.append("Here are comprehensive wellness suggestions and detailed OTC medication options:\n\n");
        
        // Add all general wellness suggestions
        sb.append("📋 General Wellness Suggestions:\n");
        for (int i = 0; i < remedies.size() - 1; i++) { // Exclude the disclaimer
            sb.append("• ").append(remedies.get(i)).append("\n");
        }
        
        // Add all medication suggestions (full details)
        if (!medications.isEmpty()) {
            sb.append("\n💊 Common OTC Medication Options (Consult healthcare provider before use):\n");
            for (String med : medications) {
                sb.append("• ").append(med).append("\n");
            }
        }
        
        // Add comprehensive disclaimers
        sb.append("\n").append(remedies.get(remedies.size() - 1)); // General disclaimer
        sb.append("\n\n⚠️ MEDICATION WARNINGS:\n");
        sb.append("• Always read and follow package instructions\n");
        sb.append("• Check for allergies before taking any medication\n");
        sb.append("• Consult healthcare provider if you have existing medical conditions or take other medications\n");
        sb.append("• Do NOT exceed recommended dosages\n");
        sb.append("• For children: Always consult healthcare provider for proper dosing\n");
        sb.append("• For seniors: Check for drug interactions with existing medications\n");
        sb.append("• If symptoms persist or worsen, seek medical attention immediately\n");
        sb.append("• These are general suggestions only, NOT medical prescriptions\n");
        sb.append("• Monitor your symptoms closely and seek professional medical care if needed");
        
        return sb.toString();
    }
    
    /**
     * Gets a formatted remedy message for the response, including both remedies and medications.
     * (Kept for backward compatibility)
     */
    public String getFormattedRemedies(String symptom, int age) {
        return getFullRemedies(symptom, age);
    }
}

