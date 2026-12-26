package com.careerpath.controller;

import com.careerpath.dao.CareerDAO;
import com.careerpath.dao.CareerRequirementDAO;
import com.careerpath.dao.CareerRequirementRuleDAO;
import com.careerpath.model.Career;
import com.careerpath.model.CareerRequirement;
import com.careerpath.model.CareerRequirementRule;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Admin maintenance for career requirements and their evaluation rules. */
@WebServlet("/admin/career-requirements")
public class ManageCareerController extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final CareerDAO careerDAO = new CareerDAO();
    private final CareerRequirementDAO requirementDAO = new CareerRequirementDAO();
    private final CareerRequirementRuleDAO ruleDAO = new CareerRequirementRuleDAO();

    private static final Set<String> REQUIREMENT_TYPES = Set.of(
            "ACADEMIC", "PERSONAL_SKILL", "TECHNICAL_SKILL", "TOOL");

    // These labels must match the eight fixed categories used by the LSAS assessment.
    private static final Set<String> PERSONAL_SKILLS = Set.of(
            "Teamwork",
            "Goal Setting",
            "Time Management",
            "Emotional Skills",
            "Interpersonal Communication",
            "Social Skills",
            "Leadership",
            "Problem Solving");

    private HttpSession requireAdmin(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute("adminId") instanceof Number)
                || !"admin".equalsIgnoreCase(String.valueOf(session.getAttribute("userRole")))) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return null;
        }
        return session;
    }

    private long parsePositiveId(String value) {
        try {
            long id = Long.parseLong(value);
            if (id <= 0) throw new NumberFormatException();
            return id;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Invalid ID.");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        HttpSession session = requireAdmin(request, response);
        if (session == null) return;

        try {
            List<Career> careers = careerDAO.getAllCareers();
            long careerId = careers.isEmpty() ? 0 : careers.get(0).getCareerId();
            String selected = request.getParameter("careerId");
            if (selected != null && !selected.isBlank()) careerId = parsePositiveId(selected);

            boolean validCareer = false;
            for (Career career : careers) {
                if (career.getCareerId() == careerId) {
                    validCareer = true;
                    break;
                }
            }
            if (careerId != 0 && !validCareer) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid career.");
                return;
            }

            String csrfToken = (String) session.getAttribute("careerRequirementCsrfToken");
            if (csrfToken == null) {
                csrfToken = UUID.randomUUID().toString();
                session.setAttribute("careerRequirementCsrfToken", csrfToken);
            }

            List<CareerRequirement> requirements = careerId == 0
                    ? List.of() : requirementDAO.getByCareerId(careerId);
            Map<Long, CareerRequirementRule> rulesByRequirementId = new LinkedHashMap<>();
            int activeRuleCount = 0;
            for (CareerRequirement requirement : requirements) {
                List<CareerRequirementRule> rules =
                        ruleDAO.getByRequirementId(requirement.getRequirementId());
                if (!rules.isEmpty()) {
                    CareerRequirementRule rule = rules.get(0);
                    rulesByRequirementId.put(requirement.getRequirementId(), rule);
                    if (rule.isActive() && requirement.isActive()) activeRuleCount++;
                }
            }

            int activeCount = 0;
            for (CareerRequirement requirement : requirements) {
                if (requirement.isActive()) activeCount++;
            }

            request.setAttribute("careers", careers);
            request.setAttribute("selectedCareerId", careerId);
            request.setAttribute("csrfToken", csrfToken);
            request.setAttribute("requirements", requirements);
            request.setAttribute("rulesByRequirementId", rulesByRequirementId);
            request.setAttribute("activeRequirementCount", activeCount);
            request.setAttribute("inactiveRequirementCount", requirements.size() - activeCount);
            request.setAttribute("activeRuleCount", activeRuleCount);
            request.setAttribute("adminName", session.getAttribute("adminName"));

            String view = request.getParameter("view");
            String editValue = request.getParameter("edit");
            if ("edit".equals(view) && (editValue == null || editValue.isBlank())) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Requirement ID is required.");
                return;
            }
            if (editValue != null && !editValue.isBlank()) {
                long requirementId = parsePositiveId(editValue);
                CareerRequirement editing = requirementDAO.getById(requirementId);
                if (editing == null || editing.getCareerId() != careerId) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Requirement not found.");
                    return;
                }
                request.setAttribute("editRequirement", editing);
                List<CareerRequirementRule> editRules = ruleDAO.getByRequirementId(requirementId);
                if (!editRules.isEmpty()) request.setAttribute("editRule", editRules.get(0));
            }

            String page = "add".equals(view) ? "/admin/addCareerRequirement.jsp"
                    : "edit".equals(view) ? "/admin/editCareerRequirement.jsp"
                    : "/admin/manageCareerRequirements.jsp";
            request.setAttribute("splitPageMode", "add".equals(view) || "edit".equals(view) ? view : "list");
            request.getRequestDispatcher(page).forward(request, response);
        } catch (IllegalArgumentException ex) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, ex.getMessage());
        } catch (SQLException ex) {
            getServletContext().log("Unable to load career requirements", ex);
            throw new ServletException("Unable to load career requirements.", ex);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = requireAdmin(request, response);
        if (session == null) return;
        request.setCharacterEncoding("UTF-8");

        String expectedToken = (String) session.getAttribute("careerRequirementCsrfToken");
        String submittedToken = request.getParameter("csrfToken");
        if (expectedToken == null || !expectedToken.equals(submittedToken)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Your form session has expired. Reload the page and try again.");
            return;
        }

        try {
            long careerId = parsePositiveId(request.getParameter("careerId"));
            if (!careerDAO.exists(careerId)) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid career.");
                return;
            }

            String action = request.getParameter("action");
            if ("add".equals(action) || "update".equals(action)) {
                CareerRequirement requirement = readRequirement(request, careerId);

                // When editing, exclude the current row from the duplicate check.
                long editingRequirementId = 0;
                if ("update".equals(action)) {
                    editingRequirementId = parsePositiveId(
                            request.getParameter("requirementId"));
                    CareerRequirement existing =
                            requirementDAO.getById(editingRequirementId);
                    if (existing == null || existing.getCareerId() != careerId) {
                        response.sendError(HttpServletResponse.SC_NOT_FOUND,
                                "Requirement not found.");
                        return;
                    }
                }

                // Check all rows, including deactivated requirements, before saving.
                if (requirementDAO.existsDuplicate(
                        careerId,
                        requirement.getRequirementType(),
                        requirement.getRequirementName(),
                        editingRequirementId)) {
                    response.sendRedirect(request.getContextPath()
                            + "/admin/career-requirements?careerId=" + careerId
                            + "&duplicate=1");
                    return;
                }

                // Validate the rule fields before inserting or updating the requirement.
                CareerRequirementRule rule = buildRule(request, requirement);

                if ("add".equals(action)) {
                    requirement.setRequirementId(requirementDAO.insert(requirement));
                } else {
                    requirement.setRequirementId(editingRequirementId);
                    if (!requirementDAO.update(requirement)) {
                        response.sendError(HttpServletResponse.SC_NOT_FOUND,
                                "Requirement not found.");
                        return;
                    }
                }

                rule.setRequirementId(requirement.getRequirementId());
                ruleDAO.saveSingleRule(rule);
            } else if ("activateRequirement".equals(action)
                    || "deactivateRequirement".equals(action)) {
                long requirementId = parsePositiveId(request.getParameter("requirementId"));
                boolean active = "activateRequirement".equals(action);
                if (!requirementDAO.setActive(requirementId, careerId, active)) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Requirement not found.");
                    return;
                }
            } else if ("activateRule".equals(action) || "deactivateRule".equals(action)) {
                long requirementId = parsePositiveId(request.getParameter("requirementId"));
                long ruleId = Long.parseLong(request.getParameter("ruleId"));
                if (ruleId <= 0) throw new IllegalArgumentException("Invalid rule ID.");
                CareerRequirement parent = requirementDAO.getById(requirementId);
                if (parent == null || parent.getCareerId() != careerId) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Requirement not found.");
                    return;
                }
                boolean active = "activateRule".equals(action);
                if (!ruleDAO.setActive(ruleId, requirementId, active)) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Rule not found.");
                    return;
                }
            } else {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid action.");
                return;
            }

            response.sendRedirect(request.getContextPath()
                    + "/admin/career-requirements?careerId=" + careerId + "&saved=1");
        } catch (IllegalArgumentException ex) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, ex.getMessage());
        } catch (SQLException ex) {
            getServletContext().log("Unable to save career requirement", ex);
            throw new ServletException("Unable to save career requirement and evaluation rule.", ex);
        }
    }

    private CareerRequirement readRequirement(HttpServletRequest request, long careerId) {
        String type = request.getParameter("requirementType");
        String name = request.getParameter("requirementName");
        String description = request.getParameter("description");
        if (type == null || !REQUIREMENT_TYPES.contains(type)) {
            throw new IllegalArgumentException("Choose a valid requirement category.");
        }
        if (name == null || name.isBlank() || name.trim().length() > 150) {
            throw new IllegalArgumentException("Requirement name must contain 1 to 150 characters.");
        }
        if (description != null && description.length() > 500) {
            throw new IllegalArgumentException("Description must not exceed 500 characters.");
        }

        String cleanedName = name.trim();
        if ("ACADEMIC".equals(type)) {
            cleanedName = "Academic Performance (CGPA)";
        } else if ("PERSONAL_SKILL".equals(type)) {
            if (!PERSONAL_SKILLS.contains(cleanedName)) {
                throw new IllegalArgumentException("Choose one of the eight available LSAS personal skill categories.");
            }
            // Confirm the selected label has a corresponding LSAS score column.
            personalEvaluateType(cleanedName);
        }

        CareerRequirement requirement = new CareerRequirement();
        requirement.setCareerId(careerId);
        requirement.setRequirementType(type);
        requirement.setRequirementName(cleanedName);
        requirement.setDescription(description == null || description.isBlank()
                ? null : description.trim());
        return requirement;
    }

    private CareerRequirementRule buildRule(HttpServletRequest request,
                                             CareerRequirement requirement) {
        CareerRequirementRule rule = new CareerRequirementRule();
        rule.setRequirementId(requirement.getRequirementId());

        switch (requirement.getRequirementType()) {
            case "ACADEMIC":
                rule.setEvaluateType("CGPA");
                rule.setMatchMethod("NORMALIZED_RANGE");
                rule.setMinValue(readDecimal(request.getParameter("minValue"), "0.00", "Minimum value"));
                rule.setMaxValue(readDecimal(request.getParameter("maxValue"), "4.00", "Maximum value"));
                validateRange(rule.getMinValue(), rule.getMaxValue(), BigDecimal.ZERO, new BigDecimal("4.00"));
                break;
            case "PERSONAL_SKILL":
                rule.setEvaluateType(personalEvaluateType(requirement.getRequirementName()));
                rule.setMatchMethod("NORMALIZED_RANGE");
                rule.setMinValue(readDecimal(request.getParameter("minValue"), "1.00", "Minimum value"));
                rule.setMaxValue(readDecimal(request.getParameter("maxValue"), "5.00", "Maximum value"));
                validateRange(rule.getMinValue(), rule.getMaxValue(), BigDecimal.ONE, new BigDecimal("5.00"));
                break;
            case "TECHNICAL_SKILL":
                rule.setEvaluateType("TECHNICAL_SKILL");
                rule.setMatchMethod("BINARY_MATCH");
                rule.setExpectedValue(readExpectedValue(request, requirement));
                break;
            case "TOOL":
                rule.setEvaluateType("TOOL");
                rule.setMatchMethod("BINARY_MATCH");
                rule.setExpectedValue(readExpectedValue(request, requirement));
                break;
            default:
                throw new IllegalArgumentException("Unsupported requirement category.");
        }
        return rule;
    }

    private String readExpectedValue(HttpServletRequest request, CareerRequirement requirement) {
        String value = request.getParameter("expectedValue");
        if (value == null || value.isBlank()) value = requirement.getRequirementName();
        value = value.trim();
        if (value.length() > 150) throw new IllegalArgumentException("Expected value is too long.");
        return value;
    }

    private BigDecimal readDecimal(String value, String defaultValue, String label) {
        try {
            String actual = value == null || value.isBlank() ? defaultValue : value.trim();
            BigDecimal parsed = new BigDecimal(actual);
            if (parsed.stripTrailingZeros().scale() > 2) {
                throw new IllegalArgumentException(label + " must have no more than two decimal places.");
            }
            return parsed;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(label + " must be a valid number.");
        }
    }

    private void validateRange(BigDecimal min, BigDecimal max, BigDecimal allowedMin,
                               BigDecimal allowedMax) {
        if (min.compareTo(max) >= 0) {
            throw new IllegalArgumentException("Maximum value must be greater than minimum value.");
        }
        if (min.compareTo(allowedMin) < 0 || min.compareTo(allowedMax) > 0
                || max.compareTo(allowedMin) < 0 || max.compareTo(allowedMax) > 0) {
            throw new IllegalArgumentException("Both minimum and maximum values must stay between "
                    + allowedMin.toPlainString() + " and " + allowedMax.toPlainString() + ".");
        }
    }

    private String personalEvaluateType(String name) {
        switch (name.trim()) {
            case "Teamwork": return "TEAMWORK_SCORE";
            case "Goal Setting": return "GOAL_SETTING_SCORE";
            case "Time Management": return "TIME_MANAGE_SCORE";
            case "Emotional Skills": return "EMOTIONAL_SCORE";
            case "Interpersonal Communication": return "INTERPERSONAL_SCORE";
            case "Social Skills": return "SOCIAL_SCORE";
            case "Leadership": return "LEADERSHIP_SCORE";
            case "Problem Solving": return "PROBLEM_SOLVE_SCORE";
            default:
                throw new IllegalArgumentException("Choose a valid LSAS personal skill category.");
        }
    }
}
