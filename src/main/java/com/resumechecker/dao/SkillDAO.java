package com.resumechecker.dao;

import com.resumechecker.exception.DatabaseException;
import com.resumechecker.model.Skill;
import com.resumechecker.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Skill operations
 */
public class SkillDAO {

    /**
     * Find all skills
     */
    public List<Skill> findAll() throws DatabaseException {
        String sql = "SELECT * FROM skills ORDER BY importance_level DESC, skill_name";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Skill> skills = new ArrayList<>();

        try {
            conn = DatabaseConnection.getInstance().getConnection();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();

            while (rs.next()) {
                skills.add(mapResultSetToSkill(rs));
            }

            return skills;

        } catch (SQLException e) {
            throw new DatabaseException("Error finding all skills", e);
        } finally {
            closeResources(conn, stmt, rs);
        }
    }

    /**
     * Find skills by category
     */
    public List<Skill> findByCategory(String category) throws DatabaseException {
        String sql = "SELECT * FROM skills WHERE category = ? ORDER BY importance_level DESC";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Skill> skills = new ArrayList<>();

        try {
            conn = DatabaseConnection.getInstance().getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, category);
            rs = stmt.executeQuery();

            while (rs.next()) {
                skills.add(mapResultSetToSkill(rs));
            }

            return skills;

        } catch (SQLException e) {
            throw new DatabaseException("Error finding skills by category", e);
        } finally {
            closeResources(conn, stmt, rs);
        }
    }

    /**
     * Find skill by name
     */
    public Skill findByName(String skillName) throws DatabaseException {
        String sql = "SELECT * FROM skills WHERE LOWER(skill_name) = LOWER(?)";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getInstance().getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, skillName);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToSkill(rs);
            }

            return null;

        } catch (SQLException e) {
            throw new DatabaseException("Error finding skill by name", e);
        } finally {
            closeResources(conn, stmt, rs);
        }
    }

    /**
     * Search skills by partial name match
     */
    public List<Skill> searchByName(String searchTerm) throws DatabaseException {
        String sql = "SELECT * FROM skills WHERE LOWER(skill_name) LIKE LOWER(?) " +
                "ORDER BY importance_level DESC";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Skill> skills = new ArrayList<>();

        try {
            conn = DatabaseConnection.getInstance().getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, "%" + searchTerm + "%");
            rs = stmt.executeQuery();

            while (rs.next()) {
                skills.add(mapResultSetToSkill(rs));
            }

            return skills;

        } catch (SQLException e) {
            throw new DatabaseException("Error searching skills", e);
        } finally {
            closeResources(conn, stmt, rs);
        }
    }

    /**
     * Create a new skill
     */
    public Skill createSkill(Skill skill) throws DatabaseException {
        String sql = "INSERT INTO skills (skill_name, category, importance_level) VALUES (?, ?, ?)";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getInstance().getConnection();
            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            stmt.setString(1, skill.getSkillName());
            stmt.setString(2, skill.getCategory());
            stmt.setInt(3, skill.getImportanceLevel());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new DatabaseException("Creating skill failed, no rows affected");
            }

            rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                skill.setSkillId(rs.getInt(1));
            }

            return skill;

        } catch (SQLException e) {
            throw new DatabaseException("Error creating skill", e);
        } finally {
            closeResources(conn, stmt, rs);
        }
    }

    /**
     * Get all unique categories
     */
    public List<String> getAllCategories() throws DatabaseException {
        String sql = "SELECT DISTINCT category FROM skills ORDER BY category";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<String> categories = new ArrayList<>();

        try {
            conn = DatabaseConnection.getInstance().getConnection();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();

            while (rs.next()) {
                categories.add(rs.getString("category"));
            }

            return categories;

        } catch (SQLException e) {
            throw new DatabaseException("Error getting categories", e);
        } finally {
            closeResources(conn, stmt, rs);
        }
    }

    /**
     * Map ResultSet to Skill object
     */
    private Skill mapResultSetToSkill(ResultSet rs) throws SQLException {
        Skill skill = new Skill();
        skill.setSkillId(rs.getInt("skill_id"));
        skill.setSkillName(rs.getString("skill_name"));
        skill.setCategory(rs.getString("category"));
        skill.setImportanceLevel(rs.getInt("importance_level"));
        return skill;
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
