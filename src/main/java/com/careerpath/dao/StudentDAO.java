package com.careerpath.dao;

import com.careerpath.model.Student;
import com.careerpath.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class StudentDAO {

    public Student getStudentById(int accountId) {
        String sql = "SELECT USER_ID, FULL_NAME, EMAIL, PASSWORD, PROGRAMME, "
                + "CGPA, CREATED_AT, MATRIC_NO, TARGET_CAREER_ID, TARGET_CAREER_SELECTED_DATE "
                + "FROM STUDENT WHERE USER_ID = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accountId);

            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) return null;

                Student student = new Student();
                student.setAccountId(rs.getInt("USER_ID"));
                student.setFullName(rs.getString("FULL_NAME"));
                student.setEmail(rs.getString("EMAIL"));
                student.setPassword(rs.getString("PASSWORD"));
                student.setProgramme(rs.getString("PROGRAMME"));

                double cgpa = rs.getDouble("CGPA");
                if (!rs.wasNull()) student.setCgpa(cgpa);

                student.setCreatedAt(rs.getDate("CREATED_AT"));
                student.setMatricNo(rs.getString("MATRIC_NO"));

                int targetCareerId = rs.getInt("TARGET_CAREER_ID");
                if (!rs.wasNull()) student.setTargetCareerId(targetCareerId);

                student.setTargetCareerSelectedDate(
                        rs.getDate("TARGET_CAREER_SELECTED_DATE"));
                return student;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean userExists(String email, String matricNo) {
        String sql = "SELECT 1 FROM STUDENT "
                + "WHERE UPPER(EMAIL) = UPPER(?) "
                + "OR (? IS NOT NULL AND UPPER(MATRIC_NO) = UPPER(?))";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            statement.setString(2, matricNo);
            statement.setString(3, matricNo);

            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateUserProfile(int accountId, String fullName, String email) {
        String sql = "UPDATE STUDENT SET FULL_NAME = ?, EMAIL = ? WHERE USER_ID = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, fullName);
            statement.setString(2, email);
            statement.setInt(3, accountId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Updates the shared STUDENT record and the correct child record in one
     * database transaction. For graduates, graduateYear is used. For active
     * students, semester is used.
     */
    public boolean updateProfile(
            int accountId,
            String fullName,
            String email,
            Integer semester,
            Integer graduateYear,
            boolean isGraduate) {

        String duplicateEmailSql =
                "SELECT USER_ID FROM STUDENT "
                + "WHERE LOWER(EMAIL) = LOWER(?) AND USER_ID <> ?";

        String updateStudentSql =
                "UPDATE STUDENT SET FULL_NAME = ?, EMAIL = ? WHERE USER_ID = ?";

        String updateActiveStudentSql =
                "UPDATE ACTIVE_STUDENT SET SEMESTER = ? WHERE USER_ID = ?";

        String updateGraduateSql =
                "UPDATE GRADUATE SET GRADUATE_YEAR = ? WHERE USER_ID = ?";

        if (isGraduate && graduateYear == null) return false;
        if (!isGraduate && semester == null) return false;

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                // Prevent changing the email to one already used by another account.
                try (PreparedStatement ps = connection.prepareStatement(duplicateEmailSql)) {
                    ps.setString(1, email);
                    ps.setInt(2, accountId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            connection.rollback();
                            return false;
                        }
                    }
                }

                // Update shared parent-table information.
                try (PreparedStatement ps = connection.prepareStatement(updateStudentSql)) {
                    ps.setString(1, fullName);
                    ps.setString(2, email);
                    ps.setInt(3, accountId);

                    if (ps.executeUpdate() != 1) {
                        connection.rollback();
                        return false;
                    }
                }

                // Update exactly one child table, based on the account type.
                String childSql = isGraduate ? updateGraduateSql : updateActiveStudentSql;

                try (PreparedStatement ps = connection.prepareStatement(childSql)) {
                    if (isGraduate) {
                        ps.setInt(1, graduateYear);
                    } else {
                        ps.setInt(1, semester);
                    }
                    ps.setInt(2, accountId);

                    if (ps.executeUpdate() != 1) {
                        connection.rollback();
                        return false;
                    }
                }

                connection.commit();
                return true;

            } catch (SQLException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }
                throw e;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateCgpa(int accountId, double cgpa) {
        String sql = "UPDATE STUDENT SET CGPA = ? WHERE USER_ID = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDouble(1, cgpa);
            statement.setInt(2, accountId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Backward-compatible active-student update method.
     * New profile code should use updateProfile(...) above.
     */
    public boolean updateStudentProfile(
            int accountId,
            String fullName,
            String email,
            int semester) {
        return updateProfile(accountId, fullName, email, semester, null, false);
    }

}
