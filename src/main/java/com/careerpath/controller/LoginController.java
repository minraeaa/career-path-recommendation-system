package com.careerpath.controller;

import com.careerpath.util.DBConnection;
import org.mindrot.jbcrypt.BCrypt;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@WebServlet("/login")
public class LoginController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String role = request.getParameter("role");
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        if (role == null || email == null ||
            email.isBlank() || password == null ||
            password.isEmpty()) {

            showError(request, response,
                "Please enter your login details.");
            return;
        }

        role = role.trim().toLowerCase();

        if (!role.equals("student") &&
            !role.equals("graduate") &&
            !role.equals("admin")) {

            showError(request, response,
                "Invalid account type.");
            return;
        }

        String sql;

        if (role.equals("admin")) {

            sql =
                "SELECT ADMIN_ID AS ACCOUNT_ID, " +
                "FULL_NAME, EMAIL, PASSWORD " +
                "FROM ADMIN WHERE LOWER(EMAIL) = LOWER(?)";

        } else if (role.equals("student")) {

            sql =
                "SELECT u.USER_ID AS ACCOUNT_ID, " +
                "u.FULL_NAME, u.EMAIL, u.PASSWORD " +
                "FROM STUDENT u " +
                "JOIN ACTIVE_STUDENT s ON s.USER_ID = u.USER_ID " +
                "WHERE LOWER(u.EMAIL) = LOWER(?)";

        } else {

            sql =
                "SELECT u.USER_ID AS ACCOUNT_ID, " +
                "u.FULL_NAME, u.EMAIL, u.PASSWORD " +
                "FROM STUDENT u " +
                "JOIN GRADUATE g ON g.USER_ID = u.USER_ID " +
                "WHERE LOWER(u.EMAIL) = LOWER(?)";
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email.trim());

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    showError(request, response,
                        "Invalid email, password, or account type.");
                    return;
                }

                String storedHash = rs.getString("PASSWORD");
                boolean passwordMatches = false;

                if (storedHash != null) {
                    storedHash = storedHash.trim();

                    // Check if password in DB is standard BCrypt hash
                    if (storedHash.startsWith("$2a$") ||
                        storedHash.startsWith("$2b$") ||
                        storedHash.startsWith("$2y$")) {

                        try {
                            passwordMatches = BCrypt.checkpw(password, storedHash);
                        } catch (IllegalArgumentException e) {
                            getServletContext().log("Invalid stored password hash format", e);
                        }
                    } else {
                        // Fallback: If DB contains plain text (e.g. for testing/initial dev DB)
                        passwordMatches = password.equals(storedHash);
                    }
                }

                if (!passwordMatches) {
                    showError(request, response,
                        "Invalid email, password, or account type.");
                    return;
                }

                long accountId = rs.getLong("ACCOUNT_ID");
                String fullName = rs.getString("FULL_NAME");
                String userEmail = rs.getString("EMAIL");

                // Replace any previous login session.
                HttpSession oldSession = request.getSession(false);
                if (oldSession != null) {
                    oldSession.invalidate();
                }

                HttpSession session = request.getSession(true);

                session.setAttribute("userRole", role);
                session.setAttribute("userName", fullName);
                session.setAttribute("fullName", fullName);
                session.setAttribute("userEmail", userEmail);

                session.setMaxInactiveInterval(30 * 60);

                if (role.equals("admin")) {

                    session.setAttribute("adminId", accountId);
                    session.setAttribute("adminName", fullName);
                    session.setAttribute("adminEmail", userEmail);

                    // Compatibility with admin controllers that require the accountId session key.
                    session.setAttribute("accountId", accountId);

                    response.sendRedirect(
                        request.getContextPath() + "/admin/dashboard"
                    );

                } else {

                    session.setAttribute("accountId", accountId);

                    if (role.equals("student")) {

                        session.setAttribute("studentAccountId", accountId);
                        session.setAttribute("studentName", fullName);
                        session.setAttribute("studentEmail", userEmail);

                    } else {

                        session.setAttribute("graduateAccountId", accountId);
                        session.setAttribute("graduateName", fullName);
                        session.setAttribute("graduateEmail", userEmail);
                    }

                    response.sendRedirect(
                        request.getContextPath() + "/student/dashboard"
                    );
                }
            }

        } catch (SQLException e) {
            getServletContext().log("Login database error", e);

            showError(request, response,
                "Unable to log in. Please try again.");
        }
    }

    private void showError(
            HttpServletRequest request,
            HttpServletResponse response,
            String message)
            throws ServletException, IOException {

        request.setAttribute("errorMessage", message);

        request.getRequestDispatcher("/login.jsp")
               .forward(request, response);
    }
}