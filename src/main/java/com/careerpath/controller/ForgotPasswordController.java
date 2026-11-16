package com.careerpath.controller;

import com.careerpath.util.DBConnection;
import com.careerpath.util.PasswordResetMail;
import com.careerpath.util.PasswordResetUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@WebServlet("/forgot-password")
public class ForgotPasswordController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(
            HttpServletRequest req,
            HttpServletResponse resp)
            throws ServletException, IOException {

        req.getRequestDispatcher("/forgotPassword.jsp")
           .forward(req, resp);
    }

    @Override
    protected void doPost(
            HttpServletRequest req,
            HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String email = req.getParameter("email");

        if (email == null || email.isBlank()) {
            req.setAttribute(
                "formError",
                "Please enter your registered email address."
            );
            req.getRequestDispatcher("/forgotPassword.jsp")
               .forward(req, resp);
            return;
        }

        email = email.trim().toLowerCase();

        try (Connection con = DBConnection.getConnection()) {

            // 1. CHECK WHETHER THE EMAIL EXISTS
            boolean userExists = false;

            String checkSql =
                "SELECT USER_ID FROM USER_ACCOUNT "
                    + "WHERE LOWER(EMAIL) = ?";

            try (PreparedStatement ps = con.prepareStatement(checkSql)) {
                ps.setString(1, email);

                try (ResultSet rs = ps.executeQuery()) {
                    userExists = rs.next();
                }
            }

            // Keep the same outward response whether or not the email exists.
            // This avoids revealing which email addresses are registered.
            if (userExists) {

                // 2. GENERATE A RANDOM CODE AND HASH IT FOR DATABASE STORAGE
                String code = PasswordResetUtil.newCode();
                String codeHash = PasswordResetUtil.hash(code);

                // 3. SAVE THE HASH WITH A 15-MINUTE EXPIRY
                String updateSql =
                    "UPDATE USER_ACCOUNT "
                        + "SET RESET_CODE_HASH = ?, "
                        + "RESET_CODE_EXPIRY = DATE_ADD(NOW(), INTERVAL 15 MINUTE) "
                        + "WHERE LOWER(EMAIL) = ?";

                try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                    ps.setString(1, codeHash);
                    ps.setString(2, email);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                            "Unable to save the password reset code."
                        );
                    }
                }

                // 4. SEND THE EMAIL
                try {

                    PasswordResetMail.sendCode(email, code);

                } catch (Exception mailException) {

                    // Log the actual SMTP error in the Tomcat server log.
                    getServletContext().log(
                        "Failed to send password reset email to "
                            + email,
                        mailException
                    );

                    // Invalidate the code because the email was not sent.
                    try (PreparedStatement ps = con.prepareStatement(
                            "UPDATE USER_ACCOUNT "
                                + "SET RESET_CODE_HASH = NULL, "
                                + "RESET_CODE_EXPIRY = NULL "
                                + "WHERE LOWER(EMAIL) = ?")) {

                        ps.setString(1, email);
                        ps.executeUpdate();

                    } catch (SQLException cleanupException) {
                        mailException.addSuppressed(cleanupException);
                        getServletContext().log(
                            "Unable to clear unused password reset code",
                            cleanupException
                        );
                    }

                    req.setAttribute(
                        "formError",
                        "We couldn't send the verification email. "
                            + "Please check the SMTP settings and try again."
                    );

                    req.getRequestDispatcher("/forgotPassword.jsp")
                       .forward(req, resp);
                    return;
                }
            }

            // 5. KEEP THE EMAIL IN SESSION FOR RESET-PASSWORD VALIDATION
            req.getSession(true).setAttribute("resetEmail", email);

            // The reset page displays a generic confirmation message.
            resp.sendRedirect(
                req.getContextPath() + "/reset-password?sent=1"
            );

        } catch (SQLException e) {

            getServletContext().log(
                "Database error during forgot-password request",
                e
            );

            req.setAttribute(
                "formError",
                "We couldn't process your request right now. "
                    + "Please try again later."
            );

            req.getRequestDispatcher("/forgotPassword.jsp")
               .forward(req, resp);
        }
    }
}
