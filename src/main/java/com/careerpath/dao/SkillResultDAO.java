
package com.careerpath.dao;

import com.careerpath.model.SkillResult;
import com.careerpath.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SkillResultDAO {

    public List<SkillResult> getResultsByAssessmentId(
            int assessmentId, long accountId) {

        List<SkillResult> results = new ArrayList<>();

        String sql =
            "SELECT TEAMWORK_SCORE, GOAL_SETTING_SCORE, " +
            "TIME_MANAGE_SCORE, EMOTIONAL_SCORE, " +
            "SOCIAL_SCORE, LEADERSHIP_SCORE, " +
            "PROBLEM_SOLVE_SCORE, INTERPERSONAL_SCORE " +
            "FROM SKILLS_ASSESSMENT " +
            "WHERE ASSESSMENT_ID = ? " +
            "AND USER_ID = ? " +
            "AND ASSESSMENT_STATUS = 'COMPLETED'";

        try (
            Connection connection =
                DBConnection.getConnection();

            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {
            statement.setInt(1, assessmentId);
            statement.setLong(2, accountId);

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {

                    addResult(results, rs, 1,
                        "Teamwork", "TEAMWORK_SCORE");

                    addResult(results, rs, 2,
                        "Goal Setting", "GOAL_SETTING_SCORE");

                    addResult(results, rs, 3,
                        "Time Management", "TIME_MANAGE_SCORE");

                    addResult(results, rs, 4,
                        "Emotional Skills", "EMOTIONAL_SCORE");

                    addResult(results, rs, 5,
                        "Social Skills", "SOCIAL_SCORE");

                    addResult(results, rs, 6,
                        "Leadership", "LEADERSHIP_SCORE");

                    addResult(results, rs, 7,
                        "Problem Solving", "PROBLEM_SOLVE_SCORE");

                    addResult(results, rs, 8,
                        "Interpersonal Communication",
                        "INTERPERSONAL_SCORE");
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Unable to load assessment results.", e
            );
        }

        return results;
    }

    private void addResult(
            List<SkillResult> results,
            ResultSet rs,
            int skillId,
            String skillName,
            String columnName) throws SQLException {

        double average = rs.getDouble(columnName);

        if (rs.wasNull()) {
            return;
        }

        // Current database stores averages on a 1-5 scale.
        // Display percentage relative to maximum score.
        double percentage = (average / 5.0) * 100.0;

        percentage = Math.round(percentage * 100.0) / 100.0;

        SkillResult result = new SkillResult();

        result.setSkillId(skillId);
        result.setSkillName(skillName);
        result.setAverageScore(average);
        result.setPercentageScore(percentage);

        // Descriptive presentation bands only.
        // Replace with validated cutoffs if required.
        String level;
        if (percentage >= 80) {
            level = "High";
        } else if (percentage >= 60) {
            level = "Moderate";
        } else {
            level = "Low";
        }

        result.setSkillLevel(level);
        results.add(result);
    }
}
