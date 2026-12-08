package com.careerpath.dao;

import com.careerpath.model.CareerRequirement;
import com.careerpath.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CareerRequirementDAO {

    /** Returns active and inactive requirements so the admin can manage both. */
    public List<CareerRequirement> getByCareerId(int careerId) throws SQLException {
        String sql = "SELECT REQUIREMENT_ID, CAREER_ID, REQUIREMENT_TYPE, "
                + "REQUIREMENT_NAME, DESCRIPTION, IS_ACTIVE "
                + "FROM CAREER_REQUIREMENT WHERE CAREER_ID = ? "
                + "ORDER BY CASE REQUIREMENT_TYPE "
                + "WHEN 'ACADEMIC' THEN 1 WHEN 'PERSONAL_SKILL' THEN 2 "
                + "WHEN 'TECHNICAL_SKILL' THEN 3 WHEN 'TOOL' THEN 4 ELSE 5 END, "
                + "REQUIREMENT_NAME";
        List<CareerRequirement> results = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, careerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) results.add(map(rs));
            }
        }
        return results;
    }

    public CareerRequirement getById(int id) throws SQLException {
        String sql = "SELECT REQUIREMENT_ID, CAREER_ID, REQUIREMENT_TYPE, "
                + "REQUIREMENT_NAME, DESCRIPTION, IS_ACTIVE "
                + "FROM CAREER_REQUIREMENT WHERE REQUIREMENT_ID = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /**
     * Checks whether the same requirement already exists for this career.
     * Inactive rows are included so deactivating a requirement cannot be used
     * to create a duplicate. Pass 0 for excludeRequirementId when adding.
     */
    public boolean existsDuplicate(int careerId, String requirementType,
                                   String requirementName, int excludeRequirementId)
            throws SQLException {
        String sql = "SELECT 1 FROM CAREER_REQUIREMENT "
                + "WHERE CAREER_ID = ? "
                + "AND REQUIREMENT_TYPE = ? "
                + "AND LOWER(TRIM(REQUIREMENT_NAME)) = LOWER(TRIM(?)) "
                + "AND REQUIREMENT_ID <> ? "
                + "LIMIT 1";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, careerId);
            ps.setString(2, requirementType);
            ps.setString(3, requirementName);
            ps.setInt(4, excludeRequirementId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int insert(CareerRequirement requirement) throws SQLException {
        String sql = "INSERT INTO CAREER_REQUIREMENT "
                + "(CAREER_ID, REQUIREMENT_TYPE, REQUIREMENT_NAME, DESCRIPTION, IS_ACTIVE) "
                + "VALUES (?, ?, ?, ?, 1)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, requirement.getCareerId());
            ps.setString(2, requirement.getRequirementType());
            ps.setString(3, requirement.getRequirementName());
            ps.setString(4, requirement.getDescription());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("Requirement ID was not generated.");
                return keys.getInt(1);
            }
        }
    }

    public boolean update(CareerRequirement requirement) throws SQLException {
        String sql = "UPDATE CAREER_REQUIREMENT SET REQUIREMENT_TYPE = ?, "
                + "REQUIREMENT_NAME = ?, DESCRIPTION = ? "
                + "WHERE REQUIREMENT_ID = ? AND CAREER_ID = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, requirement.getRequirementType());
            ps.setString(2, requirement.getRequirementName());
            ps.setString(3, requirement.getDescription());
            ps.setInt(4, requirement.getRequirementId());
            ps.setInt(5, requirement.getCareerId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean setActive(int requirementId, int careerId, boolean active) throws SQLException {
        String sql = "UPDATE CAREER_REQUIREMENT SET IS_ACTIVE = ? "
                + "WHERE REQUIREMENT_ID = ? AND CAREER_ID = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setInt(2, requirementId);
            ps.setInt(3, careerId);
            return ps.executeUpdate() > 0;
        }
    }

    private CareerRequirement map(ResultSet rs) throws SQLException {
        CareerRequirement requirement = new CareerRequirement();
        requirement.setRequirementId(rs.getInt("REQUIREMENT_ID"));
        requirement.setCareerId(rs.getInt("CAREER_ID"));
        requirement.setRequirementType(rs.getString("REQUIREMENT_TYPE"));
        requirement.setRequirementName(rs.getString("REQUIREMENT_NAME"));
        requirement.setDescription(rs.getString("DESCRIPTION"));
        requirement.setActive(rs.getBoolean("IS_ACTIVE"));
        return requirement;
    }
}
