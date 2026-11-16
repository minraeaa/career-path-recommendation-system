package com.careerpath.dao;

import com.careerpath.model.Student;
import com.careerpath.model.User;
import com.careerpath.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class StudentDAO {

    // =====================================================
    // GET STUDENT BY USER ID
    // =====================================================
    public Student getStudentById(int userId) {

        // First get common User information
        UserDAO userDAO =
                new UserDAO();

        User user =
                userDAO.getUserById(userId);

        if (user == null) {
            return null;
        }


        // Then get Student-specific information
        String sql =
                "SELECT SEMESTER " +
                "FROM STUDENT " +
                "WHERE USER_ID = ?";

        try (
            Connection connection =
                    DBConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    userId
            );

            try (ResultSet resultSet =
                    statement.executeQuery()) {

                if (resultSet.next()) {

                    Student student =
                            new Student();


                    // =====================================
                    // COPY USER INFORMATION
                    // =====================================

                    student.setUserId(
                            user.getUserId()
                    );

                    student.setFullName(
                            user.getFullName()
                    );

                    student.setEmail(
                            user.getEmail()
                    );

                    student.setPassword(
                            user.getPassword()
                    );

                    student.setProgramme(
                            user.getProgramme()
                    );

                    student.setCgpa(
                            user.getCgpa()
                    );

                    student.setMatricNo(
                            user.getMatricNo()
                    );

                    student.setCreatedAt(
                            user.getCreatedAt()
                    );

                    student.setTargetCareerId(
                            user.getTargetCareerId()
                    );

                    student.setTargetCareerSelectedDate(
                            user.getTargetCareerSelectedDate()
                    );


                    // =====================================
                    // STUDENT-SPECIFIC INFORMATION
                    // =====================================

                    int semester =
                            resultSet.getInt(
                                    "SEMESTER"
                            );

                    if (!resultSet.wasNull()) {

                        student.setSemester(
                                semester
                        );
                    }


                    return student;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }


    // =====================================================
    // UPDATE SEMESTER
    // =====================================================
    public boolean updateSemester(
            int userId,
            int semester) {

        String sql =
                "UPDATE STUDENT " +
                "SET SEMESTER = ? " +
                "WHERE USER_ID = ?";

        try (
            Connection connection =
                    DBConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    semester
            );

            statement.setInt(
                    2,
                    userId
            );

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {

            e.printStackTrace();
            return false;
        }
    }


    // =====================================================
    // CHECK IF USER IS A STUDENT
    // =====================================================
    public boolean isStudent(int userId) {

        String sql =
                "SELECT USER_ID " +
                "FROM STUDENT " +
                "WHERE USER_ID = ?";

        try (
            Connection connection =
                    DBConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    userId
            );

            try (ResultSet resultSet =
                    statement.executeQuery()) {

                return resultSet.next();
            }

        } catch (SQLException e) {

            e.printStackTrace();
            return false;
        }
    }
}