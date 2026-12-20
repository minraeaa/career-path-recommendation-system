package com.careerpath.dao;

import com.careerpath.model.AcademicResult;
import com.careerpath.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

public class AcademicResultDAO {


    // =====================================================
    // GET ACADEMIC RESULTS BY USER
    // =====================================================

    public List<AcademicResult> getResultsByAccountId(
            long accountId) {

        List<AcademicResult> results =
                new ArrayList<>();


        String sql =
                "SELECT RESULT_ID, USER_ID, " +
                "COURSE_CODE, COURSE_NAME, " +
                "GRADE, GRADE_POINT, SEMESTER " +
                "FROM ACADEMIC_RESULT " +
                "WHERE USER_ID = ? " +
                "ORDER BY SEMESTER, COURSE_CODE";


        try (
            Connection connection =
                    DBConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setLong(
                    1,
                    accountId
            );


            try (ResultSet resultSet =
                    statement.executeQuery()) {


                while (resultSet.next()) {

                    AcademicResult result =
                            new AcademicResult();


                    result.setResultId(
                            resultSet.getInt(
                                    "RESULT_ID"
                            )
                    );


                    result.setAccountId(
                            resultSet.getLong(
                                    "USER_ID"
                            )
                    );


                    result.setCourseCode(
                            resultSet.getString(
                                    "COURSE_CODE"
                            )
                    );


                    result.setCourseName(
                            resultSet.getString(
                                    "COURSE_NAME"
                            )
                    );


                    result.setGrade(
                            resultSet.getString(
                                    "GRADE"
                            )
                    );


                    double gradePoint =
                            resultSet.getDouble(
                                    "GRADE_POINT"
                            );


                    if (!resultSet.wasNull()) {

                        result.setGradePoint(
                                gradePoint
                        );
                    }


                    result.setSemester(
                            resultSet.getInt(
                                    "SEMESTER"
                            )
                    );


                    results.add(
                            result
                    );
                }
            }


        } catch (SQLException e) {

            e.printStackTrace();
        }


        return results;
    }


    // =====================================================
    // COUNT COMPLETED COURSES
    // =====================================================

    public int countCompletedCourses(
            long accountId) {

        String sql =
                "SELECT COUNT(*) AS TOTAL " +
                "FROM ACADEMIC_RESULT " +
                "WHERE USER_ID = ?";


        try (
            Connection connection =
                    DBConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setLong(
                    1,
                    accountId
            );


            try (ResultSet resultSet =
                    statement.executeQuery()) {

                if (resultSet.next()) {

                    return resultSet.getInt(
                            "TOTAL"
                    );
                }
            }


        } catch (SQLException e) {

            e.printStackTrace();
        }


        return 0;
    }


    // =====================================================
    // REPLACE ACADEMIC RESULTS AFTER NEW TRANSCRIPT
    // =====================================================

    public boolean replaceAcademicResults(
            long accountId,
            List<AcademicResult> results) {

        String deleteSql =
                "DELETE FROM ACADEMIC_RESULT " +
                "WHERE USER_ID = ?";


        String insertSql =
                "INSERT INTO ACADEMIC_RESULT " +
                "(USER_ID, COURSE_CODE, COURSE_NAME, " +
                "GRADE, GRADE_POINT, SEMESTER) " +
                "VALUES (?, ?, ?, ?, ?, ?)";


        Connection connection = null;


        try {

            connection =
                    DBConnection.getConnection();


            connection.setAutoCommit(
                    false
            );


            // =====================================
            // DELETE OLD RESULTS
            // =====================================

            try (PreparedStatement deleteStatement =
                    connection.prepareStatement(
                            deleteSql
                    )) {

                deleteStatement.setLong(
                        1,
                        accountId
                );


                deleteStatement.executeUpdate();
            }


            // =====================================
            // INSERT NEW RESULTS
            // =====================================

            try (PreparedStatement insertStatement =
                    connection.prepareStatement(
                            insertSql
                    )) {


                for (AcademicResult result
                        : results) {


                    insertStatement.setLong(
                            1,
                            accountId
                    );


                    insertStatement.setString(
                            2,
                            result.getCourseCode()
                    );


                    insertStatement.setString(
                            3,
                            result.getCourseName()
                    );


                    insertStatement.setString(
                            4,
                            result.getGrade()
                    );


                    if (result.getGradePoint()
                            != null) {

                        insertStatement.setDouble(
                                5,
                                result.getGradePoint()
                        );

                    } else {

                        insertStatement.setNull(
                                5,
                                java.sql.Types.NUMERIC
                        );
                    }


                    insertStatement.setInt(
                            6,
                            result.getSemester()
                    );


                    insertStatement.addBatch();
                }


                insertStatement.executeBatch();
            }


            connection.commit();

            return true;


        } catch (SQLException e) {

            e.printStackTrace();


            if (connection != null) {

                try {

                    connection.rollback();

                } catch (SQLException rollbackError) {

                    rollbackError.printStackTrace();
                }
            }


            return false;


        } finally {

            if (connection != null) {

                try {

                    connection.setAutoCommit(
                            true
                    );

                    connection.close();

                } catch (SQLException e) {

                    e.printStackTrace();
                }
            }
        }
    }
}