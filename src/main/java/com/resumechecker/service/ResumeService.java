package com.resumechecker.service;

import com.resumechecker.analyzer.ResumeAnalyzer;
import com.resumechecker.dao.AnalysisDAO;
import com.resumechecker.dao.ResumeDAO;
import com.resumechecker.exception.DatabaseException;
import com.resumechecker.exception.FileProcessingException;
import com.resumechecker.exception.ValidationException;
import com.resumechecker.model.AnalysisResult;
import com.resumechecker.model.Resume;
import com.resumechecker.parser.ResumeParserFactory;
import com.resumechecker.util.ConfigUtil;
import com.resumechecker.util.ValidationUtil;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/**
 * Service class for resume-related operations
 */
public class ResumeService {

    private ResumeDAO resumeDAO;
    private AnalysisDAO analysisDAO;
    private ResumeAnalyzer analyzer;
    private ConfigUtil config;

    public ResumeService() {
        this.resumeDAO = new ResumeDAO();
        this.analysisDAO = new AnalysisDAO();
        this.analyzer = new ResumeAnalyzer();
        this.config = ConfigUtil.getInstance();
    }

    /**
     * Upload and save resume
     */
    public Resume uploadResume(int userId, String fileName, InputStream fileContent,
            long fileSize) throws ValidationException, FileProcessingException, DatabaseException {

        // Validate file extension
        String extension = ValidationUtil.getFileExtension(fileName);
        String[] allowedExtensions = config.getAllowedExtensions();

        if (!ValidationUtil.isValidFileExtension(fileName, allowedExtensions)) {
            throw new ValidationException("File type not supported. Allowed types: " +
                    String.join(", ", allowedExtensions));
        }

        // Validate file size
        long maxSize = config.getMaxFileSize();
        if (fileSize > maxSize) {
            throw new ValidationException("File size exceeds maximum allowed size of " +
                    (maxSize / 1024 / 1024) + " MB");
        }

        // Sanitize filename
        String sanitizedFileName = ValidationUtil.sanitizeFileName(fileName);
        String uniqueFileName = System.currentTimeMillis() + "_" + sanitizedFileName;

        // Save file to disk
        String uploadDir = config.getUploadDirectory();
        File directory = new File(uploadDir);
        if (!directory.exists()) {
            directory.mkdirs();
        }

        String filePath = uploadDir + File.separator + uniqueFileName;
        File file = new File(filePath);

        try (FileOutputStream fos = new FileOutputStream(file)) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = fileContent.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
            }
        } catch (IOException e) {
            throw new FileProcessingException("Failed to save file", e);
        }

        // Parse resume content
        String content;
        try {
            content = ResumeParserFactory.parseResume(file);
        } catch (FileProcessingException e) {
            // Delete file if parsing fails
            file.delete();
            throw e;
        }

        // Create resume record
        Resume resume = new Resume(userId, sanitizedFileName, filePath, extension, fileSize);
        resume.setContentText(content);

        return resumeDAO.createResume(resume);
    }

    /**
     * Analyze resume
     */
    public AnalysisResult analyzeResume(int resumeId) throws DatabaseException {
        // Get resume
        Resume resume = resumeDAO.findById(resumeId);
        if (resume == null) {
            throw new DatabaseException("Resume not found");
        }

        // Update status to processing
        resumeDAO.updateStatus(resumeId, Resume.ResumeStatus.PROCESSING);

        try {
            // Analyze resume
            AnalysisResult result = analyzer.analyzeResume(resume);

            // Save analysis results
            analysisDAO.createAnalysis(result);

            // Update status to analyzed
            resumeDAO.updateStatus(resumeId, Resume.ResumeStatus.ANALYZED);

            return result;

        } catch (Exception e) {
            // Update status to error
            resumeDAO.updateStatus(resumeId, Resume.ResumeStatus.ERROR);
            throw new DatabaseException("Error analyzing resume", e);
        }
    }

    /**
     * Get resume by ID
     */
    public Resume getResumeById(int resumeId) throws DatabaseException {
        return resumeDAO.findById(resumeId);
    }

    /**
     * Get all resumes for a user
     */
    public List<Resume> getUserResumes(int userId) throws DatabaseException {
        return resumeDAO.findByUserId(userId);
    }

    /**
     * Get analysis result for a resume
     */
    public AnalysisResult getAnalysisResult(int resumeId) throws DatabaseException {
        return analysisDAO.findByResumeId(resumeId);
    }

    /**
     * Delete resume
     */
    public boolean deleteResume(int resumeId) throws DatabaseException {
        Resume resume = resumeDAO.findById(resumeId);
        if (resume != null) {
            // Delete file from disk
            File file = new File(resume.getFilePath());
            if (file.exists()) {
                file.delete();
            }

            // Delete from database
            return resumeDAO.deleteResume(resumeId);
        }
        return false;
    }
}
