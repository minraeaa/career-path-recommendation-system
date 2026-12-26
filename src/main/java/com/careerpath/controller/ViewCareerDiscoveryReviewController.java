package com.careerpath.controller;

import com.careerpath.scraper.CareerDiscoveryBundle;
import com.careerpath.scraper.CareerDiscoveryCache;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Optional;

@WebServlet("/admin/career-discovery-review")
public class ViewCareerDiscoveryReviewController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final CareerDiscoveryCache cache = CareerDiscoveryCache.getInstance();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute("adminId") instanceof Number)
                || !"admin".equalsIgnoreCase(String.valueOf(session.getAttribute("userRole")))) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }
        String token = (String) session.getAttribute("careerDiscoveryCsrfToken");
        if (token == null) {
            token = java.util.UUID.randomUUID().toString();
            session.setAttribute("careerDiscoveryCsrfToken", token);
        }
        request.setAttribute("csrfToken", token);
        String id = request.getParameter("discoveryId");
        long adminId = ((Number) session.getAttribute("adminId")).longValue();
        if (id != null && !id.isBlank()) {
            Optional<CareerDiscoveryBundle> bundle = cache.get(id, adminId);
            Optional<LocalDateTime> expiry = cache.getExpiry(id, adminId);
            if (bundle.isPresent() && expiry.isPresent()) {
                request.setAttribute("discoveryBundle", bundle.get());
                request.setAttribute("discoveryExpiry", expiry.get());
            } else {
                request.setAttribute("message", "This discovery result has expired or is unavailable.");
            }
        }
        String message = (String) session.getAttribute("careerDiscoveryMessage");
        if (message != null) {
            request.setAttribute("message", message);
            session.removeAttribute("careerDiscoveryMessage");
        }
        request.getRequestDispatcher("/admin/careerDiscoveryReview.jsp").forward(request, response);
    }
}
