package com.careerpath.dao;

import com.careerpath.model.Career;
import com.careerpath.model.CareerRequirement;
import com.careerpath.model.CareerRequirementRule;
import com.careerpath.scraper.CareerDiscoveryBundle;
import com.careerpath.scraper.CareerRoleDiscoveryResult;
import com.careerpath.scraper.DiscoveredCareer;
import com.careerpath.scraper.DiscoveredRequirement;
import com.careerpath.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.math.BigDecimal;
import java.util.Map;

/**
 * Applies only Admin-approved discovery decisions in one database transaction.
 * No career-specific IDs or career names are hardcoded.
 */
public class CareerDiscoveryApprovalDAO {

    public int applyApprovedDecisions(
            CareerDiscoveryBundle bundle,
            Map<String, String> decisions) throws SQLException {

        if (bundle == null || decisions == null) {
            throw new IllegalArgumentException("Discovery bundle and decisions are required.");
        }

        int changes = 0;
        try (Connection con = DBConnection.getConnection()) {
            boolean originalAutoCommit = con.getAutoCommit();
            con.setAutoCommit(false);
            try {
                for (int ci = 0; ci < bundle.getCareerResults().size(); ci++) {
                    CareerRoleDiscoveryResult role = bundle.getCareerResults().get(ci);
                    DiscoveredCareer discovered = role.getCareer();

                    long careerId;
                    String careerDecision = decisions.get("career:" + ci);

                    if (discovered.getMatchType() == DiscoveredCareer.MatchType.EXISTING) {
                        careerId = discovered.getMatchedCareer().getCareerId();
                    } else {
                        if (!"APPROVED".equals(careerDecision)) {
                            continue;
                        }
                        Career possibleMatch = discovered.getMatchedCareer();
                        if (discovered.getMatchType() == DiscoveredCareer.MatchType.POSSIBLE_DUPLICATE
                                && possibleMatch != null) {
                            // Approval of a possible duplicate means use the existing career,
                            // not create a duplicate role.
                            careerId = possibleMatch.getCareerId();
                        } else {
                            careerId = insertCareer(con, discovered.getSuggestedCareerName(),
                                    "Discovered", "Career role identified from reviewed job postings.");
                            changes++;
                        }
                    }

                    for (int ri = 0; ri < role.getRequirements().size(); ri++) {
                        DiscoveredRequirement requirement = role.getRequirements().get(ri);
                        String decision = decisions.get("requirement:" + ci + ":" + ri);
                        if (!"APPROVED".equals(decision)) {
                            continue;
                        }

                        // Unsupported personal skills are deliberately excluded.
                        // They remain visible in the review UI, but are never inserted
                        // into CAREER_REQUIREMENT or CAREER_REQUIREMENT_RULE.
                        if ("PERSONAL_SKILL".equalsIgnoreCase(
                                requirement.getRequirementType())
                                && !isSupportedPersonalSkill(requirement.getRequirementName())) {
                            continue;
                        }

                        RuleConfiguration config = mapRule(
                                requirement.getRequirementType(),
                                requirement.getRequirementName());

                        if (config == null) {
                            throw new SQLException("No supported evaluation mapping for requirement: "
                                    + requirement.getRequirementName() + " ("
                                    + requirement.getRequirementType() + ").");
                        }

                        if (requirement.getStatus() == DiscoveredRequirement.Status.EXISTING_ACTIVE) {
                            continue;
                        }

                        long requirementId;
                        if (requirement.getStatus() == DiscoveredRequirement.Status.REACTIVATE
                                || requirement.getStatus() == DiscoveredRequirement.Status.MISSING_RULE) {
                            CareerRequirement existing = requirement.getExistingRequirement();
                            if (existing == null) {
                                throw new SQLException("Existing requirement record is missing.");
                            }
                            requirementId = existing.getRequirementId();
                            setRequirementActive(con, requirementId, careerId, true);
                            changes++;
                        } else {
                            if (existsRequirement(con, careerId,
                                    requirement.getRequirementType(),
                                    requirement.getRequirementName())) {
                                // Idempotency: don't insert a duplicate if an Admin retries.
                                requirementId = findRequirementId(con, careerId,
                                        requirement.getRequirementType(),
                                        requirement.getRequirementName());
                                setRequirementActive(con, requirementId, careerId, true);
                            } else {
                                requirementId = insertRequirement(con, careerId,
                                        requirement.getRequirementType(),
                                        requirement.getRequirementName(),
                                        "Identified in " + requirement.getOccurrenceCount()
                                        + " of collected postings ("
                                        + String.format(java.util.Locale.ROOT, "%.2f",
                                                requirement.getFrequencyPercentage())
                                        + "% frequency).");
                                changes++;
                            }
                        }

                        saveRule(con, requirementId, config);
                    }
                }

                con.commit();
                return changes;
            } catch (Exception ex) {
                con.rollback();
                if (ex instanceof SQLException) throw (SQLException) ex;
                throw new SQLException("Unable to apply approved career discovery changes.", ex);
            } finally {
                con.setAutoCommit(originalAutoCommit);
            }
        }
    }

    private long insertCareer(Connection con, String name, String domain, String description)
            throws SQLException {
        if (name == null || name.isBlank()) throw new SQLException("Career name is required.");
        try (PreparedStatement check = con.prepareStatement(
                "SELECT CAREER_ID FROM CAREER WHERE LOWER(TRIM(CAREER_NAME)) = LOWER(TRIM(?)) LIMIT 1")) {
            check.setString(1, name);
            try (ResultSet rs = check.executeQuery()) {
                if (rs.next()) return rs.getLong(1);
            }
        }
        String sql = "INSERT INTO CAREER (CAREER_NAME, CAREER_DOMAIN, DESCRIPTION) VALUES (?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name.trim());
            ps.setString(2, domain);
            ps.setString(3, description);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("Career ID was not generated.");
                return keys.getLong(1);
            }
        }
    }

    private boolean existsRequirement(Connection con, long careerId, String type, String name)
            throws SQLException {
        String sql = "SELECT 1 FROM CAREER_REQUIREMENT WHERE CAREER_ID=? AND REQUIREMENT_TYPE=? "
                + "AND LOWER(TRIM(REQUIREMENT_NAME))=LOWER(TRIM(?)) LIMIT 1";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, careerId); ps.setString(2, type); ps.setString(3, name);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    private long findRequirementId(Connection con, long careerId, String type, String name)
            throws SQLException {
        String sql = "SELECT REQUIREMENT_ID FROM CAREER_REQUIREMENT WHERE CAREER_ID=? "
                + "AND REQUIREMENT_TYPE=? AND LOWER(TRIM(REQUIREMENT_NAME))=LOWER(TRIM(?)) "
                + "ORDER BY REQUIREMENT_ID LIMIT 1 FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, careerId); ps.setString(2, type); ps.setString(3, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Requirement disappeared during approval.");
                return rs.getLong(1);
            }
        }
    }

    private long insertRequirement(Connection con, long careerId, String type,
                                   String name, String description) throws SQLException {
        String sql = "INSERT INTO CAREER_REQUIREMENT "
                + "(CAREER_ID, REQUIREMENT_TYPE, REQUIREMENT_NAME, DESCRIPTION, IS_ACTIVE) "
                + "VALUES (?, ?, ?, ?, 1)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, careerId); ps.setString(2, type);
            ps.setString(3, name); ps.setString(4, description);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("Requirement ID was not generated.");
                return keys.getLong(1);
            }
        }
    }

    private void setRequirementActive(Connection con, long requirementId,
                                      long careerId, boolean active) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "UPDATE CAREER_REQUIREMENT SET IS_ACTIVE=? WHERE REQUIREMENT_ID=? AND CAREER_ID=?")) {
            ps.setBoolean(1, active); ps.setLong(2, requirementId); ps.setLong(3, careerId);
            if (ps.executeUpdate() == 0) throw new SQLException("Could not reactivate requirement " + requirementId);
        }
    }

    private void saveRule(Connection con, long requirementId, RuleConfiguration config)
            throws SQLException {
        String find = "SELECT RULE_ID FROM CAREER_REQUIREMENT_RULE WHERE REQUIREMENT_ID=? "
                + "ORDER BY RULE_ID LIMIT 1 FOR UPDATE";
        Long ruleId = null;
        try (PreparedStatement ps = con.prepareStatement(find)) {
            ps.setLong(1, requirementId);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) ruleId = rs.getLong(1); }
        }

        if (ruleId == null) {
            String insert = "INSERT INTO CAREER_REQUIREMENT_RULE "
                    + "(REQUIREMENT_ID,EVALUATE_TYPE,MATCH_METHOD,EXPECTED_VALUE,MIN_VALUE,MAX_VALUE,IS_ACTIVE) "
                    + "VALUES (?,?,?,?,?,?,1)";
            try (PreparedStatement ps = con.prepareStatement(insert)) {
                bindRule(ps, requirementId, config, 1);
                ps.executeUpdate();
            }
        } else {
            String update = "UPDATE CAREER_REQUIREMENT_RULE SET EVALUATE_TYPE=?,MATCH_METHOD=?,"
                    + "EXPECTED_VALUE=?,MIN_VALUE=?,MAX_VALUE=?,IS_ACTIVE=1 WHERE RULE_ID=? AND REQUIREMENT_ID=?";
            try (PreparedStatement ps = con.prepareStatement(update)) {
                ps.setString(1, config.evaluateType);
                ps.setString(2, config.matchMethod);
                ps.setString(3, config.expectedValue);
                setDecimal(ps, 4, config.minValue);
                setDecimal(ps, 5, config.maxValue);
                ps.setLong(6, ruleId);
                ps.setLong(7, requirementId);
                ps.executeUpdate();
            }
        }
    }

    private void bindRule(PreparedStatement ps, long requirementId,
                          RuleConfiguration config, int start) throws SQLException {
        ps.setLong(start, requirementId);
        ps.setString(start + 1, config.evaluateType);
        ps.setString(start + 2, config.matchMethod);
        ps.setString(start + 3, config.expectedValue);
        setDecimal(ps, start + 4, config.minValue);
        setDecimal(ps, start + 5, config.maxValue);
    }

    private void setDecimal(PreparedStatement ps, int index, BigDecimal value) throws SQLException {
        if (value == null) ps.setNull(index, java.sql.Types.DECIMAL);
        else ps.setBigDecimal(index, value);
    }

    /**
     * Only the eight personal-skill categories supported by the existing
     * LSAS assessment and scoring implementation may be integrated.
     */
    public static boolean isSupportedPersonalSkill(String name) {
        if (name == null) return false;
        String normalized = name.trim().toLowerCase(java.util.Locale.ROOT);
        switch (normalized) {
            case "teamwork":
            case "goal setting":
            case "time management":
            case "emotional skills":
            case "interpersonal communication":
            case "social skills":
            case "leadership":
            case "problem solving":
                return true;
            default:
                return false;
        }
    }

    /**
     * Maps requirement semantics to the exact evaluator contract used by
     * CareerRuleScoringService. Unknown personal skills are deliberately rejected.
     */
    private RuleConfiguration mapRule(String type, String name) {
        if (type == null || name == null) return null;
        String normalizedType = type.trim().toUpperCase(java.util.Locale.ROOT);
        String normalizedName = name.trim().toLowerCase(java.util.Locale.ROOT);

        if ("TECHNICAL_SKILL".equals(normalizedType)) {
            return new RuleConfiguration("TECHNICAL_SKILL", "BINARY_MATCH", name, null, null);
        }
        if ("TOOL".equals(normalizedType)) {
            return new RuleConfiguration("TOOL", "BINARY_MATCH", name, null, null);
        }
        if ("ACADEMIC".equals(normalizedType)) {
            return new RuleConfiguration("CGPA", "NORMALIZED_RANGE", null,
                    new BigDecimal("0.00"), new BigDecimal("4.00"));
        }
        if ("PERSONAL_SKILL".equals(normalizedType)) {
            String evaluateType = null;
            switch (normalizedName) {
                case "teamwork": evaluateType = "TEAMWORK_SCORE"; break;
                case "goal setting": evaluateType = "GOAL_SETTING_SCORE"; break;
                case "time management": evaluateType = "TIME_MANAGE_SCORE"; break;
                case "emotional skills": evaluateType = "EMOTIONAL_SCORE"; break;
                case "interpersonal communication": evaluateType = "INTERPERSONAL_SCORE"; break;
                case "social skills": evaluateType = "SOCIAL_SCORE"; break;
                case "leadership": evaluateType = "LEADERSHIP_SCORE"; break;
                case "problem solving": evaluateType = "PROBLEM_SOLVE_SCORE"; break;
                default: return null;
            }
            return new RuleConfiguration(evaluateType, "NORMALIZED_RANGE", null,
                    new BigDecimal("1.00"), new BigDecimal("5.00"));
        }
        return null;
    }

    private static final class RuleConfiguration {
        final String evaluateType, matchMethod, expectedValue;
        final BigDecimal minValue, maxValue;
        RuleConfiguration(String evaluateType, String matchMethod, String expectedValue,
                          BigDecimal minValue, BigDecimal maxValue) {
            this.evaluateType = evaluateType; this.matchMethod = matchMethod;
            this.expectedValue = expectedValue; this.minValue = minValue; this.maxValue = maxValue;
        }
    }
}
