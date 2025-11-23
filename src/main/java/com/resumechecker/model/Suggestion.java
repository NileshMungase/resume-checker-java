package com.resumechecker.model;

import java.sql.Timestamp;

/**
 * Suggestion model representing improvement suggestions
 */
public class Suggestion {
    private int suggestionId;
    private int analysisId;
    private String category;
    private String suggestionType;
    private String suggestionText;
    private Priority priority;
    private Timestamp createdAt;

    // Enum for suggestion priority
    public enum Priority {
        HIGH,
        MEDIUM,
        LOW
    }

    // Constructors
    public Suggestion() {
        this.priority = Priority.MEDIUM;
    }

    public Suggestion(String category, String suggestionType, String suggestionText, Priority priority) {
        this.category = category;
        this.suggestionType = suggestionType;
        this.suggestionText = suggestionText;
        this.priority = priority;
    }

    // Getters and Setters
    public int getSuggestionId() {
        return suggestionId;
    }

    public void setSuggestionId(int suggestionId) {
        this.suggestionId = suggestionId;
    }

    public int getAnalysisId() {
        return analysisId;
    }

    public void setAnalysisId(int analysisId) {
        this.analysisId = analysisId;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getSuggestionType() {
        return suggestionType;
    }

    public void setSuggestionType(String suggestionType) {
        this.suggestionType = suggestionType;
    }

    public String getSuggestionText() {
        return suggestionText;
    }

    public void setSuggestionText(String suggestionText) {
        this.suggestionText = suggestionText;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public void setPriorityFromString(String priority) {
        this.priority = Priority.valueOf(priority);
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Suggestion{" +
                "suggestionId=" + suggestionId +
                ", category='" + category + '\'' +
                ", suggestionType='" + suggestionType + '\'' +
                ", priority=" + priority +
                ", suggestionText='" + suggestionText + '\'' +
                '}';
    }
}
