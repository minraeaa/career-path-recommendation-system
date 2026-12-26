package com.careerpath.controller;

import com.careerpath.dao.CareerDiscoveryApprovalDAO;
import com.careerpath.scraper.CareerDiscoveryBundle;
import com.careerpath.scraper.CareerDiscoveryCache;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

@WebServlet("/admin/finalize-career-discovery")
public class FinalizeCareerDiscoveryController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final CareerDiscoveryCache cache = CareerDiscoveryCache.getInstance();
    private final CareerDiscoveryApprovalDAO approvalDAO = new CareerDiscoveryApprovalDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute("adminId") instanceof Number)
                || !"admin".equalsIgnoreCase(String.valueOf(session.getAttribute("userRole")))) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String expected = (String) session.getAttribute("careerDiscoveryCsrfToken");
        String submitted = request.getParameter("csrfToken");
        if (expected == null || submitted == null
                || !java.security.MessageDigest.isEqual(
                    expected.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                    submitted.getBytes(java.nio.charset.StandardCharsets.UTF_8))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid security token.");
            return;
        }

        String id = request.getParameter("discoveryId");
        long adminId = ((Number) session.getAttribute("adminId")).longValue();
        Optional<CareerDiscoveryBundle> bundle = cache.get(id, adminId);
        if (bundle.isEmpty()) {
            session.setAttribute("careerDiscoveryMessage", "Discovery result expired or unavailable. Run discovery again.");
            response.sendRedirect(request.getContextPath() + "/admin/career-discovery");
            return;
        }

        try {
            int changed = approvalDAO.applyApprovedDecisions(
                    bundle.get(), cache.getDecisions(id, adminId));
            cache.remove(id, adminId);
            session.setAttribute("careerDiscoveryMessage",
                    "Approved changes were saved successfully. Database records affected: " + changed + ".");
            response.sendRedirect(request.getContextPath() + "/admin/career-requirements");
        } catch (SQLException ex) {
            getServletContext().log("Unable to apply approved career discovery decisions.", ex);
            session.setAttribute("careerDiscoveryMessage",
                    "No changes were saved because approval failed. " + ex.getMessage());
            response.sendRedirect(request.getContextPath()
                    + "/admin/career-discovery-review?discoveryId="
                    + java.net.URLEncoder.encode(id, java.nio.charset.StandardCharsets.UTF_8));
        }
    }
}
