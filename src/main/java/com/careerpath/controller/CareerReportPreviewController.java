package com.careerpath.controller;

import com.careerpath.dao.CareerReportDAO;
import com.careerpath.model.CareerReport;
import com.careerpath.util.CareerReportStorage;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

@WebServlet("/career-reports/preview")
public class CareerReportPreviewController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final CareerReportDAO reportDAO = new CareerReportDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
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

        if (student && report.getUserId() != ((Number) session.getAttribute("accountId")).longValue()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        try {
            Path file = CareerReportStorage.resolveExistingReport(report.getFilePath());
            response.setContentType("application/pdf");
            response.setHeader("X-Content-Type-Options", "nosniff");
            response.setHeader("Content-Disposition", "inline; filename=\"Career_Report.pdf\"");
            response.setContentLengthLong(Files.size(file));

            try (InputStream in = Files.newInputStream(file);
                 var out = response.getOutputStream()) {
                in.transferTo(out);
            }
        } catch (Exception ex) {
            getServletContext().log("Unable to preview career report " + reportId, ex);
            if (!response.isCommitted()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "The PDF file is unavailable.");
            }
        }
    }
}
