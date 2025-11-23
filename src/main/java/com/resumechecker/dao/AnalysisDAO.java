package com.resumechecker.dao;

import com.resumechecker.exception.DatabaseException;
import com.resumechecker.model.AnalysisResult;
import com.resumechecker.model.Suggestion;
import com.resumechecker.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Analysis operations
 */
public class AnalysisDAO {

    /**
     * Create a new analysis result
     */
    public AnalysisResult createAnalysis(AnalysisResult analysis) throws DatabaseException {
        String sql = "INSERT INTO analysis_results (resume_id, overall_score, skills_score, " +
                "experience_score, education_score, format_score, extracted_skills, " +
                "extracted_experience, extracted_education) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getInstance().getConnection();
            conn.setAutoCommit(false); // Start transaction

            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            stmt.setInt(1, analysis.getResumeId());
            stmt.setDouble(2, analysis.getOverallScore());
            stmt.setDouble(3, analysis.getSkillsScore());
            stmt.setDouble(4, analysis.getExperienceScore());
            stmt.setDouble(5, analysis.getEducationScore());
            stmt.setDouble(6, analysis.getFormatScore());
            stmt.setString(7, analysis.getExtractedSkills());
            stmt.setString(8, analysis.getExtractedExperience());
            stmt.setString(9, analysis.getExtractedEducation());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new DatabaseException("Creating analysis failed, no rows affected");
            }

            rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                analysis.setAnalysisId(rs.getInt(1));
            }

            // Save suggestions
            if (analysis.getSuggestions() != null && !analysis.getSuggestions().isEmpty()) {
                saveSuggestions(conn, analysis.getAnalysisId(), analysis.getSuggestions());
            }

            conn.commit();
            return analysis;

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("Error rolling back transaction: " + ex.getMessage());
                }
            }
            throw new DatabaseException("Error creating analysis", e);
        } finally {
            closeResources(conn, stmt, rs);
        }
    }

    /**
     * Save suggestions for an analysis
     */
    private void saveSuggestions(Connection conn, int analysisId, List<Suggestion> suggestions)
            throws SQLException {
        String sql = "INSERT INTO analysis_suggestions (analysis_id, category, suggestion_type, " +
                "suggestion_text, priority) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (Suggestion suggestion : suggestions) {
                stmt.setInt(1, analysisId);
                stmt.setString(2, suggestion.getCategory());
                stmt.setString(3, suggestion.getSuggestionType());
                stmt.setString(4, suggestion.getSuggestionText());
                stmt.setString(5, suggestion.getPriority().name());
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    /**
     * Find analysis by ID
     */
    public AnalysisResult findById(int analysisId) throws DatabaseException {
        String sql = "SELECT * FROM analysis_results WHERE analysis_id = ?";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getInstance().getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, analysisId);

            rs = stmt.executeQuery();

            if (rs.next()) {
                AnalysisResult analysis = mapResultSetToAnalysis(rs);
                analysis.setSuggestions(findSuggestionsByAnalysisId(analysisId));
                return analysis;
            }

            return null;

        } catch (SQLException e) {
            throw new DatabaseException("Error finding analysis by ID", e);
        } finally {
            closeResources(conn, stmt, rs);
        }
    }

    /**
     * Find analysis by resume ID
     */
    public AnalysisResult findByResumeId(int resumeId) throws DatabaseException {
        String sql = "SELECT * FROM analysis_results WHERE resume_id = ? " +
                "ORDER BY analysis_date DESC LIMIT 1";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getInstance().getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, resumeId);

            rs = stmt.executeQuery();

            if (rs.next()) {
                AnalysisResult analysis = mapResultSetToAnalysis(rs);
                analysis.setSuggestions(findSuggestionsByAnalysisId(analysis.getAnalysisId()));
                return analysis;
            }

            return null;

        } catch (SQLException e) {
            throw new DatabaseException("Error finding analysis by resume ID", e);
        } finally {
            closeResources(conn, stmt, rs);
        }
    }

    /**
     * Find all analyses for a resume
     */
    public List<AnalysisResult> findAllByResumeId(int resumeId) throws DatabaseException {
        String sql = "SELECT * FROM analysis_results WHERE resume_id = ? ORDER BY analysis_date DESC";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<AnalysisResult> analyses = new ArrayList<>();

        try {
            conn = DatabaseConnection.getInstance().getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, resumeId);

            rs = stmt.executeQuery();

            while (rs.next()) {
                AnalysisResult analysis = mapResultSetToAnalysis(rs);
                analysis.setSuggestions(findSuggestionsByAnalysisId(analysis.getAnalysisId()));
                analyses.add(analysis);
            }

            return analyses;

        } catch (SQLException e) {
            throw new DatabaseException("Error finding analyses by resume ID", e);
        } finally {
            closeResources(conn, stmt, rs);
        }
    }

    /**
     * Find suggestions by analysis ID
     */
    public List<Suggestion> findSuggestionsByAnalysisId(int analysisId) throws DatabaseException {
        String sql = "SELECT * FROM analysis_suggestions WHERE analysis_id = ? ORDER BY priority DESC";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Suggestion> suggestions = new ArrayList<>();

        try {
            conn = DatabaseConnection.getInstance().getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, analysisId);

            rs = stmt.executeQuery();

            while (rs.next()) {
                suggestions.add(mapResultSetToSuggestion(rs));
            }

            return suggestions;

        } catch (SQLException e) {
            throw new DatabaseException("Error finding suggestions by analysis ID", e);
        } finally {
            closeResources(conn, stmt, rs);
        }
    }

    /**
     * Delete analysis
     */
    public boolean deleteAnalysis(int analysisId) throws DatabaseException {
        String sql = "DELETE FROM analysis_results WHERE analysis_id = ?";

        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getInstance().getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, analysisId);

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Error deleting analysis", e);
        } finally {
            closeResources(conn, stmt, null);
        }
    }

    /**
     * Map ResultSet to AnalysisResult object
     */
    private AnalysisResult mapResultSetToAnalysis(ResultSet rs) throws SQLException {
        AnalysisResult analysis = new AnalysisResult();
        analysis.setAnalysisId(rs.getInt("analysis_id"));
        analysis.setResumeId(rs.getInt("resume_id"));
        analysis.setOverallScore(rs.getDouble("overall_score"));
        analysis.setSkillsScore(rs.getDouble("skills_score"));
        analysis.setExperienceScore(rs.getDouble("experience_score"));
        analysis.setEducationScore(rs.getDouble("education_score"));
        analysis.setFormatScore(rs.getDouble("format_score"));
        analysis.setExtractedSkills(rs.getString("extracted_skills"));
        analysis.setExtractedExperience(rs.getString("extracted_experience"));
        analysis.setExtractedEducation(rs.getString("extracted_education"));
        analysis.setAnalysisDate(rs.getTimestamp("analysis_date"));
        return analysis;
    }

    /**
     * Map ResultSet to Suggestion object
     */
    private Suggestion mapResultSetToSuggestion(ResultSet rs) throws SQLException {
        Suggestion suggestion = new Suggestion();
        suggestion.setSuggestionId(rs.getInt("suggestion_id"));
        suggestion.setAnalysisId(rs.getInt("analysis_id"));
        suggestion.setCategory(rs.getString("category"));
        suggestion.setSuggestionType(rs.getString("suggestion_type"));
        suggestion.setSuggestionText(rs.getString("suggestion_text"));
        suggestion.setPriorityFromString(rs.getString("priority"));
        suggestion.setCreatedAt(rs.getTimestamp("created_at"));
        return suggestion;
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
