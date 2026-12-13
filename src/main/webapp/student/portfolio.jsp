
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List,java.util.Map,java.util.Collections" %>

<%!
    private String esc(Object value) {
        if (value == null) return "";
        return String.valueOf(value)
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;");
    }
%>

<%
    String context = request.getContextPath();

    List<Map<String, Object>> technicalSkills =
        (List<Map<String, Object>>) request.getAttribute("technicalSkills");
    List<Map<String, Object>> tools =
        (List<Map<String, Object>>) request.getAttribute("tools");
    List<Map<String, Object>> technicalSkillOptions =
        (List<Map<String, Object>>) request.getAttribute("technicalSkillOptions");
    List<Map<String, Object>> toolOptions =
        (List<Map<String, Object>>) request.getAttribute("toolOptions");
    List<Map<String, Object>> projects =
        (List<Map<String, Object>>) request.getAttribute("projects");
    List<Map<String, Object>> certifications =
        (List<Map<String, Object>>) request.getAttribute("certifications");
    List<Map<String, Object>> experiences =
        (List<Map<String, Object>>) request.getAttribute("experiences");
    List<String> technicalSkillSuggestions =
        (List<String>) request.getAttribute("technicalSkillSuggestions");
    List<String> toolSuggestions =
        (List<String>) request.getAttribute("toolSuggestions");

    if (technicalSkills == null) technicalSkills = Collections.emptyList();
    if (tools == null) tools = Collections.emptyList();
    if (technicalSkillOptions == null) technicalSkillOptions = Collections.emptyList();
    if (toolOptions == null) toolOptions = Collections.emptyList();
    if (projects == null) projects = Collections.emptyList();
    if (certifications == null) certifications = Collections.emptyList();
    if (experiences == null) experiences = Collections.emptyList();
    if (technicalSkillSuggestions == null) technicalSkillSuggestions = Collections.emptyList();
    if (toolSuggestions == null) toolSuggestions = Collections.emptyList();

    String status = request.getParameter("status");
    String userRole = (String) session.getAttribute("userRole");
    String dashboardPath = "graduate".equalsIgnoreCase(userRole)
        ? "/graduate/dashboard" : "/student/dashboard";
    String profilePath = "graduate".equalsIgnoreCase(userRole)
        ? "/graduate/profile" : "/student/profile";
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">
    <link rel="icon" type="image/png" href="${pageContext.request.contextPath}/image/logo.png">
    <title>Portfolio | CPRS</title>

    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;600;700&display=swap"
          rel="stylesheet">

    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css"
          rel="stylesheet">

<link
        rel="stylesheet"
        href="${pageContext.request.contextPath}/style.css?v=20261111-2">

<link
        rel="stylesheet"
        href="${pageContext.request.contextPath}/detailsForm.css?v=20261111-5">

</head>

<body class="dashboard-body">

<div class="student-dashboard details-layout"
     id="detailsLayout">

    <% request.setAttribute("activeStudentNav", "profile"); %>
    <%@ include file="/student/studentSidebar.jspf" %>

    <!-- MAIN CONTENT -->
    <main class="student-main">

        
<!-- HEADER -->
<header class="dashboard-header">

    <div class="dashboard-header-left">

        <button type="button"
                class="sidebar-toggle"
                id="sidebarToggle"
                aria-label="Toggle sidebar">

            <i class="bi bi-list"></i>

        </button>

        <div>
            <h1>My Portfolio</h1>
            <p>Add, update, and manage your career-related information.</p>
        </div>

    </div>

    <div class="dashboard-user">

        <div class="dashboard-avatar">
            <a href="<%= context + profilePath %>">
                <i class="bi bi-person-fill"></i>
            </a>
        </div>

        <div>
            <strong>${sessionScope.userName}</strong>
            <span>Student</span>
        </div>

    </div>

</header>

        <div class="details-intro">
            <h2>Build Your Portfolio</h2>
            <p>
                Tell us about your projects, technical skills,
                tools, certifications and experience.
                This information can help improve your
                future IT career recommendations.
            </p>
        </div>

        <% if ("success".equals(status)) { %>
            <div class="details-alert">
                <i class="bi bi-check-circle"></i>
                Your details were saved successfully!
            </div>
        <% } else if ("updated".equals(status)) { %>
            <div class="details-alert">
                <i class="bi bi-check-circle"></i>
                Your details were updated successfully.
            </div>
        <% } else if ("deleted".equals(status)) { %>
            <div class="details-alert">
                <i class="bi bi-check-circle"></i>
                The selected item was deleted.
            </div>
        <% } else if ("duplicate".equals(status)) { %>
            <div class="details-alert error">
                This skill or tool already exists in your profile.
            </div>
        <% } else if ("invalid".equals(status)) { %>
            <div class="details-alert error">
                Please check your information and try again.
            </div>
        <% } else if ("failed".equals(status)) { %>
            <div class="details-alert error">
                The item could not be changed. It may no longer exist or may not belong to your account.
            </div>
        <% } %>
        
        <!-- SECTION TABS -->
        <div class="details-tabs" role="tablist"
             aria-label="Portfolio sections">

            <button type="button" class="details-tab active"
                    data-section="projects">
                Projects
            </button>

            <button type="button" class="details-tab"
                    data-section="technical">
                Technical Skills
            </button>

            <button type="button" class="details-tab"
                    data-section="tools">
                Tools
            </button>

            <button type="button" class="details-tab"
                    data-section="certifications">
                Certifications
            </button>

            <button type="button" class="details-tab"
                    data-section="experience">
                Experience
            </button>
        </div>

        <!-- 1. PROJECTS -->
        <section class="details-section active" id="projects">

            <div class="details-card">
                <div class="details-card-title">
                    <i class="bi bi-folder2-open"></i>
                    <div>
                        <h3>Add Project</h3>
                        <p>Academic or personal projects</p>
                    </div>
                </div>

                <form action="<%= context %>/user/detailsForm"
                      method="post">

                    <input type="hidden" name="action"
                           value="addProject">

                    <div class="details-form-grid">

                        <div class="details-field">
                            <label>Project Name *</label>
                            <input type="text" name="projectName"
                                   maxlength="150" required
                                   placeholder="e.g. Booking System">
                        </div>

                        <div class="details-field">
                            <label>Your Role</label>
                            <input type="text" name="role"
                                   maxlength="100"
                                   placeholder="e.g. Backend Developer">
                        </div>

                        <div class="details-field full">
                            <label>Project Description</label>
                            <textarea name="description"
                                      maxlength="5000"
                                      placeholder="Describe what the project does."></textarea>
                        </div>

                        <div class="details-field full">
                            <label>Technologies Used</label>
                            <input type="text" name="technologies"
                                   maxlength="500"
                                   placeholder="e.g. Java, JSP, MySQL">
                        </div>

                        <div class="details-field full">
                            <label>Project URL (Optional)</label>
                            <input type="url" name="projectUrl"
                                   maxlength="500"
                                   placeholder="https://github.com/...">
                        </div>

                    </div>

                    <button type="submit" class="details-submit">
                        <i class="bi bi-plus-circle"></i>
                        Add Project
                    </button>
                </form>
            </div>

            <div class="details-card">
                <div class="details-card-title">
                    <i class="bi bi-collection"></i>
                    <div>
                        <h3>Saved Projects</h3>
                        <p>Your submitted project information</p>
                    </div>
                </div>

                <% if (projects.isEmpty()) { %>
                    <div class="details-empty">
                        No projects added yet.
                    </div>
                <% } else {
                    for (Map<String, Object> item : projects) { %>

                    <div class="details-saved-item">
                        <strong><%= esc(item.get("projectName")) %></strong>

                        <% if (item.get("role") != null) { %>
                            <p>Role: <%= esc(item.get("role")) %></p>
                        <% } %>

                        <% if (item.get("description") != null) { %>
                            <p><%= esc(item.get("description")) %></p>
                        <% } %>

                        <% if (item.get("technologies") != null) { %>
                            <p>Technologies:
                               <%= esc(item.get("technologies")) %></p>
                        <% } %>

                        <% if (item.get("projectUrl") != null) { %>
                            <p>Project URL:
                               <%= esc(item.get("projectUrl")) %></p>
                        <% } %>

                        <div class="details-item-actions">
                            <a class="details-action"
                               href="<%= context %>/user/detailsForm?editProject=<%= esc(item.get("projectId")) %>#projects">
                                <i class="bi bi-pencil"></i> Edit
                            </a>
                            <form action="<%= context %>/user/detailsForm"
                                  method="post"
                                  onsubmit="return confirm('Delete this project? This cannot be undone.');">
                                <input type="hidden" name="action" value="deleteProject">
                                <input type="hidden" name="projectId" value="<%= esc(item.get("projectId")) %>">
                                <button type="submit" class="details-action details-action-delete">
                                    <i class="bi bi-trash"></i> Delete
                                </button>
                            </form>
                        </div>

                        <% if (String.valueOf(item.get("projectId"))
                                .equals(request.getParameter("editProject"))) { %>
                            <form action="<%= context %>/user/detailsForm"
                                  method="post" class="details-inline-edit">
                                <input type="hidden" name="action" value="updateProject">
                                <input type="hidden" name="projectId" value="<%= esc(item.get("projectId")) %>">
                                <div class="details-form-grid">
                                    <div class="details-field">
                                        <label>Project Name *</label>
                                        <input type="text" name="projectName" maxlength="150" required
                                               value="<%= esc(item.get("projectName")) %>">
                                    </div>
                                    <div class="details-field">
                                        <label>Your Role</label>
                                        <input type="text" name="role" maxlength="100"
                                               value="<%= esc(item.get("role")) %>">
                                    </div>
                                    <div class="details-field full">
                                        <label>Project Description</label>
                                        <textarea name="description" maxlength="5000"><%= esc(item.get("description")) %></textarea>
                                    </div>
                                    <div class="details-field full">
                                        <label>Technologies Used</label>
                                        <input type="text" name="technologies" maxlength="500"
                                               value="<%= esc(item.get("technologies")) %>">
                                    </div>
                                    <div class="details-field full">
                                        <label>Project URL</label>
                                        <input type="url" name="projectUrl" maxlength="500"
                                               value="<%= esc(item.get("projectUrl")) %>">
                                    </div>
                                </div>
                                <button type="submit" class="details-submit">
                                    <i class="bi bi-check-circle"></i> Save Changes
                                </button>
                            </form>
                        <% } %>
                    </div>

                <% } } %>
            </div>
        </section>

        <!-- 2. TECHNICAL SKILLS -->
        <section class="details-section" id="technical">

            <div class="details-card">
                <div class="details-card-title">
                    <i class="bi bi-code-slash"></i>
                    <div>
                        <h3>Technical Skills</h3>
                        <p>Select skills used in career matching. Your selected skills are shown in green.</p>
                    </div>
                </div>

                <div class="details-skill-chips">
                    <% for (Map<String, Object> item : technicalSkillOptions) {
                        boolean selected = Boolean.TRUE.equals(item.get("selected"));
                        if (selected) { %>
                            <div class="details-skill-chip selected">
                                <%= esc(item.get("skillName")) %>
                                <form action="<%= context %>/user/detailsForm" method="post"
                                      onsubmit="return confirm('Remove this technical skill from your profile?');">
                                    <input type="hidden" name="action" value="deleteTechnicalSkill">
                                    <input type="hidden" name="skillId" value="<%= esc(item.get("skillId")) %>">
                                    <button type="submit" aria-label="Remove <%= esc(item.get("skillName")) %>">
                                        <i class="bi bi-check-lg"></i>
                                    </button>
                                </form>
                            </div>
                        <% } else { %>
                            <form action="<%= context %>/user/detailsForm" method="post">
                                <input type="hidden" name="action" value="addTechnicalSkill">
                                <input type="hidden" name="skillName" value="<%= esc(item.get("skillName")) %>">
                                <button type="submit" class="details-skill-chip suggestion">
                                    <%= esc(item.get("skillName")) %>
                                    <i class="bi bi-plus-lg"></i>
                                </button>
                            </form>
                        <% }
                    } %>
                </div>

                <form action="<%= context %>/user/detailsForm" method="post"
                      class="details-custom-skill-form">
                    <input type="hidden" name="action" value="addTechnicalSkill">
                    <label class="details-custom-skill-label" for="customTechnicalSkill">
                        Add another skill
                    </label>
                    <div class="details-custom-skill-control">
                        <input id="customTechnicalSkill" type="text" name="skillName"
                               maxlength="100" required list="technicalSkillSuggestions"
                               placeholder="Type a skill or choose a suggestion">
                        <button type="submit" aria-label="Add technical skill">
                            <i class="bi bi-plus-lg"></i> Add skill
                        </button>
                    </div>
                    <datalist id="technicalSkillSuggestions">
                        <% for (String suggestion : technicalSkillSuggestions) { %>
                            <option value="<%= esc(suggestion) %>">
                        <% } %>
                    </datalist>
                </form>
            </div>
        </section>

        <!-- 3. TOOLS -->
        <section class="details-section" id="tools">

            <div class="details-card">
                <div class="details-card-title">
                    <i class="bi bi-tools"></i>
                    <div>
                        <h3>Tools &amp; Technologies</h3>
                        <p>Select tools used in career matching. Your selected tools are shown in green.</p>
                    </div>
                </div>

                <div class="details-skill-chips">
                    <% for (Map<String, Object> item : toolOptions) {
                        boolean selected = Boolean.TRUE.equals(item.get("selected"));
                        if (selected) { %>
                            <div class="details-skill-chip selected">
                                <%= esc(item.get("skillName")) %>
                                <form action="<%= context %>/user/detailsForm" method="post"
                                      onsubmit="return confirm('Remove this tool from your profile?');">
                                    <input type="hidden" name="action" value="deleteTool">
                                    <input type="hidden" name="skillId" value="<%= esc(item.get("skillId")) %>">
                                    <button type="submit" aria-label="Remove <%= esc(item.get("skillName")) %>">
                                        <i class="bi bi-check-lg"></i>
                                    </button>
                                </form>
                            </div>
                        <% } else { %>
                            <form action="<%= context %>/user/detailsForm" method="post">
                                <input type="hidden" name="action" value="addTool">
                                <input type="hidden" name="skillName" value="<%= esc(item.get("skillName")) %>">
                                <button type="submit" class="details-skill-chip suggestion">
                                    <%= esc(item.get("skillName")) %>
                                    <i class="bi bi-plus-lg"></i>
                                </button>
                            </form>
                        <% }
                    } %>
                </div>

                <form action="<%= context %>/user/detailsForm" method="post"
                      class="details-custom-skill-form">
                    <input type="hidden" name="action" value="addTool">
                    <label class="details-custom-skill-label" for="customTool">
                        Add another tool
                    </label>
                    <div class="details-custom-skill-control">
                        <input id="customTool" type="text" name="skillName"
                               maxlength="100" required list="toolSuggestions"
                               placeholder="Type a tool or choose a suggestion">
                        <button type="submit" aria-label="Add tool">
                            <i class="bi bi-plus-lg"></i> Add tool
                        </button>
                    </div>
                    <datalist id="toolSuggestions">
                        <% for (String suggestion : toolSuggestions) { %>
                            <option value="<%= esc(suggestion) %>">
                        <% } %>
                    </datalist>
                </form>
            </div>
        </section>

        <!-- 4. CERTIFICATIONS -->
        <section class="details-section" id="certifications">

            <div class="details-card">
                <div class="details-card-title">
                    <i class="bi bi-award"></i>
                    <div>
                        <h3>Add Certification</h3>
                        <p>Courses and certifications you completed</p>
                    </div>
                </div>

                <form action="<%= context %>/user/detailsForm"
                      method="post">

                    <input type="hidden" name="action"
                           value="addCertification">

                    <div class="details-form-grid">

                        <div class="details-field">
                            <label>Certification Name *</label>
                            <input type="text" name="title"
                                   maxlength="150" required
                                   placeholder="e.g. AWS Cloud Practitioner">
                        </div>

                        <div class="details-field">
                            <label>Issuing Organization</label>
                            <input type="text" name="organization"
                                   maxlength="150"
                                   placeholder="e.g. AWS">
                        </div>

                        <div class="details-field">
                            <label>Issue Date</label>
                            <input type="date" name="startDate">
                        </div>

                        <div class="details-field">
                            <label>Expiry Date (if applicable)</label>
                            <input type="date" name="endDate">
                        </div>

                        <div class="details-field full">
                            <label>Description</label>
                            <textarea name="description"
                                      maxlength="5000"
                                      placeholder="Additional information (optional)"></textarea>
                        </div>
                    </div>

                    <button type="submit" class="details-submit">
                        <i class="bi bi-plus-circle"></i>
                        Add Certification
                    </button>
                </form>
            </div>

            <div class="details-card">
                <div class="details-card-title">
                    <i class="bi bi-patch-check"></i>
                    <div>
                        <h3>My Certifications</h3>
                    </div>
                </div>

                <% if (certifications.isEmpty()) { %>
                    <div class="details-empty">
                        No certifications added yet.
                    </div>
                <% } else {
                    for (Map<String, Object> item : certifications) { %>

                    <div class="details-saved-item">
                        <strong><%= esc(item.get("title")) %></strong>
                        <p>Organization:
                            <%= esc(item.get("organization")) %></p>
                        <% if (item.get("startDate") != null) { %>
                            <p>Issued: <%= esc(item.get("startDate")) %></p>
                        <% } %>
                        <% if (item.get("endDate") != null) { %>
                            <p>Expires: <%= esc(item.get("endDate")) %></p>
                        <% } %>
                        <% if (item.get("description") != null) { %>
                            <p><%= esc(item.get("description")) %></p>
                        <% } %>

                        <div class="details-item-actions">
                            <a class="details-action"
                               href="<%= context %>/user/detailsForm?editCertification=<%= esc(item.get("achievementId")) %>#certifications">
                                <i class="bi bi-pencil"></i> Edit
                            </a>
                            <form action="<%= context %>/user/detailsForm" method="post"
                                  onsubmit="return confirm('Delete this certification? This cannot be undone.');">
                                <input type="hidden" name="action" value="deleteCertification">
                                <input type="hidden" name="achievementId" value="<%= esc(item.get("achievementId")) %>">
                                <button type="submit" class="details-action details-action-delete">
                                    <i class="bi bi-trash"></i> Delete
                                </button>
                            </form>
                        </div>

                        <% if (String.valueOf(item.get("achievementId"))
                                .equals(request.getParameter("editCertification"))) { %>
                            <form action="<%= context %>/user/detailsForm" method="post"
                                  class="details-inline-edit">
                                <input type="hidden" name="action" value="updateCertification">
                                <input type="hidden" name="achievementId" value="<%= esc(item.get("achievementId")) %>">
                                <div class="details-form-grid">
                                    <div class="details-field">
                                        <label>Certification Name *</label>
                                        <input type="text" name="title" maxlength="150" required
                                               value="<%= esc(item.get("title")) %>">
                                    </div>
                                    <div class="details-field">
                                        <label>Issuing Organization</label>
                                        <input type="text" name="organization" maxlength="150"
                                               value="<%= esc(item.get("organization")) %>">
                                    </div>
                                    <div class="details-field">
                                        <label>Issue Date</label>
                                        <input type="date" name="startDate"
                                               value="<%= esc(item.get("startDate")) %>">
                                    </div>
                                    <div class="details-field">
                                        <label>Expiry Date</label>
                                        <input type="date" name="endDate"
                                               value="<%= esc(item.get("endDate")) %>">
                                    </div>
                                    <div class="details-field full">
                                        <label>Description</label>
                                        <textarea name="description" maxlength="5000"><%= esc(item.get("description")) %></textarea>
                                    </div>
                                </div>
                                <button type="submit" class="details-submit">
                                    <i class="bi bi-check-circle"></i> Save Changes
                                </button>
                            </form>
                        <% } %>
                    </div>

                <% } } %>
            </div>
        </section>

        <!-- 5. EXPERIENCE -->
        <section class="details-section" id="experience">

            <div class="details-card">
                <div class="details-card-title">
                    <i class="bi bi-briefcase"></i>
                    <div>
                        <h3>Add Experience</h3>
                        <p>Internships, part-time jobs or relevant activities</p>
                    </div>
                </div>

                <form action="<%= context %>/user/detailsForm"
                      method="post">

                    <input type="hidden" name="action"
                           value="addExperience">

                    <div class="details-form-grid">
                        <div class="details-field">
                            <label>Position / Role *</label>
                            <input type="text" name="title"
                                   maxlength="150" required
                                   placeholder="e.g. IT Intern">
                        </div>

                        <div class="details-field">
                            <label>Organization</label>
                            <input type="text" name="organization"
                                   maxlength="150"
                                   placeholder="Company or organization">
                        </div>

                        <div class="details-field">
                            <label>Start Date</label>
                            <input type="date" name="startDate">
                        </div>

                        <div class="details-field">
                            <label>End Date</label>
                            <input type="date" name="endDate">
                        </div>

                        <div class="details-field full">
                            <label>Responsibilities / Description</label>
                            <textarea name="description"
                                      maxlength="5000"
                                      placeholder="Describe your responsibilities."></textarea>
                        </div>
                    </div>

                    <button type="submit" class="details-submit">
                        <i class="bi bi-plus-circle"></i>
                        Add Experience
                    </button>
                </form>
            </div>

            <div class="details-card">
                <div class="details-card-title">
                    <i class="bi bi-journal-check"></i>
                    <div>
                        <h3>My Experience</h3>
                    </div>
                </div>

                <% if (experiences.isEmpty()) { %>
                    <div class="details-empty">
                        No experience added yet. This section is optional.
                    </div>
                <% } else {
                    for (Map<String, Object> item : experiences) { %>

                    <div class="details-saved-item">
                        <strong><%= esc(item.get("title")) %></strong>
                        <p><%= esc(item.get("organization")) %></p>

                        <% if (item.get("startDate") != null) { %>
                            <p>From: <%= esc(item.get("startDate")) %>
                            <% if (item.get("endDate") != null) { %>
                                — <%= esc(item.get("endDate")) %>
                            <% } %>
                            </p>
                        <% } %>

                        <% if (item.get("description") != null) { %>
                            <p><%= esc(item.get("description")) %></p>
                        <% } %>

                        <div class="details-item-actions">
                            <a class="details-action"
                               href="<%= context %>/user/detailsForm?editExperience=<%= esc(item.get("achievementId")) %>#experience">
                                <i class="bi bi-pencil"></i> Edit
                            </a>
                            <form action="<%= context %>/user/detailsForm" method="post"
                                  onsubmit="return confirm('Delete this experience record? This cannot be undone.');">
                                <input type="hidden" name="action" value="deleteExperience">
                                <input type="hidden" name="achievementId" value="<%= esc(item.get("achievementId")) %>">
                                <button type="submit" class="details-action details-action-delete">
                                    <i class="bi bi-trash"></i> Delete
                                </button>
                            </form>
                        </div>

                        <% if (String.valueOf(item.get("achievementId"))
                                .equals(request.getParameter("editExperience"))) { %>
                            <form action="<%= context %>/user/detailsForm" method="post"
                                  class="details-inline-edit">
                                <input type="hidden" name="action" value="updateExperience">
                                <input type="hidden" name="achievementId" value="<%= esc(item.get("achievementId")) %>">
                                <div class="details-form-grid">
                                    <div class="details-field">
                                        <label>Position / Role *</label>
                                        <input type="text" name="title" maxlength="150" required
                                               value="<%= esc(item.get("title")) %>">
                                    </div>
                                    <div class="details-field">
                                        <label>Organization</label>
                                        <input type="text" name="organization" maxlength="150"
                                               value="<%= esc(item.get("organization")) %>">
                                    </div>
                                    <div class="details-field">
                                        <label>Start Date</label>
                                        <input type="date" name="startDate"
                                               value="<%= esc(item.get("startDate")) %>">
                                    </div>
                                    <div class="details-field">
                                        <label>End Date</label>
                                        <input type="date" name="endDate"
                                               value="<%= esc(item.get("endDate")) %>">
                                    </div>
                                    <div class="details-field full">
                                        <label>Responsibilities / Description</label>
                                        <textarea name="description" maxlength="5000"><%= esc(item.get("description")) %></textarea>
                                    </div>
                                </div>
                                <button type="submit" class="details-submit">
                                    <i class="bi bi-check-circle"></i> Save Changes
                                </button>
                            </form>
                        <% } %>
                    </div>

                <% } } %>
            </div>
        </section>
    </main>
</div>

<script>
    const tabs = document.querySelectorAll(".details-tab");
    const sections = document.querySelectorAll(".details-section");

    function showSection(sectionId) {
        if (!document.getElementById(sectionId)) return;

        tabs.forEach(tab => {
            const active = tab.dataset.section === sectionId;
            tab.classList.toggle("active", active);
            tab.setAttribute("aria-selected", String(active));
        });

        sections.forEach(section => {
            section.classList.toggle(
                "active", section.id === sectionId
            );
        });
    }

    tabs.forEach(tab => {
        tab.addEventListener("click", () => {
            const sectionId = tab.dataset.section;
            showSection(sectionId);
            history.replaceState(null, "", "#" + sectionId);
        });
    });

    window.addEventListener("hashchange", () => {
        showSection(location.hash.substring(1));
    });

    if (location.hash) {
        showSection(location.hash.substring(1));
    }

    const sidebarToggle = document.getElementById("sidebarToggle");
    const detailsLayout = document.getElementById("detailsLayout");

    sidebarToggle.addEventListener("click", () => {
        detailsLayout.classList.toggle("sidebar-collapsed");
    });
</script>
</body>
</html>
