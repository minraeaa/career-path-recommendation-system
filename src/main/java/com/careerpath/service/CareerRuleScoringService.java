package com.careerpath.service;

import com.careerpath.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Scores a career from active CAREER_REQUIREMENT records and their active
 * CAREER_REQUIREMENT_RULE records. The four requirement categories each
 * contribute 25% to the final suitability score.
 */
public final class CareerRuleScoringService {
    private static final String[] CAREER_NAMES = {
        "Software Developer", "Full Stack Developer", "Backend Developer",
        "Frontend Developer", "Mobile Application Developer"
    };

    public ScoreReport scoreSoftwareDeveloper(long accountId) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(
                     "SELECT CAREER_ID FROM CAREER WHERE CAREER_NAME = ? ORDER BY CAREER_ID LIMIT 1")) {
            ps.setString(1, CAREER_NAMES[0]);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new IllegalStateException("Software Developer career is missing.");
                return scoreWithConnection(connection, accountId, rs.getLong("CAREER_ID"));
            }
        }
    }

    public ScoreReport scoreCareer(long accountId, long careerId) throws SQLException {
        try (Connection connection = DBConnection.getConnection()) {
            return scoreWithConnection(connection, accountId, careerId);
        }
    }

    private ScoreReport scoreWithConnection(Connection connection, long accountId, long careerId)
            throws SQLException {
        if (accountId <= 0 || careerId <= 0) {
            throw new IllegalArgumentException("Invalid student or career ID.");
        }

        String careerName = loadCareerName(connection, careerId);
        if (!isSupportedCareer(careerName)) {
            throw new IllegalArgumentException("Unsupported recommendation career: " + careerName);
        }

        List<Rule> rules = loadRules(connection, careerId);
        List<String> missing = new ArrayList<>();
        if (rules.isEmpty()) {
            missing.add("No active evaluation rules are configured for " + careerName + ".");
        }

        int[] categoryCounts = new int[4];
        for (Rule rule : rules) categoryCounts[rule.category]++;
        String[] categoryNames = {"academic", "personal skills", "technical skills", "tools"};
        for (int i = 0; i < categoryCounts.length; i++) {
            if (categoryCounts[i] == 0) {
                missing.add("No active " + categoryNames[i]
                        + " evaluation rules are configured for this career.");
            }
        }

        StudentData student = loadStudentData(connection, accountId);
        if (categoryCounts[0] > 0 && (student.cgpa == null || student.cgpa < 0 || student.cgpa > 4)) {
            missing.add("Provide a valid CGPA between 0 and 4 in My Profile.");
        }
        if (categoryCounts[1] > 0 && !student.hasAnyPersonalSkillScore()) {
            missing.add("Complete the LSAS skills assessment.");
        }
        if (categoryCounts[2] > 0 && student.technicalSkills.isEmpty()) {
            missing.add("Add at least one Technical Skill in the Details Form.");
        }
        if (categoryCounts[3] > 0 && student.tools.isEmpty()) {
            missing.add("Add at least one Tool or Technology in the Details Form.");
        }

        if (!missing.isEmpty()) {
            return new ScoreReport(careerId, careerName, false, null, rules.size(),
                    Collections.unmodifiableList(missing), Collections.emptyList());
        }

        double[] categoryScores = new double[4];
        List<RuleOutcome> outcomes = new ArrayList<>();
        for (Rule rule : rules) {
            Evaluation evaluation = evaluate(rule, student, missing);
            if (evaluation == null) continue;
            categoryScores[rule.category] += evaluation.matchFactor;
            outcomes.add(new RuleOutcome(rule.requirementType, rule.requirementName,
                    rule.matchMethod, evaluation.matchFactor, evaluation.status, rule.category));
        }

        if (!missing.isEmpty()) {
            return new ScoreReport(careerId, careerName, false, null, rules.size(),
                    Collections.unmodifiableList(missing),
                    Collections.unmodifiableList(outcomes));
        }

        double categoryAverageTotal = 0.0;
        for (int category = 0; category < categoryScores.length; category++) {
            categoryScores[category] /= categoryCounts[category];
            categoryAverageTotal += categoryScores[category];
        }
        for (RuleOutcome outcome : outcomes) {
            outcome.setContributionPercent(
                    outcome.matchFactor * 25.0 / categoryCounts[outcome.category]);
        }

        double suitabilityPercent = categoryAverageTotal / 4.0 * 100.0;
        return new ScoreReport(careerId, careerName, true, suitabilityPercent, rules.size(),
                Collections.emptyList(), Collections.unmodifiableList(outcomes));
    }

    private Evaluation evaluate(Rule rule, StudentData student, List<String> missing) {
        if ("NORMALIZED_RANGE".equals(rule.matchMethod)) {
            if (rule.minValue == null || rule.maxValue == null
                    || rule.maxValue <= rule.minValue) {
                throw new IllegalStateException("NORMALIZED_RANGE rule for " + rule.requirementName
                        + " needs valid MIN_VALUE and MAX_VALUE.");
            }
            Double actual = numericValue(student, rule.evaluateType);
            if (actual == null) {
                missing.add(missingMessage(rule.evaluateType));
                return null;
            }
            if (actual < rule.minValue || actual > rule.maxValue) {
                missing.add("Your " + displayEvaluateType(rule.evaluateType) + " must be between "
                        + rule.minValue + " and " + rule.maxValue + ".");
                return null;
            }
            double match = (actual - rule.minValue) / (rule.maxValue - rule.minValue);
            return new Evaluation(match, "SCORE_CONTRIBUTION");
        }

        if ("BINARY_MATCH".equals(rule.matchMethod)) {
            if (rule.expectedValue == null || rule.expectedValue.isBlank()) {
                throw new IllegalStateException("BINARY_MATCH rule for " + rule.requirementName
                        + " must have EXPECTED_VALUE.");
            }
            Set<String> values;
            if ("TECHNICAL_SKILL".equals(rule.evaluateType)) {
                values = student.technicalSkills;
            } else if ("TOOL".equals(rule.evaluateType)) {
                values = student.tools;
            } else {
                throw new IllegalStateException("BINARY_MATCH does not support EVALUATE_TYPE "
                        + rule.evaluateType + " for " + rule.requirementName + ".");
            }
            boolean found = hasSkill(values, rule.expectedValue);
            return new Evaluation(found ? 1.0 : 0.0, found ? "REPORTED" : "NOT_LISTED");
        }

        throw new IllegalStateException("Unsupported MATCH_METHOD: " + rule.matchMethod
                + " for " + rule.requirementName + ".");
    }

    private List<Rule> loadRules(Connection connection, long careerId) throws SQLException {
        String sql = "SELECT cr.REQUIREMENT_ID, cr.REQUIREMENT_TYPE, cr.REQUIREMENT_NAME, "
                + "rr.RULE_ID, rr.EVALUATE_TYPE, rr.MATCH_METHOD, rr.EXPECTED_VALUE, "
                + "rr.MIN_VALUE, rr.MAX_VALUE, rr.IS_ACTIVE AS RULE_IS_ACTIVE "
                + "FROM CAREER_REQUIREMENT cr "
                + "LEFT JOIN CAREER_REQUIREMENT_RULE rr "
                + "ON rr.REQUIREMENT_ID = cr.REQUIREMENT_ID "
                + "WHERE cr.CAREER_ID = ? AND cr.IS_ACTIVE = 1 "
                + "ORDER BY cr.REQUIREMENT_ID, rr.RULE_ID";

        List<Rule> rules = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, careerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long ruleId = rs.getLong("RULE_ID");
                    if (rs.wasNull()) {
                        throw new IllegalStateException("Active requirement '"
                                + rs.getString("REQUIREMENT_NAME")
                                + "' does not have an evaluation rule. Edit it in Manage Career Requirements.");
                    }
                    if (!rs.getBoolean("RULE_IS_ACTIVE")) {
                        // An inactive rule is intentionally excluded from scoring.
                        continue;
                    }

                    String requirementType = normalizeType(rs.getString("REQUIREMENT_TYPE"));
                    String requirementName = rs.getString("REQUIREMENT_NAME");
                    if (requirementName == null || requirementName.isBlank()) {
                        throw new IllegalStateException("A career requirement has no name.");
                    }
                    String evaluateType = normalizeCode(rs.getString("EVALUATE_TYPE"));
                    String matchMethod = normalizeCode(rs.getString("MATCH_METHOD"));
                    int category = categoryFor(requirementType);
                    validateRuleType(requirementType, evaluateType, matchMethod, requirementName);

                    rules.add(new Rule(requirementType, requirementName, category,
                            evaluateType, matchMethod, rs.getString("EXPECTED_VALUE"),
                            nullableDouble(rs, "MIN_VALUE"), nullableDouble(rs, "MAX_VALUE")));
                }
            }
        }
        return rules;
    }

    private void validateRuleType(String requirementType, String evaluateType,
                                  String matchMethod, String requirementName) {
        boolean valid;
        switch (requirementType) {
            case "ACADEMIC":
                valid = "CGPA".equals(evaluateType) && "NORMALIZED_RANGE".equals(matchMethod);
                break;
            case "PERSONAL_SKILL":
                valid = isPersonalSkillEvaluateType(evaluateType)
                        && "NORMALIZED_RANGE".equals(matchMethod);
                break;
            case "TECHNICAL_SKILL":
                valid = "TECHNICAL_SKILL".equals(evaluateType) && "BINARY_MATCH".equals(matchMethod);
                break;
            case "TOOL":
                valid = "TOOL".equals(evaluateType) && "BINARY_MATCH".equals(matchMethod);
                break;
            default:
                valid = false;
        }
        if (!valid) {
            throw new IllegalStateException("The evaluation rule for '" + requirementName
                    + "' does not match its requirement category.");
        }
    }

    private String loadCareerName(Connection connection, long careerId) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT CAREER_NAME FROM CAREER WHERE CAREER_ID = ?")) {
            ps.setLong(1, careerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new IllegalArgumentException("Career not found: " + careerId);
                return rs.getString("CAREER_NAME");
            }
        }
    }

    private StudentData loadStudentData(Connection connection, long accountId) throws SQLException {
        StudentData data = new StudentData();
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT CGPA FROM STUDENT WHERE USER_ID = ?")) {
            ps.setLong(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new IllegalArgumentException("Student account not found.");
                data.cgpa = nullableDouble(rs, "CGPA");
            }
        }
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT TEAMWORK_SCORE, GOAL_SETTING_SCORE, TIME_MANAGE_SCORE, "
                + "EMOTIONAL_SCORE, INTERPERSONAL_SCORE, SOCIAL_SCORE, "
                + "LEADERSHIP_SCORE, PROBLEM_SOLVE_SCORE "
                + "FROM SKILLS_ASSESSMENT WHERE USER_ID = ? "
                + "AND ASSESSMENT_STATUS = 'COMPLETED' "
                + "ORDER BY ASSESSMENT_DATE DESC, ASSESSMENT_ID DESC LIMIT 1")) {
            ps.setLong(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    data.teamwork = nullableDouble(rs, "TEAMWORK_SCORE");
                    data.goalSetting = nullableDouble(rs, "GOAL_SETTING_SCORE");
                    data.timeManagement = nullableDouble(rs, "TIME_MANAGE_SCORE");
                    data.emotionalSkills = nullableDouble(rs, "EMOTIONAL_SCORE");
                    data.interpersonal = nullableDouble(rs, "INTERPERSONAL_SCORE");
                    data.socialSkills = nullableDouble(rs, "SOCIAL_SCORE");
                    data.leadership = nullableDouble(rs, "LEADERSHIP_SCORE");
                    data.problemSolving = nullableDouble(rs, "PROBLEM_SOLVE_SCORE");
                }
            }
        }
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT SKILL_NAME, SKILL_TYPE FROM USER_SKILL WHERE USER_ID = ?")) {
            ps.setLong(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String name = rs.getString("SKILL_NAME");
                    if (name == null || name.isBlank()) continue;
                    String normalized = normalizeSkill(name);
                    if ("TECHNICAL".equalsIgnoreCase(rs.getString("SKILL_TYPE"))) {
                        data.technicalSkills.add(normalized);
                    } else if ("TOOL".equalsIgnoreCase(rs.getString("SKILL_TYPE"))) {
                        data.tools.add(normalized);
                    }
                }
            }
        }
        return data;
    }

    private static Double numericValue(StudentData student, String evaluateType) {
        switch (evaluateType) {
            case "CGPA": return student.cgpa;
            case "TEAMWORK_SCORE": return student.teamwork;
            case "GOAL_SETTING_SCORE": return student.goalSetting;
            case "TIME_MANAGE_SCORE": return student.timeManagement;
            case "EMOTIONAL_SCORE": return student.emotionalSkills;
            case "INTERPERSONAL_SCORE": return student.interpersonal;
            case "SOCIAL_SCORE": return student.socialSkills;
            case "LEADERSHIP_SCORE": return student.leadership;
            case "PROBLEM_SOLVE_SCORE": return student.problemSolving;
            default: throw new IllegalStateException("Unsupported NORMALIZED_RANGE EVALUATE_TYPE: "
                    + evaluateType);
        }
    }

    private static String missingMessage(String evaluateType) {
        switch (evaluateType) {
            case "CGPA": return "Provide your CGPA in My Profile.";
            case "TEAMWORK_SCORE":
            case "GOAL_SETTING_SCORE":
            case "TIME_MANAGE_SCORE":
            case "EMOTIONAL_SCORE":
            case "INTERPERSONAL_SCORE":
            case "SOCIAL_SCORE":
            case "LEADERSHIP_SCORE":
            case "PROBLEM_SOLVE_SCORE":
                return "Complete the LSAS skills assessment.";
            default: return "Student data is missing for " + evaluateType + ".";
        }
    }

    private static String displayEvaluateType(String evaluateType) {
        switch (evaluateType) {
            case "CGPA": return "CGPA";
            case "TEAMWORK_SCORE": return "Teamwork score";
            case "GOAL_SETTING_SCORE": return "Goal Setting score";
            case "TIME_MANAGE_SCORE": return "Time Management score";
            case "EMOTIONAL_SCORE": return "Emotional Skills score";
            case "INTERPERSONAL_SCORE": return "Interpersonal Communication score";
            case "SOCIAL_SCORE": return "Social Skills score";
            case "LEADERSHIP_SCORE": return "Leadership score";
            case "PROBLEM_SOLVE_SCORE": return "Problem Solving score";
            default: return evaluateType;
        }
    }

    private static boolean isPersonalSkillEvaluateType(String evaluateType) {
        return "TEAMWORK_SCORE".equals(evaluateType)
                || "GOAL_SETTING_SCORE".equals(evaluateType)
                || "TIME_MANAGE_SCORE".equals(evaluateType)
                || "EMOTIONAL_SCORE".equals(evaluateType)
                || "INTERPERSONAL_SCORE".equals(evaluateType)
                || "SOCIAL_SCORE".equals(evaluateType)
                || "LEADERSHIP_SCORE".equals(evaluateType)
                || "PROBLEM_SOLVE_SCORE".equals(evaluateType);
    }

    private static int categoryFor(String type) {
        switch (type) {
            case "ACADEMIC": return 0;
            case "PERSONAL_SKILL": return 1;
            case "TECHNICAL_SKILL": return 2;
            case "TOOL": return 3;
            default: throw new IllegalStateException("Unsupported requirement type " + type);
        }
    }

    private static String normalizeType(String type) {
        String value = type == null ? "" : type.trim().toUpperCase(Locale.ROOT);
        if ("PERSONAL".equals(value)) return "PERSONAL_SKILL";
        if ("TECHNICAL".equals(value)) return "TECHNICAL_SKILL";
        return value;
    }

    private static String normalizeCode(String value) {
        return value == null ? "" : value.trim().toUpperCase(Locale.ROOT);
    }

    private static Double nullableDouble(ResultSet rs, String column) throws SQLException {
        double value = rs.getDouble(column);
        return rs.wasNull() ? null : value;
    }

    private static String normalizeSkill(String text) {
        return text.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9#+]", "");
    }

    public static String canonicalizeSkillName(String skillName) {
        String cleaned = skillName == null ? "" : skillName.trim();
        if ("Java Development".equalsIgnoreCase(cleaned)) return "Java";
        if ("RESTful API Integration".equalsIgnoreCase(cleaned)) return "REST API Integration";
        if ("HTML5".equalsIgnoreCase(cleaned)) return "HTML";
        if ("CSS3".equalsIgnoreCase(cleaned)) return "CSS";
        if ("React.js".equalsIgnoreCase(cleaned)) return "React";
        if ("Agile".equalsIgnoreCase(cleaned) || "Scrum".equalsIgnoreCase(cleaned)) {
            return "Agile / Scrum";
        }
        return cleaned;
    }

    private static boolean hasSkill(Set<String> skills, String name) {
        String normalized = normalizeSkill(name);
        if (skills.contains(normalized)) return true;
        if ("Java".equalsIgnoreCase(name) && skills.contains(normalizeSkill("Java Development"))) return true;
        if ("HTML".equalsIgnoreCase(name) && skills.contains("html5")) return true;
        if ("CSS".equalsIgnoreCase(name) && skills.contains("css3")) return true;
        if ("REST API Integration".equalsIgnoreCase(name)
                && skills.contains(normalizeSkill("RESTful API Integration"))) return true;
        if ("React".equalsIgnoreCase(name) && skills.contains("reactjs")) return true;
        if ("Agile / Scrum".equalsIgnoreCase(name)
                && (skills.contains("agile") || skills.contains("scrum"))) return true;
        return false;
    }

    private static boolean isSupportedCareer(String name) {
        for (String supported : CAREER_NAMES) if (supported.equals(name)) return true;
        return false;
    }

    private static final class Rule {
        final String requirementType;
        final String requirementName;
        final int category;
        final String evaluateType;
        final String matchMethod;
        final String expectedValue;
        final Double minValue;
        final Double maxValue;

        Rule(String requirementType, String requirementName, int category,
             String evaluateType, String matchMethod, String expectedValue,
             Double minValue, Double maxValue) {
            this.requirementType = requirementType;
            this.requirementName = requirementName;
            this.category = category;
            this.evaluateType = evaluateType;
            this.matchMethod = matchMethod;
            this.expectedValue = expectedValue;
            this.minValue = minValue;
            this.maxValue = maxValue;
        }
    }

    private static final class StudentData {
        Double cgpa;
        Double teamwork;
        Double goalSetting;
        Double timeManagement;
        Double emotionalSkills;
        Double interpersonal;
        Double socialSkills;
        Double leadership;
        Double problemSolving;
        final Set<String> technicalSkills = new HashSet<>();
        final Set<String> tools = new HashSet<>();

        boolean hasAnyPersonalSkillScore() {
            return teamwork != null || goalSetting != null || timeManagement != null
                    || emotionalSkills != null || interpersonal != null
                    || socialSkills != null || leadership != null || problemSolving != null;
        }
    }

    private static final class Evaluation {
        final double matchFactor;
        final String status;
        Evaluation(double matchFactor, String status) {
            this.matchFactor = matchFactor;
            this.status = status;
        }
    }

    public static final class RuleOutcome {
        private final String requirementType;
        private final String requirementName;
        private final String matchMethod;
        private final double matchFactor;
        private final String status;
        private final int category;
        private double contributionPercent;

        RuleOutcome(String type, String name, String matchMethod,
                    double matchFactor, String status, int category) {
            this.requirementType = type;
            this.requirementName = name;
            this.matchMethod = matchMethod;
            this.matchFactor = matchFactor;
            this.status = status;
            this.category = category;
        }
        void setContributionPercent(double value) { contributionPercent = value; }
        public String getRequirementType() { return requirementType; }
        public String getRequirementName() { return requirementName; }
        public String getMatchMethod() { return matchMethod; }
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
