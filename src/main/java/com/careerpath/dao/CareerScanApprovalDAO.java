
package com.careerpath.dao;

import com.careerpath.util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CareerScanApprovalDAO {

    /**
     * Approves one extracted requirement.
     *
     * The career requirement, scoring rule and approval status
     * are saved in a single transaction.
     */
    public void approveRequirement(long extractedId, long adminId)
            throws SQLException {

        String selectSql =
            "SELECT er.SCAN_ID, er.REQUIREMENT_NAME, " +
            "er.REQUIREMENT_TYPE, er.OCCURRENCE_COUNT, " +
            "er.FREQUENCY_PERCENTAGE, er.APPROVAL_STATUS, " +
            "cs.CAREER_ID, cs.TOTAL_JOBS_SCANNED " +
            "FROM extracted_requirement er " +
            "JOIN career_scan cs ON er.SCAN_ID = cs.SCAN_ID " +
            "WHERE er.EXTRACTED_ID = ? " +
            "FOR UPDATE";

        String findRequirementSql =
            "SELECT REQUIREMENT_ID " +
            "FROM career_requirement " +
            "WHERE CAREER_ID = ? " +
            "AND LOWER(TRIM(REQUIREMENT_NAME)) = LOWER(TRIM(?)) " +
            "AND REQUIREMENT_TYPE = ? " +
            "LIMIT 1 FOR UPDATE";

        String insertRequirementSql =
            "INSERT INTO career_requirement " +
            "(CAREER_ID, REQUIREMENT_TYPE, REQUIREMENT_NAME, " +
            "DESCRIPTION, IS_ACTIVE) " +
            "VALUES (?, ?, ?, ?, 1)";

        String findRuleSql =
            "SELECT RULE_ID FROM career_requirement_rule " +
            "WHERE REQUIREMENT_ID = ? LIMIT 1 FOR UPDATE";

        String insertRuleSql =
            "INSERT INTO career_requirement_rule " +
            "(REQUIREMENT_ID, EVALUATE_TYPE, MATCH_METHOD, " +
            "EXPECTED_VALUE, MIN_VALUE, MAX_VALUE, IS_ACTIVE) " +
            "VALUES (?, ?, ?, ?, ?, ?, 1)";

        String updateApprovalSql =
            "UPDATE extracted_requirement " +
            "SET APPROVAL_STATUS = 'APPROVED', " +
            "REVIEWED_BY = ?, REVIEWED_AT = CURRENT_TIMESTAMP " +
            "WHERE EXTRACTED_ID = ?";

        String updateScanSql =
            "UPDATE career_scan cs " +
            "SET SCAN_STATUS = CASE " +
            "WHEN NOT EXISTS (" +
            "SELECT 1 FROM extracted_requirement er " +
            "WHERE er.SCAN_ID = cs.SCAN_ID " +
            "AND er.APPROVAL_STATUS = 'PENDING') " +
            "THEN 'COMPLETED' ELSE 'PENDING' END " +
            "WHERE cs.SCAN_ID = ?";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                long scanId;
                long careerId;
                int occurrenceCount;
                int totalJobs;
                String requirementName;
                String requirementType;
                String approvalStatus;
                BigDecimal frequency;

                // 1. Retrieve and lock the extracted requirement.
                try (PreparedStatement ps =
                        con.prepareStatement(selectSql)) {

                    ps.setLong(1, extractedId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                "Extracted requirement not found."
                            );
                        }

                        scanId = rs.getLong("SCAN_ID");
                        careerId = rs.getLong("CAREER_ID");
                        requirementName =
                            rs.getString("REQUIREMENT_NAME");
                        requirementType =
                            rs.getString("REQUIREMENT_TYPE");
                        occurrenceCount =
                            rs.getInt("OCCURRENCE_COUNT");
                        totalJobs =
                            rs.getInt("TOTAL_JOBS_SCANNED");
                        frequency =
                            rs.getBigDecimal("FREQUENCY_PERCENTAGE");
                        approvalStatus =
                            rs.getString("APPROVAL_STATUS");
                    }
                }

                if (!"PENDING".equalsIgnoreCase(approvalStatus)) {
                    throw new SQLException(
                        "This requirement has already been reviewed."
                    );
                }

                // 2. Determine the scoring rule.
                RuleConfiguration rule =
                    getRuleConfiguration(
                        requirementName,
                        requirementType
                    );

                if (rule == null) {
                    throw new SQLException(
                        "No supported scoring rule exists for: "
                        + requirementName
                    );
                }

                // 3. Check for an existing career requirement.
                Long requirementId = null;

                try (PreparedStatement ps =
                        con.prepareStatement(findRequirementSql)) {

                    ps.setLong(1, careerId);
                    ps.setString(2, requirementName);
                    ps.setString(3, requirementType);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {
                            requirementId =
                                rs.getLong("REQUIREMENT_ID");
                        }
                    }
                }

                // 4. Insert requirement if it does not exist.
                if (requirementId == null) {

                    String description =
                        "Identified in " + occurrenceCount
                        + " out of " + totalJobs
                        + " collected job postings ("
                        + frequency + "% frequency).";

                    try (PreparedStatement ps =
                            con.prepareStatement(
                                insertRequirementSql,
                                PreparedStatement.RETURN_GENERATED_KEYS
                            )) {

                        ps.setLong(1, careerId);
                        ps.setString(2, requirementType);
                        ps.setString(3, requirementName);
                        ps.setString(4, description);

                        ps.executeUpdate();

                        try (ResultSet keys = ps.getGeneratedKeys()) {

                            if (!keys.next()) {
                                throw new SQLException(
                                    "Failed to create career requirement."
                                );
                            }

                            requirementId = keys.getLong(1);
                        }
                    }
                }

                // 5. Check whether a scoring rule already exists.
                boolean ruleExists = false;

                try (PreparedStatement ps =
                        con.prepareStatement(findRuleSql)) {

                    ps.setLong(1, requirementId);

                    try (ResultSet rs = ps.executeQuery()) {
                        ruleExists = rs.next();
                    }
                }

                // 6. Insert scoring rule if it does not exist.
                if (!ruleExists) {

                    try (PreparedStatement ps =
                            con.prepareStatement(insertRuleSql)) {

                        ps.setLong(1, requirementId);
                        ps.setString(2, rule.evaluateType);
                        ps.setString(3, rule.matchMethod);

                        if (rule.expectedValue == null) {
                            ps.setNull(4, java.sql.Types.VARCHAR);
                        } else {
                            ps.setString(4, rule.expectedValue);
                        }

                        if (rule.minValue == null) {
                            ps.setNull(5, java.sql.Types.DECIMAL);
                        } else {
                            ps.setBigDecimal(5, rule.minValue);
                        }

                        if (rule.maxValue == null) {
                            ps.setNull(6, java.sql.Types.DECIMAL);
                        } else {
                            ps.setBigDecimal(6, rule.maxValue);
                        }

                        ps.executeUpdate();
                    }
                }

                // 7. Mark extracted requirement as approved.
                try (PreparedStatement ps =
                        con.prepareStatement(updateApprovalSql)) {

                    ps.setLong(1, adminId);
                    ps.setLong(2, extractedId);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                            "Failed to update approval status."
                        );
                    }
                }

                // 8. Update scan status.
                try (PreparedStatement ps =
                        con.prepareStatement(updateScanSql)) {

                    ps.setLong(1, scanId);
                    ps.executeUpdate();
                }

                con.commit();

            } catch (Exception e) {

                con.rollback();

                if (e instanceof SQLException) {
                    throw (SQLException) e;
                }

                throw new SQLException(
                    "Career requirement approval failed.", e
                );

            } finally {

                con.setAutoCommit(true);
            }
        }
    }


public boolean rejectRequirement(long extractedId, long adminId)
        throws SQLException {

    String checkSql =
        "SELECT APPROVAL_STATUS " +
        "FROM extracted_requirement " +
        "WHERE EXTRACTED_ID = ? " +
        "FOR UPDATE";

    String rejectSql =
        "UPDATE extracted_requirement " +
        "SET APPROVAL_STATUS = 'REJECTED', " +
        "REVIEWED_BY = ?, " +
        "REVIEWED_AT = CURRENT_TIMESTAMP " +
        "WHERE EXTRACTED_ID = ? " +
        "AND APPROVAL_STATUS = 'PENDING'";

    String updateScanSql =
        "UPDATE career_scan cs " +
        "SET SCAN_STATUS = CASE " +
        "WHEN EXISTS ( " +
        "SELECT 1 FROM extracted_requirement er " +
        "WHERE er.SCAN_ID = cs.SCAN_ID " +
        "AND er.APPROVAL_STATUS = 'PENDING' " +
        ") THEN 'PENDING' ELSE 'COMPLETED' END " +
        "WHERE cs.SCAN_ID = ( " +
        "SELECT SCAN_ID FROM extracted_requirement " +
        "WHERE EXTRACTED_ID = ? " +
        ")";

    try (Connection conn = DBConnection.getConnection()) {
        conn.setAutoCommit(false);

        try {
            // Lock and check the extracted requirement.
            try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
                ps.setLong(1, extractedId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next() ||
                        !"PENDING".equalsIgnoreCase(
                            rs.getString("APPROVAL_STATUS"))) {
                        conn.rollback();
                        return false;
                    }
                }
            }

            // Mark the requirement as rejected.
            int updated;

            try (PreparedStatement ps = conn.prepareStatement(rejectSql)) {
                ps.setLong(1, adminId);
                ps.setLong(2, extractedId);
                updated = ps.executeUpdate();
            }

            if (updated != 1) {
                conn.rollback();
                return false;
            }

            // Update the scan status.
            try (PreparedStatement ps =
                    conn.prepareStatement(updateScanSql)) {
                ps.setLong(1, extractedId);
                ps.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }
}


    /**
     * Returns the rule configuration supported by the
     * existing career recommendation system.
     */
    private RuleConfiguration getRuleConfiguration(
            String requirementName,
            String requirementType) {

        if ("TECHNICAL_SKILL".equals(requirementType)) {

            return new RuleConfiguration(
                "TECHNICAL_SKILL",
                "BINARY_MATCH",
                requirementName,
                null,
                null
            );
        }

        if ("TOOL".equals(requirementType)) {

            return new RuleConfiguration(
                "TOOL",
                "BINARY_MATCH",
                requirementName,
                null,
                null
            );
        }

        if ("PERSONAL_SKILL".equals(requirementType)) {

            if ("Problem Solving".equalsIgnoreCase(requirementName)) {

                return new RuleConfiguration(
                    "PROBLEM_SOLVE_SCORE",
                    "NORMALIZED_RANGE",
                    null,
                    new BigDecimal("1.00"),
                    new BigDecimal("5.00")
                );
            }

            if ("Interpersonal Communication".equalsIgnoreCase(
                    requirementName)) {

                return new RuleConfiguration(
                    "INTERPERSONAL_SCORE",
                    "NORMALIZED_RANGE",
                    null,
                    new BigDecimal("1.00"),
                    new BigDecimal("5.00")
                );
            }

            if ("Teamwork".equalsIgnoreCase(requirementName)) {

                return new RuleConfiguration(
                    "TEAMWORK_SCORE",
                    "NORMALIZED_RANGE",
                    null,
                    new BigDecimal("1.00"),
                    new BigDecimal("5.00")
                );
            }
        }

        // Unsupported personal skills must remain pending.
        return null;
    }


    // Internal rule configuration.
    private static class RuleConfiguration {

        private final String evaluateType;
        private final String matchMethod;
        private final String expectedValue;
        private final BigDecimal minValue;
        private final BigDecimal maxValue;

        private RuleConfiguration(
                String evaluateType,
                String matchMethod,
                String expectedValue,
                BigDecimal minValue,
                BigDecimal maxValue) {

            this.evaluateType = evaluateType;
            this.matchMethod = matchMethod;
            this.expectedValue = expectedValue;
            this.minValue = minValue;
            this.maxValue = maxValue;
        }
    }
}
