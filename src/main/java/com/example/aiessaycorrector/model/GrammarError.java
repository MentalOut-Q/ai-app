package com.example.aiessaycorrector.model;

import java.io.Serializable;

public class GrammarError implements Serializable {
    private String position;
    private String type;
    private String reason;
    private String suggestion;

    public GrammarError() {}

    public GrammarError(String position, String type, String reason, String suggestion) {
        this.position = position;
        this.type = type;
        this.reason = reason;
        this.suggestion = suggestion;
    }

    // Getters and Setters
    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getSuggestion() { return suggestion; }
    public void setSuggestion(String suggestion) { this.suggestion = suggestion; }
}
