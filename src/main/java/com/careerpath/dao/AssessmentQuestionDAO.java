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


    // =====================================================
    // GET ALL ASSESSMENT QUESTIONS
    // =====================================================

    public List<AssessmentQuestion> getAllQuestions() {

        List<AssessmentQuestion> questions =
                new ArrayList<>();


        String sql =
                "SELECT " +
                "QUESTION_ID, " +
                "QUESTION_TEXT, " +
                "QUESTION_ORDER, " +
                "SKILL_CATEGORY " +
                "FROM ASSESSMENT_QUESTION " +
                "ORDER BY QUESTION_ORDER ASC";


        try (
            Connection connection =
                    DBConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(sql);

            ResultSet resultSet =
                    statement.executeQuery()
        ) {


            while (resultSet.next()) {

                AssessmentQuestion question =
                        new AssessmentQuestion();


                question.setQuestionId(
                        resultSet.getInt(
                                "QUESTION_ID"
                        )
                );


                question.setQuestionText(
                        resultSet.getString(
                                "QUESTION_TEXT"
                        )
                );


                question.setQuestionOrder(
                        resultSet.getInt(
                                "QUESTION_ORDER"
                        )
                );


                question.setSkillCategory(
                        resultSet.getString(
                                "SKILL_CATEGORY"
                        )
                );


                questions.add(
                        question
                );
            }


        } catch (SQLException e) {

            e.printStackTrace();
        }


        return questions;
    }


    // =====================================================
    // GET QUESTION BY ID
    // =====================================================

    public AssessmentQuestion getQuestionById(
            int questionId) {

        String sql =
                "SELECT " +
                "QUESTION_ID, " +
                "QUESTION_TEXT, " +
                "QUESTION_ORDER, " +
                "SKILL_CATEGORY " +
                "FROM ASSESSMENT_QUESTION " +
                "WHERE QUESTION_ID = ?";


        try (
            Connection connection =
                    DBConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {


            statement.setInt(
                    1,
                    questionId
            );


            try (ResultSet resultSet =
                    statement.executeQuery()) {


                if (resultSet.next()) {

                    AssessmentQuestion question =
                            new AssessmentQuestion();


                    question.setQuestionId(
                            resultSet.getInt(
                                    "QUESTION_ID"
                            )
                    );


                    question.setQuestionText(
                            resultSet.getString(
                                    "QUESTION_TEXT"
                            )
                    );


                    question.setQuestionOrder(
                            resultSet.getInt(
                                    "QUESTION_ORDER"
                            )
                    );


                    question.setSkillCategory(
                            resultSet.getString(
                                    "SKILL_CATEGORY"
                            )
                    );


                    return question;
                }
            }


        } catch (SQLException e) {

            e.printStackTrace();
        }


        return null;
    }
}