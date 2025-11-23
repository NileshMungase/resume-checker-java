package com.resumechecker.servlet;

import com.google.gson.Gson;
import com.resumechecker.exception.DatabaseException;
import com.resumechecker.model.AnalysisResult;
import com.resumechecker.model.Resume;
import com.resumechecker.service.ResumeService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Servlet for viewing analysis results
 */
@WebServlet("/results")
public class ResultsServlet extends HttpServlet {

    private ResumeService resumeService;
    private Gson gson;

    @Override
    public void init() throws ServletException {
        resumeService = new ResumeService();
        gson = new Gson();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Check if user is logged in
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String resumeIdParam = request.getParameter("resumeId");

        if (resumeIdParam != null && !resumeIdParam.isEmpty()) {
            try {
                int resumeId = Integer.parseInt(resumeIdParam);

                // Get resume and analysis
                Resume resume = resumeService.getResumeById(resumeId);
                AnalysisResult analysis = resumeService.getAnalysisResult(resumeId);

                request.setAttribute("resume", resume);
                request.setAttribute("analysis", analysis);

                request.getRequestDispatcher("/jsp/results.jsp").forward(request, response);

            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid resume ID");
            } catch (DatabaseException e) {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Error retrieving results: " + e.getMessage());
            }
        } else {
            // Show all user resumes
            try {
                int userId = (Integer) session.getAttribute("userId");
                List<Resume> resumes = resumeService.getUserResumes(userId);

                request.setAttribute("resumes", resumes);
                request.getRequestDispatcher("/jsp/dashboard.jsp").forward(request, response);

            } catch (DatabaseException e) {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Error retrieving resumes: " + e.getMessage());
            }
        }
    }

    /**
     * Get results as JSON (API endpoint)
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        Map<String, Object> jsonResponse = new HashMap<>();

        try {
            // Check if user is logged in
            HttpSession session = request.getSession(false);
            if (session == null || session.getAttribute("userId") == null) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                jsonResponse.put("success", false);
                jsonResponse.put("error", "Please login to view results");
                response.getWriter().write(gson.toJson(jsonResponse));
                return;
            }

            String resumeIdParam = request.getParameter("resumeId");
            if (resumeIdParam == null || resumeIdParam.isEmpty()) {
                throw new IllegalArgumentException("Resume ID is required");
            }

            int resumeId = Integer.parseInt(resumeIdParam);

            // Get analysis result
            AnalysisResult analysis = resumeService.getAnalysisResult(resumeId);

            if (analysis == null) {
                jsonResponse.put("success", false);
                jsonResponse.put("error", "No analysis found for this resume");
            } else {
                Map<String, Object> resultData = new HashMap<>();
                resultData.put("overallScore", analysis.getOverallScore());
                resultData.put("skillsScore", analysis.getSkillsScore());
                resultData.put("experienceScore", analysis.getExperienceScore());
                resultData.put("educationScore", analysis.getEducationScore());
                resultData.put("formatScore", analysis.getFormatScore());
                resultData.put("extractedSkills", analysis.getExtractedSkills());
                resultData.put("extractedExperience", analysis.getExtractedExperience());
                resultData.put("extractedEducation", analysis.getExtractedEducation());

                // Convert suggestions to simple format
                List<Map<String, String>> suggestions = analysis.getSuggestions().stream()
                        .map(s -> {
                            Map<String, String> suggestionMap = new HashMap<>();
                            suggestionMap.put("category", s.getCategory());
                            suggestionMap.put("type", s.getSuggestionType());
                            suggestionMap.put("text", s.getSuggestionText());
                            suggestionMap.put("priority", s.getPriority().name());
                            return suggestionMap;
                        })
                        .collect(Collectors.toList());

                resultData.put("suggestions", suggestions);

                jsonResponse.put("success", true);
                jsonResponse.put("data", resultData);
            }

        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            jsonResponse.put("success", false);
            jsonResponse.put("error", "Invalid resume ID");

        } catch (IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            jsonResponse.put("success", false);
            jsonResponse.put("error", e.getMessage());

        } catch (DatabaseException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            jsonResponse.put("success", false);
            jsonResponse.put("error", "Error retrieving results: " + e.getMessage());
        }

        response.getWriter().write(gson.toJson(jsonResponse));
    }
}
