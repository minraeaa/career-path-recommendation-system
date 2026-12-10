package com.careerpath.dao;

import com.careerpath.model.LearningSuggestion;
import com.careerpath.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Persists one LearningSuggestion per ProfileAnalysis and its reusable resources. */
public class LearningSuggestionDAO {

    public long saveOrReplaceResources(long analysisId, List<Long> resourceIds) throws SQLException {
        if (analysisId <= 0) throw new IllegalArgumentException("A valid analysis ID is required.");
        List<Long> ids = resourceIds == null ? new ArrayList<>() : new ArrayList<>(resourceIds);

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                Long suggestionId = findSuggestionId(con, analysisId);
                if (suggestionId == null) {
                    String insert = "INSERT INTO learning_suggestion (analysisId, suggestionDate) "
                            + "VALUES (?, CURRENT_TIMESTAMP)";
                    try (PreparedStatement ps = con.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS)) {
                        ps.setLong(1, analysisId);
                        ps.executeUpdate();
                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            if (!keys.next()) throw new SQLException("Learning Suggestion ID was not returned.");
                            suggestionId = keys.getLong(1);
                        }
                    }
                } else {
                    try (PreparedStatement ps = con.prepareStatement(
                            "UPDATE learning_suggestion SET suggestionDate=CURRENT_TIMESTAMP WHERE suggestionId=?")) {
                        ps.setLong(1, suggestionId);
                        ps.executeUpdate();
                    }
                    try (PreparedStatement ps = con.prepareStatement(
                            "DELETE FROM learning_suggestion_resource WHERE suggestionId=?")) {
                        ps.setLong(1, suggestionId);
                        ps.executeUpdate();
                    }
                }

                String linkSql = "INSERT INTO learning_suggestion_resource (suggestionId, resourcesId) VALUES (?, ?)";
                try (PreparedStatement ps = con.prepareStatement(linkSql)) {
                    for (Long resourceId : ids) {
                        if (resourceId == null || resourceId <= 0) continue;
                        ps.setLong(1, suggestionId);
                        ps.setLong(2, resourceId);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                con.commit();
                return suggestionId;
            } catch (SQLException | RuntimeException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public LearningSuggestion getByAnalysisId(long analysisId) throws SQLException {
        String sql = "SELECT suggestionId, analysisId, suggestionDate "
                + "FROM learning_suggestion WHERE analysisId=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, analysisId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                LearningSuggestion item = new LearningSuggestion();
                item.setSuggestionId(rs.getLong("suggestionId"));
                item.setAnalysisId(rs.getLong("analysisId"));
                item.setSuggestionDate(rs.getTimestamp("suggestionDate"));
                item.setResourceIds(loadResourceIds(con, item.getSuggestionId()));
                return item;
            }
        }
    }

    private Long findSuggestionId(Connection con, long analysisId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT suggestionId FROM learning_suggestion WHERE analysisId=?")) {
            ps.setLong(1, analysisId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : null;
            }
        }
    }

    private List<Long> loadResourceIds(Connection con, long suggestionId) throws SQLException {
        List<Long> ids = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT resourcesId FROM learning_suggestion_resource WHERE suggestionId=? ORDER BY resourcesId")) {
            ps.setLong(1, suggestionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ids.add(rs.getLong("resourcesId"));
            }
        }
        return ids;
    }
}
