<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ page import="com.resumechecker.model.Resume" %>
        <%@ page import="com.resumechecker.model.AnalysisResult" %>
            <%@ page import="com.resumechecker.model.Suggestion" %>
                <%@ page import="java.util.List" %>
                    <% // Check authentication if (session==null || session.getAttribute("userId")==null) {
                        response.sendRedirect(request.getContextPath() + "/login" ); return; } // Get data attributes
                        Resume resume=(Resume) request.getAttribute("resume"); AnalysisResult analysis=(AnalysisResult)
                        request.getAttribute("analysis"); %>
                        <!DOCTYPE html>
                        <html lang="en">

                        <head>
                            <meta charset="UTF-8">
                            <meta name="viewport" content="width=device-width, initial-scale=1.0">
                            <title>Analysis Results - Resume Checker</title>
                            <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
                        </head>

                        <body>
                            <div class="container">
                                <header>
                                    <h1>Resume Analysis Results</h1>
                                    <a href="<%= request.getContextPath() %>/dashboard" class="btn btn-secondary">Back
                                        to Dashboard</a>
                                </header>

                                <% if (resume !=null && analysis !=null) { %>
                                    <main class="results-page">
                                        <div class="resume-info">
                                            <h2>
                                                <%= resume.getFileName() %>
                                            </h2>
                                            <p>Analyzed on: <%= analysis.getAnalysisDate() %>
                                            </p>
                                        </div>

                                        <div class="scores-grid">
                                            <div class="score-card overall">
                                                <h3>Overall Score</h3>
                                                <div class="score-value">
                                                    <%= String.format("%.1f", analysis.getOverallScore()) %>%
                                                </div>
                                                <div class="score-bar">
                                                    <div class="score-fill"
                                                        style="width: <%= analysis.getOverallScore() %>%"></div>
                                                </div>
                                            </div>

                                            <div class="score-card">
                                                <h3>Skills</h3>
                                                <div class="score-value">
                                                    <%= String.format("%.1f", analysis.getSkillsScore()) %>%
                                                </div>
                                                <div class="score-bar">
                                                    <div class="score-fill"
                                                        style="width: <%= analysis.getSkillsScore() %>%"></div>
                                                </div>
                                            </div>

                                            <div class="score-card">
                                                <h3>Experience</h3>
                                                <div class="score-value">
                                                    <%= String.format("%.1f", analysis.getExperienceScore()) %>%
                                                </div>
                                                <div class="score-bar">
                                                    <div class="score-fill"
                                                        style="width: <%= analysis.getExperienceScore() %>%"></div>
                                                </div>
                                            </div>

                                            <div class="score-card">
                                                <h3>Education</h3>
                                                <div class="score-value">
                                                    <%= String.format("%.1f", analysis.getEducationScore()) %>%
                                                </div>
                                                <div class="score-bar">
                                                    <div class="score-fill"
                                                        style="width: <%= analysis.getEducationScore() %>%"></div>
                                                </div>
                                            </div>

                                            <div class="score-card">
                                                <h3>Format</h3>
                                                <div class="score-value">
                                                    <%= String.format("%.1f", analysis.getFormatScore()) %>%
                                                </div>
                                                <div class="score-bar">
                                                    <div class="score-fill"
                                                        style="width: <%= analysis.getFormatScore() %>%"></div>
                                                </div>
                                            </div>
                                        </div>

                                        <div class="analysis-details">
                                            <div class="detail-section">
                                                <h3>📋 Extracted Skills</h3>
                                                <p>
                                                    <%= analysis.getExtractedSkills() !=null ?
                                                        analysis.getExtractedSkills() : "No skills extracted" %>
                                                </p>
                                            </div>

                                            <div class="detail-section">
                                                <h3>💼 Experience Summary</h3>
                                                <p>
                                                    <%= analysis.getExtractedExperience() !=null ?
                                                        analysis.getExtractedExperience()
                                                        : "No experience information found" %>
                                                </p>
                                            </div>

                                            <div class="detail-section">
                                                <h3>🎓 Education Summary</h3>
                                                <p>
                                                    <%= analysis.getExtractedEducation() !=null ?
                                                        analysis.getExtractedEducation()
                                                        : "No education information found" %>
                                                </p>
                                            </div>
                                        </div>

                                        <div class="suggestions-section">
                                            <h2>💡 Improvement Suggestions</h2>

                                            <% List<Suggestion> suggestions = analysis.getSuggestions();
                                                if (suggestions != null && !suggestions.isEmpty()) {
                                                for (Suggestion suggestion : suggestions) {
                                                %>
                                                <div
                                                    class="suggestion-card priority-<%= suggestion.getPriority().name().toLowerCase() %>">
                                                    <div class="suggestion-header">
                                                        <span class="suggestion-category">
                                                            <%= suggestion.getCategory() %>
                                                        </span>
                                                        <span class="suggestion-priority">
                                                            <%= suggestion.getPriority() %>
                                                        </span>
                                                    </div>
                                                    <p class="suggestion-text">
                                                        <%= suggestion.getSuggestionText() %>
                                                    </p>
                                                </div>
                                                <% } } else { %>
                                                    <p class="no-data">Great job! No major improvements needed.</p>
                                                    <% } %>
                                        </div>
                                    </main>
                                    <% } else { %>
                                        <main>
                                            <div class="error-container">
                                                <p class="no-data">No analysis results found for this resume.</p>
                                                <p>Please upload a resume from the dashboard to see results.</p>
                                                <a href="<%= request.getContextPath() %>/dashboard"
                                                    class="btn btn-primary">Go to Dashboard</a>
                                            </div>
                                        </main>
                                        <% } %>
                            </div>
                        </body>

                        </html>