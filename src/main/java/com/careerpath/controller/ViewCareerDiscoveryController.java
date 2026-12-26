package com.careerpath.controller;

import com.careerpath.scraper.CareerDiscoveryBundle;
import com.careerpath.scraper.CareerDiscoveryCache;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Optional;

@WebServlet("/admin/career-discovery")
public class ViewCareerDiscoveryController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final CareerDiscoveryCache discoveryCache =
            CareerDiscoveryCache.getInstance();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setHeader("Cache-Control",
                "no-store, no-cache, must-revalidate, max-age=0");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        HttpSession session = request.getSession(false);

        if (session == null
                || !(session.getAttribute("adminId") instanceof Number)
                || !"admin".equalsIgnoreCase(
                        String.valueOf(session.getAttribute("userRole")))) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String csrfToken =
                (String) session.getAttribute("careerDiscoveryCsrfToken");

        if (csrfToken == null) {
            csrfToken = java.util.UUID.randomUUID().toString();
            session.setAttribute("careerDiscoveryCsrfToken", csrfToken);
        }

        request.setAttribute("csrfToken", csrfToken);
        request.setAttribute("adminName",
                session.getAttribute("adminName"));

        String message =
                (String) session.getAttribute("careerDiscoveryMessage");
        if (message != null) {
            request.setAttribute("message", message);
            session.removeAttribute("careerDiscoveryMessage");
        }

        String discoveryId = request.getParameter("discoveryId");

        if (discoveryId != null && !discoveryId.isBlank()) {
            long adminId =
                    ((Number) session.getAttribute("adminId")).longValue();

            Optional<CareerDiscoveryBundle> result =
                    discoveryCache.get(discoveryId, adminId);

            Optional<LocalDateTime> expiry =
                    discoveryCache.getExpiry(discoveryId, adminId);

            if (result.isPresent() && expiry.isPresent()) {
                request.setAttribute("discoveryBundle", result.get());
                request.setAttribute("discoveryExpiry", expiry.get());
            } else {
                request.setAttribute("message",
                        "This discovery result has expired or is unavailable. Please run discovery again.");
            }
        }

        request.getRequestDispatcher(
                "/admin/careerDiscovery.jsp").forward(request, response);
    }
}
