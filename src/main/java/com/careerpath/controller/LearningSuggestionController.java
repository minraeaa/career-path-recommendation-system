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

/** Dynamic, read-only learning suggestions for the logged-in student's target career. */
@WebServlet("/student/learning-suggestion")
public class LearningSuggestionController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final CareerRuleScoringService scoringService = new CareerRuleScoringService();
    private final LearningSuggestionService suggestionService = new LearningSuggestionService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute("userId") instanceof Number)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }
        if ("admin".equalsIgnoreCase(String.valueOf(session.getAttribute("userRole")))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        int userId = ((Number) session.getAttribute("userId")).intValue();
        if (userId <= 0) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        try {
            Long careerId = getTargetCareerId(session, userId);
            if (careerId == null) {
                request.setAttribute("learningMessage",
                        "Please select a target career before viewing learning suggestions.");
                showPage(request, response);
                return;
            }
            String careerName = loadCareerName(careerId);
            if (careerName == null) {
                request.setAttribute("learningMessage",
                        "Your selected target career is unavailable. Please choose another career.");
                showPage(request, response);
                return;
            }
            request.setAttribute("targetCareerName", careerName);

            ScoreReport report;
            try {
                report = scoringService.scoreCareer(userId, careerId);
            } catch (IllegalStateException | IllegalArgumentException ex) {
                // Some of the 15 careers are still awaiting scored requirements.
                getServletContext().log("Learning suggestions not yet available for " + careerName, ex);
                request.setAttribute("learningMessage",
                        "Learning suggestions for this career are not available yet. Its scoring rules have not been finalized.");
                showPage(request, response);
                return;
            }

            request.setAttribute("learningScoreReport", report);
            if (report.isComplete()) {
                request.setAttribute("learningPlan", suggestionService.build(report));
            }
            showPage(request, response);
        } catch (SQLException ex) {
            getServletContext().log("Unable to load learning suggestions", ex);
            throw new ServletException("Unable to load learning suggestions", ex);
        }
    }

    private Long getTargetCareerId(HttpSession session, int userId) throws SQLException {
        // Match the behavior of ProfileAnalysisController (session selection first).
        Object selected = session.getAttribute("selectedCareerId");
        if (selected instanceof Number) {
            long id = ((Number) selected).longValue();
            if (id > 0) return id;
        }
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT TARGET_CAREER_ID FROM USER_ACCOUNT WHERE USER_ID=?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    long id = rs.getLong(1);
                    if (!rs.wasNull() && id > 0) return id;
                }
            }
        }
        return null;
    }

    private String loadCareerName(long careerId) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT CAREER_NAME FROM CAREER WHERE CAREER_ID=?")) {
            ps.setLong(1, careerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    private void showPage(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/student/learningSuggestion.jsp")
                .forward(request, response);
    }
}
