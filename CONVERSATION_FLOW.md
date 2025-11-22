# Deva Conversation Flow

## ✅ Updated Flow Implementation

The chatbot now follows this exact flow:

### Step 1: Initial Greeting (Once Only)
- Greets based on time of day
- Immediately asks: "Can you describe the symptoms you are experiencing?"
- **Never greets again** in subsequent messages

### Step 2: Process Patient Input
The chatbot analyzes the input to determine if it's a **valid symptom** or not.

**Valid Symptoms:**
- chest pain
- headache
- fever
- nausea
- dizziness
- shortness of breath
- Any health-related concern

**Invalid Input:**
- Numbers (1, 2, 3)
- Single words (yes, no, ok)
- Random text (hasdf, asdf, etc.)
- Non-symptom responses

### Step 3A: If Valid Symptom Detected
- Acknowledges the symptom empathetically
- **Immediately asks**: "On a scale of 1 to 10, how severe is your [symptom]?"
- Severity scale appears in UI
- Does NOT ask for more symptom details
- Does NOT repeat greeting

### Step 3B: If NOT a Valid Symptom
- Politely responds: "I understand. Could you please describe the symptoms you are experiencing? For example, you might mention pain, discomfort, fever, or any other health concerns."
- Does NOT ask for severity rating yet
- Does NOT repeat greeting

### Step 4: After Severity Rating
- Patient clicks severity (1-10) in UI
- Backend provides appropriate guidance based on severity:
  - **1-3 (Minor)**: Monitor symptoms
  - **4-5 (Major)**: Consult doctor soon
  - **6-7 (High)**: Schedule appointment quickly
  - **8-10 (Emergency)**: Go to nearest hospital + show hospital list

## 🔧 Technical Implementation

### Conversation History
- **ConversationService** maintains conversation context per session
- Each message is stored with role (user/assistant)
- Full conversation history is sent to OpenAI for context awareness

### Updated Prompt
- New structured prompt in `PromptUtil.java` and `openai_prompt.txt`
- Clear step-by-step instructions
- Explicit rules about not repeating greetings
- Clear distinction between valid/invalid symptoms

### Frontend Detection
- Automatically shows severity scale when chatbot asks for severity
- Detects phrases like "severity", "scale", "rate", "1-10", "how severe"

## 📝 Example Conversation

```
Deva: Good evening! Can you describe the symptoms you are experiencing?

User: chest pain

Deva: I understand you're experiencing chest pain. On a scale of 1 to 10, how severe is your chest pain?
[Severity scale appears in UI]

User: [Clicks 9]

Deva: [Backend provides emergency guidance + hospital list]
```

## 🐛 Troubleshooting

**Chatbot keeps greeting?**
- Check that conversation history is being maintained
- Verify sessionId is consistent

**Severity scale not appearing?**
- Check if reply contains severity-related keywords
- Verify frontend detection logic

**Invalid input not handled?**
- Check prompt includes examples of invalid input
- Verify OpenAI is following the prompt instructions

---

**Note**: The conversation flow is now strictly enforced through the updated prompt and conversation history management.

