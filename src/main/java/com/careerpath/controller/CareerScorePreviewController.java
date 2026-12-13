package com.careerpath.controller;

import com.careerpath.service.CareerRuleScoringService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

/** Read-only student prototype: does NOT persist results as ranked recommendations. */
@WebServlet("/student/software-developer-preview")
public class CareerScorePreviewController extends HttpServlet {
    private final CareerRuleScoringService scorer = new CareerRuleScoringService();

    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute("accountId") instanceof Number)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }
        String userRole = (String) session.getAttribute("userRole");

if (!"student".equalsIgnoreCase(userRole)
        && !"graduate".equalsIgnoreCase(userRole)) {
    response.sendError(HttpServletResponse.SC_FORBIDDEN);
    return;
}
        long accountId = ((Number) session.getAttribute("accountId")).longValue();
        try {
            request.setAttribute("scoreReport", scorer.scoreSoftwareDeveloper(accountId));
        } catch (SQLException ex) {
            throw new ServletException("Database problem calculating Software Developer prototype score.", ex);
        } catch (IllegalStateException | IllegalArgumentException ex) {
            request.setAttribute("scoringError", ex.getMessage());
        }
        request.getRequestDispatcher("/student/careerScorePreview.jsp")
               .forward(request, response);
    }
}
