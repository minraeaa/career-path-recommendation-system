package com.careerpath.controller;

import com.careerpath.dao.AdminDashboardDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/admin/dashboard")
public class AdminDashboardController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final AdminDashboardDAO dashboardDAO = new AdminDashboardDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute("adminId") instanceof Number)
                || !"admin".equalsIgnoreCase(String.valueOf(session.getAttribute("userRole")))) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        Long careerId = null;
        String idValue = request.getParameter("careerId");
        if (idValue != null && !idValue.isBlank()) {
            try {
                long id = Long.parseLong(idValue);
                if (id > 0) careerId = id;
            } catch (NumberFormatException ignored) {
                // Invalid ID simply leaves the dashboard on its overview.
            }
        }

        try {
            request.setAttribute("dashboard", dashboardDAO.load(careerId));
            request.setAttribute("adminName", session.getAttribute("adminName"));
            request.getRequestDispatcher("/admin/dashboardAdmin.jsp")
                    .forward(request, response);
        } catch (SQLException ex) {
            getServletContext().log("Unable to load admin dashboard", ex);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to load admin dashboard. Check the server log.");
        }
    }
}
