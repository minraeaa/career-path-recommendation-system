package com.careerpath.controller;

import com.careerpath.scraper.CareerDiscoveryBundle;
import com.careerpath.scraper.CareerDiscoveryCache;
import com.careerpath.scraper.CareerRoleDiscoveryResult;
import com.careerpath.scraper.DiscoveredCareer;
import com.careerpath.scraper.DiscoveredRequirement;
import com.careerpath.dao.CareerDiscoveryApprovalDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Optional;

@WebServlet("/admin/review-career-discovery")
public class ReviewCareerDiscoveryController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final CareerDiscoveryCache cache = CareerDiscoveryCache.getInstance();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (!isAdmin(session)) {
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

        String discoveryId = request.getParameter("discoveryId");
        String target = request.getParameter("target");
        String decision = request.getParameter("decision");
        long adminId = ((Number) session.getAttribute("adminId")).longValue();

        Optional<CareerDiscoveryBundle> optional = cache.get(discoveryId, adminId);
        if (optional.isEmpty()) {
            session.setAttribute("careerDiscoveryMessage",
                    "This discovery result has expired or is unavailable. Run discovery again.");
            response.sendRedirect(request.getContextPath() + "/admin/career-discovery");
            return;
        }

        CareerDiscoveryBundle bundle = optional.get();
        if (!isValidTarget(bundle, target, decision, discoveryId, adminId)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid review item.");
            return;
        }

        if (!cache.saveDecision(discoveryId, adminId, target, decision)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid review decision.");
            return;
        }

        session.setAttribute("careerDiscoveryMessage",
        "Your review decision has been saved temporarily. No database records have been changed.");

response.sendRedirect(request.getContextPath()
        + "/admin/career-discovery-review?discoveryId="
        + java.net.URLEncoder.encode(discoveryId,
            java.nio.charset.StandardCharsets.UTF_8));
    }

    private boolean isValidTarget(
            CareerDiscoveryBundle bundle, String target, String decision,
            String discoveryId, long adminId) {
        if (target == null) return false;
        try {
            String[] parts = target.split(":");
            if (parts.length == 2 && "career".equals(parts[0])) {
                int ci = Integer.parseInt(parts[1]);
                return ci >= 0 && ci < bundle.getCareerResults().size();
            }
            if (parts.length == 3 && "requirement".equals(parts[0])) {
                int ci = Integer.parseInt(parts[1]);
                int ri = Integer.parseInt(parts[2]);
                if (ci < 0 || ci >= bundle.getCareerResults().size()) return false;
                CareerRoleDiscoveryResult role = bundle.getCareerResults().get(ci);
                if (ri < 0 || ri >= role.getRequirements().size()) return false;
                DiscoveredCareer career = role.getCareer();
                DiscoveredRequirement requirement = role.getRequirements().get(ri);
                String careerDecision = cache.getDecision(
                        discoveryId, adminId, "career:" + ci);
                // New careers require approval before their requirements can be reviewed.
                if (career.getMatchType() != DiscoveredCareer.MatchType.EXISTING
                        && !"APPROVED".equals(careerDecision)) return false;

                if (requirement.getStatus() == DiscoveredRequirement.Status.EXISTING_ACTIVE) {
                    return false;
                }

                // Unsupported personal skills may be rejected, but never approved.
                if ("PERSONAL_SKILL".equalsIgnoreCase(requirement.getRequirementType())
                        && "APPROVED".equalsIgnoreCase(decision)
                        && !CareerDiscoveryApprovalDAO.isSupportedPersonalSkill(
                                requirement.getRequirementName())) {
                    return false;
                }
                return true;
            }
        } catch (NumberFormatException ex) {
            return false;
        }
        return false;
    }

    private boolean isAdmin(HttpSession session) {
        return session != null
                && session.getAttribute("adminId") instanceof Number
                && "admin".equalsIgnoreCase(String.valueOf(session.getAttribute("userRole")));
    }
}
