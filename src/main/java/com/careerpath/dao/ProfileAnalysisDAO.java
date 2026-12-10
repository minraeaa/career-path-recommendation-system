package com.careerpath.dao;

import com.careerpath.model.ProfileAnalysis;
import com.careerpath.service.CareerRuleScoringService.RuleOutcome;
import com.careerpath.service.CareerRuleScoringService.ScoreReport;
import com.careerpath.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

/**
 * Persists completed career profile analyses.
 * A refresh for the same student/career updates the latest row rather than
 * creating another row every time the page is opened.
 */
public class ProfileAnalysisDAO {

    public long saveOrUpdate(long userId, ScoreReport report) throws SQLException {
        if (userId <= 0 || report == null || !report.isComplete()) {
            throw new IllegalArgumentException("A completed analysis and valid student ID are required.");
        }

        String strengths = joinOutcomes(report, "REPORTED");
        String weaknesses = joinOutcomes(report, "NOT_LISTED");
        if (strengths.length() > 1000) strengths = strengths.substring(0, 1000);
        if (weaknesses.length() > 1000) weaknesses = weaknesses.substring(0, 1000);

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                Long assessmentId = findLatestCompletedAssessmentId(con, userId);
                Long existingId = findLatestAnalysisId(con, userId, report.getCareerId());

                if (existingId != null) {
                    String update = "UPDATE profile_analysis SET STRENGTH=?, WEAKNESS=?, "
                            + "ANALYSIS_DATE=CURRENT_TIMESTAMP, ASSESSMENT_ID=? "
                            + "WHERE ANALYSIS_ID=?";
                    try (PreparedStatement ps = con.prepareStatement(update)) {
                        ps.setString(1, strengths);
                        ps.setString(2, weaknesses);
                        if (assessmentId == null) ps.setNull(3, Types.BIGINT);
                        else ps.setLong(3, assessmentId);
                        ps.setLong(4, existingId);
                        ps.executeUpdate();
                    }
                    con.commit();
                    return existingId;
                }

                String insert = "INSERT INTO profile_analysis "
                        + "(USER_ID, STRENGTH, WEAKNESS, ANALYSIS_DATE, CAREER_ID, ASSESSMENT_ID) "
                        + "VALUES (?, ?, ?, CURRENT_TIMESTAMP, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setLong(1, userId);
                    ps.setString(2, strengths);
                    ps.setString(3, weaknesses);
                    ps.setLong(4, report.getCareerId());
                    if (assessmentId == null) ps.setNull(5, Types.BIGINT);
                    else ps.setLong(5, assessmentId);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            long id = keys.getLong(1);
                            con.commit();
                            return id;
                        }
                    }
                }
                throw new SQLException("Profile analysis was saved but its generated ID was not returned.");
            } catch (SQLException | RuntimeException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public ProfileAnalysis getById(long analysisId) throws SQLException {
        String sql = "SELECT ANALYSIS_ID, USER_ID, STRENGTH, WEAKNESS, ANALYSIS_DATE, "
                + "CAREER_ID, ASSESSMENT_ID FROM profile_analysis WHERE ANALYSIS_ID=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, analysisId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public ProfileAnalysis getLatestForCareer(long userId, long careerId) throws SQLException {
        String sql = "SELECT ANALYSIS_ID, USER_ID, STRENGTH, WEAKNESS, ANALYSIS_DATE, "
                + "CAREER_ID, ASSESSMENT_ID FROM profile_analysis "
                + "WHERE USER_ID=? AND CAREER_ID=? ORDER BY ANALYSIS_DATE DESC, ANALYSIS_ID DESC LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, careerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    private Long findLatestAnalysisId(Connection con, long userId, long careerId) throws SQLException {
        String sql = "SELECT ANALYSIS_ID FROM profile_analysis WHERE USER_ID=? AND CAREER_ID=? "
                + "ORDER BY ANALYSIS_DATE DESC, ANALYSIS_ID DESC LIMIT 1";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, careerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : null;
            }
        }
    }

    private Long findLatestCompletedAssessmentId(Connection con, long userId) throws SQLException {
        String sql = "SELECT ASSESSMENT_ID FROM skills_assessment WHERE USER_ID=? "
                + "AND ASSESSMENT_STATUS='COMPLETED' "
                + "ORDER BY ASSESSMENT_DATE DESC, ASSESSMENT_ID DESC LIMIT 1";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong("ASSESSMENT_ID") : null;
            }
        }
    }

    private String joinOutcomes(ScoreReport report, String wantedStatus) {
        List<String> values = new ArrayList<>();
        for (RuleOutcome outcome : report.getRuleOutcomes()) {
            if (wantedStatus.equals(outcome.getStatus())
                    && ("TECHNICAL_SKILL".equals(outcome.getRequirementType())
                    || "TOOL".equals(outcome.getRequirementType()))) {
                values.add(outcome.getRequirementName());
            }
        }
        return String.join(", ", values);
    }

    private ProfileAnalysis map(ResultSet rs) throws SQLException {
        ProfileAnalysis item = new ProfileAnalysis();
        item.setAnalysisId(rs.getLong("ANALYSIS_ID"));
        item.setUserId(rs.getLong("USER_ID"));
        item.setStrength(rs.getString("STRENGTH"));
        item.setWeakness(rs.getString("WEAKNESS"));
        item.setAnalysisDate(rs.getTimestamp("ANALYSIS_DATE"));
        long careerId = rs.getLong("CAREER_ID");
        item.setCareerId(rs.wasNull() ? null : careerId);
        long assessmentId = rs.getLong("ASSESSMENT_ID");
        item.setAssessmentId(rs.wasNull() ? null : assessmentId);
        return item;
    }
}
