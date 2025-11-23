package com.resumechecker.dao;

import com.resumechecker.exception.DatabaseException;
import com.resumechecker.model.Resume;
import com.resumechecker.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Resume operations
 */
public class ResumeDAO {

    /**
     * Create a new resume record
     */
    public Resume createResume(Resume resume) throws DatabaseException {
        String sql = "INSERT INTO resumes (user_id, file_name, file_path, file_type, " +
                "file_size, content_text, status) VALUES (?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getInstance().getConnection();
            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            stmt.setInt(1, resume.getUserId());
            stmt.setString(2, resume.getFileName());
            stmt.setString(3, resume.getFilePath());
            stmt.setString(4, resume.getFileType());
            stmt.setLong(5, resume.getFileSize());
            stmt.setString(6, resume.getContentText());
            stmt.setString(7, resume.getStatus().name());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new DatabaseException("Creating resume failed, no rows affected");
            }

            rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                resume.setResumeId(rs.getInt(1));
            }

            return resume;

        } catch (SQLException e) {
            throw new DatabaseException("Error creating resume", e);
        } finally {
            closeResources(conn, stmt, rs);
        }
    }

    /**
     * Find resume by ID
     */
    public Resume findById(int resumeId) throws DatabaseException {
        String sql = "SELECT * FROM resumes WHERE resume_id = ?";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getInstance().getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, resumeId);

            rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToResume(rs);
            }

            return null;

        } catch (SQLException e) {
            throw new DatabaseException("Error finding resume by ID", e);
        } finally {
            closeResources(conn, stmt, rs);
        }
    }

    /**
     * Find all resumes for a user
     */
    public List<Resume> findByUserId(int userId) throws DatabaseException {
        String sql = "SELECT * FROM resumes WHERE user_id = ? ORDER BY upload_date DESC";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Resume> resumes = new ArrayList<>();

        try {
            conn = DatabaseConnection.getInstance().getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);

            rs = stmt.executeQuery();

            while (rs.next()) {
                resumes.add(mapResultSetToResume(rs));
            }

            return resumes;

        } catch (SQLException e) {
            throw new DatabaseException("Error finding resumes by user ID", e);
        } finally {
            closeResources(conn, stmt, rs);
        }
    }

    /**
     * Update resume
     */
    public boolean updateResume(Resume resume) throws DatabaseException {
        String sql = "UPDATE resumes SET content_text = ?, status = ? WHERE resume_id = ?";

        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getInstance().getConnection();
            stmt = conn.prepareStatement(sql);

            stmt.setString(1, resume.getContentText());
            stmt.setString(2, resume.getStatus().name());
            stmt.setInt(3, resume.getResumeId());

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Error updating resume", e);
        } finally {
            closeResources(conn, stmt, null);
        }
    }

    /**
     * Update resume status
     */
    public boolean updateStatus(int resumeId, Resume.ResumeStatus status) throws DatabaseException {
        String sql = "UPDATE resumes SET status = ? WHERE resume_id = ?";

        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getInstance().getConnection();
            stmt = conn.prepareStatement(sql);

            stmt.setString(1, status.name());
            stmt.setInt(2, resumeId);

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Error updating resume status", e);
        } finally {
            closeResources(conn, stmt, null);
        }
    }

    /**
     * Delete resume
     */
    public boolean deleteResume(int resumeId) throws DatabaseException {
        String sql = "DELETE FROM resumes WHERE resume_id = ?";

        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getInstance().getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, resumeId);

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Error deleting resume", e);
        } finally {
            closeResources(conn, stmt, null);
        }
    }

    /**
     * Map ResultSet to Resume object
     */
    private Resume mapResultSetToResume(ResultSet rs) throws SQLException {
        Resume resume = new Resume();
        resume.setResumeId(rs.getInt("resume_id"));
        resume.setUserId(rs.getInt("user_id"));
        resume.setFileName(rs.getString("file_name"));
        resume.setFilePath(rs.getString("file_path"));
        resume.setFileType(rs.getString("file_type"));
        resume.setFileSize(rs.getLong("file_size"));
        resume.setContentText(rs.getString("content_text"));
        resume.setUploadDate(rs.getTimestamp("upload_date"));
        resume.setStatusFromString(rs.getString("status"));
        return resume;
    }

    /**
     * Close database resources
     */
    private void closeResources(Connection conn, PreparedStatement stmt, ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                System.err.println("Error closing ResultSet: " + e.getMessage());
            }
        }
        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException e) {
                System.err.println("Error closing Statement: " + e.getMessage());
            }
        }
        DatabaseConnection.closeConnection(conn);
    }
}
