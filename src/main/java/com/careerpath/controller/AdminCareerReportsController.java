package com.careerpath.controller;

import com.careerpath.dao.CareerReportDAO;
import com.careerpath.model.CareerReport;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/admin/career-reports")
public class AdminCareerReportsController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final CareerReportDAO reportDAO = new CareerReportDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute("adminId") instanceof Number)
                || !"admin".equalsIgnoreCase(String.valueOf(session.getAttribute("userRole")))) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        List<CareerReport> reports = reportDAO.getAllReports();
        request.setAttribute("reports", reports);
        request.getRequestDispatcher("/admin/careerReports.jsp").forward(request, response);
    }
}
