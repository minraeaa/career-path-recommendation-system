package com.careerpath.dao;

import com.careerpath.model.AssessmentQuestion;
import com.careerpath.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** MySQL 8-compatible DAO for the 43-item Life Skills Ability Scale (LSAS). */
public class AssessmentDAO {

    public int getOrCreateInProgressAssessment(long accountId) {
        Integer current = getInProgressAssessmentId(accountId);
        return current != null ? current : createInProgressAssessment(accountId);
    }

    public Integer getInProgressAssessmentId(long accountId) {
        String sql =
            "SELECT ASSESSMENT_ID FROM SKILLS_ASSESSMENT " +
            "WHERE USER_ID = ? AND ASSESSMENT_STATUS = 'IN_PROGRESS' " +
            "ORDER BY LAST_UPDATED DESC, ASSESSMENT_ID DESC LIMIT 1";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("ASSESSMENT_ID") : null;
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to find current assessment", ex);
        }
    }

    public int createInProgressAssessment(long accountId) {
        String sql =
            "INSERT INTO SKILLS_ASSESSMENT " +
            "(USER_ID, ASSESSMENT_DATE, ASSESSMENT_STATUS, LAST_UPDATED) " +
            "VALUES (?, NOW(), 'IN_PROGRESS', NOW())";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, accountId);
            if (ps.executeUpdate() != 1) {
                return -1;
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to start assessment", ex);
        }
    }

    public Map<Integer, Integer> getSavedResponses(int assessmentId, long accountId) {
        Map<Integer, Integer> answers = new LinkedHashMap<>();
        String sql =
            "SELECT ar.QUESTION_ID, ar.RESPONSE_VALUE " +
            "FROM ASSESSMENT_RESPONSE ar " +
            "JOIN SKILLS_ASSESSMENT sa ON sa.ASSESSMENT_ID = ar.ASSESSMENT_ID " +
            "WHERE sa.ASSESSMENT_ID = ? AND sa.USER_ID = ? " +
            "ORDER BY ar.QUESTION_ID";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, assessmentId);
            ps.setLong(2, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    answers.put(rs.getInt("QUESTION_ID"), rs.getInt("RESPONSE_VALUE"));
                }
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to load saved answers", ex);
        }
        return answers;
    }

    /** Save answered questions only. Unanswered questions are not overwritten. */
    public boolean saveProgress(int assessmentId, long accountId,
                                Map<Integer, Integer> responses) {
        if (responses == null || !validResponseValues(responses)) {
            return false;
        }
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (!isInProgressAssessment(conn, assessmentId, accountId)) {
                    conn.rollback();
                    return false;
                }

                saveResponses(conn, assessmentId, responses);

                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE SKILLS_ASSESSMENT SET LAST_UPDATED = NOW() " +
                        "WHERE ASSESSMENT_ID = ? AND USER_ID = ?")) {
                    ps.setInt(1, assessmentId);
                    ps.setLong(2, accountId);
                    ps.executeUpdate();
                }

                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    public boolean completeAssessment(int assessmentId, long accountId,
                                      List<AssessmentQuestion> questions,
                                      Map<Integer, Integer> responses) {
        if (questions == null || questions.isEmpty() || responses == null ||
                responses.size() != questions.size() || !validResponseValues(responses)) {
            return false;
        }

        for (AssessmentQuestion q : questions) {
            if (!responses.containsKey(q.getQuestionId())) {
                return false;
            }
        }

        Map<String, Double> scores;
        try {
            scores = calculateSkillScores(questions, responses);
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (!isInProgressAssessment(conn, assessmentId, accountId)) {
                    conn.rollback();
                    return false;
                }

                saveResponses(conn, assessmentId, responses);

                String sql =
                    "UPDATE SKILLS_ASSESSMENT SET " +
                    "TEAMWORK_SCORE = ?, GOAL_SETTING_SCORE = ?, " +
                    "TIME_MANAGE_SCORE = ?, EMOTIONAL_SCORE = ?, " +
                    "SOCIAL_SCORE = ?, LEADERSHIP_SCORE = ?, " +
                    "PROBLEM_SOLVE_SCORE = ?, INTERPERSONAL_SCORE = ?, " +
                    "ASSESSMENT_STATUS = 'COMPLETED', LAST_UPDATED = NOW() " +
                    "WHERE ASSESSMENT_ID = ? AND USER_ID = ? " +
                    "AND ASSESSMENT_STATUS = 'IN_PROGRESS'";

                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setDouble(1, scores.get("TEAMWORK"));
                    ps.setDouble(2, scores.get("GOAL_SETTING"));
                    ps.setDouble(3, scores.get("TIME_MANAGEMENT"));
                    ps.setDouble(4, scores.get("EMOTIONAL"));
                    ps.setDouble(5, scores.get("SOCIAL"));
                    ps.setDouble(6, scores.get("LEADERSHIP"));
                    ps.setDouble(7, scores.get("PROBLEM_SOLVING"));
                    ps.setDouble(8, scores.get("INTERPERSONAL"));
                    ps.setInt(9, assessmentId);
                    ps.setLong(10, accountId);
                    if (ps.executeUpdate() != 1) {
                        conn.rollback();
                        return false;
                    }
                }

                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    /** Save/update answers using ASSESSMENT_ID and QUESTION_ID (no RESPONSE_ID dependency). */
    private void saveResponses(Connection conn, int assessmentId,
                               Map<Integer, Integer> responses) throws SQLException {
        String selectSql =
            "SELECT 1 FROM ASSESSMENT_RESPONSE " +
            "WHERE ASSESSMENT_ID = ? AND QUESTION_ID = ?";
        String updateSql =
            "UPDATE ASSESSMENT_RESPONSE SET RESPONSE_VALUE = ? " +
            "WHERE ASSESSMENT_ID = ? AND QUESTION_ID = ?";
        String insertSql =
            "INSERT INTO ASSESSMENT_RESPONSE " +
            "(ASSESSMENT_ID, QUESTION_ID, RESPONSE_VALUE) VALUES (?, ?, ?)";

        try (PreparedStatement select = conn.prepareStatement(selectSql);
             PreparedStatement update = conn.prepareStatement(updateSql);
             PreparedStatement insert = conn.prepareStatement(insertSql)) {
            for (Map.Entry<Integer, Integer> entry : responses.entrySet()) {
                int questionId = entry.getKey();
                int value = entry.getValue();

                select.setInt(1, assessmentId);
                select.setInt(2, questionId);

                boolean responseExists;
                try (ResultSet rs = select.executeQuery()) {
                    responseExists = rs.next();
                }

                if (responseExists) {
                    update.setInt(1, value);
                    update.setInt(2, assessmentId);
                    update.setInt(3, questionId);
                    update.executeUpdate();
                } else {
                    insert.setInt(1, assessmentId);
                    insert.setInt(2, questionId);
                    insert.setInt(3, value);
                    insert.executeUpdate();
                }
            }
        }
    }

    private boolean isInProgressAssessment(Connection conn, int assessmentId,
                                            long accountId) throws SQLException {
        String sql =
            "SELECT ASSESSMENT_ID FROM SKILLS_ASSESSMENT " +
            "WHERE ASSESSMENT_ID = ? AND USER_ID = ? " +
            "AND ASSESSMENT_STATUS = 'IN_PROGRESS' FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, assessmentId);
            ps.setLong(2, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private boolean validResponseValues(Map<Integer, Integer> responses) {
        for (Map.Entry<Integer, Integer> entry : responses.entrySet()) {
            if (entry.getKey() == null || entry.getValue() == null ||
                    entry.getValue() < 1 || entry.getValue() > 5) {
                return false;
            }
        }
        return true;
    }

    private Map<String, Double> calculateSkillScores(
            List<AssessmentQuestion> questions,
            Map<Integer, Integer> responses) throws SQLException {

        
        Map<String, Integer> total = new LinkedHashMap<>();
        Map<String, Integer> count = new LinkedHashMap<>();

        for (AssessmentQuestion q : questions) {
            String key = resolveScoreKey(q.getSkillCategory());
            int value = responses.get(q.getQuestionId());
            total.put(key, total.getOrDefault(key, 0) + value);
            count.put(key, count.getOrDefault(key, 0) + 1);
        }

        Map<String, Double> scores = new LinkedHashMap<>();
        String[] required = {
            "TEAMWORK", "GOAL_SETTING", "TIME_MANAGEMENT", "EMOTIONAL",
            "SOCIAL", "LEADERSHIP", "PROBLEM_SOLVING", "INTERPERSONAL"
        };
        for (String key : required) {
            int n = count.getOrDefault(key, 0);
            if (n == 0) {
                throw new SQLException("Missing assessment skill category: " + key);
            }
            scores.put(key, Math.round((total.get(key) / (double) n) * 100.0) / 100.0);
        }
        return scores;
    }

    private String resolveScoreKey(String category) throws SQLException {
        if (category == null) {
            throw new SQLException("Assessment question has no skill category");
        }
        String key = category.toUpperCase(Locale.ROOT)
                .replaceAll("[^A-Z0-9]", "");
        switch (key) {
            case "TEAMWORK": return "TEAMWORK";
            case "GOALSETTING": return "GOAL_SETTING";
            case "TIMEMANAGEMENT":
            case "TIMEMANAGE": return "TIME_MANAGEMENT";
            case "EMOTIONAL":
            case "EMOTIONALSKILLS": return "EMOTIONAL";
            case "SOCIAL":
            case "SOCIALSKILLS": return "SOCIAL";
            case "LEADERSHIP": return "LEADERSHIP";
            case "PROBLEMSOLVING":
            case "PROBLEMSOLVINGANDDECISIONMAKING":
            case "PROBLEMSOLVINGDECISIONMAKING": return "PROBLEM_SOLVING";
            case "INTERPERSONAL":
            case "INTERPERSONALSKILLS":
            case "INTERPERSONALCOMMUNICATION": return "INTERPERSONAL";
            default: throw new SQLException("Unknown LSAS category: " + category);
        }
    }

    public Integer getLatestCompletedAssessmentId(long accountId) {
        String sql =
            "SELECT ASSESSMENT_ID FROM SKILLS_ASSESSMENT " +
            "WHERE USER_ID = ? AND ASSESSMENT_STATUS = 'COMPLETED' " +
            "ORDER BY ASSESSMENT_DATE DESC, ASSESSMENT_ID DESC LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("ASSESSMENT_ID") : null;
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to load latest assessment", ex);
        }
    }

    public Integer getLatestAssessmentIdByAccountId(long accountId) {
        return getLatestCompletedAssessmentId(accountId);
    }

    /** Compatibility for older callers; creates a fresh assessment and completes it. */
    public int saveAssessment(long accountId, List<AssessmentQuestion> questions,
                              Map<Integer, Integer> responses) {
        int assessmentId = createInProgressAssessment(accountId);
        if (assessmentId <= 0) {
            return -1;
        }
        return completeAssessment(assessmentId, accountId, questions, responses)
                ? assessmentId : -1;
    }
}
