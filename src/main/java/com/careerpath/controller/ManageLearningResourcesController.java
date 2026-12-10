package com.careerpath.controller;

import com.careerpath.dao.LearningResourceDAO;
import com.careerpath.model.LearningResource;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@WebServlet("/admin/learning-resources")
public class ManageLearningResourcesController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final LearningResourceDAO resourceDAO = new LearningResourceDAO();

    private static final Set<String> RESOURCE_TYPES = Set.of(
            "COURSE", "TUTORIAL", "VIDEO", "ARTICLE", "DOCUMENT", "OTHER");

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

    private long parseId(String raw) {
        try {
            long id = Long.parseLong(raw);
            if (id <= 0) throw new NumberFormatException();
            return id;
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid learning resource ID.");
        }
    }

    private String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private String validateUrl(String raw) {
        String value = clean(raw);
        if (value.isEmpty()) return null;
        try {
            URI uri = new URI(value);
            String scheme = uri.getScheme();
            if (uri.getHost() == null || scheme == null
                    || !("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))) {
                throw new IllegalArgumentException("Resource URL must start with http:// or https://.");
            }
            return uri.toASCIIString();
        } catch (URISyntaxException ex) {
            throw new IllegalArgumentException("Please enter a valid resource URL.");
        }
    }

    private LearningResource readForm(HttpServletRequest request) {
        String title = clean(request.getParameter("title"));
        String type = clean(request.getParameter("resourceType")).toUpperCase();
        String provider = clean(request.getParameter("provider"));
        String skill = clean(request.getParameter("skillName"));
        String description = clean(request.getParameter("description"));
        String url = validateUrl(request.getParameter("resourceUrl"));

        if (title.isEmpty()) throw new IllegalArgumentException("Resource title is required.");
        if (title.length() > 200) throw new IllegalArgumentException("Title must not exceed 200 characters.");
        if (!RESOURCE_TYPES.contains(type)) throw new IllegalArgumentException("Please select a valid resource type.");
        if (provider.length() > 150) throw new IllegalArgumentException("Provider must not exceed 150 characters.");
        if (skill.isEmpty()) throw new IllegalArgumentException("Related skill is required so the Learning Suggestion feature can match resources to skill gaps.");
        if (skill.length() > 150) throw new IllegalArgumentException("Related skill must not exceed 150 characters.");
        if (description.length() > 10000) throw new IllegalArgumentException("Description is too long.");

        LearningResource resource = new LearningResource();
        resource.setTitle(title);
        resource.setResourceType(type);
        resource.setProvider(provider.isEmpty() ? null : provider);
        resource.setSkillName(skill);
        resource.setDescription(description.isEmpty() ? null : description);
        resource.setResourceUrl(url);
        return resource;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        HttpSession session = requireAdmin(request, response);
        if (session == null) return;

        String csrf = (String) session.getAttribute("learningResourceCsrfToken");
        if (csrf == null) {
            csrf = UUID.randomUUID().toString();
            session.setAttribute("learningResourceCsrfToken", csrf);
        }

        try {
            List<LearningResource> resources = resourceDAO.getAll();
            int active = 0;
            for (LearningResource resource : resources) if (resource.isActive()) active++;

            request.setAttribute("resources", resources);
            request.setAttribute("activeCount", active);
            request.setAttribute("inactiveCount", resources.size() - active);
            request.setAttribute("csrfToken", csrf);
            request.setAttribute("adminName", session.getAttribute("adminName"));

            Object flash = session.getAttribute("learningResourceFlash");
            Object flashType = session.getAttribute("learningResourceFlashType");
            if (flash != null) request.setAttribute("flashMessage", flash);
            if (flashType != null) request.setAttribute("flashType", flashType);
            session.removeAttribute("learningResourceFlash");
            session.removeAttribute("learningResourceFlashType");

            String view = clean(request.getParameter("view"));
            String edit = request.getParameter("edit");
            if ("edit".equals(view) && (edit == null || edit.isBlank())) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Learning resource ID is required.");
                return;
            }
            if (edit != null && !edit.isBlank()) {
                LearningResource selected = resourceDAO.getById(parseId(edit));
                if (selected == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Learning resource not found.");
                    return;
                }
                request.setAttribute("editResource", selected);
            }

            String page = "add".equals(view) ? "/admin/addLearningResource.jsp"
                    : "edit".equals(view) ? "/admin/editLearningResource.jsp"
                    : "/admin/manageLearningResources.jsp";
            request.setAttribute("splitPageMode", "add".equals(view) || "edit".equals(view) ? view : "list");
            request.getRequestDispatcher(page).forward(request, response);
        } catch (IllegalArgumentException ex) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, ex.getMessage());
        } catch (SQLException ex) {
            getServletContext().log("Unable to load learning resources", ex);
            throw new ServletException("Unable to load learning resources.", ex);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = requireAdmin(request, response);
        if (session == null) return;
        request.setCharacterEncoding("UTF-8");

        String expected = (String) session.getAttribute("learningResourceCsrfToken");
        String submitted = request.getParameter("csrfToken");
        if (expected == null || !expected.equals(submitted)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Your form session has expired. Reload the page and try again.");
            return;
        }

        String context = request.getContextPath();
        try {
            String action = clean(request.getParameter("action"));
            switch (action) {
                case "add": {
                    LearningResource resource = readForm(request);
                    Object adminId = session.getAttribute("adminId");
                    resource.setCreatedByAdminId(((Number) adminId).longValue());
                    resourceDAO.insert(resource);
                    flash(session, "Learning resource added successfully.", "success");
                    break;
                }
                case "update": {
                    long id = parseId(request.getParameter("resourceId"));
                    LearningResource resource = readForm(request);
                    resource.setResourceId(id);
                    if (!resourceDAO.update(resource)) throw new IllegalArgumentException("Learning resource was not found.");
                    flash(session, "Learning resource updated successfully.", "success");
                    break;
                }
                case "activate":
                case "deactivate": {
                    long id = parseId(request.getParameter("resourceId"));
                    boolean active = "activate".equals(action);
                    if (!resourceDAO.setActive(id, active)) throw new IllegalArgumentException("Learning resource was not found.");
                    flash(session, active ? "Learning resource activated." : "Learning resource deactivated.", "success");
                    break;
                }
                default:
                    throw new IllegalArgumentException("Invalid learning resource action.");
            }
        } catch (IllegalArgumentException ex) {
            flash(session, ex.getMessage(), "error");
        } catch (SQLException ex) {
            getServletContext().log("Unable to save learning resource", ex);
            flash(session, "Unable to save the learning resource. Check the server log and database connection.", "error");
        }
        response.sendRedirect(context + "/admin/learning-resources");
    }

    private void flash(HttpSession session, String message, String type) {
        session.setAttribute("learningResourceFlash", message);
        session.setAttribute("learningResourceFlashType", type);
    }
}
