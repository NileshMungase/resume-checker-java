package com.resumechecker.analyzer;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Analyzer for extracting and evaluating education from resume
 */
public class EducationAnalyzer {

    // Education level keywords
    private static final String[] DOCTORATE_KEYWORDS = { "phd", "ph.d", "doctorate", "doctoral" };
    private static final String[] MASTERS_KEYWORDS = { "master", "m.s", "m.sc", "mba", "m.tech", "m.e" };
    private static final String[] BACHELORS_KEYWORDS = { "bachelor", "b.s", "b.sc", "b.tech", "b.e", "undergraduate" };
    private static final String[] DIPLOMA_KEYWORDS = { "diploma", "associate", "certification" };

    /**
     * Extract education information from resume content
     */
    public Map<String, Object> extractEducation(String content) {
        Map<String, Object> educationData = new HashMap<>();

        String contentLower = content.toLowerCase();

        // Determine highest education level
        String level = determineEducationLevel(contentLower);
        educationData.put("level", level);

        // Check for education section
        boolean hasEducationSection = hasEducationSection(contentLower);
        educationData.put("hasSection", hasEducationSection);

        // Check for GPA/grades mention
        boolean hasGPA = hasGPAMention(content);
        educationData.put("hasGPA", hasGPA);

        // Check for graduation year
        boolean hasGradYear = hasGraduationYear(content);
        educationData.put("hasGradYear", hasGradYear);

        // Check for institution name
        boolean hasInstitution = hasInstitutionName(contentLower);
        educationData.put("hasInstitution", hasInstitution);

        // Generate summary
        String summary = generateEducationSummary(level, hasEducationSection, hasInstitution);
        educationData.put("summary", summary);

        return educationData;
    }

    /**
     * Determine highest education level
     */
    private String determineEducationLevel(String content) {
        if (containsAny(content, DOCTORATE_KEYWORDS)) {
            return "Doctorate";
        } else if (containsAny(content, MASTERS_KEYWORDS)) {
            return "Master's";
        } else if (containsAny(content, BACHELORS_KEYWORDS)) {
            return "Bachelor's";
        } else if (containsAny(content, DIPLOMA_KEYWORDS)) {
            return "Diploma";
        }
        return "Not specified";
    }

    /**
     * Check if content contains any of the keywords
     */
    private boolean containsAny(String content, String[] keywords) {
        for (String keyword : keywords) {
            if (content.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Check if resume has education section
     */
    private boolean hasEducationSection(String content) {
        return content.contains("education") ||
                content.contains("academic") ||
                content.contains("qualification");
    }

    /**
     * Check if GPA is mentioned
     */
    private boolean hasGPAMention(String content) {
        return Pattern.compile("\\b(gpa|grade|cgpa|percentage)\\b", Pattern.CASE_INSENSITIVE)
                .matcher(content).find();
    }

    /**
     * Check if graduation year is mentioned
     */
    private boolean hasGraduationYear(String content) {
        return Pattern.compile("\\b(19|20)\\d{2}\\b").matcher(content).find();
    }

    /**
     * Check if institution name is mentioned
     */
    private boolean hasInstitutionName(String content) {
        return content.contains("university") ||
                content.contains("college") ||
                content.contains("institute") ||
                content.contains("school");
    }

    /**
     * Generate education summary
     */
    private String generateEducationSummary(String level, boolean hasSection, boolean hasInstitution) {
        StringBuilder summary = new StringBuilder();

        summary.append("Highest degree: ").append(level);

        if (hasSection) {
            summary.append(", dedicated education section present");
        }

        if (hasInstitution) {
            summary.append(", institution mentioned");
        }

        return summary.toString();
    }

    /**
     * Calculate education score
     */
    public double calculateEducationScore(Map<String, Object> educationData) {
        double score = 0.0;

        // Education level (40 points max)
        String level = (String) educationData.get("level");
        switch (level) {
            case "Doctorate":
                score += 40;
                break;
            case "Master's":
                score += 35;
                break;
            case "Bachelor's":
                score += 30;
                break;
            case "Diploma":
                score += 20;
                break;
            default:
                score += 0;
        }

        // Has education section (20 points)
        if ((Boolean) educationData.get("hasSection")) {
            score += 20;
        }

        // Has institution (20 points)
        if ((Boolean) educationData.get("hasInstitution")) {
            score += 20;
        }

        // Has graduation year (10 points)
        if ((Boolean) educationData.get("hasGradYear")) {
            score += 10;
        }

        // Has GPA (10 points)
        if ((Boolean) educationData.get("hasGPA")) {
            score += 10;
        }

        return Math.min(score, 100.0);
    }
}
