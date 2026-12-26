package com.careerpath.controller;

import com.careerpath.scraper.CareerDiscoveryBundle;
import com.careerpath.scraper.CareerDiscoveryCache;
import com.careerpath.scraper.CompleteCareerDiscoveryService;
import com.careerpath.scraper.JobPosting;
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

@WebServlet("/admin/start-career-discovery")
public class StartCareerDiscoveryController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final SampleJobPostingProvider postingProvider =
            new SampleJobPostingProvider();

    private final CompleteCareerDiscoveryService discoveryService =
            new CompleteCareerDiscoveryService();

    private final CareerDiscoveryCache discoveryCache =
            CareerDiscoveryCache.getInstance();

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (!isAdmin(session)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String expectedToken =
                (String) session.getAttribute("careerDiscoveryCsrfToken");
        String submittedToken = request.getParameter("csrfToken");

        if (expectedToken == null || submittedToken == null
                || !constantTimeEquals(expectedToken, submittedToken)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Invalid security token.");
            return;
        }

        long adminId =
                ((Number) session.getAttribute("adminId")).longValue();

        try {
            List<JobPosting> postings =
                    postingProvider.getSampleJobPostings();

            if (postings == null || postings.isEmpty()) {
                session.setAttribute("careerDiscoveryMessage",
                        "No job postings were available for discovery.");
                response.sendRedirect(request.getContextPath()
                        + "/admin/career-discovery");
                return;
            }

            CareerDiscoveryBundle bundle =
                    discoveryService.discover(postings);

            String discoveryId = discoveryCache.store(adminId, bundle);

            response.sendRedirect(request.getContextPath()
                    + "/admin/career-discovery?discoveryId="
                    + java.net.URLEncoder.encode(
                            discoveryId,
                            java.nio.charset.StandardCharsets.UTF_8));

        } catch (SQLException | IllegalArgumentException ex) {
            getServletContext().log("Career discovery failed.", ex);
            session.setAttribute("careerDiscoveryMessage",
                    "Career discovery could not be completed. Please try again.");
            response.sendRedirect(request.getContextPath()
                    + "/admin/career-discovery");
        }
    }

    private boolean isAdmin(HttpSession session) {
        return session != null
                && session.getAttribute("adminId") instanceof Number
                && "admin".equalsIgnoreCase(
                        String.valueOf(session.getAttribute("userRole")));
    }

    private boolean constantTimeEquals(String first, String second) {
        return java.security.MessageDigest.isEqual(
                first.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                second.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
}
