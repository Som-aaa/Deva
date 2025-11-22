package com.deva.model;

import java.util.List;

public class ApiResponse {
    private String reply;
    private String category;
    private List<?> extra;

    public ApiResponse() {}
    public ApiResponse(String reply) { this.reply = reply; }
    public String getReply() { return reply; }
    public void setReply(String reply) { this.reply = reply; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public List<?> getExtra() { return extra; }
    public void setExtra(List<?> extra) { this.extra = extra; }
}
