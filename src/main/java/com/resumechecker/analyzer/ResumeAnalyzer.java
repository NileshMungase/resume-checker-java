package com.resumechecker.analyzer;

import com.resumechecker.dao.SkillDAO;
import com.resumechecker.exception.DatabaseException;
import com.resumechecker.model.AnalysisResult;
import com.resumechecker.model.Resume;
import com.resumechecker.model.Skill;
import com.resumechecker.model.Suggestion;

import java.util.*;

/**
 * Main resume analyzer that coordinates all analysis components
 */
public class ResumeAnalyzer {

    private SkillDAO skillDAO;
    private SkillsAnalyzer skillsAnalyzer;
    private ExperienceAnalyzer experienceAnalyzer;
    private EducationAnalyzer educationAnalyzer;
    private FormatAnalyzer formatAnalyzer;

    public ResumeAnalyzer() {
        this.skillDAO = new SkillDAO();
        this.skillsAnalyzer = new SkillsAnalyzer();
        this.experienceAnalyzer = new ExperienceAnalyzer();
        this.educationAnalyzer = new EducationAnalyzer();
        this.formatAnalyzer = new FormatAnalyzer();
    }

    /**
     * Analyze resume and generate comprehensive results
     */
    public AnalysisResult analyzeResume(Resume resume) throws DatabaseException {
        String content = resume.getContentText();

        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("Resume content is empty");
        }

        AnalysisResult result = new AnalysisResult(resume.getResumeId());

        // Analyze different aspects
        analyzeSkills(content, result);
        analyzeExperience(content, result);
        analyzeEducation(content, result);
        analyzeFormat(content, result);

        // Calculate overall score
        result.calculateOverallScore();

        // Generate suggestions based on analysis
        generateSuggestions(result);

        return result;
    }

    /**
     * Analyze skills in resume
     */
    private void analyzeSkills(String content, AnalysisResult result) throws DatabaseException {
        List<Skill> allSkills = skillDAO.findAll();
        List<Skill> foundSkills = skillsAnalyzer.extractSkills(content, allSkills);

        // Store extracted skills
        StringBuilder skillsText = new StringBuilder();
        for (Skill skill : foundSkills) {
            if (skillsText.length() > 0)
                skillsText.append(", ");
            skillsText.append(skill.getSkillName());
        }
        result.setExtractedSkills(skillsText.toString());

        // Calculate skills score
        double score = skillsAnalyzer.calculateSkillsScore(foundSkills, allSkills);
        result.setSkillsScore(score);
    }

    /**
     * Analyze experience in resume
     */
    private void analyzeExperience(String content, AnalysisResult result) {
        Map<String, Object> experienceData = experienceAnalyzer.extractExperience(content);

        // Store extracted experience
        result.setExtractedExperience(experienceData.get("summary").toString());

        // Calculate experience score
        double score = experienceAnalyzer.calculateExperienceScore(experienceData);
        result.setExperienceScore(score);
    }

    /**
     * Analyze education in resume
     */
    private void analyzeEducation(String content, AnalysisResult result) {
        Map<String, Object> educationData = educationAnalyzer.extractEducation(content);

        // Store extracted education
        result.setExtractedEducation(educationData.get("summary").toString());

        // Calculate education score
        double score = educationAnalyzer.calculateEducationScore(educationData);
        result.setEducationScore(score);
    }

    /**
     * Analyze format and structure
     */
    private void analyzeFormat(String content, AnalysisResult result) {
        Map<String, Object> formatData = formatAnalyzer.analyzeFormat(content);

        // Calculate format score
        double score = formatAnalyzer.calculateFormatScore(formatData);
        result.setFormatScore(score);
    }

    /**
     * Generate improvement suggestions based on analysis
     */
    private void generateSuggestions(AnalysisResult result) {
        List<Suggestion> suggestions = new ArrayList<>();

        // Skills suggestions
        if (result.getSkillsScore() < 70) {
            suggestions.add(new Suggestion(
                    "Skills",
                    "Missing Skills",
                    "Add more relevant technical skills to your resume. Consider including popular technologies in your field.",
                    Suggestion.Priority.HIGH));
        }

        if (result.getSkillsScore() < 50) {
            suggestions.add(new Suggestion(
                    "Skills",
                    "Skill Diversity",
                    "Diversify your skill set by including both technical and soft skills.",
                    Suggestion.Priority.MEDIUM));
        }

        // Experience suggestions
        if (result.getExperienceScore() < 70) {
            suggestions.add(new Suggestion(
                    "Experience",
                    "Work Experience",
                    "Provide more detailed descriptions of your work experience. Include specific achievements and quantifiable results.",
                    Suggestion.Priority.HIGH));
        }

        if (!result.getExtractedExperience().toLowerCase().contains("year")) {
            suggestions.add(new Suggestion(
                    "Experience",
                    "Duration",
                    "Clearly mention the duration of your work experience (e.g., '2 years', '6 months').",
                    Suggestion.Priority.MEDIUM));
        }

        // Education suggestions
        if (result.getEducationScore() < 70) {
            suggestions.add(new Suggestion(
                    "Education",
                    "Educational Background",
                    "Provide complete educational details including degree, institution, and graduation year.",
                    Suggestion.Priority.HIGH));
        }

        // Format suggestions
        if (result.getFormatScore() < 70) {
            suggestions.add(new Suggestion(
                    "Format",
                    "Resume Structure",
                    "Improve resume structure by using clear section headers (e.g., EXPERIENCE, EDUCATION, SKILLS).",
                    Suggestion.Priority.MEDIUM));
        }

        if (result.getFormatScore() < 50) {
            suggestions.add(new Suggestion(
                    "Format",
                    "Length",
                    "Optimize resume length. Aim for 1-2 pages with concise, impactful content.",
                    Suggestion.Priority.LOW));
        }

        // Overall suggestions
        if (result.getOverallScore() < 60) {
            suggestions.add(new Suggestion(
                    "General",
                    "Overall Improvement",
                    "Your resume needs significant improvement. Focus on adding more relevant content and improving structure.",
                    Suggestion.Priority.HIGH));
        }

        result.setSuggestions(suggestions);
    }
}
