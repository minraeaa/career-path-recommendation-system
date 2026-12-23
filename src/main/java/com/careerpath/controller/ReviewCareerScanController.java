
package com.careerpath.controller;

import com.careerpath.dao.CareerScanReviewDAO;
import com.careerpath.dao.CareerScanReviewDAO.CareerScanRecord;
import com.careerpath.dao.CareerScanReviewDAO.ExtractedRequirementRecord;
import com.careerpath.dao.CareerScanReviewDAO.JobPostingRecord;
import com.careerpath.dao.CareerScanApprovalDAO;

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

@WebServlet("/admin/review-career-scan")
public class ReviewCareerScanController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final CareerScanReviewDAO scanDAO =
        new CareerScanReviewDAO();

    private final CareerScanApprovalDAO approvalDAO =
        new CareerScanApprovalDAO();

    // =====================================================
    // ADMIN SESSION VALIDATION
    // =====================================================

    private HttpSession requireAdmin(
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        HttpSession session = request.getSession(false);

        if (session == null
                || !(session.getAttribute("adminId") instanceof Number)
                || !"admin".equalsIgnoreCase(
                    String.valueOf(session.getAttribute("userRole")))) {

            response.sendRedirect(
                request.getContextPath() + "/login.jsp"
            );

            return null;
        }

        return session;
    }


    // =====================================================
    // GET: DISPLAY CAREER SCAN REVIEW PAGE
    // =====================================================

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setHeader(
            "Cache-Control",
            "no-store, no-cache, must-revalidate, max-age=0"
        );

        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        HttpSession session = requireAdmin(request, response);

        if (session == null) {
            return;
        }

        try {

            // Generate CSRF token.
            String csrfToken =
                (String) session.getAttribute("careerScanCsrfToken");

            if (csrfToken == null) {

                csrfToken = UUID.randomUUID().toString();

                session.setAttribute(
                    "careerScanCsrfToken",
                    csrfToken
                );
            }

            // Retrieve all career scans.
            List<CareerScanRecord> scans =
                scanDAO.getAllScans();

            request.setAttribute("scans", scans);
            request.setAttribute("csrfToken", csrfToken);
            request.setAttribute(
                "adminName",
                session.getAttribute("adminName")
            );

            // Determine selected scan.
            String scanValue = request.getParameter("scanId");

            if (scanValue != null && !scanValue.isBlank()) {

                long scanId;

                try {

                    scanId = Long.parseLong(scanValue);

                    if (scanId <= 0) {
                        throw new NumberFormatException();
                    }

                } catch (NumberFormatException ex) {

                    response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid scan ID."
                    );

                    return;
                }

                // Retrieve selected scan.
                CareerScanRecord selectedScan =
                    scanDAO.getScanById(scanId);

                if (selectedScan == null) {

                    response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Career scan not found."
                    );

                    return;
                }

                // Retrieve extracted requirements.
                List<ExtractedRequirementRecord> requirements =
                    scanDAO.getRequirementsByScanId(scanId);

                // Retrieve original job postings.
                List<JobPostingRecord> postings =
                    scanDAO.getJobPostingsByScanId(scanId);

                request.setAttribute("selectedScan", selectedScan);
                request.setAttribute("requirements", requirements);
                request.setAttribute("postings", postings);
            }

            request.getRequestDispatcher(
                "/admin/reviewCareerScan.jsp"
            ).forward(request, response);

        } catch (SQLException ex) {

            getServletContext().log(
                "Unable to load career scan review page.",
                ex
            );

            throw new ServletException(
                "Unable to load career scan review page.",
                ex
            );
        }
    }


        @Override
        protected void doPost(
                HttpServletRequest request,
                HttpServletResponse response)
                throws ServletException, IOException {

            HttpSession session = requireAdmin(request, response);

            if (session == null) {
                return;
            }

            // Validate CSRF token.
            String sessionToken =
                (String) session.getAttribute("careerScanCsrfToken");

            String requestToken =
                request.getParameter("csrfToken");

            if (sessionToken == null
                    || requestToken == null
                    || !java.security.MessageDigest.isEqual(
                        sessionToken.getBytes(
                            java.nio.charset.StandardCharsets.UTF_8
                        ),
                        requestToken.getBytes(
                            java.nio.charset.StandardCharsets.UTF_8
                        )
                    )) {

                response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Invalid security token."
                );

                return;
            }

            String action = request.getParameter("action");
            String extractedIdValue =
                request.getParameter("extractedId");

            String scanIdValue = request.getParameter("scanId");

            long extractedId = 0;
            long scanId;
            long adminId =
                ((Number) session.getAttribute("adminId")).longValue();

            try {
                scanId = Long.parseLong(scanIdValue);

                if (scanId <= 0) {
                    throw new NumberFormatException();
                }

                if (!"bulkApprove".equals(action)) {
                    extractedId = Long.parseLong(extractedIdValue);
                    if (extractedId <= 0) {
                        throw new NumberFormatException();
                    }
                }

            } catch (NumberFormatException | NullPointerException e) {

                response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid requirement or scan ID."
                );

                return;
            }

            try {

                // Bulk approval: process only selected requirements
                // belonging to the currently displayed scan.
                if ("bulkApprove".equals(action)) {

                    String[] selectedValues =
                        request.getParameterValues("selectedExtractedIds");

                    if (selectedValues == null || selectedValues.length == 0) {
                        session.setAttribute("careerScanMessage",
                            "Please select at least one eligible requirement.");
                        session.setAttribute("careerScanMessageType", "warning");
                    } else {
                        List<ExtractedRequirementRecord> scanRequirements =
                            scanDAO.getRequirementsByScanId(scanId);

                        java.util.Set<Long> allowedIds = new java.util.HashSet<>();
                        for (ExtractedRequirementRecord item : scanRequirements) {
                            String type = item.getRequirementType();
                            String name = item.getRequirementName();

                            boolean supported =
                                "TECHNICAL_SKILL".equals(type)
                                || "TOOL".equals(type)
                                || ("PERSONAL_SKILL".equals(type)
                                    && ("Problem Solving".equalsIgnoreCase(name)
                                        || "Interpersonal Communication".equalsIgnoreCase(name)
                                        || "Teamwork".equalsIgnoreCase(name)));

                            if (supported
                                    && "PENDING".equalsIgnoreCase(item.getApprovalStatus())) {
                                allowedIds.add(item.getExtractedId());
                            }
                        }

                        int approved = 0;
                        int failed = 0;

                        for (String value : selectedValues) {
                            try {
                                long id = Long.parseLong(value);
                                if (id <= 0 || !allowedIds.contains(id)) {
                                    failed++;
                                    continue;
                                }

                                approvalDAO.approveRequirement(id, adminId);
                                approved++;

                            } catch (NumberFormatException ex) {
                                failed++;
                            } catch (SQLException ex) {
                                failed++;
                                getServletContext().log(
                                    "Bulk approval failed for extracted requirement " + value,
                                    ex
                                );
                            }
                        }

                        session.setAttribute(
                            "careerScanMessage",
                            approved + " requirement(s) approved."
                            + (failed > 0 ? " " + failed + " requirement(s) could not be approved." : "")
                        );
                        session.setAttribute(
                            "careerScanMessageType",
                            failed > 0 ? "warning" : "success"
                        );
                    }

                } else if ("approve".equals(action)) {

                    approvalDAO.approveRequirement(
                        extractedId,
                        adminId
                    );

                    session.setAttribute(
                        "careerScanMessage",
                        "Requirement approved successfully."
                    );

                    session.setAttribute(
                        "careerScanMessageType",
                        "success"
                    );

                } else if ("reject".equals(action)) {

    boolean success = approvalDAO.rejectRequirement(
        extractedId,
        adminId
    );

    if (success) {

        session.setAttribute(
            "careerScanMessage",
            "Requirement rejected successfully."
        );

        session.setAttribute(
            "careerScanMessageType",
            "success"
        );

    } else {

        session.setAttribute(
            "careerScanMessage",
            "Requirement could not be rejected. It may already have been reviewed."
        );

        session.setAttribute(
            "careerScanMessageType",
            "error"
        );
    }

} else {

                    response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid action."
                    );

                    return;
                }

            } catch (java.sql.SQLException e) {

                getServletContext().log(
                    "Career scan review action failed.",
                    e
                );

                session.setAttribute(
                    "careerScanMessage",
                    e.getMessage()
                );

                session.setAttribute(
                    "careerScanMessageType",
                    "error"
                );
            }

            response.sendRedirect(
                request.getContextPath()
                + "/admin/review-career-scan?scanId="
                + scanId
            );
        }

}
