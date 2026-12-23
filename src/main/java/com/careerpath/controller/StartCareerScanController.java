
package com.careerpath.controller;

import com.careerpath.dao.CareerDAO;
import com.careerpath.dao.CareerScanDAO;
import com.careerpath.model.Career;
import com.careerpath.scraper.JobPosting;
import com.careerpath.scraper.RequirementFrequency;
import com.careerpath.scraper.RequirementFrequencyAnalyzer;
import com.careerpath.scraper.SampleJobPostingProvider;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

@WebServlet("/admin/start-career-scan")
public class StartCareerScanController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final CareerDAO careerDAO = new CareerDAO();
    private final CareerScanDAO scanDAO = new CareerScanDAO();

    private final SampleJobPostingProvider postingProvider =
            new SampleJobPostingProvider();

    private final RequirementFrequencyAnalyzer frequencyAnalyzer =
            new RequirementFrequencyAnalyzer();

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // Validate Admin session.
        if (session == null
                || !(session.getAttribute("adminId") instanceof Number)
                || !"admin".equalsIgnoreCase(
                    String.valueOf(session.getAttribute("userRole")))) {

            response.sendRedirect(
                request.getContextPath() + "/login.jsp"
            );
            return;
        }

        // Validate CSRF token.
        String expectedToken =
                (String) session.getAttribute(
                    "careerRequirementCsrfToken");

        String submittedToken =
                request.getParameter("csrfToken");

        if (expectedToken == null
                || submittedToken == null
                || !expectedToken.equals(submittedToken)) {

            response.sendError(
                HttpServletResponse.SC_FORBIDDEN,
                "Invalid security token."
            );
            return;
        }

        // Validate selected career.
int careerId;

try {
    careerId = Integer.parseInt(
            request.getParameter("careerId"));

    if (careerId <= 0) {
        throw new NumberFormatException();
    }

    if (!careerDAO.exists(careerId)) {
        response.sendError(
            HttpServletResponse.SC_BAD_REQUEST,
            "Selected career does not exist."
        );
        return;
    }

} catch (NumberFormatException e) {

    response.sendError(
        HttpServletResponse.SC_BAD_REQUEST,
        "Invalid career selected."
    );
    return;

} catch (SQLException e) {

    getServletContext().log(
        "Unable to validate selected career.",
        e
    );

    throw new ServletException(
        "Unable to validate selected career.",
        e
    );
}

        try {

            // Current sample dataset is specifically for Data Analyst.
            List<Career> careers = careerDAO.getAllCareers();

            String careerName = null;

            for (Career career : careers) {
                if (career.getCareerId() == careerId) {
                    careerName = career.getCareerName();
                    break;
                }
            }

            if (!"Data Analyst".equalsIgnoreCase(careerName)) {
                session.setAttribute(
                    "careerScanMessage",
                    "Sample scanning is currently available for Data Analyst only."
                );

                session.setAttribute(
                    "careerScanMessageType",
                    "warning"
                );

                response.sendRedirect(
                    request.getContextPath()
                    + "/admin/career-requirements?careerId="
                    + careerId
                );
                return;
            }

            // 1. Collect sample job postings.
            List<JobPosting> postings =
                    postingProvider.getSampleJobPostings();

            if (postings == null || postings.isEmpty()) {
                throw new ServletException(
                    "No job postings were collected."
                );
            }

            // 2. Extract and calculate requirement frequencies.
            List<RequirementFrequency> requirements =
                    frequencyAnalyzer.analyze(postings);

            // 3. Save scan, postings and extracted requirements.
            long adminId =
                    ((Number) session.getAttribute("adminId")).longValue();

            long scanId = scanDAO.saveScan(
                    careerId,
                    adminId,
                    postings,
                    requirements
            );

            // 4. Show success message.
            session.setAttribute(
                "careerScanMessage",
                "Career scan completed. "
                + postings.size()
                + " sample job postings were processed and "
                + requirements.size()
                + " requirements were extracted."
            );

            session.setAttribute(
                "careerScanMessageType",
                "success"
            );

            // 5. Redirect Admin to review extracted requirements.
            response.sendRedirect(
                request.getContextPath()
                + "/admin/review-career-scan?scanId="
                + scanId
            );

        } catch (SQLException e) {

    e.printStackTrace();

    getServletContext().log(
        "Unable to save career scan. SQL Error: "
        + e.getMessage(),
        e
    );

    session.setAttribute(
        "careerScanMessage",
        "Unable to save career scan: " + e.getMessage()
    );

    session.setAttribute(
        "careerScanMessageType",
        "error"
    );

    response.sendRedirect(
        request.getContextPath()
        + "/admin/career-requirements?careerId="
        + careerId
    );
}

    }
}
