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
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Manage Career Requirements | Career Path</title>
    <link rel="stylesheet" href="<%= esc(ctx) %>/style.css">
    <link rel="stylesheet" href="<%= esc(ctx) %>/adminDashboard.css">
    <link rel="stylesheet" href="<%= esc(ctx) %>/careerRequirements.css">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
</head>
<body class="dashboard-body admin-body">
<div class="student-dashboard admin-dashboard-layout" id="adminDashboardLayout">
    <aside class="student-sidebar admin-sidebar" id="adminSidebar" aria-label="Admin navigation">
        <div>
            <div class="dashboard-brand">
                <div class="dashboard-logo"><i class="bi bi-stars"></i></div>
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
                <a href="<%= esc(ctx) %>/admin/dashboard#learning-resources" class="dashboard-menu-item">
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
                <% if (editing != null) { %>
                    <a class="cr-btn cr-btn-light" href="<%= esc(ctx) %>/admin/career-requirements?careerId=<%= careerId %>">Cancel edit</a>
                <% } %>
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
                               list="personalSkillOptions"
                               value="<%= editing == null ? "" : esc(editing.getRequirementName()) %>"
                               placeholder="e.g. Java, Teamwork, MySQL">
                        <datalist id="personalSkillOptions">
                            <option value="Teamwork"></option>
                            <option value="Problem Solving"></option>
                            <option value="Interpersonal Communication"></option>
                        </datalist>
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
                            <input type="number" id="minValue" name="minValue" step="0.01" value="<%= esc(minValue) %>">
                        </div>
                        <div class="cr-field cr-numeric-fields" id="numericRuleFields2">
                            <label for="maxValue">Maximum Value</label>
                            <input type="number" id="maxValue" name="maxValue" step="0.01" value="<%= esc(maxValue) %>">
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
                        <%= editing == null ? "Add Requirement" : "Save Changes" %>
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
                    <p>Review and manage all requirements configured for <strong><%= esc(selectedCareerName) %></strong>.</p>
                </div>
                <span class="cr-total-pill"><%= requirements.size() %> records</span>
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
                        <tr>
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
                                    <a class="cr-action-edit" href="<%= esc(ctx) %>/admin/career-requirements?careerId=<%= careerId %>&edit=<%= item.getRequirementId() %>#requirement-form">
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

    const typeSelect = document.getElementById("requirementType");
    const numericOne = document.getElementById("numericRuleFields");
    const numericTwo = document.getElementById("numericRuleFields2");
    const binaryFields = document.getElementById("binaryRuleFields");
    const minInput = document.getElementById("minValue");
    const maxInput = document.getElementById("maxValue");
    const expectedInput = document.getElementById("expectedValue");
    const nameInput = document.getElementById("requirementName");
    const hint = document.getElementById("requirementNameHint");
    const info = document.getElementById("ruleInfo");

    function updateRuleFields() {
        if (!typeSelect) return;
        const type = typeSelect.value;
        const numeric = type === "ACADEMIC" || type === "PERSONAL_SKILL";
        numericOne.style.display = numeric ? "block" : "none";
        numericTwo.style.display = numeric ? "block" : "none";
        binaryFields.style.display = numeric ? "none" : "block";
        minInput.required = numeric;
        maxInput.required = numeric;
        expectedInput.required = !numeric;

        if (type === "ACADEMIC") {
            if (!minInput.value || minInput.value === "1.00") minInput.value = "0.00";
            if (!maxInput.value || maxInput.value === "5.00") maxInput.value = "4.00";
            nameInput.value = "Academic Performance (CGPA)";
            nameInput.readOnly = true;
            hint.textContent = "Academic requirements use the student's CGPA.";
            info.textContent = "NORMALIZED_RANGE · EVALUATE_TYPE: CGPA · Default range: 0.00 to 4.00";
        } else if (type === "PERSONAL_SKILL") {
            if (!minInput.value || minInput.value === "0.00") minInput.value = "1.00";
            if (!maxInput.value || maxInput.value === "4.00") maxInput.value = "5.00";
            nameInput.readOnly = false;
            hint.textContent = "Supported LSAS categories: Teamwork, Problem Solving, Interpersonal Communication.";
            info.textContent = "NORMALIZED_RANGE · LSAS score · Default range: 1.00 to 5.00";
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
    }

    if (typeSelect) {
        typeSelect.addEventListener("change", updateRuleFields);
        updateRuleFields();
    }
    if (nameInput && expectedInput) {
        nameInput.addEventListener("input", function () {
            if (typeSelect.value === "TECHNICAL_SKILL" || typeSelect.value === "TOOL") {
                expectedInput.value = nameInput.value;
            }
        });
    }
});
</script>
</body>
</html>
