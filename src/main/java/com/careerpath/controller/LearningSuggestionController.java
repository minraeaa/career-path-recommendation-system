
package com.careerpath.controller;

import com.careerpath.service.CareerRuleScoringService;
import com.careerpath.service.CareerRuleScoringService.ScoreReport;
import com.careerpath.service.LearningSuggestionService;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/student/learning-suggestion")
public class LearningSuggestionController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final CareerRuleScoringService scoringService =
            new CareerRuleScoringService();

    private final LearningSuggestionService suggestionService =
            new LearningSuggestionService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setHeader(
                "Cache-Control",
                "no-store, no-cache, must-revalidate, max-age=0"
        );

        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        HttpSession session = request.getSession(false);

        if (session == null ||
                !(session.getAttribute("accountId") instanceof Number)) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );

            return;
        }

        if ("admin".equalsIgnoreCase(
                String.valueOf(session.getAttribute("userRole")))) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN
            );

            return;
        }

        int accountId =
                ((Number) session.getAttribute("accountId")).intValue();

        if (accountId <= 0) {

            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED
            );

            return;
        }

        try {

            // Load available careers for the dropdown.
            request.setAttribute(
                    "careerOptions",
                    loadCareerOptions()
            );

            // Resolve the selected career.
            // This does not change the saved target career.
            Long careerId = getSelectedCareerId(
                    request,
                    session,
                    accountId
            );

            if (request.getAttribute("careerSelectionError") != null) {
                showPage(request, response);
                return;
            }

            if (careerId == null) {

                request.setAttribute(
                        "learningMessage",
                        "Please select a career from the career selector to view learning suggestions."
                );

                showPage(request, response);
                return;
            }

            String careerName = loadCareerName(careerId);

            if (careerName == null) {

                request.setAttribute(
                        "learningMessage",
                        "The selected career is unavailable. Please choose another career."
                );

                showPage(request, response);
                return;
            }

            request.setAttribute("targetCareerName", careerName);
            request.setAttribute("selectedCareerId", careerId);

            // Score the profile against the selected career.
            ScoreReport report;

            try {

                report = scoringService.scoreCareer(
                        accountId,
                        careerId
                );

            } catch (IllegalStateException |
                     IllegalArgumentException ex) {

                getServletContext().log(
                        "Learning suggestions are not available for "
                                + careerName,
                        ex
                );

                request.setAttribute(
                        "learningMessage",
                        "Learning suggestions for this career are not available yet because its scoring rules are still being prepared."
                );

                showPage(request, response);
                return;
            }

            request.setAttribute("learningScoreReport", report);

            // Generate suggestions only when the profile evaluation is complete.
            if (report.isComplete()) {

                request.setAttribute(
                        "learningPlan",
                        suggestionService.build(report)
                );
            }

            showPage(request, response);

        } catch (SQLException ex) {

            getServletContext().log(
                    "Unable to load learning suggestions",
                    ex
            );

            throw new ServletException(
                    "Unable to load learning suggestions",
                    ex
            );
        }
    }

    /**
     * A careerId query parameter is temporary.
     * It does not update STUDENT.TARGET_CAREER_ID.
     */
    private Long getSelectedCareerId(
            HttpServletRequest request,
            HttpSession session,
            int accountId) throws SQLException {

        String requested = request.getParameter("careerId");

        if (requested != null && !requested.isBlank()) {

            try {

                long id = Long.parseLong(requested.trim());

                if (id > 0 && loadCareerName(id) != null) {
                    return id;
                }

            } catch (NumberFormatException ignored) {
                // Display the validation message below.
            }

            request.setAttribute(
                    "learningMessage",
                    "The selected career is invalid or unavailable. Please choose another career."
            );

            request.setAttribute(
                    "careerSelectionError",
                    Boolean.TRUE
            );

            return null;
        }

        // Use the student's saved target career by default.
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

        // Fall back to the session selection if available.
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
                "/student/learningSuggestion.jsp"
        ).forward(request, response);
    }
}
