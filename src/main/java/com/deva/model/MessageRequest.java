package com.deva.model;

import java.util.Map;

public class MessageRequest {
    private String sessionId;
    private String message;
    private Map<String,Object> geo;

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public Map<String, Object> getGeo() { return geo; }
    public void setGeo(Map<String, Object> geo) { this.geo = geo; }
}
