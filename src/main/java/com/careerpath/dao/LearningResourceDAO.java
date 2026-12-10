package com.careerpath.dao;

import com.careerpath.model.LearningResource;
import com.careerpath.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Maps ERD column names to the existing LearningResource Java bean properties. */
public class LearningResourceDAO {
    private static final String TABLE = "learning_resource";
    private static final String COLUMNS =
            "resourcesId AS RESOURCE_ID, resourcesName AS TITLE, resourcesType AS RESOURCE_TYPE, "
            + "provider AS PROVIDER, skillName AS SKILL_NAME, resourcesDesc AS DESCRIPTION, "
            + "resourcesUrl AS RESOURCE_URL, adminId AS CREATED_BY_ADMIN_ID, "
            + "is_active AS IS_ACTIVE, createdAt AS CREATED_AT";

    public List<LearningResource> getAll() throws SQLException {
        List<LearningResource> list = new ArrayList<>();
        String sql = "SELECT " + COLUMNS + " FROM " + TABLE
                + " ORDER BY createdAt DESC, resourcesId DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public LearningResource getById(long id) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM " + TABLE + " WHERE resourcesId=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        }
    }

    public long insert(LearningResource r) throws SQLException {
        String sql = "INSERT INTO " + TABLE
                + " (resourcesName, resourcesType, provider, skillName, resourcesDesc, resourcesUrl, adminId, is_active, createdAt) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, 1, CURRENT_TIMESTAMP)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindEditable(ps, r);
            if (r.getCreatedByAdminId() == null) ps.setNull(7, Types.BIGINT);
            else ps.setLong(7, r.getCreatedByAdminId());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
            }
        }
        throw new SQLException("The learning resource was inserted but its generated ID was not returned.");
    }

    public boolean update(LearningResource r) throws SQLException {
        String sql = "UPDATE " + TABLE
                + " SET resourcesName=?, resourcesType=?, provider=?, skillName=?, resourcesDesc=?, resourcesUrl=? "
                + "WHERE resourcesId=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bindEditable(ps, r);
            ps.setLong(7, r.getResourceId());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean setActive(long id, boolean active) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE " + TABLE + " SET is_active=? WHERE resourcesId=?")) {
            ps.setBoolean(1, active);
            ps.setLong(2, id);
            return ps.executeUpdate() == 1;
        }
    }

    private void bindEditable(PreparedStatement ps, LearningResource r) throws SQLException {
        ps.setString(1, r.getTitle());
        ps.setString(2, r.getResourceType());
        ps.setString(3, r.getProvider());
        ps.setString(4, r.getSkillName());
        ps.setString(5, r.getDescription());
        ps.setString(6, r.getResourceUrl());
    }

    private LearningResource map(ResultSet rs) throws SQLException {
        LearningResource r = new LearningResource();
        r.setResourceId(rs.getLong("RESOURCE_ID"));
        r.setTitle(rs.getString("TITLE"));
        r.setResourceType(rs.getString("RESOURCE_TYPE"));
        r.setProvider(rs.getString("PROVIDER"));
        r.setSkillName(rs.getString("SKILL_NAME"));
        r.setDescription(rs.getString("DESCRIPTION"));
        r.setResourceUrl(rs.getString("RESOURCE_URL"));
        long adminId = rs.getLong("CREATED_BY_ADMIN_ID");
        r.setCreatedByAdminId(rs.wasNull() ? null : adminId);
        r.setActive(rs.getBoolean("IS_ACTIVE"));
        r.setCreatedAt(rs.getTimestamp("CREATED_AT"));
        return r;
    }
}
