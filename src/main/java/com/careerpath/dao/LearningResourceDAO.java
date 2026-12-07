package com.careerpath.dao;

import com.careerpath.model.LearningResource;
import com.careerpath.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class LearningResourceDAO {

    private static LearningResource map(ResultSet rs) throws SQLException {
        LearningResource resource = new LearningResource();
        resource.setResourceId(rs.getLong("RESOURCE_ID"));
        resource.setTitle(rs.getString("TITLE"));
        resource.setResourceType(rs.getString("RESOURCE_TYPE"));
        resource.setSkillName(rs.getString("SKILL_NAME"));
        resource.setDescription(rs.getString("DESCRIPTION"));
        resource.setResourceUrl(rs.getString("RESOURCE_URL"));
        long adminId = rs.getLong("CREATED_BY_ADMIN_ID");
        resource.setCreatedByAdminId(rs.wasNull() ? null : adminId);
        resource.setActive(rs.getBoolean("IS_ACTIVE"));
        resource.setCreatedAt(rs.getTimestamp("CREATED_AT"));
        return resource;
    }

    public List<LearningResource> getAll() throws SQLException {
        String sql = "SELECT RESOURCE_ID, TITLE, RESOURCE_TYPE, SKILL_NAME, DESCRIPTION, "
                + "RESOURCE_URL, CREATED_BY_ADMIN_ID, IS_ACTIVE, CREATED_AT "
                + "FROM LEARNING_RESOURCE ORDER BY IS_ACTIVE DESC, CREATED_AT DESC, RESOURCE_ID DESC";
        List<LearningResource> resources = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) resources.add(map(rs));
        }
        return resources;
    }

    public LearningResource getById(long resourceId) throws SQLException {
        String sql = "SELECT RESOURCE_ID, TITLE, RESOURCE_TYPE, SKILL_NAME, DESCRIPTION, "
                + "RESOURCE_URL, CREATED_BY_ADMIN_ID, IS_ACTIVE, CREATED_AT "
                + "FROM LEARNING_RESOURCE WHERE RESOURCE_ID=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, resourceId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public long insert(LearningResource resource) throws SQLException {
        String sql = "INSERT INTO LEARNING_RESOURCE "
                + "(TITLE, RESOURCE_TYPE, SKILL_NAME, DESCRIPTION, RESOURCE_URL, CREATED_BY_ADMIN_ID, IS_ACTIVE) "
                + "VALUES (?, ?, ?, ?, ?, ?, 1)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, resource.getTitle());
            ps.setString(2, resource.getResourceType());
            ps.setString(3, resource.getSkillName());
            ps.setString(4, resource.getDescription());
            ps.setString(5, resource.getResourceUrl());
            if (resource.getCreatedByAdminId() == null) ps.setNull(6, java.sql.Types.BIGINT);
            else ps.setLong(6, resource.getCreatedByAdminId());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
            }
        }
        throw new SQLException("The learning resource was saved but its generated ID was not returned.");
    }

    public boolean update(LearningResource resource) throws SQLException {
        String sql = "UPDATE LEARNING_RESOURCE SET TITLE=?, RESOURCE_TYPE=?, SKILL_NAME=?, "
                + "DESCRIPTION=?, RESOURCE_URL=? WHERE RESOURCE_ID=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, resource.getTitle());
            ps.setString(2, resource.getResourceType());
            ps.setString(3, resource.getSkillName());
            ps.setString(4, resource.getDescription());
            ps.setString(5, resource.getResourceUrl());
            ps.setLong(6, resource.getResourceId());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean setActive(long resourceId, boolean active) throws SQLException {
        String sql = "UPDATE LEARNING_RESOURCE SET IS_ACTIVE=? WHERE RESOURCE_ID=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setLong(2, resourceId);
            return ps.executeUpdate() == 1;
        }
    }
}
