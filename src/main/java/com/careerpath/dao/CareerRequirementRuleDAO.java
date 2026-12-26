package com.careerpath.dao;

import com.careerpath.model.CareerRequirementRule;
import com.careerpath.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class CareerRequirementRuleDAO {

    public List<CareerRequirementRule> getByRequirementId(long requirementId) throws SQLException {
        String sql = "SELECT RULE_ID, REQUIREMENT_ID, EVALUATE_TYPE, MATCH_METHOD, "
                + "EXPECTED_VALUE, MIN_VALUE, MAX_VALUE, IS_ACTIVE "
                + "FROM CAREER_REQUIREMENT_RULE WHERE REQUIREMENT_ID = ? ORDER BY RULE_ID";
        List<CareerRequirementRule> rules = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, requirementId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) rules.add(map(rs));
            }
        }
        return rules;
    }

    public List<CareerRequirementRule> getByCareerId(long careerId) throws SQLException {
        String sql = "SELECT rr.RULE_ID, rr.REQUIREMENT_ID, rr.EVALUATE_TYPE, "
                + "rr.MATCH_METHOD, rr.EXPECTED_VALUE, rr.MIN_VALUE, rr.MAX_VALUE, rr.IS_ACTIVE "
                + "FROM CAREER_REQUIREMENT_RULE rr "
                + "JOIN CAREER_REQUIREMENT cr ON cr.REQUIREMENT_ID = rr.REQUIREMENT_ID "
                + "WHERE cr.CAREER_ID = ? ORDER BY cr.REQUIREMENT_ID, rr.RULE_ID";
        List<CareerRequirementRule> rules = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, careerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) rules.add(map(rs));
            }
        }
        return rules;
    }

    public long insert(CareerRequirementRule rule) throws SQLException {
        String sql = "INSERT INTO CAREER_REQUIREMENT_RULE "
                + "(REQUIREMENT_ID, EVALUATE_TYPE, MATCH_METHOD, EXPECTED_VALUE, MIN_VALUE, MAX_VALUE, IS_ACTIVE) "
                + "VALUES (?, ?, ?, ?, ?, ?, 1)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, rule);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("Rule ID was not generated.");
                return keys.getLong(1);
            }
        }
    }

    public boolean update(CareerRequirementRule rule) throws SQLException {
        String sql = "UPDATE CAREER_REQUIREMENT_RULE SET EVALUATE_TYPE = ?, MATCH_METHOD = ?, "
                + "EXPECTED_VALUE = ?, MIN_VALUE = ?, MAX_VALUE = ? "
                + "WHERE RULE_ID = ? AND REQUIREMENT_ID = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, rule.getEvaluateType());
            ps.setString(2, rule.getMatchMethod());
            ps.setString(3, rule.getExpectedValue());
            setDecimal(ps, 4, rule.getMinValue());
            setDecimal(ps, 5, rule.getMaxValue());
            ps.setLong(6, rule.getRuleId());
            ps.setLong(7, rule.getRequirementId());
            return ps.executeUpdate() > 0;
        }
    }

    /** The admin form maintains one rule per requirement; existing status is preserved. */
    public void saveSingleRule(CareerRequirementRule rule) throws SQLException {
        List<CareerRequirementRule> existing = getByRequirementId(rule.getRequirementId());
        if (existing.isEmpty()) {
            insert(rule);
        } else {
            CareerRequirementRule current = existing.get(0);
            rule.setRuleId(current.getRuleId());
            update(rule);
        }
    }

    public boolean setActive(long ruleId, long requirementId, boolean active) throws SQLException {
        String sql = "UPDATE CAREER_REQUIREMENT_RULE SET IS_ACTIVE = ? "
                + "WHERE RULE_ID = ? AND REQUIREMENT_ID = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setLong(2, ruleId);
            ps.setLong(3, requirementId);
            return ps.executeUpdate() > 0;
        }
    }

    private void bind(PreparedStatement ps, CareerRequirementRule rule) throws SQLException {
        ps.setLong(1, rule.getRequirementId());
        ps.setString(2, rule.getEvaluateType());
        ps.setString(3, rule.getMatchMethod());
        ps.setString(4, rule.getExpectedValue());
        setDecimal(ps, 5, rule.getMinValue());
        setDecimal(ps, 6, rule.getMaxValue());
    }

    private void setDecimal(PreparedStatement ps, int index, java.math.BigDecimal value)
            throws SQLException {
        if (value == null) ps.setNull(index, Types.DECIMAL);
        else ps.setBigDecimal(index, value);
    }

    private CareerRequirementRule map(ResultSet rs) throws SQLException {
        CareerRequirementRule rule = new CareerRequirementRule();
        rule.setRuleId(rs.getLong("RULE_ID"));
        rule.setRequirementId(rs.getLong("REQUIREMENT_ID"));
        rule.setEvaluateType(rs.getString("EVALUATE_TYPE"));
        rule.setMatchMethod(rs.getString("MATCH_METHOD"));
        rule.setExpectedValue(rs.getString("EXPECTED_VALUE"));
        rule.setMinValue(rs.getBigDecimal("MIN_VALUE"));
        rule.setMaxValue(rs.getBigDecimal("MAX_VALUE"));
        rule.setActive(rs.getBoolean("IS_ACTIVE"));
        return rule;
    }
}
