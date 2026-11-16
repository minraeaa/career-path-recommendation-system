package com.careerpath.dao;

import com.careerpath.model.Graduate;
import com.careerpath.model.User;
import com.careerpath.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class GraduateDAO {

    // =====================================================
    // GET GRADUATE BY USER ID
    // =====================================================
    public Graduate getGraduateById(int userId) {

        UserDAO userDAO =
                new UserDAO();

        User user =
                userDAO.getUserById(userId);

        if (user == null) {
            return null;
        }

        String sql =
                "SELECT GRADUATE_YEAR " +
                "FROM GRADUATE " +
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

                    Graduate graduate =
                            new Graduate();

                    // =====================================
                    // COPY USER INFORMATION
                    // =====================================

                    graduate.setUserId(
                            user.getUserId()
                    );

                    graduate.setFullName(
                            user.getFullName()
                    );

                    graduate.setEmail(
                            user.getEmail()
                    );

                    graduate.setPassword(
                            user.getPassword()
                    );

                    graduate.setProgramme(
                            user.getProgramme()
                    );

                    graduate.setCgpa(
                            user.getCgpa()
                    );

                    graduate.setMatricNo(
                            user.getMatricNo()
                    );

                    graduate.setCreatedAt(
                            user.getCreatedAt()
                    );

                    graduate.setTargetCareerId(
                            user.getTargetCareerId()
                    );

                    graduate.setTargetCareerSelectedDate(
                            user.getTargetCareerSelectedDate()
                    );


                    // =====================================
                    // GRADUATE-SPECIFIC INFORMATION
                    // =====================================

                    int graduateYear =
                            resultSet.getInt(
                                    "GRADUATE_YEAR"
                            );

                    if (!resultSet.wasNull()) {

                        graduate.setGraduateYear(
                                graduateYear
                        );
                    }

                    return graduate;
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return null;
    }


    // =====================================================
    // UPDATE GRADUATE YEAR
    // =====================================================
    public boolean updateGraduateYear(
            int userId,
            int graduateYear) {

        String sql =
                "UPDATE GRADUATE " +
                "SET GRADUATE_YEAR = ? " +
                "WHERE USER_ID = ?";

        try (
            Connection connection =
                    DBConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    graduateYear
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
    // CHECK IF USER IS GRADUATE
    // =====================================================
    public boolean isGraduate(int userId) {

        String sql =
                "SELECT USER_ID " +
                "FROM GRADUATE " +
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