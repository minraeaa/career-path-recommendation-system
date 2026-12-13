package com.careerpath.controller;

import com.careerpath.dao.CareerReportDAO;
import com.careerpath.model.CareerReport;
import com.careerpath.util.CareerReportStorage;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

@WebServlet("/career-reports/download")
public class CareerReportDownloadController extends HttpServlet {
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

        boolean admin = "admin".equalsIgnoreCase(String.valueOf(session.getAttribute("userRole")))
                && session.getAttribute("adminId") instanceof Number;
        boolean student = ("student".equalsIgnoreCase(String.valueOf(session.getAttribute("userRole")))
                || "graduate".equalsIgnoreCase(String.valueOf(session.getAttribute("userRole"))))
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

        // Students and graduates may download only their own reports.
        if (student && report.getUserId() != ((Number) session.getAttribute("accountId")).longValue()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        try {
            Path file = CareerReportStorage.resolveExistingReport(report.getFilePath());
            String downloadName = safeDownloadName(report.getOriginalFileName());
            response.setContentType("application/pdf");
            response.setHeader("X-Content-Type-Options", "nosniff");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + downloadName + "\"");
            response.setContentLengthLong(Files.size(file));

            try (InputStream in = Files.newInputStream(file);
                 var out = response.getOutputStream()) {
                in.transferTo(out);
            }
        } catch (Exception ex) {
            getServletContext().log("Unable to download career report " + reportId, ex);
            if (!response.isCommitted()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "The PDF file is unavailable.");
            }
        }
    }

    private String safeDownloadName(String name) {
        String value = (name == null || name.isBlank()) ? "Career_Report.pdf" : name;
        value = value.replaceAll("[\\\\/\\r\\n\\\"]", "_");
        return value.toLowerCase().endsWith(".pdf") ? value : value + ".pdf";
    }
}
