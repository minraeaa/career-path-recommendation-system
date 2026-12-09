package com.careerpath.controller;

import com.careerpath.dao.AdminDAO;
import com.careerpath.model.Admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/admin/profile")
public class AdminProfileController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final AdminDAO adminDAO = new AdminDAO();

    private Integer getAdminId(HttpServletRequest request,
                               HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        if (session == null
                || !"admin".equalsIgnoreCase(
                        String.valueOf(session.getAttribute("userRole")))) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return null;
        }

        Object value = session.getAttribute("adminId");
        if (!(value instanceof Number)) {
            session.invalidate();
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return null;
        }

        return ((Number) value).intValue();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        Integer adminId = getAdminId(request, response);
        if (adminId == null) return;

        try {
            Admin admin = adminDAO.getAdminById(adminId);

            if (admin == null) {
                request.getSession(false).invalidate();
                response.sendRedirect(request.getContextPath() + "/login.jsp");
                return;
            }

            request.setAttribute("admin", admin);
            request.getRequestDispatcher("/admin/adminProfile.jsp")
                   .forward(request, response);

        } catch (SQLException e) {
            getServletContext().log("Unable to load admin profile", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to load the admin profile.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        Integer adminId = getAdminId(request, response);
        if (adminId == null) return;

        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");

        fullName = fullName == null ? "" : fullName.trim();
        email = email == null ? "" : email.trim();

        if (fullName.isBlank() || email.isBlank()) {
            response.sendRedirect(request.getContextPath()
                    + "/admin/profile?error=required");
            return;
        }

        if (fullName.length() > 150 || email.length() > 255
                || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            response.sendRedirect(request.getContextPath()
                    + "/admin/profile?error=invalid");
            return;
        }

        try {
            if (adminDAO.emailExistsForAnotherAdmin(email, adminId)) {
                response.sendRedirect(request.getContextPath()
                        + "/admin/profile?error=email");
                return;
            }

            boolean updated = adminDAO.updateAdminProfile(
                    adminId, fullName, email);

            if (!updated) {
                response.sendRedirect(request.getContextPath()
                        + "/admin/profile?error=failed");
                return;
            }

            // Keep the current login session in sync with the updated profile.
            HttpSession session = request.getSession(false);
            session.setAttribute("adminName", fullName);
            session.setAttribute("adminEmail", email);
            session.setAttribute("userName", fullName);
            session.setAttribute("fullName", fullName);
            session.setAttribute("userEmail", email);

            response.sendRedirect(request.getContextPath()
                    + "/admin/profile?success=updated");

        } catch (SQLException e) {
            getServletContext().log("Unable to update admin profile", e);
            response.sendRedirect(request.getContextPath()
                    + "/admin/profile?error=database");
        }
    }
}
