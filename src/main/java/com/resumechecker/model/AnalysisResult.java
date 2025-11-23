package com.resumechecker.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * AnalysisResult model representing resume analysis results
 */
public class AnalysisResult {
    private int analysisId;
    private int resumeId;
    private double overallScore;
    private double skillsScore;
    private double experienceScore;
    private double educationScore;
    private double formatScore;
    private String extractedSkills;
    private String extractedExperience;
    private String extractedEducation;
    private Timestamp analysisDate;
    private List<Suggestion> suggestions;

    // Constructors
    public AnalysisResult() {
        this.suggestions = new ArrayList<>();
    }

    public AnalysisResult(int resumeId) {
        this.resumeId = resumeId;
        this.suggestions = new ArrayList<>();
    }

    // Getters and Setters
    public int getAnalysisId() {
        return analysisId;
    }

    public void setAnalysisId(int analysisId) {
        this.analysisId = analysisId;
    }

    public int getResumeId() {
        return resumeId;
    }

    public void setResumeId(int resumeId) {
        this.resumeId = resumeId;
    }

    public double getOverallScore() {
        return overallScore;
    }

    public void setOverallScore(double overallScore) {
        this.overallScore = overallScore;
    }

    public double getSkillsScore() {
        return skillsScore;
    }

    public void setSkillsScore(double skillsScore) {
        this.skillsScore = skillsScore;
    }

    public double getExperienceScore() {
        return experienceScore;
    }

    public void setExperienceScore(double experienceScore) {
        this.experienceScore = experienceScore;
    }

    public double getEducationScore() {
        return educationScore;
    }

    public void setEducationScore(double educationScore) {
        this.educationScore = educationScore;
    }

    public double getFormatScore() {
        return formatScore;
    }

    public void setFormatScore(double formatScore) {
        this.formatScore = formatScore;
    }

    public String getExtractedSkills() {
        return extractedSkills;
    }

    public void setExtractedSkills(String extractedSkills) {
        this.extractedSkills = extractedSkills;
    }

    public String getExtractedExperience() {
        return extractedExperience;
    }

    public void setExtractedExperience(String extractedExperience) {
        this.extractedExperience = extractedExperience;
    }

    public String getExtractedEducation() {
        return extractedEducation;
    }

    public void setExtractedEducation(String extractedEducation) {
        this.extractedEducation = extractedEducation;
    }

    public Timestamp getAnalysisDate() {
        return analysisDate;
    }

    public void setAnalysisDate(Timestamp analysisDate) {
        this.analysisDate = analysisDate;
    }

    public List<Suggestion> getSuggestions() {
        return suggestions;
    }

    public void setSuggestions(List<Suggestion> suggestions) {
        this.suggestions = suggestions;
    }

    public void addSuggestion(Suggestion suggestion) {
        this.suggestions.add(suggestion);
    }

    /**
     * Calculate overall score based on component scores
     */
    public void calculateOverallScore() {
        this.overallScore = (skillsScore * 0.35 +
                experienceScore * 0.30 +
                educationScore * 0.20 +
                formatScore * 0.15);
    }

    @Override
    public String toString() {
        return "AnalysisResult{" +
                "analysisId=" + analysisId +
                ", resumeId=" + resumeId +
                ", overallScore=" + overallScore +
                ", skillsScore=" + skillsScore +
                ", experienceScore=" + experienceScore +
                ", educationScore=" + educationScore +
                ", formatScore=" + formatScore +
                ", analysisDate=" + analysisDate +
                ", suggestionsCount=" + suggestions.size() +
                '}';
    }
}
