
package com.careerpath.controller;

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

        int accountId =
                ((Number) session.getAttribute("accountId")).intValue();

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
            Long careerId =
                    resolveCareerId(request, session, accountId);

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

            request.setAttribute("targetCareerName", careerName);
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
                        personal.add(item);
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
     * The careerId parameter is only for the current analysis.
     * It does not update STUDENT.TARGET_CAREER_ID.
     */
    private Long resolveCareerId(
            HttpServletRequest request,
            HttpSession session,
            int accountId) throws SQLException {

        String requested = request.getParameter("careerId");

        if (requested != null && !requested.isBlank()) {

            try {

                long id = Long.parseLong(requested.trim());

                if (id <= 0 || loadCareerName(id) == null) {

                    request.setAttribute(
                            "analysisMessage",
                            "The selected career is unavailable. Please choose another career."
                    );

                    request.setAttribute(
                            "careerSelectionError",
                            Boolean.TRUE
                    );

                    return null;
                }

                return id;

            } catch (NumberFormatException ex) {

                request.setAttribute(
                        "analysisMessage",
                        "The selected career is invalid. Please choose a career from the list."
                );

                request.setAttribute(
                        "careerSelectionError",
                        Boolean.TRUE
                );

                return null;
            }
        }

        return readTargetCareerId(session, accountId);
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

    private Long readTargetCareerId(
            HttpSession session,
            int accountId) throws SQLException {

        // First use the student's saved target career.
        String sql =
                "SELECT TARGET_CAREER_ID " +
                "FROM STUDENT " +
                "WHERE USER_ID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, accountId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    long id = rs.getLong("TARGET_CAREER_ID");

                    if (!rs.wasNull() && id > 0) {
                        return id;
                    }
                }
            }
        }

        // Fall back to the existing session selection.
        Object selected =
                session.getAttribute("selectedCareerId");

        if (selected instanceof Number) {

            long id = ((Number) selected).longValue();

            if (id > 0) {
                return id;
            }
        }

        return null;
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
