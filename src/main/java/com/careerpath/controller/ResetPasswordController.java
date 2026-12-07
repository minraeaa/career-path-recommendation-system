package com.careerpath.controller;

import com.careerpath.util.DBConnection;
import com.careerpath.util.PasswordResetUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@WebServlet("/reset-password")
public class ResetPasswordController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(
            HttpServletRequest req,
            HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setHeader("Cache-Control", "no-store");
        req.getRequestDispatcher("/resetPassword.jsp")
           .forward(req, resp);
    }

    @Override
    protected void doPost(
            HttpServletRequest req,
            HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        resp.setHeader("Cache-Control", "no-store");

        HttpSession session = req.getSession(false);

        String sessionEmail = session == null
                ? null
                : (String) session.getAttribute("resetEmail");

        String email = req.getParameter("email");

        if (email == null || email.isBlank()) {
            email = sessionEmail;
        }

        String code = req.getParameter("code");
        String password = req.getParameter("password");
        String confirm = req.getParameter("confirmPassword");

        if (email == null || email.isBlank()) {
            req.setAttribute(
                "formError",
                "Your reset session has expired. Please request a new code."
            );
            req.getRequestDispatcher("/forgotPassword.jsp")
               .forward(req, resp);
            return;
        }

        if (!PasswordResetUtil.validCode(code)) {
            req.setAttribute(
                "formError",
                "Please enter a valid 6-digit verification code."
            );
            req.getRequestDispatcher("/resetPassword.jsp")
               .forward(req, resp);
            return;
        }

        if (password == null
                || !password.equals(confirm)
                || password.length() < 8
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {

            req.setAttribute(
                "formError",
                "Passwords must match, contain at least 8 characters, "
                    + "and be no more than 72 UTF-8 bytes."
            );
            req.getRequestDispatcher("/resetPassword.jsp")
               .forward(req, resp);
            return;
        }

        String hashedPassword =
                BCrypt.hashpw(password, BCrypt.gensalt(12));

        boolean success = false;

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                long accountId = 0;

                String selectSql =
                    "SELECT USER_ID FROM STUDENT "
                        + "WHERE LOWER(EMAIL) = LOWER(?) "
                        + "AND RESET_CODE_HASH = ? "
                        + "AND RESET_CODE_EXPIRY > NOW() "
                        + "FOR UPDATE";

                try (PreparedStatement ps = con.prepareStatement(selectSql)) {
                    ps.setString(1, email.trim());
                    ps.setString(2, PasswordResetUtil.hash(code.trim()));

                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            accountId = rs.getLong("USER_ID");
                        }
                    }
                }

                if (accountId != 0) {
                    String updateSql =
                        "UPDATE STUDENT "
                            + "SET PASSWORD = ?, "
                            + "RESET_CODE_HASH = NULL, "
                            + "RESET_CODE_EXPIRY = NULL "
                            + "WHERE USER_ID = ?";

                    try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                        ps.setString(1, hashedPassword);
                        ps.setLong(2, accountId);
                        success = ps.executeUpdate() == 1;
                    }
                }

                con.commit();

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {

            getServletContext().log(
                "Database error while resetting password",
                e
            );

            throw new ServletException(
                "Unable to reset password. Please try again.",
                e
            );
        }

        if (success) {

            if (session != null) {
                session.removeAttribute("resetEmail");
            }

            // Your login.jsp is located in /student, not the webapp root.
            resp.sendRedirect(
                req.getContextPath() + "/login.jsp?reset=success"
            );

        } else {

            req.setAttribute(
                "formError",
                "The verification code is invalid or has expired. "
                    + "Please request a new code."
            );

            req.getRequestDispatcher("/resetPassword.jsp")
               .forward(req, resp);
        }
    }
}
