<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%@ page import="com.careerpath.model.LearningResource" %>

<%!
    private String esc(Object value) {
        if (value == null) return "";
        return String.valueOf(value).replace("&", "&amp;")
                .replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    private String typeLabel(String value) {
        if (value == null || value.isBlank()) return "Other";
        String lower = value.toLowerCase(java.util.Locale.ROOT);
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }
%>
<%
    String ctx = request.getContextPath();
    List<LearningResource> resources = (List<LearningResource>) request.getAttribute("resources");
    if (resources == null) resources = java.util.Collections.emptyList();
    LearningResource editResource = (LearningResource) request.getAttribute("editResource");
    String adminName = (String) request.getAttribute("adminName");
    if (adminName == null || adminName.isBlank()) adminName = "Administrator";
    String displayName = adminName.trim().split("\\s+")[0];
    String csrfToken = (String) request.getAttribute("csrfToken");
    String flashMessage = (String) request.getAttribute("flashMessage");
    String flashType = (String) request.getAttribute("flashType");
    if (flashType == null) flashType = "success";
    int activeCount = request.getAttribute("activeCount") == null ? 0 : (Integer) request.getAttribute("activeCount");
    int inactiveCount = request.getAttribute("inactiveCount") == null ? 0 : (Integer) request.getAttribute("inactiveCount");
    SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy");
    boolean editing = editResource != null;
    int courseCount = 0, tutorialCount = 0, videoCount = 0, otherCount = 0;
    for (LearningResource item : resources) {
        String type = item.getResourceType() == null ? "" : item.getResourceType().toUpperCase(java.util.Locale.ROOT);
        if ("COURSE".equals(type)) courseCount++;
        else if ("TUTORIAL".equals(type)) tutorialCount++;
        else if ("VIDEO".equals(type)) videoCount++;
        else otherCount++;
    }


    String splitPageMode = (String) request.getAttribute("splitPageMode");

if (splitPageMode == null) {
    splitPageMode = request.getParameter("view");
}

if (splitPageMode == null) {
    splitPageMode = "list";
}

%>

<!DOCTYPE html>
<html lang="en">
<head>
    <style>
    body.split-page-list .learning-admin-grid {
        display: none !important;
    }

    body.split-page-form .learning-library-panel {
        display: none !important;
    }

    .split-page-action {
        display: inline-flex;
        align-items: center;
        gap: 8px;
        padding: 9px 15px;
        border-radius: 9px;
        background: #4f46e5;
        color: #fff !important;
        text-decoration: none;
        font-weight: 600;
        font-size: 13px;
        margin: 10px 0 16px;
    }

    .split-page-action:hover {
        filter: brightness(.96);
    }

    .learning-heading-actions,
.cr-heading-actions {
    display: flex;
    align-items: center;
    gap: 12px;
    flex-wrap: wrap;
}

.learning-heading-actions .split-page-action,
.cr-heading-actions .split-page-action {
    margin: 0;
    white-space: nowrap;
}

</style>

    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Manage Learning Resources | Career Path</title>
    <link rel="stylesheet" href="<%= esc(ctx) %>/style.css">
    <link rel="stylesheet" href="<%= esc(ctx) %>/adminDashboard.css">
    <link rel="stylesheet" href="<%= esc(ctx) %>/adminPageConsistency.css">
    <link rel="stylesheet" href="<%= esc(ctx) %>/learningResources.css">
<link rel="stylesheet" href="<%= esc(ctx) %>/adminPageConsistency.css?v=2">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
</head>
<body class="dashboard-body admin-body <%= "list".equals(splitPageMode) ? "split-page-list" : "split-page-form" %>">
<div class="student-dashboard admin-dashboard-layout" id="adminDashboardLayout">
    <aside class="student-sidebar admin-sidebar" aria-label="Admin navigation">
        <div>
            <div class="dashboard-brand">
                <div class="dashboard-logo dashboard-logo-image">
                    <img src="<%= esc(ctx) %>/image/logo.png" alt="Career Path" class="dashboard-logo-img">
                </div>
                <div><h2>Career Path</h2></div>
            </div>
            <p class="sidebar-label">ADMIN PANEL</p>
                        <nav class="dashboard-menu">
                <a href="<%= esc(ctx) %>/admin/dashboard" class="dashboard-menu-item">
                    <i class="bi bi-grid"></i><span>Dashboard</span>
                </a>
                <a href="<%= esc(ctx) %>/admin/assessment-questions" class="dashboard-menu-item">
                    <i class="bi bi-clipboard-check"></i><span>Assessment Questions</span>
                </a>
                <a href="<%= esc(ctx) %>/admin/career-requirements" class="dashboard-menu-item">
                    <i class="bi bi-briefcase"></i><span>Career Requirements</span>
                </a>
                <a href="<%= esc(ctx) %>/admin/learning-resources" class="dashboard-menu-item active" aria-current="page">
                    <i class="bi bi-journal-bookmark"></i><span>Learning Resources</span>
                </a>
                <a href="<%= esc(ctx) %>/admin/dashboard#career-report" class="dashboard-menu-item">
                    <i class="bi bi-file-earmark"></i><span>Career Report</span>
                </a>
            </nav>
        </div>
        <div class="sidebar-footer">
            <a href="<%= esc(ctx) %>/logout" class="dashboard-menu-item">
                <i class="bi bi-box-arrow-right"></i><span>Logout</span>
            </a>
        </div>
    </aside>

    <main class="student-main admin-main learning-admin-main">
        <header class="dashboard-header admin-header">
            <div class="dashboard-header-left">
                <button type="button" class="sidebar-toggle" id="sidebarToggle" aria-label="Toggle sidebar" aria-expanded="true">
                    <i class="bi bi-list"></i>
                </button>
                <div>
                    <h1>Manage Learning Resources</h1>
                    <p>Add and maintain shared learning materials for students and graduates.</p>
                </div>
            </div>
            <div class="dashboard-user admin-account">
                <div class="dashboard-avatar"><i class="bi bi-person-gear"></i></div>
                <div><strong><%= esc(adminName) %></strong><span>Administrator</span></div>
            </div>
        </header>

        <section class="cr-welcome">
            <div>
                <span class="cr-eyebrow">LEARNING RESOURCES</span>
                <h2>Learning resource settings</h2>
                <p>Manage courses, tutorials, videos and other learning materials that support students in developing their IT skills.</p>
            </div>
            <div class="cr-welcome-icon"><i class="bi bi-journal-richtext"></i></div>
        </section>

        <section class="cr-stat-grid" aria-label="Learning resource summary">
            <article class="cr-stat-card cr-stat-purple">
                <div class="cr-stat-icon"><i class="bi bi-collection"></i></div>
                <div class="cr-stat-copy"><span>Total Resources</span><strong><%= resources.size() %></strong></div>
            </article>
            <article class="cr-stat-card cr-stat-mint">
                <div class="cr-stat-icon"><i class="bi bi-check-circle"></i></div>
                <div class="cr-stat-copy"><span>Active Resources</span><strong><%= activeCount %></strong></div>
            </article>
            <article class="cr-stat-card cr-stat-blue">
                <div class="cr-stat-icon"><i class="bi bi-pause-circle"></i></div>
                <div class="cr-stat-copy"><span>Inactive Resources</span><strong><%= inactiveCount %></strong></div>
            </article>
        </section>

        <% if (flashMessage != null && !flashMessage.isBlank()) { %>
            <div class="learning-alert <%= "error".equals(flashType) ? "learning-alert-error" : "learning-alert-success" %>" role="status">
                <i class="bi <%= "error".equals(flashType) ? "bi-exclamation-circle" : "bi-check-circle" %>"></i>
                <span><%= esc(flashMessage) %></span>
            </div>
        <% } %>

        <section class="learning-info-note">
            <i class="bi bi-info-circle-fill"></i>
            <p><strong>Shared resource library:</strong> Resources are not assigned to a specific career. They are available to all students and graduates. The related skill tag helps the Learning Suggestion feature match a resource to a student's identified skill gap.</p>
        </section>

        <section class="learning-admin-grid">
            <article class="learning-panel learning-form-panel">
                <div class="learning-panel-heading">
                    <div>
                        <span class="learning-eyebrow"><%= editing ? "UPDATE RESOURCE" : "RESOURCE DETAILS" %></span>
                        <h2><%= editing ? "Edit Learning Resource" : "Add New Resource" %></h2>
                        <p><%= editing ? "Update the selected learning material." : "Add a useful learning material to the shared library." %></p>
                    </div>
                    <span class="learning-heading-icon"><i class="bi <%= editing ? "bi-pencil-square" : "bi-plus-lg" %>"></i></span>
                </div>

                <form method="post" action="<%= esc(ctx) %>/admin/learning-resources" class="learning-resource-form">
                    <input type="hidden" name="csrfToken" value="<%= esc(csrfToken) %>">
                    <input type="hidden" name="action" value="<%= editing ? "update" : "add" %>">
                    <% if (editing) { %>
                        <input type="hidden" name="resourceId" value="<%= editResource.getResourceId() %>">
                    <% } %>

                    <div class="learning-form-field">
                        <label for="resourceTitle">Resource Title <span>*</span></label>
                        <input type="text" id="resourceTitle" name="title" maxlength="200" required
                               placeholder="e.g. Java Programming for Beginners"
                               value="<%= editing ? esc(editResource.getTitle()) : "" %>">
                    </div>

                    <div class="learning-form-field">
                        <label for="resourceProvider">Provider</label>
                        <input type="text" id="resourceProvider" name="provider" maxlength="150"
                               placeholder="e.g. W3Schools, freeCodeCamp, Cisco"
                               value="<%= editing ? esc(editResource.getProvider()) : "" %>">
                    </div>

                    <div class="learning-form-row">
                        <div class="learning-form-field">
                            <label for="resourceType">Resource Type <span>*</span></label>
                            <select id="resourceType" name="resourceType" required>
                                <option value="">Select type</option>
                                <% String currentType = editing ? editResource.getResourceType() : ""; %>
                                <option value="COURSE" <%= "COURSE".equalsIgnoreCase(currentType) ? "selected" : "" %>>Course</option>
                                <option value="TUTORIAL" <%= "TUTORIAL".equalsIgnoreCase(currentType) ? "selected" : "" %>>Tutorial</option>
                                <option value="VIDEO" <%= "VIDEO".equalsIgnoreCase(currentType) ? "selected" : "" %>>Video</option>
                                <option value="OTHER" <%= "OTHER".equalsIgnoreCase(currentType) ? "selected" : "" %>>Other</option>
                            </select>
                        </div>
                        <div class="learning-form-field">
                            <label for="skillName">Related Skill <span>*</span></label>
                            <input type="text" id="skillName" name="skillName" maxlength="150" required
                                   placeholder="e.g. Java, HTML, Communication"
                                   value="<%= editing ? esc(editResource.getSkillName()) : "" %>">
                        </div>
                    </div>
                    <p class="learning-field-help">This is a skill tag, not a career assignment. Use the same skill wording used in Career Requirements where possible.</p>

                    <div class="learning-form-field">
                        <label for="resourceDescription">Description</label>
                        <textarea id="resourceDescription" name="description" rows="4" maxlength="10000"
                                  placeholder="Briefly describe what students can learn from this resource."><%= editing ? esc(editResource.getDescription()) : "" %></textarea>
                    </div>

                    <div class="learning-form-field">
                        <label for="resourceUrl">Resource URL</label>
                        <input type="url" id="resourceUrl" name="resourceUrl" maxlength="1000"
                               placeholder="https://example.com/learning-resource"
                               value="<%= editing ? esc(editResource.getResourceUrl()) : "" %>">
                        <small>Use a valid http:// or https:// link. The URL can be left blank if the material has no online link.</small>
                    </div>

                    <div class="learning-form-actions">
                        <button type="submit" class="learning-primary-btn">
                            <i class="bi <%= editing ? "bi-save" : "bi-plus-circle" %>"></i>
                            <%= editing ? "Save Changes" : "Add Learning Resource" %>
                        </button>
                        <a href="<%= esc(ctx) %>/admin/learning-resources" class="learning-secondary-btn">Cancel</a>
                    </div>
                </form>
            </article>

            <article class="learning-panel learning-guidance-panel">
                <div class="learning-panel-heading">
                    <div><span class="learning-eyebrow">ADMIN GUIDE</span><h2>Resource Guidelines</h2></div>
                    <span class="learning-heading-icon"><i class="bi bi-lightbulb"></i></span>
                </div>
                <div class="learning-guide-item">
                    <span><i class="bi bi-link-45deg"></i></span>
                    <div><strong>Use trusted sources</strong><p>Choose reliable courses, tutorials and videos.</p></div>
                </div>
                <div class="learning-guide-item">
                    <span><i class="bi bi-tags"></i></span>
                    <div><strong>Use clear skill tags</strong><p>For example: Java, Python, HTML, CSS, SQL or Communication.</p></div>
                </div>
                <div class="learning-guide-item">
                    <span><i class="bi bi-people"></i></span>
                    <div><strong>Keep resources general</strong><p>Do not assign a resource to a particular career. The same library can support different students.</p></div>
                </div>
                <div class="learning-guide-item">
                    <span><i class="bi bi-toggle-on"></i></span>
                    <div><strong>Deactivate instead of deleting</strong><p>Inactive resources are retained in the database and are no longer offered in learning suggestions.</p></div>
                </div>
            </article>
        </section>

        <section class="learning-panel learning-library-panel">
            <div class="learning-panel-heading learning-library-heading">
    <div>
        <span class="learning-eyebrow">RESOURCE CATALOGUE</span>
        <h2>Recorded Learning Resources</h2>
        <p>Review and manage all learning materials in the shared resource library.</p>
    </div>

    <div class="learning-heading-actions">
        <span class="learning-count-pill">
            <i class="bi bi-collection"></i> <%= resources.size() %> records
        </span>

        <% if ("list".equals(splitPageMode)) { %>
            <a class="split-page-action"
               href="<%= esc(ctx) %>/admin/learning-resources?view=add">
                <i class="bi bi-plus-lg"></i> Add Resource
            </a>
        <% } %>
    </div>
</div>

            <% if (!resources.isEmpty()) { %>
                <div class="learning-resource-filters" role="group" aria-label="Filter learning resources">
                    <button type="button" class="learning-filter-tab is-active" data-filter="all">All Resources <span><%= resources.size() %></span></button>
                    <button type="button" class="learning-filter-tab" data-filter="COURSE">Courses <span><%= courseCount %></span></button>
                    <button type="button" class="learning-filter-tab" data-filter="TUTORIAL">Tutorials <span><%= tutorialCount %></span></button>
                    <button type="button" class="learning-filter-tab" data-filter="VIDEO">Videos <span><%= videoCount %></span></button>
                    <button type="button" class="learning-filter-tab" data-filter="OTHER">Other <span><%= otherCount %></span></button>
                </div>
            <% } %>

            <% if (resources.isEmpty()) { %>
                <div class="learning-empty-state">
                    <div><i class="bi bi-journal-plus"></i></div>
                    <h3>No learning resources yet</h3>
                    <p>Use the form above to add the first resource to the shared library.</p>
                </div>
            <% } else { %>
                <div class="learning-table-wrap">
                    <table class="learning-resource-table">
                        <thead>
                            <tr>
                                <th>Resource</th>
                                <th>Type</th>
                                <th>Related Skill</th>
                                <th>Added</th>
                                <th>Status</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                        <% for (LearningResource resource : resources) { %>
                            <tr data-resource-type="<%= esc(resource.getResourceType() == null ? "OTHER" : resource.getResourceType().toUpperCase(java.util.Locale.ROOT)) %>">
                                <td class="learning-resource-title-cell">
                                    <strong><%= esc(resource.getTitle()) %></strong>
                                    <% if (resource.getProvider() != null && !resource.getProvider().isBlank()) { %><small>Provider: <%= esc(resource.getProvider()) %></small><% } %>
                                    <% if (resource.getDescription() != null && !resource.getDescription().isBlank()) { %>
                                        <small><%= esc(resource.getDescription()) %></small>
                                    <% } %>
                                    <% if (resource.getResourceUrl() != null && !resource.getResourceUrl().isBlank()) { %>
                                        <a class="learning-open-link" href="<%= esc(resource.getResourceUrl()) %>" target="_blank" rel="noopener noreferrer">
                                            Open resource <i class="bi bi-box-arrow-up-right"></i>
                                        </a>
                                    <% } %>
                                </td>
                                <td><span class="learning-type-pill"><%= esc(typeLabel(resource.getResourceType())) %></span></td>
                                <td><span class="learning-skill-tag"><%= esc(resource.getSkillName()) %></span></td>
                                <td class="learning-date-cell"><%= resource.getCreatedAt() == null ? "—" : dateFormat.format(resource.getCreatedAt()) %></td>
                                <td>
                                    <% if (resource.isActive()) { %>
                                        <span class="learning-status active"><i class="bi bi-check-circle-fill"></i> Active</span>
                                    <% } else { %>
                                        <span class="learning-status inactive"><i class="bi bi-pause-circle-fill"></i> Inactive</span>
                                    <% } %>
                                </td>
                                <td>
                                    <div class="learning-row-actions">
                                        <a class="learning-edit-btn" href="<%= esc(ctx) %>/admin/learning-resources?view=edit&edit=<%= resource.getResourceId() %>" title="Edit resource" aria-label="Edit <%= esc(resource.getTitle()) %>">
                                            <i class="bi bi-pencil-square"></i><span>Edit</span>
                                        </a>
                                        
                                        <form method="post"
      action="<%= esc(ctx) %>/admin/learning-resources"
      onsubmit="return confirm(this.dataset.confirmMessage);"
      data-confirm-message="<%= resource.isActive() ? "Are you sure you want to deactivate this resource?" : "Are you sure you want to activate this resource?" %>">

                                            <input type="hidden" name="csrfToken" value="<%= esc(csrfToken) %>">
                                            <input type="hidden" name="resourceId" value="<%= resource.getResourceId() %>">
                                            <input type="hidden" name="action" value="<%= resource.isActive() ? "deactivate" : "activate" %>">
                                            <% if (resource.isActive()) { %>
                                                <button type="submit" class="learning-deactivate-btn" title="Deactivate resource" aria-label="Deactivate <%= esc(resource.getTitle()) %>"><i class="bi bi-pause-circle"></i><span>Deactivate</span></button>
                                            <% } else { %>
                                                <button type="submit" class="learning-activate-btn" title="Activate resource" aria-label="Activate <%= esc(resource.getTitle()) %>"><i class="bi bi-play-circle"></i><span>Activate</span></button>
                                            <% } %>
                                        </form>
                                    </div>
                                </td>
                            </tr>
                        <% } %>
                        </tbody>
                    </table>
                </div>
            <% } %>
        </section>

                <p class="learning-footer-note">
            <i class="bi bi-shield-check"></i>
            Resource records are retained when deactivated.
            Only active resources are used by the Learning Suggestion feature.
        </p>

    </main>
</div>

<script>
    const adminLayout = document.getElementById("adminDashboardLayout");
    const sidebarButton = document.getElementById("sidebarToggle");

    if (adminLayout && sidebarButton) {
        sidebarButton.onclick = function () {
            adminLayout.classList.toggle("sidebar-collapsed");
        };
    }

    // Resource category filters (presentation only; records remain stored).
    const resourceFilterButtons = document.querySelectorAll(".learning-filter-tab");
    const resourceRows = document.querySelectorAll(".learning-resource-table tbody tr[data-resource-type]");
    resourceFilterButtons.forEach(function (button) {
        button.addEventListener("click", function () {
            const selected = button.dataset.filter;
            resourceFilterButtons.forEach(function (item) {
                item.classList.toggle("is-active", item === button);
            });
            resourceRows.forEach(function (row) {
                row.hidden = selected !== "all" && row.dataset.resourceType !== selected;
            });
        });
    });
</script>

</body>
</html>