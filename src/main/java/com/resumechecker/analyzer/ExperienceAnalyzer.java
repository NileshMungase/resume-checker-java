package com.resumechecker.analyzer;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Analyzer for extracting and evaluating work experience from resume
 */
public class ExperienceAnalyzer {

    // Patterns for experience extraction
    private static final Pattern YEARS_PATTERN = Pattern.compile(
            "(\\d+)\\s*(?:\\+)?\\s*(?:years?|yrs?)", Pattern.CASE_INSENSITIVE);

    private static final Pattern MONTHS_PATTERN = Pattern.compile(
            "(\\d+)\\s*(?:months?|mos?)", Pattern.CASE_INSENSITIVE);

    private static final Pattern DATE_RANGE_PATTERN = Pattern.compile(
            "(\\d{4})\\s*[-–—]\\s*(\\d{4}|present|current)", Pattern.CASE_INSENSITIVE);

    private static final Pattern JOB_TITLE_KEYWORDS = Pattern.compile(
            "\\b(developer|engineer|manager|analyst|designer|consultant|architect|lead|senior|junior|intern)\\b",
            Pattern.CASE_INSENSITIVE);

    /**
     * Extract experience information from resume content
     */
    public Map<String, Object> extractExperience(String content) {
        Map<String, Object> experienceData = new HashMap<>();

        // Extract years of experience
        double totalYears = extractYearsOfExperience(content);
        experienceData.put("years", totalYears);

        // Count job positions mentioned
        int jobCount = countJobPositions(content);
        experienceData.put("jobCount", jobCount);

        // Check for experience section
        boolean hasExperienceSection = hasExperienceSection(content);
        experienceData.put("hasSection", hasExperienceSection);

        // Check for achievements/accomplishments
        boolean hasAchievements = hasAchievements(content);
        experienceData.put("hasAchievements", hasAchievements);

        // Generate summary
        String summary = generateExperienceSummary(totalYears, jobCount, hasExperienceSection);
        experienceData.put("summary", summary);

        return experienceData;
    }

    /**
     * Extract total years of experience (including months as decimal)
     */
    private double extractYearsOfExperience(String content) {
        double maxYears = 0.0;

        // Look for explicit year mentions
        Matcher yearsMatcher = YEARS_PATTERN.matcher(content);
        while (yearsMatcher.find()) {
            int years = Integer.parseInt(yearsMatcher.group(1));
            maxYears = Math.max(maxYears, years);
        }

        // Look for explicit month mentions and convert to years
        Matcher monthsMatcher = MONTHS_PATTERN.matcher(content);
        while (monthsMatcher.find()) {
            int months = Integer.parseInt(monthsMatcher.group(1));
            double yearsFromMonths = months / 12.0;
            maxYears = Math.max(maxYears, yearsFromMonths);
        }

        // Calculate from date ranges
        Matcher dateMatcher = DATE_RANGE_PATTERN.matcher(content);
        while (dateMatcher.find()) {
            int startYear = Integer.parseInt(dateMatcher.group(1));
            String endYearStr = dateMatcher.group(2);
            int endYear = endYearStr.matches("\\d{4}") ? Integer.parseInt(endYearStr) : java.time.Year.now().getValue();

            int duration = endYear - startYear;
            maxYears = Math.max(maxYears, duration);
        }

        return maxYears;
    }

    /**
     * Count number of job positions mentioned
     */
    private int countJobPositions(String content) {
        Matcher matcher = JOB_TITLE_KEYWORDS.matcher(content);
        int count = 0;
        while (matcher.find()) {
            count++;
        }
        return Math.min(count, 10); // Cap at reasonable number
    }

    /**
     * Check if resume has experience section
     */
    private boolean hasExperienceSection(String content) {
        String contentLower = content.toLowerCase();
        return contentLower.contains("experience") ||
                contentLower.contains("work history") ||
                contentLower.contains("employment");
    }

    /**
     * Check if resume mentions achievements
     */
    private boolean hasAchievements(String content) {
        String contentLower = content.toLowerCase();
        return contentLower.contains("achieved") ||
                contentLower.contains("accomplished") ||
                contentLower.contains("improved") ||
                contentLower.contains("increased") ||
                contentLower.contains("reduced") ||
                contentLower.contains("led") ||
                contentLower.contains("managed");
    }

    /**
     * Generate experience summary
     */
    private String generateExperienceSummary(double years, int jobCount, boolean hasSection) {
        StringBuilder summary = new StringBuilder();

        if (years > 0) {
            summary.append(String.format("%.1f", years)).append(" years of experience");
        } else {
            summary.append("Experience duration not clearly specified");
        }

        if (jobCount > 0) {
            summary.append(", ").append(jobCount).append(" position(s) mentioned");
        }

        if (hasSection) {
            summary.append(", dedicated experience section present");
        }

        return summary.toString();
    }

    /**
     * Calculate experience score
     */
    public double calculateExperienceScore(Map<String, Object> experienceData) {
        double score = 0.0;

        // Years of experience (40 points max)
        double years = (Double) experienceData.get("years");
        score += Math.min(years * 8, 40);

        // Number of positions (20 points max)
        int jobCount = (Integer) experienceData.get("jobCount");
        score += Math.min(jobCount * 5, 20);

        // Has experience section (20 points)
        if ((Boolean) experienceData.get("hasSection")) {
            score += 20;
        }

        // Has achievements (20 points)
        if ((Boolean) experienceData.get("hasAchievements")) {
            score += 20;
        }

        return Math.min(score, 100.0);
    }
}
