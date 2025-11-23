package com.resumechecker.analyzer;

import com.resumechecker.model.Skill;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Analyzer for extracting and evaluating skills from resume
 */
public class SkillsAnalyzer {

    /**
     * Extract skills from resume content
     */
    public List<Skill> extractSkills(String content, List<Skill> allSkills) {
        List<Skill> foundSkills = new ArrayList<>();
        String contentLower = content.toLowerCase();

        for (Skill skill : allSkills) {
            if (containsSkill(contentLower, skill.getSkillName())) {
                foundSkills.add(skill);
            }
        }

        return foundSkills;
    }

    /**
     * Check if content contains the skill (case-insensitive, word boundary aware)
     */
    private boolean containsSkill(String content, String skillName) {
        // Create pattern with word boundaries to avoid partial matches
        String pattern = "\\b" + Pattern.quote(skillName.toLowerCase()) + "\\b";
        return Pattern.compile(pattern).matcher(content).find();
    }

    /**
     * Calculate skills score based on found skills
     */
    public double calculateSkillsScore(List<Skill> foundSkills, List<Skill> allSkills) {
        if (foundSkills.isEmpty()) {
            return 0.0;
        }

        // Calculate weighted score based on skill importance
        double totalImportance = 0;
        double foundImportance = 0;

        for (Skill skill : allSkills) {
            totalImportance += skill.getImportanceLevel();
        }

        for (Skill skill : foundSkills) {
            foundImportance += skill.getImportanceLevel();
        }

        // Base score on percentage of important skills found
        double baseScore = (foundImportance / totalImportance) * 100;

        // Bonus for having diverse skills
        int uniqueCategories = getUniqueCategories(foundSkills).size();
        double diversityBonus = Math.min(uniqueCategories * 5, 20);

        // Cap at 100
        return Math.min(baseScore + diversityBonus, 100.0);
    }

    /**
     * Get unique skill categories
     */
    private List<String> getUniqueCategories(List<Skill> skills) {
        List<String> categories = new ArrayList<>();
        for (Skill skill : skills) {
            if (!categories.contains(skill.getCategory())) {
                categories.add(skill.getCategory());
            }
        }
        return categories;
    }

    /**
     * Get missing important skills
     */
    public List<Skill> getMissingImportantSkills(List<Skill> foundSkills, List<Skill> allSkills) {
        List<Skill> missing = new ArrayList<>();

        for (Skill skill : allSkills) {
            if (skill.getImportanceLevel() >= 8 && !foundSkills.contains(skill)) {
                missing.add(skill);
            }
        }

        return missing;
    }
}
