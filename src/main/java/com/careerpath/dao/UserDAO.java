package com.careerpath.dao;

import com.careerpath.model.User;
import com.careerpath.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    // =====================================================
    // GET USER BY ID
    // =====================================================
    public User getUserById(int userId) {

        User user = null;

        String sql =
                "SELECT USER_ID, FULL_NAME, EMAIL, PASSWORD, " +
                "PROGRAMME, CGPA, CREATED_AT, MATRIC_NO, " +
                "TARGET_CAREER_ID, TARGET_CAREER_SELECTED_DATE " +
                "FROM USER_ACCOUNT " +
                "WHERE USER_ID = ?";

        try (
            Connection connection =
                    DBConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setInt(1, userId);

            try (ResultSet resultSet =
                    statement.executeQuery()) {

                if (resultSet.next()) {

                    user = new User();

                    user.setUserId(
                            resultSet.getInt("USER_ID")
                    );

                    user.setFullName(
                            resultSet.getString("FULL_NAME")
                    );

                    user.setEmail(
                            resultSet.getString("EMAIL")
                    );

                    user.setPassword(
                            resultSet.getString("PASSWORD")
                    );

                    user.setProgramme(
                            resultSet.getString("PROGRAMME")
                    );

                    double cgpa =
                            resultSet.getDouble("CGPA");

                    if (!resultSet.wasNull()) {
                        user.setCgpa(cgpa);
                    }

                    user.setCreatedAt(
                            resultSet.getDate("CREATED_AT")
                    );

                    user.setMatricNo(
                            resultSet.getString("MATRIC_NO")
                    );


                    int targetCareerId =
                            resultSet.getInt(
                                    "TARGET_CAREER_ID"
                            );

                    if (!resultSet.wasNull()) {
                        user.setTargetCareerId(
                                targetCareerId
                        );
                    }

                    user.setTargetCareerSelectedDate(
                            resultSet.getDate(
                                    "TARGET_CAREER_SELECTED_DATE"
                            )
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return user;
    }


    // =====================================================
    // CHECK DUPLICATE EMAIL / MATRIC NUMBER
    // =====================================================
    public boolean userExists(
            String email,
            String matricNo) {

        String sql =
                "SELECT USER_ID " +
                "FROM USER_ACCOUNT " +
                "WHERE UPPER(EMAIL) = UPPER(?) " +
                "OR UPPER(MATRIC_NO) = UPPER(?)";

        try (
            Connection connection =
                    DBConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setString(1, email);
            statement.setString(2, matricNo);

            try (ResultSet resultSet =
                    statement.executeQuery()) {

                return resultSet.next();
            }

        } catch (SQLException e) {

            e.printStackTrace();
            return false;
        }
    }


    // =====================================================
    // UPDATE COMMON USER PROFILE
    // =====================================================
    public boolean updateUserProfile(
            int userId,
            String fullName,
            String email) {

        String sql =
                "UPDATE USER_ACCOUNT " +
                "SET FULL_NAME = ?, " +
                "EMAIL = ? " +
                "WHERE USER_ID = ?";

        try (
            Connection connection =
                    DBConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setString(
                    1,
                    fullName
            );

            statement.setString(
                    2,
                    email
            );

            statement.setInt(
                    3,
                    userId
            );

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {

            e.printStackTrace();
            return false;
        }
    }


    // =====================================================
    // UPDATE CGPA
    // =====================================================
    public boolean updateCgpa(
            int userId,
            double cgpa) {

        String sql =
                "UPDATE USER_ACCOUNT " +
                "SET CGPA = ? " +
                "WHERE USER_ID = ?";

        try (
            Connection connection =
                    DBConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setDouble(
                    1,
                    cgpa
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
}