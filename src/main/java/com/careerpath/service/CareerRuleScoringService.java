package com.careerpath.service;

import com.careerpath.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Read-only prototype of weighted rule matching.
 * Uses ONLY tagged SAMPLE_AHP_V1 rows, never previously imported zero-weight drafts.
 * One career at a time; NO recommendation history or ranking is written here.
 */
public final class CareerRuleScoringService {

    private static final String RULE_TAG = "SAMPLE_AHP_V1|RULE=";

    public ScoreReport scoreSoftwareDeveloper(int userId) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            long careerId = findSoftwareDeveloperId(c);
            if (careerId == 0) {
                throw new IllegalStateException("Software Developer career is missing. Import 01_import_software_developer.sql first.");
            }
            return scoreWithConnection(c, userId, careerId);
        }
    }

    public ScoreReport scoreCareer(int userId, long careerId) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            return scoreWithConnection(c, userId, careerId);
        }
    }

    private long findSoftwareDeveloperId(Connection c) throws SQLException {
        String sql = "SELECT CAREER_ID FROM CAREER "
            + "WHERE CAREER_NAME IN ('Software Developer','Software Engineer / Software Developer') "
            + "ORDER BY CASE WHEN CAREER_NAME='Software Developer' THEN 0 ELSE 1 END, CAREER_ID LIMIT 1";
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getLong(1) : 0;
        }
    }

    private ScoreReport scoreWithConnection(Connection c, int userId, long careerId)
            throws SQLException {
        if (userId <= 0 || careerId <= 0) {
            throw new IllegalArgumentException("Invalid student or career ID.");
        }
        String careerName = loadCareerName(c, careerId);
        List<Rule> rules = loadRules(c, careerId);
        if (rules.isEmpty()) {
            throw new IllegalStateException("No SAMPLE_AHP_V1 rules for " + careerName + ". Import the scored rules first.");
        }
        double totalWeight = 0;
        for (Rule r : rules) totalWeight += r.weightPercent;
        if (Math.abs(totalWeight - 100.0) > 0.005) {
            throw new IllegalStateException(String.format(Locale.US,
                    "Rule weights for %s total %.2f%%, expected 100%%.", careerName, totalWeight));
        }
        if ((careerName.equalsIgnoreCase("Software Developer")
             || careerName.equalsIgnoreCase("Software Engineer / Software Developer"))
             && rules.size() != 24) {
            throw new IllegalStateException("Software Developer must have 24 tagged V1 rules; found " + rules.size()
                    + ". Check for duplicate or missing imports.");
        }

        StudentData student = loadStudentData(c, userId);
        List<String> missing = new ArrayList<>();
        if (student.cgpa == null || student.cgpa < 0 || student.cgpa > 4) {
            missing.add("Provide a valid CGPA in My Profile.");
        }
        if (student.teamwork == null || student.interpersonal == null || student.problemSolving == null) {
            missing.add("Complete the LSAS skills assessment.");
        }
        if (student.technicalSkillCount == 0) {
            missing.add("Add at least one Technical Skill in the Details Form.");
        }
        if (student.toolCount == 0) {
            missing.add("Add at least one Tool or Technology in the Details Form.");
        }
        // USER_SKILL has no explicit details-form-submitted flag. This is a temporary proxy:
        // nonempty TECHNICAL and TOOL lists are required to prevent treating a never-filled form as zero.
        if (!missing.isEmpty()) {
            return new ScoreReport(careerId, careerName, false, null, rules.size(),
                    Collections.unmodifiableList(missing), Collections.emptyList());
        }

        double totalScore = 0;
        List<RuleOutcome> outcomes = new ArrayList<>();
        for (Rule rule : rules) {
            double match;
            String status;
            switch (rule.requirementType) {
                case "ACADEMIC":
                    if (!rule.requirementName.equals("Academic Performance (CGPA)")) {
                        throw new IllegalStateException("No academic evaluation for " + rule.requirementName);
                    }
                    match = student.cgpa / 4.0;
                    status = "SCORE_CONTRIBUTION";
                    break;
                case "PERSONAL_SKILL":
                    Double lsas = lsasScoreFor(student, rule.requirementName);
                    if (lsas == null || lsas < 1 || lsas > 5) {
                        throw new IllegalStateException("No valid LSAS score for " + rule.requirementName);
                    }
                    match = (lsas - 1.0) / 4.0;
                    status = "SCORE_CONTRIBUTION";
                    break;
                case "TECHNICAL_SKILL": {
                    boolean found = hasSkill(student.technicalSkills, rule.requirementName);
                    match = found ? 1 : 0;
                    status = found ? "REPORTED" : "NOT_LISTED";
                    break;
                }
                case "TOOL": {
                    boolean found = hasSkill(student.tools, rule.requirementName);
                    match = found ? 1 : 0;
                    status = found ? "REPORTED" : "NOT_LISTED";
                    break;
                }
                default:
                    throw new IllegalStateException("Unsupported requirement type " + rule.requirementType);
            }
            double contribution = rule.weightPercent * match;
            totalScore += contribution;
            outcomes.add(new RuleOutcome(rule.requirementType, rule.requirementName,
                    rule.weightPercent, match, contribution, status));
        }
        return new ScoreReport(careerId, careerName, true, totalScore, rules.size(),
                Collections.emptyList(), Collections.unmodifiableList(outcomes));
    }

    private String loadCareerName(Connection c, long id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT CAREER_NAME FROM CAREER WHERE CAREER_ID=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new IllegalArgumentException("Career not found: " + id);
                return rs.getString(1);
            }
        }
    }

    private List<Rule> loadRules(Connection c, long careerId) throws SQLException {
        // This prefix check is deliberately exact; unweighted DRAFT NOT SCORED rows are excluded.
        String sql = "SELECT REQUIREMENT_TYPE, REQUIREMENT_NAME, WEIGHT "
                + "FROM CAREER_REQUIREMENT WHERE CAREER_ID=? "
                + "AND LEFT(DESCRIPTION, 19) = ? ORDER BY REQUIREMENT_ID";
        List<Rule> list = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, careerId);
            ps.setString(2, RULE_TAG);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Rule(rs.getString(1), rs.getString(2), rs.getDouble(3)));
                }
            }
        }
        return list;
    }

    private StudentData loadStudentData(Connection c, int userId) throws SQLException {
        StudentData data = new StudentData();
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT CGPA FROM USER_ACCOUNT WHERE USER_ID=?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new IllegalArgumentException("Student account not found.");
                Object cgpa = rs.getObject(1);
                if (cgpa instanceof Number) data.cgpa = ((Number) cgpa).doubleValue();
            }
        }
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT INTERPERSONAL_SCORE, TEAMWORK_SCORE, PROBLEM_SOLVE_SCORE "
                + "FROM SKILLS_ASSESSMENT WHERE USER_ID=? AND ASSESSMENT_STATUS='COMPLETED' "
                + "ORDER BY ASSESSMENT_DATE DESC, ASSESSMENT_ID DESC LIMIT 1")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    data.interpersonal = readNullableDouble(rs, "INTERPERSONAL_SCORE");
                    data.teamwork = readNullableDouble(rs, "TEAMWORK_SCORE");
                    data.problemSolving = readNullableDouble(rs, "PROBLEM_SOLVE_SCORE");
                }
            }
        }
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT SKILL_NAME, SKILL_TYPE FROM USER_SKILL WHERE USER_ID=?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String skillName = rs.getString("SKILL_NAME");
                    String skillType = rs.getString("SKILL_TYPE");
                    if (skillName == null || skillName.isBlank()) continue;
                    if ("TECHNICAL".equalsIgnoreCase(skillType)) {
                        data.technicalSkills.add(normalize(skillName));
                        data.technicalSkillCount++;
                    } else if ("TOOL".equalsIgnoreCase(skillType)) {
                        data.tools.add(normalize(skillName));
                        data.toolCount++;
                    }
                }
            }
        }
        return data;
    }

    private static Double readNullableDouble(ResultSet rs, String col) throws SQLException {
        double v = rs.getDouble(col);
        return rs.wasNull() ? null : v;
    }

    private static Double lsasScoreFor(StudentData s, String name) {
        switch (name) {
            case "Teamwork": return s.teamwork;
            case "Problem Solving": return s.problemSolving;
            case "Interpersonal Communication": return s.interpersonal;
            default: return null;
        }
    }

    private static String normalize(String text) {
        return text.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9#+]", "");
    }

    private static final Map<String, List<String>> ALIASES = createAliases();
    private static Map<String, List<String>> createAliases() {
        Map<String, List<String>> map = new HashMap<>();
        map.put(normalize("Java"), List.of("Java", "Java Development"));
        map.put(normalize("REST API Integration"), List.of("REST API Integration", "RESTful API Integration"));
        map.put(normalize("HTML"), List.of("HTML", "HTML5"));
        map.put(normalize("CSS"), List.of("CSS", "CSS3"));
        map.put(normalize("React"), List.of("React", "React.js"));
        map.put(normalize("Agile / Scrum"), List.of("Agile / Scrum", "Agile", "Scrum"));
        return Collections.unmodifiableMap(map);
    }

    public static String canonicalizeSkillName(String skillName) {
        String cleaned = skillName == null ? "" : skillName.trim();
        String normalized = normalize(cleaned);
        for (Map.Entry<String, List<String>> entry : ALIASES.entrySet()) {
            for (String alias : entry.getValue()) {
                if (normalize(alias).equals(normalized)) {
                    return entry.getValue().get(0);
                }
            }
        }
        return cleaned;
    }

    private static boolean hasSkill(Set<String> reported, String standardizedName) {
        if (reported.contains(normalize(standardizedName))) return true;
        List<String> aliases = ALIASES.get(normalize(standardizedName));
        if (aliases != null) {
            for (String alias : aliases) if (reported.contains(normalize(alias))) return true;
        }
        return false;
    }

    private static final class StudentData {
        Double cgpa;
        Double interpersonal;
        Double teamwork;
        Double problemSolving;
        int technicalSkillCount;
        int toolCount;
        // Keep technical skills and tools separate so a tool cannot satisfy
        // a technical-skill requirement (or vice versa).
        final Set<String> technicalSkills = new HashSet<>();
        final Set<String> tools = new HashSet<>();
    }

    private static final class Rule {
        final String requirementType;
        final String requirementName;
        final double weightPercent;
        Rule(String type, String name, double weight) {
            this.requirementType = type;
            this.requirementName = name;
            this.weightPercent = weight;
        }
    }

    public static final class RuleOutcome {
        private final String requirementType;
        private final String requirementName;
        private final double weightPercent;
        private final double matchFactor;
        private final double contributionPercent;
        private final String status;
        RuleOutcome(String type, String name, double weight, double match, double contribution, String status) {
            this.requirementType = type;
            this.requirementName = name;
            this.weightPercent = weight;
            this.matchFactor = match;
            this.contributionPercent = contribution;
            this.status = status;
        }
        public String getRequirementType() { return requirementType; }
        public String getRequirementName() { return requirementName; }
        public double getWeightPercent() { return weightPercent; }
        public double getMatchFactor() { return matchFactor; }
        public double getContributionPercent() { return contributionPercent; }
        public String getStatus() { return status; }
    }

    public static final class ScoreReport {
        private final long careerId;
        private final String careerName;
        private final boolean complete;
        private final Double suitabilityPercent;
        private final int evaluatedRuleCount;
        private final List<String> missingInputs;
        private final List<RuleOutcome> ruleOutcomes;
        ScoreReport(long careerId, String careerName, boolean complete, Double suitabilityPercent,
                    int evaluatedRuleCount, List<String> missingInputs, List<RuleOutcome> outcomes) {
            this.careerId = careerId;
            this.careerName = careerName;
            this.complete = complete;
            this.suitabilityPercent = suitabilityPercent;
            this.evaluatedRuleCount = evaluatedRuleCount;
            this.missingInputs = missingInputs;
            this.ruleOutcomes = outcomes;
        }
        public long getCareerId() { return careerId; }
        public String getCareerName() { return careerName; }
        public boolean isComplete() { return complete; }
        public Double getSuitabilityPercent() { return suitabilityPercent; }
        public int getEvaluatedRuleCount() { return evaluatedRuleCount; }
        public List<String> getMissingInputs() { return missingInputs; }
        public List<RuleOutcome> getRuleOutcomes() { return ruleOutcomes; }
    }
}
