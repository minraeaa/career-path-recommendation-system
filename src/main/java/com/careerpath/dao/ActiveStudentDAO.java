package com.careerpath.dao;

import com.careerpath.model.ActiveStudent;
import com.careerpath.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ActiveStudentDAO {
    public ActiveStudent getByAccountId(long accountId) {
        String sql = "SELECT a.USER_ID, s.MATRIC_NO, a.SEMESTER\n" +
                "FROM ACTIVE_STUDENT a\n" +
                "JOIN STUDENT s ON s.USER_ID = a.USER_ID\n" +
                "WHERE a.USER_ID = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, accountId);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) return null;
                ActiveStudent student = new ActiveStudent();
                student.setAccountId(rs.getLong("USER_ID"));
                int semester = rs.getInt("SEMESTER");
                if (!rs.wasNull()) student.setSemester(semester);
                return student;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean updateSemester(long accountId, int semester) {
        String sql = "UPDATE ACTIVE_STUDENT SET SEMESTER = ? WHERE USER_ID = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, semester);
            statement.setLong(2, accountId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean isStudent(long accountId) {
        String sql = "SELECT USER_ID FROM ACTIVE_STUDENT WHERE USER_ID = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, accountId);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
