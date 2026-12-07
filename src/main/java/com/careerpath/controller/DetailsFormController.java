
package com.careerpath.controller;

import com.careerpath.dao.DetailsFormDAO;
import com.careerpath.service.CareerRuleScoringService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@WebServlet("/user/detailsForm")
public class DetailsFormController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final DetailsFormDAO detailsDAO =
            new DetailsFormDAO();

    // =========================================
    // VIEW DETAILS FORM
    // =========================================
    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        Integer accountId = getAuthenticatedAccountId(
                request, response);

        if (accountId == null) {
            return;
        }

        try {
            List<Map<String, Object>> technicalSkills =
                detailsDAO.getSkills(accountId, "TECHNICAL");
            List<Map<String, Object>> tools =
                detailsDAO.getSkills(accountId, "TOOL");
            List<String> technicalSuggestions =
                detailsDAO.getCareerRuleSkillSuggestions("TECHNICAL_SKILL");
            List<String> toolSuggestions =
                detailsDAO.getCareerRuleSkillSuggestions("TOOL");

            request.setAttribute(
                "technicalSkills",
                technicalSkills
            );

            request.setAttribute(
                "tools",
                tools
            );

            request.setAttribute(
                "technicalSkillSuggestions",
                technicalSuggestions
            );

            request.setAttribute(
                "toolSuggestions",
                toolSuggestions
            );

            request.setAttribute(
                "technicalSkillOptions",
                buildSkillOptions(technicalSuggestions, technicalSkills)
            );

            request.setAttribute(
                "toolOptions",
                buildSkillOptions(toolSuggestions, tools)
            );

            request.setAttribute(
                "projects",
                detailsDAO.getProjects(accountId)
            );

            request.setAttribute(
                "certifications",
                detailsDAO.getAchievements(
                    accountId, "CERTIFICATION")
            );

            request.setAttribute(
                "experiences",
                detailsDAO.getAchievements(
                    accountId, "EXPERIENCE")
            );

            response.setHeader("Cache-Control", "no-store");

            request.getRequestDispatcher(
                "/student/detailsForm.jsp"
            ).forward(request, response);

        } catch (SQLException e) {
            throw new ServletException(
                "Unable to load Details Form.", e);
        }
    }

    private static List<Map<String, Object>> buildSkillOptions(
            List<String> suggestions,
            List<Map<String, Object>> savedSkills) {

        List<Map<String, Object>> options = new ArrayList<>();
        Set<Integer> matchedSkillIds = new HashSet<>();

        for (String suggestion : suggestions) {
            Map<String, Object> option = new LinkedHashMap<>();
            option.put("skillName", suggestion);
            option.put("skillId", null);
            option.put("selected", false);

            for (Map<String, Object> saved : savedSkills) {
                String savedName = String.valueOf(saved.get("skillName"));
                if (CareerRuleScoringService.canonicalizeSkillName(savedName)
                        .equalsIgnoreCase(suggestion)) {
                    Integer skillId = (Integer) saved.get("skillId");
                    option.put("skillId", skillId);
                    option.put("selected", true);
                    matchedSkillIds.add(skillId);
                    break;
                }
            }

            options.add(option);
        }

        for (Map<String, Object> saved : savedSkills) {
            Integer skillId = (Integer) saved.get("skillId");
            if (matchedSkillIds.contains(skillId)) {
                continue;
            }

            Map<String, Object> option = new LinkedHashMap<>();
            option.put("skillName", CareerRuleScoringService.canonicalizeSkillName(
                    String.valueOf(saved.get("skillName"))));
            option.put("skillId", skillId);
            option.put("selected", true);
            options.add(option);
        }

        return options;
    }

    // =========================================
    // ADD NEW DETAILS
    // =========================================
    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        Integer accountId = getAuthenticatedAccountId(
                request, response);

        if (accountId == null) {
            return;
        }

        request.setCharacterEncoding("UTF-8");

        String action = clean(request.getParameter("action"));
        String section = "";
        String successStatus = "success";

        try {
            boolean saved;

            switch (action) {

                case "addTechnicalSkill":
                    section = "technical";
                    String technicalSkill = CareerRuleScoringService.canonicalizeSkillName(
                        required(request.getParameter("skillName"), 100));

                    saved = detailsDAO.addSkill(
                        accountId, technicalSkill, "TECHNICAL");
                    break;

                case "addTool":
                    section = "tools";
                    String tool = CareerRuleScoringService.canonicalizeSkillName(
                        required(request.getParameter("skillName"), 100));

                    saved = detailsDAO.addSkill(
                        accountId, tool, "TOOL");
                    break;

                case "updateTechnicalSkill": {
                    section = "technical";
                    successStatus = "updated";
                    saved = detailsDAO.updateSkill(
                        accountId,
                        requiredId(request.getParameter("skillId")),
                        CareerRuleScoringService.canonicalizeSkillName(
                            required(request.getParameter("skillName"), 100)),
                        "TECHNICAL");
                    break;
                }

                case "deleteTechnicalSkill": {
                    section = "technical";
                    successStatus = "deleted";
                    saved = detailsDAO.deleteSkill(
                        accountId,
                        requiredId(request.getParameter("skillId")),
                        "TECHNICAL");
                    break;
                }

                case "updateTool": {
                    section = "tools";
                    successStatus = "updated";
                    saved = detailsDAO.updateSkill(
                        accountId,
                        requiredId(request.getParameter("skillId")),
                        CareerRuleScoringService.canonicalizeSkillName(
                            required(request.getParameter("skillName"), 100)),
                        "TOOL");
                    break;
                }

                case "deleteTool": {
                    section = "tools";
                    successStatus = "deleted";
                    saved = detailsDAO.deleteSkill(
                        accountId,
                        requiredId(request.getParameter("skillId")),
                        "TOOL");
                    break;
                }

                case "addProject":
                    section = "projects";

                    saved = detailsDAO.addProject(
                        accountId,
                        required(
                            request.getParameter("projectName"), 150),
                        optional(
                            request.getParameter("description"), 5000),
                        optional(
                            request.getParameter("role"), 100),
                        optional(
                            request.getParameter("technologies"), 500),
                        optional(
                            request.getParameter("projectUrl"), 500)
                    );
                    break;

                case "updateProject": {
                    section = "projects";
                    successStatus = "updated";
                    saved = detailsDAO.updateProject(
                        accountId,
                        requiredId(request.getParameter("projectId")),
                        required(request.getParameter("projectName"), 150),
                        optional(request.getParameter("description"), 5000),
                        optional(request.getParameter("role"), 100),
                        optional(request.getParameter("technologies"), 500),
                        optional(request.getParameter("projectUrl"), 500));
                    break;
                }

                case "deleteProject": {
                    section = "projects";
                    successStatus = "deleted";
                    saved = detailsDAO.deleteProject(
                        accountId,
                        requiredId(request.getParameter("projectId")));
                    break;
                }

                case "addCertification":
                    section = "certifications";

                    saved = detailsDAO.addAchievement(
                        accountId,
                        "CERTIFICATION",
                        required(
                            request.getParameter("title"), 150),
                        optional(
                            request.getParameter("organization"), 150),
                        optional(
                            request.getParameter("description"), 5000),
                        parseDate(
                            request.getParameter("startDate")),
                        parseDate(
                            request.getParameter("endDate"))
                    );
                    break;

                case "updateCertification": {
                    section = "certifications";
                    successStatus = "updated";
                    saved = detailsDAO.updateAchievement(
                        accountId,
                        requiredId(request.getParameter("achievementId")),
                        "CERTIFICATION",
                        required(request.getParameter("title"), 150),
                        optional(request.getParameter("organization"), 150),
                        optional(request.getParameter("description"), 5000),
                        parseDate(request.getParameter("startDate")),
                        parseDate(request.getParameter("endDate")));
                    break;
                }

                case "deleteCertification": {
                    section = "certifications";
                    successStatus = "deleted";
                    saved = detailsDAO.deleteAchievement(
                        accountId,
                        requiredId(request.getParameter("achievementId")),
                        "CERTIFICATION");
                    break;
                }

                case "addExperience":
                    section = "experience";

                    Date startDate = parseDate(
                        request.getParameter("startDate"));
                    Date endDate = parseDate(
                        request.getParameter("endDate"));

                    validateExperienceDates(startDate, endDate);

                    saved = detailsDAO.addAchievement(
                        accountId,
                        "EXPERIENCE",
                        required(
                            request.getParameter("title"), 150),
                        optional(
                            request.getParameter("organization"), 150),
                        optional(
                            request.getParameter("description"), 5000),
                        startDate,
                        endDate
                    );
                    break;

                case "updateExperience": {
                    section = "experience";
                    successStatus = "updated";
                    Date experienceStart = parseDate(
                        request.getParameter("startDate"));
                    Date experienceEnd = parseDate(
                        request.getParameter("endDate"));
                    validateExperienceDates(experienceStart, experienceEnd);
                    saved = detailsDAO.updateAchievement(
                        accountId,
                        requiredId(request.getParameter("achievementId")),
                        "EXPERIENCE",
                        required(request.getParameter("title"), 150),
                        optional(request.getParameter("organization"), 150),
                        optional(request.getParameter("description"), 5000),
                        experienceStart,
                        experienceEnd);
                    break;
                }

                case "deleteExperience": {
                    section = "experience";
                    successStatus = "deleted";
                    saved = detailsDAO.deleteAchievement(
                        accountId,
                        requiredId(request.getParameter("achievementId")),
                        "EXPERIENCE");
                    break;
                }

                default:
                    response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid Details Form action.");
                    return;
            }

            response.sendRedirect(
                request.getContextPath()
                + "/user/detailsForm?status="
                + (saved ? successStatus : "failed")
                + "#" + section
            );

        } catch (IllegalArgumentException e) {

            response.sendRedirect(
                request.getContextPath()
                + "/user/detailsForm?status=invalid"
                + "#" + section
            );

        } catch (SQLException e) {

            // MySQL duplicate unique constraint error.
            if ("23000".equals(e.getSQLState()) &&
                e.getErrorCode() == 1062) {

                response.sendRedirect(
                    request.getContextPath()
                    + "/user/detailsForm?status=duplicate"
                    + "#" + section
                );
                return;
            }

            throw new ServletException(
                "Unable to save Details Form.", e);
        }
    }

    // =========================================
    // SESSION AND ROLE VALIDATION
    // =========================================
    private Integer getAuthenticatedAccountId(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
            !(session.getAttribute("accountId") instanceof Number)) {

            response.sendRedirect(
                request.getContextPath() + "/login.jsp");
            return null;
        }

        String role = (String) session.getAttribute("userRole");

        if (!"student".equalsIgnoreCase(role) &&
            !"graduate".equalsIgnoreCase(role)) {

            response.sendError(
                HttpServletResponse.SC_FORBIDDEN,
                "Students and graduates only.");
            return null;
        }

        return ((Number) session.getAttribute("accountId"))
                .intValue();
    }

    // =========================================
    // INPUT VALIDATION HELPERS
    // =========================================
    private String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private String required(String value, int maxLength) {
        String result = clean(value);

        if (result.isEmpty() || result.length() > maxLength) {
            throw new IllegalArgumentException(
                "Required field is missing or too long.");
        }

        return result;
    }

    private String optional(String value, int maxLength) {
        String result = clean(value);

        if (result.length() > maxLength) {
            throw new IllegalArgumentException(
                "Field is too long.");
        }

        return result.isEmpty() ? null : result;
    }

    private int requiredId(String value) {
        String result = clean(value);
        try {
            int id = Integer.parseInt(result);
            if (id > 0) return id;
        } catch (NumberFormatException ignored) {
            // Report malformed and missing identifiers through the existing invalid-input path.
        }
        throw new IllegalArgumentException("Invalid record ID.");
    }

    private void validateExperienceDates(Date startDate, Date endDate) {
        if (startDate != null && endDate != null && endDate.before(startDate)) {
            throw new IllegalArgumentException(
                "End date cannot be before start date.");
        }
    }

    private Date parseDate(String value) {
        String result = clean(value);

        if (result.isEmpty()) {
            return null;
        }

        try {
            LocalDate date = LocalDate.parse(result);
            return Date.valueOf(date);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date.", e);
        }
    }
}
