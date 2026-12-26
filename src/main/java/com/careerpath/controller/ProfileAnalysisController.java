
package com.careerpath.controller;

import com.careerpath.dao.ProfileAnalysisDAO;
import com.careerpath.service.CareerRuleScoringService;
import com.careerpath.service.CareerRuleScoringService.RuleOutcome;
import com.careerpath.service.CareerRuleScoringService.ScoreReport;
import com.careerpath.util.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

@WebServlet("/student/profile-analysis")
public class ProfileAnalysisController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final CareerRuleScoringService scoringService =
            new CareerRuleScoringService();

    private final ProfileAnalysisDAO profileAnalysisDAO =
            new ProfileAnalysisDAO();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setHeader("Cache-Control", "no-store");

        HttpSession session = request.getSession(false);

        if (session == null ||
                !(session.getAttribute("accountId") instanceof Number)) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp");
            return;
        }

        Object role = session.getAttribute("userRole");

        if (role != null &&
                "admin".equalsIgnoreCase(String.valueOf(role))) {

            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        long accountId =
                ((Number) session.getAttribute("accountId")).longValue();

        if (accountId <= 0) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        try {

            // Load all available careers for the selector.
            List<Map<String, Object>> careerOptions =
                    loadCareerOptions();

            request.setAttribute("careerOptions", careerOptions);

            // Resolve the selected career without changing saved preference.
            Long careerId = resolveCareerId(request);

            if (request.getAttribute("careerSelectionError") != null) {

                request.setAttribute("selectedCareerId", null);
                showPage(request, response);
                return;
            }

            if (careerId == null) {

                request.setAttribute(
                        "analysisMessage",
                        "Please select a career from the career selector to view your profile analysis."
                );

                showPage(request, response);
                return;
            }

            String careerName = loadCareerName(careerId);

            if (careerName == null) {

                request.setAttribute(
                        "analysisMessage",
                        "The selected career is no longer available. Please choose another career."
                );

                showPage(request, response);
                return;
            }

            request.setAttribute("selectedCareerName", careerName);
            request.setAttribute("selectedCareerId", careerId);

            // Evaluate the student's profile against the selected career.
            ScoreReport report;

            try {

                report = scoringService.scoreCareer(
                        accountId,
                        careerId
                );

            } catch (IllegalStateException |
                     IllegalArgumentException ex) {

                getServletContext().log(
                        "Profile analysis is not available for "
                                + careerName,
                        ex
                );

                request.setAttribute(
                        "analysisMessage",
                        "Profile analysis for this career is not available yet because its scoring rules are still being prepared."
                );

                showPage(request, response);
                return;
            }

            request.setAttribute("analysisReport", report);

            if (!report.isComplete()) {
                showPage(request, response);
                return;
            }

            // Persist the completed analysis for the profile analysis report.
            long analysisId = profileAnalysisDAO.saveOrUpdate(accountId, report);
            request.setAttribute("profileAnalysisId", analysisId);

            List<RuleOutcome> strengths = new ArrayList<>();
            List<RuleOutcome> notListed = new ArrayList<>();
            List<RuleOutcome> personal = new ArrayList<>();

            RuleOutcome academic = null;

            for (RuleOutcome item : report.getRuleOutcomes()) {

                switch (item.getRequirementType()) {

                    case "TECHNICAL_SKILL":
                    case "TOOL":

                        if ("REPORTED".equals(item.getStatus())) {
                            strengths.add(item);

                        } else if ("NOT_LISTED".equals(item.getStatus())) {
                            notListed.add(item);
                        }

                        break;

                    case "PERSONAL_SKILL":
                        // Personal skills come from the latest completed LSAS assessment.
                        // Include career-related assessed personal skills in Strengths,
                        // while retaining their dedicated score section below.
                        personal.add(item);
                        strengths.add(item);
                        break;

                    case "ACADEMIC":
                        academic = item;
                        break;

                    default:
                        break;
                }
            }

            // Sort strengths alphabetically.
            strengths.sort(
                    Comparator.comparing(
                            RuleOutcome::getRequirementName
                    )
            );

            // Sort development areas by contribution.
            Comparator<RuleOutcome> priority =
                    Comparator.comparingDouble(
                            RuleOutcome::getContributionPercent
                    ).reversed().thenComparing(
                            RuleOutcome::getRequirementName
                    );

            notListed.sort(priority);

            personal.sort(
                    Comparator.comparing(
                            RuleOutcome::getRequirementName
                    )
            );

            request.setAttribute("strengths", strengths);
            request.setAttribute("notListed", notListed);
            request.setAttribute("personalSkills", personal);
            request.setAttribute("academicOutcome", academic);

            showPage(request, response);

        } catch (SQLException ex) {

            getServletContext().log(
                    "Unable to build profile analysis",
                    ex
            );

            throw new ServletException(
                    "Unable to load profile analysis",
                    ex
            );
        }
    }

    /**
     * Only an explicitly selected career is analysed.
     * No saved career preference or session selection is loaded.
     */
    private Long resolveCareerId(
            HttpServletRequest request) throws SQLException {

        String requestedId = request.getParameter("careerId");
        String requestedName = request.getParameter("careerName");

        // First page visit: wait for the user to choose a career.
        if ((requestedId == null || requestedId.isBlank())
                && (requestedName == null || requestedName.isBlank())) {
            return null;
        }

        // Searchable career selector submits the exact career name.
        if (requestedName != null && !requestedName.isBlank()) {
            Long matchedId = findCareerIdByName(requestedName.trim());

            if (matchedId != null) {
                return matchedId;
            }

            request.setAttribute(
                    "analysisMessage",
                    "Please select a career from the suggestions."
            );
            request.setAttribute("careerSelectionError", Boolean.TRUE);
            return null;
        }

        try {
            long id = Long.parseLong(requestedId.trim());

            if (id > 0 && loadCareerName(id) != null) {
                return id;
            }

            request.setAttribute(
                    "analysisMessage",
                    "The selected career is unavailable. Please choose another career."
            );

        } catch (NumberFormatException ex) {
            request.setAttribute(
                    "analysisMessage",
                    "The selected career is invalid. Please choose a career from the list."
            );
        }

        request.setAttribute("careerSelectionError", Boolean.TRUE);
        return null;
    }

    private Long findCareerIdByName(String careerName)
            throws SQLException {

        String sql =
                "SELECT CAREER_ID " +
                "FROM CAREER " +
                "WHERE LOWER(TRIM(CAREER_NAME)) = LOWER(TRIM(?)) " +
                "ORDER BY CAREER_ID DESC " +
                "LIMIT 1";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, careerName);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong("CAREER_ID") : null;
            }
        }
    }

    private List<Map<String, Object>> loadCareerOptions()
            throws SQLException {

        List<Map<String, Object>> careers = new ArrayList<>();

        String sql =
                "SELECT CAREER_ID, CAREER_NAME " +
                "FROM CAREER " +
                "ORDER BY CAREER_NAME";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Map<String, Object> career =
                        new LinkedHashMap<>();

                career.put("id", rs.getLong("CAREER_ID"));
                career.put("name", rs.getString("CAREER_NAME"));

                careers.add(career);
            }
        }

        return careers;
    }

    private String loadCareerName(long careerId)
            throws SQLException {

        String sql =
                "SELECT CAREER_NAME " +
                "FROM CAREER " +
                "WHERE CAREER_ID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, careerId);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next()
                        ? rs.getString("CAREER_NAME")
                        : null;
            }
        }
    }

    private void showPage(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher(
                "/student/profileAnalysis.jsp"
        ).forward(request, response);
    }
}
