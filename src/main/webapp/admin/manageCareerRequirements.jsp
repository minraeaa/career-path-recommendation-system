<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="java.util.Collections" %>
<%@ page import="com.careerpath.model.Career" %>
<%@ page import="com.careerpath.model.CareerRequirement" %>
<%@ page import="com.careerpath.model.CareerRequirementRule" %>
<%!
    private String esc(Object value) {
        if (value == null) return "";
        return String.valueOf(value).replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }
    private String categoryLabel(String type) {
        if (type == null) return "Other";
        switch (type) {
            case "ACADEMIC": return "Academic Performance";
            case "PERSONAL_SKILL": return "Personal Skills";
            case "TECHNICAL_SKILL": return "Technical Skills";
            case "TOOL": return "Tools";
            default: return type;
        }
    }
    private String categoryClass(String type) {
        if (type == null) return "cr-category-default";
        switch (type) {
            case "ACADEMIC": return "cr-category-academic";
            case "PERSONAL_SKILL": return "cr-category-personal";
            case "TECHNICAL_SKILL": return "cr-category-technical";
            case "TOOL": return "cr-category-tools";
            default: return "cr-category-default";
        }
    }
%>
<%
    List<Career> careers = (List<Career>) request.getAttribute("careers");
    List<CareerRequirement> requirements = (List<CareerRequirement>) request.getAttribute("requirements");
    Map<Integer, CareerRequirementRule> rulesByRequirementId =
            (Map<Integer, CareerRequirementRule>) request.getAttribute("rulesByRequirementId");
    Integer careerId = (Integer) request.getAttribute("selectedCareerId");
    CareerRequirement editing = (CareerRequirement) request.getAttribute("editRequirement");
    CareerRequirementRule editingRule = (CareerRequirementRule) request.getAttribute("editRule");
    String csrfToken = (String) request.getAttribute("csrfToken");
    String adminName = (String) request.getAttribute("adminName");
    if (adminName == null || adminName.isBlank()) adminName = "Administrator";
    String displayName = adminName.trim().split("\\s+")[0];
    String ctx = request.getContextPath();
    int activeCount = request.getAttribute("activeRequirementCount") == null ? 0
            : (Integer) request.getAttribute("activeRequirementCount");
    int inactiveCount = request.getAttribute("inactiveRequirementCount") == null ? 0
            : (Integer) request.getAttribute("inactiveRequirementCount");
    int activeRuleCount = request.getAttribute("activeRuleCount") == null ? 0
            : (Integer) request.getAttribute("activeRuleCount");
    int academicRequirementCount = 0;
    int personalSkillRequirementCount = 0;
    int technicalSkillRequirementCount = 0;
    int toolRequirementCount = 0;
    for (CareerRequirement requirement : requirements == null
            ? Collections.<CareerRequirement>emptyList() : requirements) {
        switch (requirement.getRequirementType()) {
            case "ACADEMIC": academicRequirementCount++; break;
            case "PERSONAL_SKILL": personalSkillRequirementCount++; break;
            case "TECHNICAL_SKILL": technicalSkillRequirementCount++; break;
            case "TOOL": toolRequirementCount++; break;
            default: break;
        }
    }
    if (careers == null || requirements == null || careerId == null) {
        response.sendError(500, "Career requirement data is unavailable.");
        return;
    }
    if (rulesByRequirementId == null) rulesByRequirementId = Collections.emptyMap();
    String selectedCareerName = "";
    for (Career career : careers) {
        if (career.getCareerId() == careerId) selectedCareerName = career.getCareerName();
    }
    String selectedType = editing == null ? "ACADEMIC" : editing.getRequirementType();
    String minValue = editingRule != null && editingRule.getMinValue() != null
            ? editingRule.getMinValue().toPlainString()
            : ("ACADEMIC".equals(selectedType) ? "0.00" : "1.00");
    String maxValue = editingRule != null && editingRule.getMaxValue() != null
            ? editingRule.getMaxValue().toPlainString()
            : ("ACADEMIC".equals(selectedType) ? "4.00" : "5.00");
    String expectedValue = editingRule != null && editingRule.getExpectedValue() != null
            ? editingRule.getExpectedValue()
            : (editing == null ? "" : editing.getRequirementName());
    String requirementName = editing == null ? "" : editing.getRequirementName();
    String[] personalSkillOptions = {
        "Teamwork", "Goal Setting", "Time Management", "Emotional Skills",
        "Interpersonal Communication", "Social Skills", "Leadership", "Problem Solving"
    };
    String editingRequirementId = editing == null
        ? "" : String.valueOf(editing.getRequirementId());
%>

<%
String splitPageMode = request.getParameter("view");

if (splitPageMode == null) {
    splitPageMode = "list";
}
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <style>
      body.split-page-list #requirement-form {
    display: none !important;
}

body.split-page-form .cr-panel:not(#requirement-form) {
    display: none !important;
}

.split-page-action {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    padding: 9px 15px;
    border-radius: 9px;
    background: #4f46e5;
    color: #fff;
    text-decoration: none;
}

.split-page-action:hover {
    filter: brightness(.96);
}

    </style>

    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Manage Career Requirements | Career Path</title>
    <link rel="stylesheet" href="<%= esc(ctx) %>/style.css">
    <link rel="stylesheet" href="<%= esc(ctx) %>/adminDashboard.css">
    <link rel="stylesheet" href="<%= esc(ctx) %>/careerRequirements.css">
    <link rel="stylesheet" href="<%= esc(ctx) %>/adminPageConsistency.css?v=3">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    <style>
        .cr-requirement-filters {
            display: flex;
            flex-wrap: wrap;
            gap: 10px;
            margin: 4px 0 18px;
        }
        .cr-filter-tab {
            display: inline-flex;
            align-items: center;
            gap: 9px;
            padding: 10px 15px;
            border: 1px solid #e9e5f1;
            border-radius: 12px;
            background: #fff;
            color: #6f6a7e;
            font: inherit;
            font-size: 13px;
            font-weight: 600;
            cursor: pointer;
            transition: .18s ease;
        }
        .cr-filter-tab:hover {
            border-color: #c9b9ed;
            color: #7660b5;
            background: #faf8ff;
        }
        .cr-filter-tab.is-active {
            border-color: #d8cdf3;
            background: #f1edfb;
            color: #7259b2;
        }
        .cr-filter-tab-count {
            display: inline-flex;
            min-width: 23px;
            height: 23px;
            align-items: center;
            justify-content: center;
            padding: 0 6px;
            border-radius: 20px;
            background: #f1eff5;
            color: #777184;
            font-size: 11px;
            font-weight: 700;
        }
        .cr-filter-tab.is-active .cr-filter-tab-count {
            background: #fff;
            color: #7259b2;
        }
        .cr-filter-empty {
            display: none;
            text-align: center;
            padding: 28px 16px;
            color: #8a8496;
        }
        @media (max-width: 700px) {
            .cr-requirement-filters { gap: 7px; }
            .cr-filter-tab { padding: 9px 11px; font-size: 12px; }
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
</head>
<body class="dashboard-body admin-body <%= "list".equals(splitPageMode)
    ? "split-page-list"
    : "split-page-form" %>">
<div class="student-dashboard admin-dashboard-layout" id="adminDashboardLayout">
    <aside class="student-sidebar admin-sidebar" id="adminSidebar" aria-label="Admin navigation">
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
                <a href="<%= esc(ctx) %>/admin/career-requirements" class="dashboard-menu-item active" aria-current="page">
                    <i class="bi bi-briefcase"></i><span>Career Requirements</span>
                </a>
                <a href="<%= esc(ctx) %>/admin/learning-resources" class="dashboard-menu-item">
                    <i class="bi bi-journal-bookmark"></i><span>Learning Resources</span>
                </a>
                <a href="<%= esc(ctx) %>/admin/dashboard#career-report" class="dashboard-menu-item">
                    <i class="bi bi-file-earmark"></i><span>Career Report</span>
                </a>
            </nav>
        </div>
        <div class="sidebar-footer">
            <a href="<%= esc(ctx) %>/logout" class="dashboard-menu-item" id="adminLogoutLink">
                <i class="bi bi-box-arrow-right"></i><span>Logout</span>
            </a>
        </div>
    </aside>

    <main class="student-main admin-main">
        <header class="dashboard-header admin-header">
            <div class="dashboard-header-left">
                <button type="button" class="sidebar-toggle" id="sidebarToggle"
                        aria-label="Toggle sidebar" aria-expanded="true">
                    <i class="bi bi-list"></i>
                </button>
                <div>
                    <h1>Manage Career Requirements</h1>
                    <p>Maintain the criteria and evaluation rules used for career recommendations.</p>
                </div>
            </div>
            <div class="dashboard-user admin-account">
                <div class="dashboard-avatar"><i class="bi bi-person-gear"></i></div>
                <div><strong><%= esc(adminName) %></strong><span>Administrator</span></div>
            </div>
        </header>

        <section class="cr-welcome">
            <div>
                <span class="cr-eyebrow">CAREER REQUIREMENTS</span>
                <h2>Career requirement settings</h2>
                <p>Manage academic performance, personal skills, technical skills and tools for each IT career.</p>
            </div>
            <div class="cr-welcome-icon"><i class="bi bi-sliders2"></i></div>
        </section>

        <section class="cr-stat-grid" aria-label="Career requirement summary">
            <article class="cr-stat-card cr-stat-purple">
                <div class="cr-stat-icon"><i class="bi bi-list-check"></i></div>
                <div class="cr-stat-copy"><span>Requirements</span><strong><%= requirements.size() %></strong></div>
            </article>
            <article class="cr-stat-card cr-stat-mint">
                <div class="cr-stat-icon"><i class="bi bi-check-circle"></i></div>
                <div class="cr-stat-copy"><span>Active Requirements</span><strong><%= activeCount %></strong></div>
            </article>
            <article class="cr-stat-card cr-stat-blue">
                <div class="cr-stat-icon"><i class="bi bi-gear-wide-connected"></i></div>
                <div class="cr-stat-copy"><span>Active Evaluation Rules</span><strong><%= activeRuleCount %></strong></div>
            </article>
        </section>

        <% if ("1".equals(request.getParameter("saved"))) { %>
            <div class="cr-alert cr-alert-success"><i class="bi bi-check-circle-fill"></i> Changes saved successfully.</div>
        <% } %>
        <% if ("1".equals(request.getParameter("duplicate"))) { %>
            <div class="cr-alert cr-alert-error">
                <i class="bi bi-exclamation-triangle-fill"></i>
                This requirement already exists for the selected career. Please choose a different requirement.
            </div>
        <% } %>

        <section class="cr-panel cr-career-picker">
            <div class="cr-section-heading">
                <div>
                    <h2>Select IT Career</h2>
                    <p>Choose a career to view and manage its requirements.</p>
                </div>
                <span class="cr-career-count"><%= careers.size() %> careers</span>
            </div>
            <form method="get" action="<%= esc(ctx) %>/admin/career-requirements" class="cr-career-select-form">
                <label for="careerId">Career</label>
                <select id="careerId" name="careerId" onchange="this.form.submit()">
                    <% for (Career career : careers) { %>
                        <option value="<%= career.getCareerId() %>"
                            <%= career.getCareerId() == careerId ? "selected" : "" %>>
                            <%= esc(career.getCareerName()) %>
                        </option>
                    <% } %>
                </select>
                <noscript><button type="submit" class="cr-btn cr-btn-primary">Load Career</button></noscript>
            </form>
            
            <div class="current-career-banner">
    <div class="current-career-icon">
        <i class="bi bi-briefcase-fill"></i>
    </div>

    <div class="current-career-info">
        <span class="current-career-label">CURRENTLY MANAGING</span>
        <strong><%= esc(selectedCareerName) %></strong>
    </div>

    <span class="current-career-status">
        <i class="bi bi-check-circle-fill"></i>
        Selected
    </span>
</div>

        </section>

        <section class="cr-panel" id="requirement-form">
            <div class="cr-section-heading">
                <div>
                    <h2><%= editing == null ? "Add New Requirement" : "Edit Requirement" %></h2>
                    <p>Each requirement is automatically assigned an evaluation rule based on its category.</p>
                </div>
                <a class="cr-btn cr-btn-light" href="<%= esc(ctx) %>/admin/career-requirements?careerId=<%= careerId %>">Cancel</a>
            </div>

            <form method="post" action="<%= esc(ctx) %>/admin/career-requirements" class="cr-form" id="careerRequirementForm">
                <input type="hidden" name="csrfToken" value="<%= esc(csrfToken) %>">
                <input type="hidden" name="careerId" value="<%= careerId %>">
                <input type="hidden" name="action" value="<%= editing == null ? "add" : "update" %>">
                <% if (editing != null) { %>
                    <input type="hidden" name="requirementId" value="<%= editing.getRequirementId() %>">
                <% } %>

                <div class="cr-form-grid">
                    <div class="cr-field">
                        <label for="requirementType">Requirement Category <span>*</span></label>
                        <select id="requirementType" name="requirementType" required>
                            <option value="ACADEMIC" <%= "ACADEMIC".equals(selectedType) ? "selected" : "" %>>Academic Performance</option>
                            <option value="PERSONAL_SKILL" <%= "PERSONAL_SKILL".equals(selectedType) ? "selected" : "" %>>Personal Skills</option>
                            <option value="TECHNICAL_SKILL" <%= "TECHNICAL_SKILL".equals(selectedType) ? "selected" : "" %>>Technical Skills</option>
                            <option value="TOOL" <%= "TOOL".equals(selectedType) ? "selected" : "" %>>Tools</option>
                        </select>
                    </div>
                    <div class="cr-field">
                        <label for="requirementName">Requirement Name <span>*</span></label>
                        <input id="requirementName" name="requirementName" maxlength="150" required
                               value="<%= esc(requirementName) %>"
                               placeholder="e.g. Java, MySQL">
                        <select id="personalSkillSelect" name="requirementName" required disabled>
                            <option value="">Select a personal skill</option>
                            <% for (String skillOption : personalSkillOptions) { %>
                                <option value="<%= esc(skillOption) %>"
                                    <%= skillOption.equals(requirementName) ? "selected" : "" %>>
                                    <%= esc(skillOption) %>
                                </option>
                            <% } %>
                        </select>
                        <small id="requirementNameHint">Enter the requirement name.</small>
                    </div>
                    <div class="cr-field cr-field-full">
                        <label for="description">Description</label>
                        <textarea id="description" name="description" maxlength="500" rows="3"
                                  placeholder="Briefly describe this career requirement"><%= editing == null ? "" : esc(editing.getDescription()) %></textarea>
                    </div>
                </div>

                <div class="cr-rule-editor">
                    <div class="cr-rule-editor-heading">
                        <div>
                            <h3><i class="bi bi-sliders"></i> Evaluation Rule</h3>
                            <p>The matching method is selected automatically based on the requirement category.</p>
                        </div>
                    </div>
                    <div class="cr-form-grid">
                        <div class="cr-field cr-numeric-fields" id="numericRuleFields">
                            <label for="minValue">Minimum Value</label>
                            <input type="number" id="minValue" name="minValue" step="0.01"
                                   min="<%= "ACADEMIC".equals(selectedType) ? "0.00" : "1.00" %>"
                                   max="<%= "ACADEMIC".equals(selectedType) ? "4.00" : "5.00" %>"
                                   value="<%= esc(minValue) %>">
                        </div>
                        <div class="cr-field cr-numeric-fields" id="numericRuleFields2">
                            <label for="maxValue">Maximum Value</label>
                            <input type="number" id="maxValue" name="maxValue" step="0.01"
                                   min="<%= "ACADEMIC".equals(selectedType) ? "0.00" : "1.00" %>"
                                   max="<%= "ACADEMIC".equals(selectedType) ? "4.00" : "5.00" %>"
                                   value="<%= esc(maxValue) %>">
                        </div>
                        <div class="cr-field cr-binary-fields cr-field-full" id="binaryRuleFields">
                            <label for="expectedValue">Expected Value</label>
                            <input type="text" id="expectedValue" name="expectedValue" maxlength="150"
                                   value="<%= esc(expectedValue) %>" placeholder="Defaults to the requirement name">
                            <small>Student skills/tools are checked against this value. Leave blank to use the requirement name.</small>
                        </div>
                    </div>
                    <div class="cr-rule-info" id="ruleInfo"></div>
                </div>

                <div class="cr-form-actions">
                    <button type="submit" class="cr-btn cr-btn-primary">
                        <i class="bi <%= editing == null ? "bi-plus-lg" : "bi-check-lg" %>"></i>
                        <%= editing == null ? "Add Career Requirement" : "Save Changes" %>
                    </button>
                    <% if (editing != null) { %>
                        <a class="cr-btn cr-btn-light" href="<%= esc(ctx) %>/admin/career-requirements?careerId=<%= careerId %>">Cancel</a>
                    <% } %>
                </div>
            </form>
        </section>

        <section class="cr-panel">
            <div class="cr-section-heading">
    <div>
        <h2>Recorded Requirements</h2>
        <p>Review and manage all requirements configured for
            <strong><%= esc(selectedCareerName) %></strong>.
        </p>
    </div>

    <div class="cr-heading-actions">
        <span class="cr-total-pill">
            <%= requirements.size() %> records
        </span>

        <% if ("list".equals(splitPageMode)) { %>
            <a class="split-page-action"
               href="<%= esc(ctx) %>/admin/career-requirements?view=add&careerId=<%= careerId %>">
                <i class="bi bi-plus-lg"></i> Add Requirement
            </a>
        <% } %>
    </div>
</div>

            <div class="cr-requirement-filters" role="group" aria-label="Filter recorded requirements by category">
                <button type="button" class="cr-filter-tab is-active" data-requirement-filter="ALL" aria-pressed="true">
                    All Requirements <span class="cr-filter-tab-count"><%= requirements.size() %></span>
                </button>
                <button type="button" class="cr-filter-tab" data-requirement-filter="ACADEMIC" aria-pressed="false">
                    Academic Performance <span class="cr-filter-tab-count"><%= academicRequirementCount %></span>
                </button>
                <button type="button" class="cr-filter-tab" data-requirement-filter="PERSONAL_SKILL" aria-pressed="false">
                    Personal Skills <span class="cr-filter-tab-count"><%= personalSkillRequirementCount %></span>
                </button>
                <button type="button" class="cr-filter-tab" data-requirement-filter="TECHNICAL_SKILL" aria-pressed="false">
                    Technical Skills <span class="cr-filter-tab-count"><%= technicalSkillRequirementCount %></span>
                </button>
                <button type="button" class="cr-filter-tab" data-requirement-filter="TOOL" aria-pressed="false">
                    Tools <span class="cr-filter-tab-count"><%= toolRequirementCount %></span>
                </button>
            </div>

            <div class="cr-table-wrap">
                <table class="cr-table">
                    <thead>
                        <tr>
                            <th>Category</th>
                            <th>Requirement</th>
                            <th>Evaluation Rule</th>
                            <th>Status</th>
                            <th>Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                    <% if (requirements.isEmpty()) { %>
                        <tr><td colspan="5" class="cr-empty">No requirements have been added for this career yet.</td></tr>
                    <% } else { for (CareerRequirement item : requirements) {
                        CareerRequirementRule rule = rulesByRequirementId.get(item.getRequirementId());
                    %>
                        <tr data-requirement-category="<%= esc(item.getRequirementType()) %>">
                            <td><span class="cr-category-pill <%= categoryClass(item.getRequirementType()) %>"><%= esc(categoryLabel(item.getRequirementType())) %></span></td>
                            <td>
                                <strong class="cr-requirement-name"><%= esc(item.getRequirementName()) %></strong>
                                <% if (item.getDescription() != null && !item.getDescription().isBlank()) { %>
                                    <small class="cr-description"><%= esc(item.getDescription()) %></small>
                                <% } %>
                            </td>
                            <td>
                                <% if (rule == null) { %>
                                    <span class="cr-rule-missing"><i class="bi bi-exclamation-circle"></i> Rule not configured</span>
                                <% } else { %>
                                    <strong class="cr-rule-method"><%= esc(rule.getMatchMethod()) %></strong>
                                    <small class="cr-rule-detail">
                                        <%= esc(rule.getEvaluateType()) %>
                                        <% if ("NORMALIZED_RANGE".equals(rule.getMatchMethod())) { %>
                                            · <%= rule.getMinValue() == null ? "—" : esc(rule.getMinValue().toPlainString()) %>
                                            to <%= rule.getMaxValue() == null ? "—" : esc(rule.getMaxValue().toPlainString()) %>
                                        <% } else { %>
                                            · <%= esc(rule.getExpectedValue()) %>
                                        <% } %>
                                    </small>
                                    <small class="cr-rule-status <%= rule.isActive() ? "is-active" : "is-inactive" %>">
                                        Rule <%= rule.isActive() ? "Active" : "Inactive" %>
                                    </small>
                                <% } %>
                            </td>
                            <td>
                                <span class="cr-status <%= item.isActive() ? "cr-status-active" : "cr-status-inactive" %>">
                                    <%= item.isActive() ? "Active" : "Inactive" %>
                                </span>
                            </td>
                            <td>
                                <div class="cr-actions">
                                    <a class="cr-action-edit" href="<%= esc(ctx) %>/admin/career-requirements?view=edit&careerId=<%= careerId %>&edit=<%= item.getRequirementId() %>">
                                        <i class="bi bi-pencil"></i> Edit
                                    </a>
                                    <form method="post" action="<%= esc(ctx) %>/admin/career-requirements"
                                          onsubmit="return confirm('Change the status of this requirement?');">
                                        <input type="hidden" name="csrfToken" value="<%= esc(csrfToken) %>">
                                        <input type="hidden" name="careerId" value="<%= careerId %>">
                                        <input type="hidden" name="requirementId" value="<%= item.getRequirementId() %>">
                                        <input type="hidden" name="action" value="<%= item.isActive() ? "deactivateRequirement" : "activateRequirement" %>">
                                        <button type="submit" class="<%= item.isActive() ? "cr-action-deactivate" : "cr-action-activate" %>">
                                            <i class="bi <%= item.isActive() ? "bi-pause-circle" : "bi-play-circle" %>"></i>
                                            <%= item.isActive() ? "Deactivate" : "Activate" %>
                                        </button>
                                    </form>
                                    <% if (rule != null) { %>
                                        <form method="post" action="<%= esc(ctx) %>/admin/career-requirements"
                                              onsubmit="return confirm('Change the status of this evaluation rule?');">
                                            <input type="hidden" name="csrfToken" value="<%= esc(csrfToken) %>">
                                            <input type="hidden" name="careerId" value="<%= careerId %>">
                                            <input type="hidden" name="requirementId" value="<%= item.getRequirementId() %>">
                                            <input type="hidden" name="ruleId" value="<%= rule.getRuleId() %>">
                                            <input type="hidden" name="action" value="<%= rule.isActive() ? "deactivateRule" : "activateRule" %>">
                                            <button type="submit" class="cr-action-rule <%= rule.isActive() ? "rule-on" : "rule-off" %>">
                                                <i class="bi bi-gear"></i> Rule <%= rule.isActive() ? "On" : "Off" %>
                                            </button>
                                        </form>
                                    <% } %>
                                </div>
                            </td>
                        </tr>
                    <% } } %>
                        <tr class="cr-filter-empty" id="requirementFilterEmpty">
                            <td colspan="5">There are no requirements in this category for the selected career.</td>
                        </tr>
                    </tbody>
                </table>
            </div>
            <div class="cr-table-note">
                <i class="bi bi-info-circle"></i>
                Deactivated requirements and rules are retained in the database and excluded from recommendation scoring.
            </div>
        </section>

        <footer class="cr-footer">Career Path Recommendation System · Admin Panel</footer>
    </main>
</div>

<div id="existingRequirementsData" hidden>
    <% for (CareerRequirement existing : requirements) { %>
        <span class="existing-requirement"
              data-id="<%= existing.getRequirementId() %>"
              data-type="<%= esc(existing.getRequirementType()) %>"
              data-name="<%= esc(existing.getRequirementName()) %>">
        </span>
    <% } %>
</div>

<script>
document.addEventListener("DOMContentLoaded", function () {
    const layout = document.getElementById("adminDashboardLayout");
    const toggle = document.getElementById("sidebarToggle");
    if (layout && toggle) {
        toggle.addEventListener("click", function () {
            layout.classList.toggle("sidebar-collapsed");
            toggle.setAttribute("aria-expanded", String(!layout.classList.contains("sidebar-collapsed")));
        });
    }

    // Filter the Recorded Requirements table by category without reloading the page.
    const requirementFilterTabs = document.querySelectorAll("[data-requirement-filter]");
    const requirementRows = document.querySelectorAll(".cr-table tbody tr[data-requirement-category]");
    const filterEmptyRow = document.getElementById("requirementFilterEmpty");

    requirementFilterTabs.forEach(function (tab) {
        tab.addEventListener("click", function () {
            const selectedFilter = tab.dataset.requirementFilter;
            let visibleCount = 0;

            requirementFilterTabs.forEach(function (otherTab) {
                const isSelected = otherTab === tab;
                otherTab.classList.toggle("is-active", isSelected);
                otherTab.setAttribute("aria-pressed", String(isSelected));
            });

            requirementRows.forEach(function (row) {
                const matches = selectedFilter === "ALL"
                    || row.dataset.requirementCategory === selectedFilter;
                row.hidden = !matches;
                if (matches) visibleCount++;
            });

            if (filterEmptyRow) {
                filterEmptyRow.style.display = visibleCount === 0 && requirementRows.length > 0
                    ? "table-row" : "none";
            }
        });
    });

    const form = document.getElementById("careerRequirementForm");
    const typeSelect = document.getElementById("requirementType");
    const numericOne = document.getElementById("numericRuleFields");
    const numericTwo = document.getElementById("numericRuleFields2");
    const binaryFields = document.getElementById("binaryRuleFields");
    const minInput = document.getElementById("minValue");
    const maxInput = document.getElementById("maxValue");
    const expectedInput = document.getElementById("expectedValue");
    const nameInput = document.getElementById("requirementName");
    const personalSkillSelect = document.getElementById("personalSkillSelect");
    const hint = document.getElementById("requirementNameHint");
    const info = document.getElementById("ruleInfo");

    function setNumericBounds(minimum, maximum) {
        minInput.min = minimum;
        minInput.max = maximum;
        maxInput.min = minimum;
        maxInput.max = maximum;
    }

    function updateRuleFields() {
        if (!typeSelect) return;
        const type = typeSelect.value;
        const academic = type === "ACADEMIC";
        const personal = type === "PERSONAL_SKILL";
        const numeric = academic || personal;

        numericOne.style.display = numeric ? "block" : "none";
        numericTwo.style.display = numeric ? "block" : "none";
        binaryFields.style.display = numeric ? "none" : "block";

        minInput.required = numeric;
        maxInput.required = numeric;
        minInput.disabled = !numeric;
        maxInput.disabled = !numeric;
        expectedInput.required = !numeric;
        expectedInput.disabled = numeric;

        // Only one requirementName control is enabled and submitted at a time.
        nameInput.style.display = personal ? "none" : "block";
        nameInput.disabled = personal;
        personalSkillSelect.style.display = personal ? "block" : "none";
        personalSkillSelect.disabled = !personal;
        personalSkillSelect.required = personal;
        nameInput.required = !personal;

        if (academic) {
            setNumericBounds("0.00", "4.00");
            if (!minInput.value || minInput.value === "1.00") minInput.value = "0.00";
            if (!maxInput.value || maxInput.value === "5.00") maxInput.value = "4.00";
            nameInput.value = "Academic Performance (CGPA)";
            nameInput.readOnly = true;
            hint.textContent = "Academic requirements use the student's CGPA.";
            info.textContent = "NORMALIZED_RANGE · EVALUATE_TYPE: CGPA · Allowed range: 0.00 to 4.00.";
        } else if (personal) {
            setNumericBounds("1.00", "5.00");
            if (!minInput.value || minInput.value === "0.00") minInput.value = "1.00";
            if (!maxInput.value || maxInput.value === "4.00") maxInput.value = "5.00";
            nameInput.readOnly = false;
            hint.textContent = "Select one of the eight fixed LSAS personal skill categories.";
            info.textContent = "NORMALIZED_RANGE · LSAS score · Allowed range: 1.00 to 5.00.";
        } else if (type === "TECHNICAL_SKILL") {
            nameInput.readOnly = false;
            hint.textContent = "Enter a technical skill, e.g. Java, Backend Development or REST API Integration.";
            if (!expectedInput.value) expectedInput.value = nameInput.value;
            info.textContent = "BINARY_MATCH · EVALUATE_TYPE: TECHNICAL_SKILL · Student has the skill = 1; otherwise = 0.";
        } else {
            nameInput.readOnly = false;
            hint.textContent = "Enter a tool or technology, e.g. Git, MySQL, React or Docker.";
            if (!expectedInput.value) expectedInput.value = nameInput.value;
            info.textContent = "BINARY_MATCH · EVALUATE_TYPE: TOOL · Student has the tool = 1; otherwise = 0.";
        }
        validateNumericRange();
    }

    
function validateNumericRange() {
    if (!minInput || !maxInput || !typeSelect) return true;

    const type = typeSelect.value;

    if (type !== "ACADEMIC" && type !== "PERSONAL_SKILL") {
        minInput.setCustomValidity("");
        maxInput.setCustomValidity("");
        return true;
    }

    // CGPA: 0.00–4.00
    // Personal Skills (LSAS): 1.00–5.00
    const minimum = type === "ACADEMIC" ? 0 : 1;
    const maximum = type === "ACADEMIC" ? 4 : 5;

    const min = Number(minInput.value);
    const max = Number(maxInput.value);

    // Allow whole numbers or decimals with up to 2 decimal places.
    const validFormat = value => /^\d+(\.\d{1,2})?$/.test(value);

    let minMessage = "";
    let maxMessage = "";

    // Validate minimum value
    if (!minInput.value || !validFormat(minInput.value)) {
        minMessage = "Enter a number with no more than two decimal places.";
    } else if (min < minimum || min > maximum) {
        minMessage = "Minimum value must be between "
            + minimum.toFixed(2) + " and " + maximum.toFixed(2) + ".";
    }

    // Validate maximum value
    if (!maxInput.value || !validFormat(maxInput.value)) {
        maxMessage = "Enter a number with no more than two decimal places.";
    } else if (max < minimum || max > maximum) {
        maxMessage = "Maximum value must be between "
            + minimum.toFixed(2) + " and " + maximum.toFixed(2) + ".";
    } else if (
        minInput.value &&
        validFormat(minInput.value) &&
        min >= minimum &&
        min <= maximum &&
        max <= min
    ) {
        maxMessage = "Maximum value must be greater than minimum value.";
    }

    minInput.setCustomValidity(minMessage);
    maxInput.setCustomValidity(maxMessage);

    return !minMessage && !maxMessage;
}

    if (typeSelect) {
        typeSelect.addEventListener("change", updateRuleFields);
        updateRuleFields();
    }
    [minInput, maxInput].forEach(function (input) {
        if (input) {
            input.addEventListener("input", validateNumericRange);
            input.addEventListener("change", validateNumericRange);
        }
    });

    if (nameInput && expectedInput) {
        nameInput.addEventListener("input", function () {
            if (typeSelect.value === "TECHNICAL_SKILL" || typeSelect.value === "TOOL") {
                expectedInput.value = nameInput.value;
            }
        });
    }

    if (form) {
        form.addEventListener("submit", function (event) {
            if (!validateNumericRange()) {
                event.preventDefault();
                if (minInput.validationMessage) minInput.reportValidity();
                else maxInput.reportValidity();
                return;
            }
            if (typeSelect.value === "PERSONAL_SKILL" && !personalSkillSelect.value) {
                event.preventDefault();
                personalSkillSelect.reportValidity();
                return;
            }

            if (!checkDuplicateRequirement()) {
    event.preventDefault();

    const activeInput = typeSelect.value === "PERSONAL_SKILL"
        ? personalSkillSelect
        : nameInput;

    activeInput.reportValidity();
    return;
}
        });
    }

    function checkDuplicateRequirement() {
    const type = typeSelect.value;

    const name = type === "PERSONAL_SKILL"
        ? personalSkillSelect.value.trim()
        : nameInput.value.trim();

    if (!name) return true;

    const editingId = "<%= editingRequirementId %>";

    const existingRequirements = Array.from(
        document.querySelectorAll(".existing-requirement")
    );

    const normalize = value => value.trim().toLowerCase();

    const duplicate = existingRequirements.some(item => {
        const existingId = item.dataset.id;
        const existingType = item.dataset.type;
        const existingName = item.dataset.name;

        // Ignore the current record when editing.
        if (editingId && existingId === editingId) {
            return false;
        }

        // Only compare requirements belonging to the same category.
        if (existingType !== type) {
            return false;
        }

        // Academic Performance can only exist once per career.
        if (type === "ACADEMIC") {
            return true;
        }

        return normalize(existingName) === normalize(name);
    });

    const activeInput = type === "PERSONAL_SKILL"
        ? personalSkillSelect
        : nameInput;

    activeInput.setCustomValidity(
        duplicate
            ? "This requirement already exists for the selected career."
            : ""
    );

    return !duplicate;
}

    // Recheck immediately when the admin changes the category or requirement name.
    if (typeSelect) {
        typeSelect.addEventListener("change", function () {
            nameInput.setCustomValidity("");
            personalSkillSelect.setCustomValidity("");
            checkDuplicateRequirement();
        });
    }
    if (nameInput) {
        nameInput.addEventListener("input", checkDuplicateRequirement);
        nameInput.addEventListener("change", checkDuplicateRequirement);
    }
    if (personalSkillSelect) {
        personalSkillSelect.addEventListener("change", checkDuplicateRequirement);
    }

});
</script>
</body>
</html>
