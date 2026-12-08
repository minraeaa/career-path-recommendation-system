
package com.careerpath.dao;

import com.careerpath.model.AssessmentQuestion;
import com.careerpath.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class AssessmentQuestionDAO {

    /*
     * The order in this list is the order in which LSAS categories
     * appear in the assessment.
     */
    private static final List<String> CATEGORY_SEQUENCE = Arrays.asList(
            "teamwork",
            "goal setting",
            "time management",
            "emotional skills",
            "interpersonal communication",
            "social skills",
            "leadership",
            "problem solving"
    );

    private String normalizeCategory(String category) {
        return category == null
                ? ""
                : category.trim().replaceAll("\\s+", " ")
                        .toLowerCase(Locale.ROOT);
    }

    private int getCategoryPosition(String category) {
        return CATEGORY_SEQUENCE.indexOf(normalizeCategory(category));
    }

    /*
     * Finds where a new question belongs in the GLOBAL question sequence.
     *
     * If the selected category already has questions, insert after its
     * last question. If it has no questions yet, insert before the first
     * question belonging to a later category in CATEGORY_SEQUENCE.
     */
    private int determineInsertionOrder(
            Connection connection,
            String skillCategory) throws SQLException {

        String normalizedCategory = normalizeCategory(skillCategory);
        int selectedCategoryPosition =
                getCategoryPosition(normalizedCategory);

        if (selectedCategoryPosition < 0) {
            throw new SQLException(
                    "Invalid assessment skill category: " + skillCategory);
        }

        String categoryMaxSql =
                "SELECT COALESCE(MAX(QUESTION_ORDER), 0) " +
                "FROM assessment_question " +
                "WHERE LOWER(TRIM(SKILL_CATEGORY)) = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(categoryMaxSql)) {

            statement.setString(1, normalizedCategory);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    int categoryMax = rs.getInt(1);

                    if (categoryMax > 0) {
                        return categoryMax + 1;
                    }
                }
            }
        }

        // The category is currently empty. Find the first later category.
        String orderedQuestionsSql =
                "SELECT QUESTION_ORDER, SKILL_CATEGORY " +
                "FROM assessment_question " +
                "ORDER BY QUESTION_ORDER ASC, QUESTION_ID ASC";

        int highestOrder = 0;

        try (PreparedStatement statement =
                     connection.prepareStatement(orderedQuestionsSql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                int existingOrder = rs.getInt("QUESTION_ORDER");
                highestOrder = Math.max(highestOrder, existingOrder);

                int existingCategoryPosition =
                        getCategoryPosition(rs.getString("SKILL_CATEGORY"));

                if (existingCategoryPosition > selectedCategoryPosition) {
                    return existingOrder;
                }
            }
        }

        // No later category has questions yet, so append at the end.
        return highestOrder + 1;
    }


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

    // Add a new question at the end of its category in the GLOBAL sequence.
    // All later questions are shifted down by one position.
    public boolean addQuestion(AssessmentQuestion question) {

        if (question == null
                || question.getQuestionText() == null
                || question.getQuestionText().isBlank()
                || question.getSkillCategory() == null
                || question.getSkillCategory().isBlank()) {
            return false;
        }

        try (Connection connection = DBConnection.getConnection()) {

            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);

            try {
                /*
                 * Lock the current question rows so two admins cannot
                 * calculate the same insertion position concurrently.
                 */
                String lockSql =
                        "SELECT QUESTION_ID " +
                        "FROM assessment_question " +
                        "ORDER BY QUESTION_ORDER ASC, QUESTION_ID ASC " +
                        "FOR UPDATE";

                try (PreparedStatement lockStatement =
                             connection.prepareStatement(lockSql);
                     ResultSet ignored = lockStatement.executeQuery()) {
                    while (ignored.next()) {
                        // Consume the result set while retaining row locks.
                    }
                }

                int insertionOrder = determineInsertionOrder(
                        connection, question.getSkillCategory());

                /*
                 * Shift all questions at and after the insertion point.
                 * Descending update order avoids collisions if a unique
                 * index on QUESTION_ORDER exists.
                 *
                 * Inactive questions are intentionally included.
                 */
                String shiftSql =
                        "UPDATE assessment_question " +
                        "SET QUESTION_ORDER = QUESTION_ORDER + 1 " +
                        "WHERE QUESTION_ORDER >= ? " +
                        "ORDER BY QUESTION_ORDER DESC, QUESTION_ID DESC";

                try (PreparedStatement shiftStatement =
                             connection.prepareStatement(shiftSql)) {
                    shiftStatement.setInt(1, insertionOrder);
                    shiftStatement.executeUpdate();
                }

                String insertSql =
                        "INSERT INTO assessment_question " +
                        "(QUESTION_TEXT, QUESTION_ORDER, SKILL_CATEGORY, IS_ACTIVE) " +
                        "VALUES (?, ?, ?, 1)";

                int inserted;

                try (PreparedStatement insertStatement =
                             connection.prepareStatement(insertSql)) {
                    insertStatement.setString(
                            1, question.getQuestionText().trim());
                    insertStatement.setInt(2, insertionOrder);
                    insertStatement.setString(
                            3, question.getSkillCategory().trim());

                    inserted = insertStatement.executeUpdate();
                }

                if (inserted != 1) {
                    connection.rollback();
                    return false;
                }

                connection.commit();

                // Keep the model consistent with the order assigned by the DAO.
                question.setQuestionOrder(insertionOrder);
                return true;

            } catch (SQLException | RuntimeException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }
                throw e;

            } finally {
                try {
                    connection.setAutoCommit(originalAutoCommit);
                } catch (SQLException ignored) {
                    // Connection is closing; do not hide the original result.
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to add assessment question and update question order.",
                    e);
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
