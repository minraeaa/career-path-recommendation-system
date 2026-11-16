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

/** Read-only, prototype profile analysis for the student's chosen target career. */
@WebServlet("/student/profile-analysis")
public class ProfileAnalysisController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final CareerRuleScoringService scoringService = new CareerRuleScoringService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store");
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute("userId") instanceof Number)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        Object role = session.getAttribute("userRole");
        if (role != null && "admin".equalsIgnoreCase(String.valueOf(role))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        int userId = ((Number) session.getAttribute("userId")).intValue();
        if (userId <= 0) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        try {
            Long careerId = readTargetCareerId(session, userId);
            if (careerId == null) {
                request.setAttribute("analysisMessage",
                        "Select a target career on the Career Recommendations page to view your profile analysis.");
                showPage(request, response);
                return;
            }

            String careerName = loadCareerName(careerId);
            if (careerName == null) {
                request.setAttribute("analysisMessage",
                        "Your selected career is no longer available. Please choose another career.");
                showPage(request, response);
                return;
            }
            request.setAttribute("targetCareerName", careerName);

            ScoreReport report;
            try {
                report = scoringService.scoreCareer(userId, careerId);
            } catch (IllegalStateException | IllegalArgumentException ex) {
                // Other careers can be selected before their rules are prepared.
                getServletContext().log("Profile analysis not yet available for " + careerName, ex);
                request.setAttribute("analysisMessage",
                        "Profile analysis for this career is not available yet because its scoring rules are still being prepared.");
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
                        if ("REPORTED".equals(item.getStatus())) strengths.add(item);
                        else if ("NOT_LISTED".equals(item.getStatus())) notListed.add(item);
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

            // Stronger job-ad evidence first; never expose formula or individual weights.
            Comparator<RuleOutcome> priority = Comparator
                    .comparingDouble(RuleOutcome::getWeightPercent).reversed()
                    .thenComparing(RuleOutcome::getRequirementName);
            strengths.sort(Comparator.comparing(RuleOutcome::getRequirementName));
            notListed.sort(priority);
            personal.sort(Comparator.comparing(RuleOutcome::getRequirementName));

            request.setAttribute("strengths", strengths);
            request.setAttribute("notListed", notListed);
            request.setAttribute("personalSkills", personal);
            request.setAttribute("academicOutcome", academic);
            showPage(request, response);
        } catch (SQLException ex) {
            getServletContext().log("Unable to build profile analysis", ex);
            throw new ServletException("Unable to load profile analysis", ex);
        }
    }

    private Long readTargetCareerId(HttpSession session, int userId) throws SQLException {
        // Support the existing session-based Select Target Career flow first.
        Object selected = session.getAttribute("selectedCareerId");
        if (selected instanceof Number) {
            long id = ((Number) selected).longValue();
            if (id > 0) return id;
        }

        // Also support versions of the system that save the choice in MySQL.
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
        request.getRequestDispatcher("/student/profileAnalysis.jsp")
                .forward(request, response);
    }
}
