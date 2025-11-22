# Prompt and OpenAI Utility Classes

This document explains how to view and manage the prompt being sent to OpenAI.

## 📋 Utility Classes Created

### 1. `PromptUtil` (`src/main/java/com/deva/util/PromptUtil.java`)

Manages and provides access to the Deva master prompt.

**Features:**
- Loads prompt from `openai_prompt.txt` file (if available)
- Falls back to default hardcoded prompt
- Provides formatted output with line numbers
- Can print prompt to console

**Usage in Code:**
```java
@Autowired
private PromptUtil promptUtil;

// Get the current prompt
String prompt = promptUtil.getMasterPrompt();

// Print prompt to console
promptUtil.printPrompt();

// Get formatted prompt with line numbers
String formatted = promptUtil.getFormattedPrompt();
```

### 2. `OpenAIUtil` (`src/main/java/com/deva/util/OpenAIUtil.java`)

Views and formats OpenAI API requests and responses for debugging.

**Features:**
- Formats request payload as JSON
- Prints system prompt being sent
- Prints user message being sent
- Prints complete request payload
- Formats and prints API responses
- Provides request summaries

**Usage in Code:**
```java
@Autowired
private OpenAIUtil openAIUtil;

// Print complete request payload
openAIUtil.printRequestPayload(model, systemPrompt, userMessage, 0.7, 500);

// Print just the system prompt
openAIUtil.printSystemPrompt(systemPrompt);

// Print the response
openAIUtil.printResponse(responseBody);
```

## 🔍 How to View the Prompt

### Method 1: REST API Endpoints

After starting the backend, you can view the prompt via REST API:

**View Current Prompt:**
```bash
curl http://localhost:8080/api/prompt
```

**View Formatted Prompt (with line numbers):**
```bash
curl http://localhost:8080/api/prompt/formatted
```

**View Default Prompt:**
```bash
curl http://localhost:8080/api/prompt/default
```

Or open in browser:
- http://localhost:8080/api/prompt
- http://localhost:8080/api/prompt/formatted
- http://localhost:8080/api/prompt/default

### Method 2: Debug Mode

Enable debug mode to see all OpenAI requests and responses in the console.

**Windows (PowerShell):**
```powershell
$env:DEVA_DEBUG = "true"
mvn spring-boot:run
```

**Windows (CMD):**
```cmd
set DEVA_DEBUG=true
mvn spring-boot:run
```

**Linux/Mac:**
```bash
export DEVA_DEBUG=true
mvn spring-boot:run
```

**Or using Java system property:**
```bash
mvn spring-boot:run -Ddeva.debug=true
```

When debug mode is enabled, you'll see:
- ✅ System prompt being sent
- ✅ User message being sent
- ✅ Complete request payload (JSON)
- ✅ API response (JSON)
- ✅ Extracted response content

### Method 3: View in Code

The prompt is loaded in `OpenAIService` using `PromptUtil`:

```java
// In OpenAIService.java
String systemPrompt = promptUtil.getMasterPrompt();
```

## 📝 Prompt Source Priority

The prompt is loaded in this order:

1. **File**: `src/main/resources/openai_prompt.txt` (if exists and valid)
2. **Default**: Hardcoded prompt in `PromptUtil.DEFAULT_PROMPT`

## 🛠️ Modifying the Prompt

### Option 1: Edit the File

Edit `src/main/resources/openai_prompt.txt` and restart the application.

### Option 2: Modify Default Prompt

Edit `PromptUtil.java` and change the `DEFAULT_PROMPT` constant.

### Option 3: Use Environment Variable

You could extend `PromptUtil` to also check for an environment variable.

## 📊 Example Debug Output

When debug mode is enabled, you'll see output like:

```
🔍 DEBUG MODE ENABLED - OpenAI requests will be logged

================================================================================
SYSTEM PROMPT BEING SENT TO OPENAI:
================================================================================
You are Deva, a healthcare chatbot whose motto is "Patients First."

Your responsibilities:
...
================================================================================

================================================================================
USER MESSAGE BEING SENT TO OPENAI:
================================================================================
I have chest pain
================================================================================

================================================================================
OPENAI API REQUEST PAYLOAD:
================================================================================
{
  "model" : "gpt-4o-mini",
  "messages" : [ {
    "role" : "system",
    "content" : "You are Deva, a healthcare chatbot..."
  }, {
    "role" : "user",
    "content" : "I have chest pain"
  } ],
  "temperature" : 0.7,
  "max_tokens" : 500
}
================================================================================

================================================================================
OPENAI API RESPONSE:
================================================================================
{
  "id" : "chatcmpl-...",
  "object" : "chat.completion",
  "created" : 1234567890,
  "model" : "gpt-4o-mini",
  "choices" : [ {
    "index" : 0,
    "message" : {
      "role" : "assistant",
      "content" : "I understand you're experiencing chest pain..."
    },
    "finish_reason" : "stop"
  } ]
}
================================================================================

✅ Extracted response: I understand you're experiencing chest pain...
```

## 🎯 Quick Reference

| What | How |
|------|-----|
| View prompt via API | `GET http://localhost:8080/api/prompt` |
| Enable debug logging | Set `DEVA_DEBUG=true` environment variable |
| View formatted prompt | `GET http://localhost:8080/api/prompt/formatted` |
| Modify prompt | Edit `src/main/resources/openai_prompt.txt` |

## 📁 File Locations

- **PromptUtil**: `src/main/java/com/deva/util/PromptUtil.java`
- **OpenAIUtil**: `src/main/java/com/deva/util/OpenAIUtil.java`
- **PromptController**: `src/main/java/com/deva/controller/PromptController.java`
- **Prompt File**: `src/main/resources/openai_prompt.txt`
- **OpenAIService**: `src/main/java/com/deva/service/OpenAIService.java`

---

**Note**: The utility classes are automatically injected via Spring's dependency injection. No manual instantiation needed!

