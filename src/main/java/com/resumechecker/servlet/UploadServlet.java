package com.resumechecker.servlet;

import com.google.gson.Gson;
import com.resumechecker.exception.DatabaseException;
import com.resumechecker.exception.FileProcessingException;
import com.resumechecker.exception.ValidationException;
import com.resumechecker.model.Resume;
import com.resumechecker.service.ResumeService;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Servlet for resume upload
 */
@WebServlet("/upload")
@MultipartConfig(fileSizeThreshold = 1024 * 1024 * 2, // 2MB
        maxFileSize = 1024 * 1024 * 10, // 10MB
        maxRequestSize = 1024 * 1024 * 50 // 50MB
)
public class UploadServlet extends HttpServlet {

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
        request.getRequestDispatcher("/jsp/upload.jsp").forward(request, response);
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
                jsonResponse.put("error", "Please login to upload resume");
                response.getWriter().write(gson.toJson(jsonResponse));
                return;
            }

            int userId = (Integer) session.getAttribute("userId");

            // Get uploaded file
            Part filePart = request.getPart("resume");

            if (filePart == null) {
                throw new ValidationException("No file uploaded");
            }

            String fileName = getFileName(filePart);
            long fileSize = filePart.getSize();

            // Upload and process resume
            Resume resume;
            try (InputStream fileContent = filePart.getInputStream()) {
                resume = resumeService.uploadResume(userId, fileName, fileContent, fileSize);
            }

            jsonResponse.put("success", true);
            jsonResponse.put("message", "Resume uploaded successfully");
            jsonResponse.put("resumeId", resume.getResumeId());
            jsonResponse.put("fileName", resume.getFileName());

        } catch (ValidationException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            jsonResponse.put("success", false);
            jsonResponse.put("error", e.getMessage());

        } catch (FileProcessingException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            jsonResponse.put("success", false);
            jsonResponse.put("error", "Error processing file: " + e.getMessage());

        } catch (DatabaseException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            jsonResponse.put("success", false);
            jsonResponse.put("error", "Database error: " + e.getMessage());
        }

        response.getWriter().write(gson.toJson(jsonResponse));
    }

    /**
     * Extract filename from Part header
     */
    private String getFileName(Part part) {
        String contentDisposition = part.getHeader("content-disposition");
        String[] tokens = contentDisposition.split(";");

        for (String token : tokens) {
            if (token.trim().startsWith("filename")) {
                return token.substring(token.indexOf('=') + 1).trim()
                        .replace("\"", "");
            }
        }

        return "unknown";
    }
}
