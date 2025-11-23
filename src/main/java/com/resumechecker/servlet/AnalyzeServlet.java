package com.resumechecker.servlet;

import com.google.gson.Gson;
import com.resumechecker.exception.DatabaseException;
import com.resumechecker.model.AnalysisResult;
import com.resumechecker.service.ResumeService;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Servlet for analyzing resumes
 */
@WebServlet("/analyze")
@MultipartConfig
public class AnalyzeServlet extends HttpServlet {

    private ResumeService resumeService;
    private Gson gson;

    @Override
    public void init() throws ServletException {
        resumeService = new ResumeService();
        gson = new Gson();
    }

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
                jsonResponse.put("error", "Please login to analyze resume");
                response.getWriter().write(gson.toJson(jsonResponse));
                return;
            }

            // Get resume ID
            String resumeIdParam = request.getParameter("resumeId");
            if (resumeIdParam == null || resumeIdParam.isEmpty()) {
                throw new IllegalArgumentException("Resume ID is required");
            }

            int resumeId = Integer.parseInt(resumeIdParam);

            // Analyze resume
            AnalysisResult result = resumeService.analyzeResume(resumeId);

            jsonResponse.put("success", true);
            jsonResponse.put("message", "Resume analyzed successfully");
            jsonResponse.put("analysisId", result.getAnalysisId());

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
            jsonResponse.put("error", "Error analyzing resume: " + e.getMessage());
        }

        response.getWriter().write(gson.toJson(jsonResponse));
    }
}
