package com.careerpath.controller;

import com.careerpath.dao.CareerReportDAO;
import com.careerpath.model.CareerReport;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/student/career-reports")
public class StudentCareerReportsController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final CareerReportDAO reportDAO = new CareerReportDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute("accountId") instanceof Number)
                || !isStudentRole(session.getAttribute("userRole"))) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        long userId = ((Number) session.getAttribute("accountId")).longValue();
        List<CareerReport> reports = reportDAO.getReportsByStudent(userId);
        request.setAttribute("reports", reports);
        request.getRequestDispatcher("/student/careerReports.jsp").forward(request, response);
    }

    private boolean isStudentRole(Object role) {
        String value = String.valueOf(role);
        return "student".equalsIgnoreCase(value) || "graduate".equalsIgnoreCase(value);
    }
}
