package com.resumechecker.analyzer;

import java.util.HashMap;
import java.util.Map;

/**
 * Analyzer for evaluating resume format and structure
 */
public class FormatAnalyzer {

    // Standard resume sections
    private static final String[] STANDARD_SECTIONS = {
            "summary", "objective", "experience", "education",
            "skills", "projects", "certifications", "achievements"
    };

    /**
     * Analyze resume format and structure
     */
    public Map<String, Object> analyzeFormat(String content) {
        Map<String, Object> formatData = new HashMap<>();

        // Count sections
        int sectionCount = countSections(content);
        formatData.put("sectionCount", sectionCount);

        // Check length
        int wordCount = countWords(content);
        formatData.put("wordCount", wordCount);

        // Check for contact information
        boolean hasContact = hasContactInfo(content);
        formatData.put("hasContact", hasContact);

        // Check for bullet points
        boolean hasBullets = hasBulletPoints(content);
        formatData.put("hasBullets", hasBullets);

        // Check readability
        boolean isReadable = checkReadability(content);
        formatData.put("isReadable", isReadable);

        return formatData;
    }

    /**
     * Count standard sections in resume
     */
    private int countSections(String content) {
        String contentLower = content.toLowerCase();
        int count = 0;

        for (String section : STANDARD_SECTIONS) {
            if (contentLower.contains(section)) {
                count++;
            }
        }

        return count;
    }

    /**
     * Count words in content
     */
    private int countWords(String content) {
        if (content == null || content.trim().isEmpty()) {
            return 0;
        }

        String[] words = content.trim().split("\\s+");
        return words.length;
    }

    /**
     * Check if resume has contact information
     */
    private boolean hasContactInfo(String content) {
        // Check for email
        boolean hasEmail = content.matches(".*[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}.*");

        // Check for phone
        boolean hasPhone = content.matches(".*\\b\\d{3}[-.]?\\d{3}[-.]?\\d{4}\\b.*") ||
                content.matches(".*\\(\\d{3}\\)\\s*\\d{3}[-.]?\\d{4}.*");

        return hasEmail || hasPhone;
    }

    /**
     * Check if resume uses bullet points
     */
    private boolean hasBulletPoints(String content) {
        return content.contains("•") ||
                content.contains("·") ||
                content.contains("○") ||
                content.matches(".*\\n\\s*[-*]\\s+.*");
    }

    /**
     * Check basic readability
     */
    private boolean checkReadability(String content) {
        // Check if content has reasonable line breaks
        String[] lines = content.split("\n");

        if (lines.length < 10) {
            return false; // Too few lines, probably poorly formatted
        }

        // Check average line length
        int totalLength = 0;
        for (String line : lines) {
            totalLength += line.length();
        }

        double avgLineLength = (double) totalLength / lines.length;

        // Good resumes have moderate line lengths (not too long, not too short)
        return avgLineLength > 10 && avgLineLength < 150;
    }

    /**
     * Calculate format score
     */
    public double calculateFormatScore(Map<String, Object> formatData) {
        double score = 0.0;

        // Section count (30 points max)
        int sectionCount = (Integer) formatData.get("sectionCount");
        score += Math.min(sectionCount * 6, 30);

        // Word count (25 points max)
        int wordCount = (Integer) formatData.get("wordCount");
        if (wordCount >= 200 && wordCount <= 800) {
            score += 25; // Ideal length
        } else if (wordCount >= 100 && wordCount <= 1000) {
            score += 15; // Acceptable length
        } else if (wordCount > 0) {
            score += 5; // Has content but not ideal
        }

        // Has contact info (20 points)
        if ((Boolean) formatData.get("hasContact")) {
            score += 20;
        }

        // Has bullet points (15 points)
        if ((Boolean) formatData.get("hasBullets")) {
            score += 15;
        }

        // Is readable (10 points)
        if ((Boolean) formatData.get("isReadable")) {
            score += 10;
        }

        return Math.min(score, 100.0);
    }
}
