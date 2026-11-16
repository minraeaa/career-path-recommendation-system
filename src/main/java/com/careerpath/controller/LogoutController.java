
package com.careerpath.controller;

import java.io.IOException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/logout")
public class LogoutController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        performLogout(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        performLogout(request, response);
    }

    private void performLogout(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        // Get existing session without creating a new one
        HttpSession session = request.getSession(false);

        // Invalidate the entire session
        if (session != null) {
            session.invalidate();
        }

        // Prevent caching of logout response
        response.setHeader(
                "Cache-Control",
                "no-store, no-cache, must-revalidate, max-age=0"
        );

        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        // Redirect back to login page
        response.sendRedirect(
                request.getContextPath()
                + "/login.jsp?logout=success"
        );
    }
}
