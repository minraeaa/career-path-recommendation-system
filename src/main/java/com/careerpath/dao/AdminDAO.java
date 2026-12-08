package com.careerpath.dao;

import com.careerpath.model.Admin;
import com.careerpath.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Database operations for the ADMIN profile.
 * Uses the existing ADMIN table and does not read or expose the password.
 */
public class AdminDAO {

    public Admin getAdminById(int adminId) throws SQLException {
        String sql = """
            SELECT ADMIN_ID, FULL_NAME, EMAIL
            FROM ADMIN
            WHERE ADMIN_ID = ?
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, adminId);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }

                Admin admin = new Admin();
                admin.setAdminId(rs.getInt("ADMIN_ID"));
                admin.setFullName(rs.getString("FULL_NAME"));
                admin.setEmail(rs.getString("EMAIL"));
                return admin;
            }
        }
    }

    /**
     * Returns true when another admin account already uses this email.
     */
    public boolean emailExistsForAnotherAdmin(String email, int adminId)
            throws SQLException {

        String sql = """
            SELECT 1
            FROM ADMIN
            WHERE LOWER(EMAIL) = LOWER(?)
              AND ADMIN_ID <> ?
            LIMIT 1
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email.trim());
            ps.setInt(2, adminId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Updates only the admin's full name and email.
     * The password and admin ID remain unchanged.
     */
    public boolean updateAdminProfile(int adminId, String fullName, String email)
            throws SQLException {

        String sql = """
            UPDATE ADMIN
            SET FULL_NAME = ?, EMAIL = ?
            WHERE ADMIN_ID = ?
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, fullName.trim());
            ps.setString(2, email.trim());
            ps.setInt(3, adminId);

            return ps.executeUpdate() == 1;
        }
    }
}
