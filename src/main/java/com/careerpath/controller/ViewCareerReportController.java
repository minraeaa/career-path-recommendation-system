package com.careerpath.controller;

import com.careerpath.dao.CareerReportDAO;
import com.careerpath.model.CareerReport;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet(urlPatterns = {
    "/student/view-career-report",
    "/admin/view-career-report"
})
public class ViewCareerReportController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final CareerReportDAO reportDAO = new CareerReportDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String role = String.valueOf(session.getAttribute("userRole"));
        boolean admin = "admin".equalsIgnoreCase(role)
                && session.getAttribute("adminId") instanceof Number;
        boolean student = ("student".equalsIgnoreCase(role) || "graduate".equalsIgnoreCase(role))
                && session.getAttribute("accountId") instanceof Number;

        if (!admin && !student) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        long reportId;
        try {
            reportId = Long.parseLong(request.getParameter("reportId"));
            if (reportId <= 0) throw new NumberFormatException();
        } catch (Exception ex) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid report ID.");
            return;
        }

        CareerReport report = reportDAO.getReportById(reportId);
        if (report == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Report not found.");
            return;
        }

        // A student/graduate can view only their own report. Admin can view all.
        if (student && report.getUserId() != ((Number) session.getAttribute("accountId")).longValue()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        request.setAttribute("report", report);
        request.setAttribute("isAdminViewer", admin);
        request.getRequestDispatcher("/student/viewCareerReport.jsp").forward(request, response);
    }
}
