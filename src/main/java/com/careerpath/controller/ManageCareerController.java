
package com.careerpath.controller;

import com.careerpath.dao.CareerDAO;
import com.careerpath.dao.CareerRequirementDAO;
import com.careerpath.model.CareerRequirement;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Set;
import java.util.UUID;

@WebServlet("/admin/career-requirements")
public class ManageCareerController extends HttpServlet {

    private final CareerDAO careerDAO = new CareerDAO();
    private final CareerRequirementDAO requirementDAO =
            new CareerRequirementDAO();

    private static final Set<String> TYPES = Set.of(
        "ACADEMIC", "PERSONAL", "TECHNICAL",
        "TOOL", "CERTIFICATION"
    );

    private HttpSession requireAdmin(
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
                session.getAttribute("userId") == null) {
            response.sendRedirect(
                request.getContextPath() + "/login.jsp");
            return null;
        }

        String role = String.valueOf(
            session.getAttribute("userRole"));

        if (!"admin".equalsIgnoreCase(role)) {
            response.sendError(403, "Admin access only.");
            return null;
        }

        return session;
    }

    private int parsePositiveId(String value) {
        int id = Integer.parseInt(value);
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid ID.");
        }
        return id;
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = requireAdmin(request, response);
        if (session == null) return;

        try {
            var careers = careerDAO.getAllCareers();

            int careerId = careers.isEmpty()
                ? 0 : careers.get(0).getCareerId();

            String selected = request.getParameter("careerId");
            if (selected != null && !selected.isBlank()) {
                careerId = parsePositiveId(selected);
            }

            boolean validCareer = false;
            for (var career : careers) {
                if (career.getCareerId() == careerId) {
                    validCareer = true;
                    break;
                }
            }

            if (!careers.isEmpty() && !validCareer) {
                response.sendError(400, "Invalid career.");
                return;
            }

            String token = (String)
                session.getAttribute("requirementCsrfToken");

            if (token == null) {
                token = UUID.randomUUID().toString();
                session.setAttribute(
                    "requirementCsrfToken", token);
            }

            request.setAttribute("careers", careers);
            request.setAttribute("selectedCareerId", careerId);
            request.setAttribute("csrfToken", token);
            request.setAttribute(
                "requirements",
                careerId == 0
                    ? java.util.Collections.emptyList()
                    : requirementDAO.getByCareerId(careerId)
            );

            String edit = request.getParameter("edit");
            if (edit != null && !edit.isBlank()) {
                CareerRequirement item =
                    requirementDAO.getById(parsePositiveId(edit));

                if (item == null || item.getCareerId() != careerId) {
                    response.sendError(404, "Requirement not found.");
                    return;
                }
                request.setAttribute("editRequirement", item);
            }

            request.getRequestDispatcher(
                "/admin/manageCareerRequirements.jsp"
            ).forward(request, response);

        } catch (IllegalArgumentException e) {

            response.sendError(400, "Invalid request parameter.");

        } catch (SQLException e) {
            throw new ServletException(
                "Unable to load career requirements.", e);
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = requireAdmin(request, response);
        if (session == null) return;

        request.setCharacterEncoding("UTF-8");

        String expectedToken = (String)
            session.getAttribute("requirementCsrfToken");

        String submittedToken = request.getParameter("csrfToken");

        if (expectedToken == null ||
            !expectedToken.equals(submittedToken)) {
            response.sendError(403, "Invalid form token.");
            return;
        }

        try {
            int careerId = parsePositiveId(
                request.getParameter("careerId"));

            if (!careerDAO.exists(careerId)) {
                response.sendError(400, "Invalid career.");
                return;
            }

            String action = request.getParameter("action");
            boolean successful = false;

            if ("delete".equals(action)) {
                int requirementId = parsePositiveId(
                    request.getParameter("requirementId"));

                successful = requirementDAO.delete(
                    requirementId, careerId);

            } else if ("add".equals(action) ||
                       "update".equals(action)) {

                CareerRequirement r = new CareerRequirement();
                r.setCareerId(careerId);

                String type = request.getParameter("requirementType");
                String name = request.getParameter("requirementName");
                String description = request.getParameter("description");

                if (type == null || !TYPES.contains(type)) {
                    throw new IllegalArgumentException(
                        "Choose a valid requirement type.");
                }

                if (name == null || name.isBlank() ||
                    name.length() > 150) {
                    throw new IllegalArgumentException(
                        "Requirement name must be 1–150 characters.");
                }

                if (description != null &&
                    description.length() > 500) {
                    throw new IllegalArgumentException(
                        "Description is too long.");
                }

                r.setRequirementType(type);
                r.setRequirementName(name.trim());
                r.setDescription(description);

                String valueText =
                    request.getParameter("requiredValue");

                if (valueText != null && !valueText.isBlank()) {
                    BigDecimal value =
                        new BigDecimal(valueText.trim());

                    if (value.scale() > 2 ||
                        value.compareTo(BigDecimal.ZERO) < 0 ||
                        value.compareTo(
                            new BigDecimal("999.99")) > 0) {
                        throw new IllegalArgumentException(
                            "Invalid required value.");
                    }

                    if ("PERSONAL".equals(type) &&
                        (value.compareTo(BigDecimal.ONE) < 0 ||
                         value.compareTo(new BigDecimal("5")) > 0)) {
                        throw new IllegalArgumentException(
                            "Personal scores must be between 1 and 5.");
                    }

                    if ("ACADEMIC".equals(type) &&
                        "CGPA".equalsIgnoreCase(name.trim()) &&
                        value.compareTo(new BigDecimal("4")) > 0) {
                        throw new IllegalArgumentException(
                            "CGPA cannot exceed 4.00.");
                    }

                    r.setRequiredValue(value.doubleValue());
                }

                String weightText = request.getParameter("weight");
                BigDecimal weight =
                    new BigDecimal(weightText.trim());

                if (weight.scale() > 2 ||
                    weight.compareTo(BigDecimal.ZERO) < 0 ||
                    weight.compareTo(BigDecimal.ONE) > 0) {
                    throw new IllegalArgumentException(
                        "Weight must be between 0 and 1.");
                }

                r.setWeight(weight.doubleValue());

                if ("add".equals(action)) {
                    requirementDAO.insert(r);
                    successful = true;

                } else {
                    int requirementId = parsePositiveId(
                        request.getParameter("requirementId"));

                    r.setRequirementId(requirementId);
                    successful = requirementDAO.update(r);
                }

            } else {
                response.sendError(400, "Invalid action.");
                return;
            }

            if (!successful) {
                response.sendError(404, "Requirement not found.");
                return;
            }

            response.sendRedirect(
                request.getContextPath() +
                "/admin/career-requirements?careerId=" +
                careerId + "&saved=1"
            );

        } catch (IllegalArgumentException e) {

            response.sendError(400,
                "Invalid requirement input: " + e.getMessage());

        } catch (SQLException e) {
            throw new ServletException(
                "Unable to save career requirement.", e);
        }
    }
}
