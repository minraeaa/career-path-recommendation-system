
package com.careerpath.dao;

import com.careerpath.model.AssessmentQuestion;
import com.careerpath.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AssessmentQuestionDAO {

    private AssessmentQuestion mapQuestion(ResultSet rs)
            throws SQLException {

        AssessmentQuestion question = new AssessmentQuestion();

        question.setQuestionId(rs.getInt("QUESTION_ID"));
        question.setQuestionText(rs.getString("QUESTION_TEXT"));
        question.setQuestionOrder(rs.getInt("QUESTION_ORDER"));
        question.setSkillCategory(rs.getString("SKILL_CATEGORY"));
        question.setActive(rs.getBoolean("IS_ACTIVE"));

        return question;
    }

    // Get ALL questions for admin, including inactive questions.
    public List<AssessmentQuestion> getAllQuestions() {

        String sql =
                "SELECT QUESTION_ID, QUESTION_TEXT, QUESTION_ORDER, " +
                "SKILL_CATEGORY, IS_ACTIVE " +
                "FROM assessment_question " +
                "ORDER BY QUESTION_ORDER ASC, QUESTION_ID ASC";

        List<AssessmentQuestion> questions = new ArrayList<>();

        try (
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet rs = statement.executeQuery()
        ) {
            while (rs.next()) {
                questions.add(mapQuestion(rs));
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to retrieve assessment questions.", e);
        }

        return questions;
    }

    // Get ACTIVE questions only for student assessment.
    public List<AssessmentQuestion> getActiveQuestions() {

        String sql =
                "SELECT QUESTION_ID, QUESTION_TEXT, QUESTION_ORDER, " +
                "SKILL_CATEGORY, IS_ACTIVE " +
                "FROM assessment_question " +
                "WHERE IS_ACTIVE = 1 " +
                "ORDER BY QUESTION_ORDER ASC, QUESTION_ID ASC";

        List<AssessmentQuestion> questions = new ArrayList<>();

        try (
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet rs = statement.executeQuery()
        ) {
            while (rs.next()) {
                questions.add(mapQuestion(rs));
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to retrieve active assessment questions.", e);
        }

        return questions;
    }

    // Get a question by ID.
    public AssessmentQuestion getQuestionById(int questionId) {

        String sql =
                "SELECT QUESTION_ID, QUESTION_TEXT, QUESTION_ORDER, " +
                "SKILL_CATEGORY, IS_ACTIVE " +
                "FROM assessment_question " +
                "WHERE QUESTION_ID = ?";

        try (
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setInt(1, questionId);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapQuestion(rs);
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to retrieve assessment question.", e);
        }

        return null;
    }

    // Add a new question. New questions are active by default.
    public boolean addQuestion(AssessmentQuestion question) {

        String sql =
                "INSERT INTO assessment_question " +
                "(QUESTION_TEXT, QUESTION_ORDER, SKILL_CATEGORY, IS_ACTIVE) " +
                "VALUES (?, ?, ?, 1)";

        try (
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, question.getQuestionText());
            statement.setInt(2, question.getQuestionOrder());
            statement.setString(3, question.getSkillCategory());

            return statement.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to add assessment question.", e);
        }
    }

    // Update an existing question.
    public boolean updateQuestion(AssessmentQuestion question) {

        String sql =
                "UPDATE assessment_question " +
                "SET QUESTION_TEXT = ?, QUESTION_ORDER = ?, " +
                "SKILL_CATEGORY = ? " +
                "WHERE QUESTION_ID = ?";

        try (
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, question.getQuestionText());
            statement.setInt(2, question.getQuestionOrder());
            statement.setString(3, question.getSkillCategory());
            statement.setInt(4, question.getQuestionId());

            return statement.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to update assessment question.", e);
        }
    }

    // Activate or deactivate a question.
    public boolean setQuestionActive(int questionId, boolean active) {

        String sql =
                "UPDATE assessment_question " +
                "SET IS_ACTIVE = ? " +
                "WHERE QUESTION_ID = ?";

        try (
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setBoolean(1, active);
            statement.setInt(2, questionId);

            return statement.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to change assessment question status.", e);
        }
    }
}
