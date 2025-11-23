package com.resumechecker.model;

import java.sql.Timestamp;

/**
 * Resume model representing an uploaded resume
 */
public class Resume {
    private int resumeId;
    private int userId;
    private String fileName;
    private String filePath;
    private String fileType;
    private long fileSize;
    private String contentText;
    private Timestamp uploadDate;
    private ResumeStatus status;

    // Enum for resume status
    public enum ResumeStatus {
        UPLOADED,
        PROCESSING,
        ANALYZED,
        ERROR
    }

    // Constructors
    public Resume() {
        this.status = ResumeStatus.UPLOADED;
    }

    public Resume(int userId, String fileName, String filePath, String fileType, long fileSize) {
        this.userId = userId;
        this.fileName = fileName;
        this.filePath = filePath;
        this.fileType = fileType;
        this.fileSize = fileSize;
        this.status = ResumeStatus.UPLOADED;
    }

    // Getters and Setters
    public int getResumeId() {
        return resumeId;
    }

    public void setResumeId(int resumeId) {
        this.resumeId = resumeId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    public long getFileSize() {
        return fileSize;
    }

    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }

    public String getContentText() {
        return contentText;
    }

    public void setContentText(String contentText) {
        this.contentText = contentText;
    }

    public Timestamp getUploadDate() {
        return uploadDate;
    }

    public void setUploadDate(Timestamp uploadDate) {
        this.uploadDate = uploadDate;
    }

    public ResumeStatus getStatus() {
        return status;
    }

    public void setStatus(ResumeStatus status) {
        this.status = status;
    }

    public void setStatusFromString(String status) {
        this.status = ResumeStatus.valueOf(status);
    }

    @Override
    public String toString() {
        return "Resume{" +
                "resumeId=" + resumeId +
                ", userId=" + userId +
                ", fileName='" + fileName + '\'' +
                ", fileType='" + fileType + '\'' +
                ", fileSize=" + fileSize +
                ", status=" + status +
                ", uploadDate=" + uploadDate +
                '}';
    }
}
