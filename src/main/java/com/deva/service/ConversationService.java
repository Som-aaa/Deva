package com.deva.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service to manage conversation history for each session.
 * Maintains context across multiple messages in a conversation.
 */
@Service
public class ConversationService {
    
    // Map of sessionId -> conversation history
    private final Map<String, List<Map<String, String>>> conversations = new HashMap<>();
    
    /**
     * Adds a message to the conversation history.
     * 
     * @param sessionId Session identifier
     * @param role "system", "user", or "assistant"
     * @param content Message content
     */
    public void addMessage(String sessionId, String role, String content) {
        conversations.putIfAbsent(sessionId, new ArrayList<>());
        
        Map<String, String> message = new HashMap<>();
        message.put("role", role);
        message.put("content", content);
        conversations.get(sessionId).add(message);
    }
    
    /**
     * Gets the conversation history for a session.
     * 
     * @param sessionId Session identifier
     * @return List of messages in the conversation
     */
    public List<Map<String, String>> getConversationHistory(String sessionId) {
        return conversations.getOrDefault(sessionId, new ArrayList<>());
    }
    
    /**
     * Clears conversation history for a session.
     * 
     * @param sessionId Session identifier
     */
    public void clearConversation(String sessionId) {
        conversations.remove(sessionId);
    }
    
    /**
     * Gets all messages except the system prompt (for building OpenAI payload).
     * 
     * @param sessionId Session identifier
     * @return List of user and assistant messages
     */
    public List<Map<String, String>> getUserMessages(String sessionId) {
        List<Map<String, String>> allMessages = getConversationHistory(sessionId);
        List<Map<String, String>> userMessages = new ArrayList<>();
        
        for (Map<String, String> msg : allMessages) {
            String role = msg.get("role");
            if ("user".equals(role) || "assistant".equals(role)) {
                userMessages.add(msg);
            }
        }
        
        return userMessages;
    }
    
    /**
     * Checks if this is the first message in a conversation.
     * 
     * @param sessionId Session identifier
     * @return true if this is the first message
     */
    public boolean isFirstMessage(String sessionId) {
        List<Map<String, String>> history = getConversationHistory(sessionId);
        return history.isEmpty();
    }
}

