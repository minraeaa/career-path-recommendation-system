<%@ page import="java.util.Map" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.ArrayList" %>
<%@ page import="java.util.LinkedHashMap" %>
<%@ page import="java.util.Arrays" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.careerpath.model.AssessmentQuestion" %>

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
    String ctx = request.getContextPath();

    List<AssessmentQuestion> questions =
            (List<AssessmentQuestion>) request.getAttribute("questions");

    AssessmentQuestion selectedQuestion =
            (AssessmentQuestion) request.getAttribute("selectedQuestion");

    String adminName = (String) request.getAttribute("adminName");

    if (adminName == null || adminName.isBlank()) {
        adminName = "Admin";
    }

    String status = request.getParameter("status");
    String errorMessage = (String) request.getAttribute("errorMessage");

    int activeCount = 0;
    int inactiveCount = 0;

    if (questions != null) {
        for (AssessmentQuestion question : questions) {
            if (question.isActive()) {
                activeCount++;
            } else {
                inactiveCount++;
            }
        }
    }

    // Group assessment questions by personal skill category
Map<String, List<AssessmentQuestion>> questionsByCategory =
        new LinkedHashMap<>();

List<String> categoryOrder = Arrays.asList(
    "Teamwork",
    "Goal Setting",
    "Time Management",
    "Emotional Skills",
    "Social Skills",
    "Leadership",
    "Problem Solving",
    "Interpersonal Communication"
);

// Initialise all categories
for (String category : categoryOrder) {
    questionsByCategory.put(category, new ArrayList<>());
}

// Put each question into its category
if (questions != null) {
    for (AssessmentQuestion question : questions) {

        String category = question.getSkillCategory();

        if (category == null || category.trim().isEmpty()) {
            category = "Other";
        }

        if (!questionsByCategory.containsKey(category)) {
            questionsByCategory.put(category, new ArrayList<>());
        }

        questionsByCategory.get(category).add(question);
    }
}

// Assign colours to each category
Map<String, String> categoryColors = new LinkedHashMap<>();

categoryColors.put("Teamwork", "category-teamwork");
categoryColors.put("Goal Setting", "category-goal");
categoryColors.put("Time Management", "category-time");
categoryColors.put("Emotional Skills", "category-emotional");
categoryColors.put("Social Skills", "category-social");
categoryColors.put("Leadership", "category-leadership");
categoryColors.put("Problem Solving", "category-problem");
categoryColors.put("Interpersonal Communication", "category-communication");
categoryColors.put("Other", "category-default");

    String displayName = adminName.trim().split("\\s+")[0];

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
    body.split-page-list #question-form {
        display: none !important;
    }

    body.split-page-form .aq-panel:not(#question-form) {
        display: none !important;
    }

    body.split-page-form .cr-stat-grid,
    body.split-page-form .cr-welcome {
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
    }

    .split-page-action:hover {
        filter: brightness(.96);
    }
</style>

    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Manage Assessment Questions | Career Path</title>

    <link rel="stylesheet" href="<%= esc(ctx) %>/style.css">
    <link rel="stylesheet" href="<%= esc(ctx) %>/adminDashboard.css">
    
    <link rel="stylesheet" href="<%= esc(ctx) %>/assessmentQuestions.css">
    <link rel="stylesheet" href="<%= esc(ctx) %>/adminPageConsistency.css?v=3">
    

    <link rel="stylesheet"
          href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
</head>

<script>
document.addEventListener("DOMContentLoaded", function () {

    const tabs = document.querySelectorAll(".skill-tab");
    const panels = document.querySelectorAll(".skill-panel");

    tabs.forEach(function (tab) {

        tab.addEventListener("click", function () {

            const targetPanel = tab.getAttribute("data-panel");

            // Remove active state from all tabs
            tabs.forEach(function (item) {
                item.classList.remove("active");
                item.setAttribute("aria-selected", "false");
            });

            // Hide all category panels
            panels.forEach(function (panel) {
                panel.classList.remove("active");
            });

            // Activate clicked tab
            tab.classList.add("active");
            tab.setAttribute("aria-selected", "true");

            // Display the selected category
            const selectedPanel = document.getElementById(targetPanel);

            if (selectedPanel) {
                selectedPanel.classList.add("active");
            }

        });

    });

    // Hamburger menu - collapse and expand sidebar
const menuButton = document.getElementById("sidebarToggle");
const dashboardLayout = document.getElementById("adminDashboardLayout");

if (menuButton && dashboardLayout) {
    menuButton.addEventListener("click", function () {
        const isCollapsed = dashboardLayout.classList.toggle("sidebar-collapsed");
        menuButton.setAttribute("aria-expanded", String(!isCollapsed));
        menuButton.setAttribute(
            "aria-label",
            isCollapsed ? "Expand sidebar" : "Collapse sidebar"
        );
    });
}

});
</script>

<body class="dashboard-body admin-body <%= "list".equals(splitPageMode) ? "split-page-list" : "split-page-form" %>">

<div class="student-dashboard admin-dashboard-layout"
     id="adminDashboardLayout">

    <!-- SIDEBAR -->
    <aside class="student-sidebar admin-sidebar">

        <div>
            <div class="dashboard-brand">
                <div class="dashboard-logo dashboard-logo-image">
                    <img src="<%= esc(ctx) %>/image/logo.png" alt="Career Path" class="dashboard-logo-img">
                </div>

                <div>
                    <h2>Career Path</h2>
                </div>
            </div>

            <p class="sidebar-label">ADMIN PANEL</p>

                        <nav class="dashboard-menu">
                <a href="<%= esc(ctx) %>/admin/dashboard" class="dashboard-menu-item">
                    <i class="bi bi-grid"></i><span>Dashboard</span>
                </a>
                <a href="<%= esc(ctx) %>/admin/assessment-questions" class="dashboard-menu-item active" aria-current="page">
                    <i class="bi bi-clipboard-check"></i><span>Assessment Questions</span>
                </a>
                <a href="<%= esc(ctx) %>/admin/career-requirements" class="dashboard-menu-item">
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
            <a href="<%= esc(ctx) %>/logout"
               class="dashboard-menu-item">
                <i class="bi bi-box-arrow-right"></i>
                <span>Logout</span>
            </a>
        </div>

    </aside>

    <!-- MAIN CONTENT -->
    <main class="student-main admin-main">

        <header class="dashboard-header admin-header">

            <div class="dashboard-header-left">

                <button type="button"
        class="sidebar-toggle"
        id="sidebarToggle"
        aria-label="Toggle sidebar"
        aria-expanded="true">

    <i class="bi bi-list"></i>

</button>

                <div>
                    <h1>Manage Assessment Questions</h1>
                    <p>Manage questions used in the Personal Skills Assessment.</p>
                </div>

            </div>

            <div class="dashboard-user admin-account">
                <div class="dashboard-avatar">
                    <i class="bi bi-person-gear"></i>
                </div>

                <div>
                    <strong><%= esc(adminName) %></strong>
                    <small>Administrator</small>
                </div>
            </div>

        </header>

        <section class="cr-welcome">
            <div>
                <span class="cr-eyebrow">ASSESSMENT QUESTIONS</span>
                <h2>Assessment question settings</h2>
                <p>Manage the questions used to evaluate students' personal skills and competencies.</p>
            </div>
            <div class="cr-welcome-icon"><i class="bi bi-clipboard-check"></i></div>
        </section>
                <section class="cr-stat-grid" aria-label="Assessment question summary">
            <article class="cr-stat-card cr-stat-purple">
                <div class="cr-stat-icon"><i class="bi bi-card-list"></i></div>
                <div class="cr-stat-copy"><span>Total Questions</span><strong><%= questions == null ? 0 : questions.size() %></strong></div>
            </article>
            <article class="cr-stat-card cr-stat-mint">
                <div class="cr-stat-icon"><i class="bi bi-check-circle"></i></div>
                <div class="cr-stat-copy"><span>Active Questions</span><strong><%= activeCount %></strong></div>
            </article>
            <article class="cr-stat-card cr-stat-blue">
                <div class="cr-stat-icon"><i class="bi bi-pause-circle"></i></div>
                <div class="cr-stat-copy"><span>Inactive Questions</span><strong><%= inactiveCount %></strong></div>
            </article>
        </section>

        <!-- FEEDBACK MESSAGES -->
        <%
            if ("added".equals(status)) {
        %>
            <div class="aq-alert aq-success">
                <i class="bi bi-check-circle"></i>
                Assessment question added successfully.
            </div>
        <%
            } else if ("updated".equals(status)) {
        %>
            <div class="aq-alert aq-success">
                <i class="bi bi-check-circle"></i>
                Assessment question updated successfully.
            </div>
        <%
            } else if ("deactivated".equals(status)) {
        %>
            <div class="aq-alert aq-success">
                <i class="bi bi-check-circle"></i>
                Assessment question deactivated successfully.
            </div>
        <%
            } else if ("activated".equals(status)) {
        %>
            <div class="aq-alert aq-success">
                <i class="bi bi-check-circle"></i>
                Assessment question activated successfully.
            </div>
        <%
            } else if ("invalid".equals(status)) {
        %>
            <div class="aq-alert aq-error">
                <i class="bi bi-exclamation-circle"></i>
                Please check your input and try again.
            </div>
        <%
            } else if ("failed".equals(status)) {
        %>
            <div class="aq-alert aq-error">
                <i class="bi bi-exclamation-circle"></i>
                The operation could not be completed. Please try again.
            </div>
        <%
            }

            if (errorMessage != null) {
        %>
            <div class="aq-alert aq-error">
                <i class="bi bi-exclamation-circle"></i>
                <%= esc(errorMessage) %>
            </div>
        <%
            }
        %>

        <!-- QUESTION LIST -->
        <section class="cr-panel aq-panel">

            <div class="aq-panel-heading">

                <div>
                    <h2>Assessment Question List</h2>
                    <p>View and manage all assessment questions.</p>
                </div>

                <div class="cr-heading-actions">
                    <span class="aq-count">
                        <%= questions == null ? 0 : questions.size() %> Questions
                    </span>
                    <% if ("list".equals(splitPageMode)) { %>
                    <a class="split-page-action" href="<%= esc(ctx) %>/admin/assessment-questions?view=add"><i class="bi bi-plus-lg"></i> Add Assessment Question</a>
                    <% } %>
                </div>

            </div>

            <!-- PERSONAL SKILL CATEGORY TABS -->
<div class="skill-tabs-container">

    <div class="skill-tabs">

        <%
        int tabIndex = 0;

        for (Map.Entry<String, List<AssessmentQuestion>> entry
                : questionsByCategory.entrySet()) {

            String category = entry.getKey();

            List<AssessmentQuestion> categoryQuestions =
                    entry.getValue();

            String colorClass = categoryColors.getOrDefault(
                    category, "category-default");

            String panelId = "skill-panel-" + tabIndex;
        %>

        <button type="button"
                class="skill-tab <%= colorClass %> <%= tabIndex == 0 ? "active" : "" %>"
                data-panel="<%= panelId %>"
                aria-selected="<%= tabIndex == 0 %>">

            <span class="tab-category-name">
                <%= esc(category) %>
            </span>

            <span class="tab-count">
                <%= categoryQuestions.size() %>
            </span>

        </button>

        <%
            tabIndex++;
        }
        %>

    </div>

    <!-- CATEGORY QUESTION PANELS -->

    <%
    tabIndex = 0;

    for (Map.Entry<String, List<AssessmentQuestion>> entry
            : questionsByCategory.entrySet()) {

        String category = entry.getKey();

        List<AssessmentQuestion> categoryQuestions =
                entry.getValue();

        String colorClass = categoryColors.getOrDefault(
                category, "category-default");

        String panelId = "skill-panel-" + tabIndex;
    %>

    <div id="<%= panelId %>"
         class="skill-panel <%= tabIndex == 0 ? "active" : "" %>">

        <div class="skill-panel-heading <%= colorClass %>">

            <div>
                <h3><%= esc(category) %></h3>

                <p>
                    Manage assessment questions for
                    <%= esc(category) %>.
                </p>
            </div>

            <span class="panel-question-count">
                <%= categoryQuestions.size() %> Questions
            </span>

        </div>

        <div class="question-table-wrapper">

            <table class="question-table">

                <thead>
                    <tr>
                        <th>Order</th>
                        <th>Question</th>
                        <th>Status</th>
                        <th>Actions</th>
                    </tr>
                </thead>

                <tbody>

                <% if (categoryQuestions.isEmpty()) { %>

                    <tr>
                        <td colspan="4" class="empty-questions">
                            No questions available in this category.
                        </td>
                    </tr>

                <% } else { %>

                    <% for (AssessmentQuestion question : categoryQuestions) { %>

                    <tr>

                        <td>
                            <span class="order-number <%= colorClass %>">
                                <%= question.getQuestionOrder() %>
                            </span>
                        </td>

                        <td class="question-text">
                            <%= esc(question.getQuestionText()) %>
                        </td>

                        <td>
                            <% if (question.isActive()) { %>

                                <span class="status-badge status-active">
                                    Active
                                </span>

                            <% } else { %>

                                <span class="status-badge status-inactive">
                                    Inactive
                                </span>

                            <% } %>
                        </td>

                        <td>
                            <div class="question-actions">

                                <a class="edit-question-btn"
                                   href="<%= esc(ctx) %>/admin/assessment-questions?view=edit&editId=<%= question.getQuestionId() %>">

                                    <i class="bi bi-pencil"></i>
                                    Edit

                                </a>

                                <form method="post"
                                      action="<%= esc(ctx) %>/admin/assessment-questions"
                                      onsubmit="return confirm('Are you sure you want to change this question status?');">

                                    <input type="hidden"
                                           name="questionId"
                                           value="<%= question.getQuestionId() %>">

                                    <input type="hidden"
                                           name="action"
                                           value="<%= question.isActive() ? "deactivate" : "activate" %>">

                                    <% if (question.isActive()) { %>

                                        <button type="submit"
                                                class="deactivate-question-btn">

                                            <i class="bi bi-pause-circle"></i>
                                            Deactivate

                                        </button>

                                    <% } else { %>

                                        <button type="submit"
                                                class="activate-question-btn">

                                            <i class="bi bi-play-circle"></i>
                                            Activate

                                        </button>

                                    <% } %>

                                </form>

                            </div>
                        </td>

                    </tr>

                    <% } %>

                <% } %>

                </tbody>

            </table>

        </div>

    </div>

    <%
        tabIndex++;
    }
    %>

</div>

            <div class="aq-footnote">
                <i class="bi bi-info-circle"></i>
                Deactivated questions are hidden from future student assessments.
                Existing assessment responses are preserved.
            </div>

        </section>

        <!-- ADD / EDIT QUESTION -->
        <section class="aq-panel" id="question-form">

            <div class="aq-panel-heading">

                <div>
                    <h2>
                        <%= selectedQuestion == null
                                ? "Add New Question"
                                : "Edit Assessment Question" %>
                    </h2>

                    <p>
                        <%= selectedQuestion == null
                                ? "Create a new question for the personal skills assessment."
                                : "Update the selected assessment question." %>
                    </p>
                </div>

                <i class="bi bi-pencil-square aq-heading-icon"></i>

            </div>

            <form method="post"
                  action="<%= esc(ctx) %>/admin/assessment-questions"
                  class="aq-form">

                <input type="hidden"
                       name="action"
                       value="<%= selectedQuestion == null ? "add" : "update" %>">

                <% if (selectedQuestion != null) { %>
                    <input type="hidden"
                           name="questionId"
                           value="<%= selectedQuestion.getQuestionId() %>">
                <% } %>

                <div class="aq-form-group aq-full-width">
                    <label for="questionText">Question Text</label>

                    <textarea id="questionText"
                              name="questionText"
                              rows="3"
                              maxlength="500"
                              required
                              placeholder="Enter the assessment question..."><%= selectedQuestion == null ? "" : esc(selectedQuestion.getQuestionText()) %></textarea>

                    <small>Maximum 500 characters.</small>
                </div>

                <div class="aq-form-group">
                    <label for="questionOrder">Question Order</label>

                    <input type="number"
                           id="questionOrder"
                           name="questionOrder"
                           min="1"
                           required
                           value="<%= selectedQuestion == null ? "" : selectedQuestion.getQuestionOrder() %>"
                           placeholder="e.g. 44">
                </div>

                <div class="aq-form-group">
                    <label for="skillCategory">Skill Category</label>

                    <input type="text"
                           id="skillCategory"
                           name="skillCategory"
                           maxlength="100"
                           list="categoryOptions"
                           required
                           value="<%= selectedQuestion == null ? "" : esc(selectedQuestion.getSkillCategory()) %>"
                           placeholder="Select or enter a category">

                    <datalist id="categoryOptions">
                        <option value="Teamwork">
                        <option value="Goal Setting">
                        <option value="Time Management">
                        <option value="Emotional Skills">
                        <option value="Interpersonal Communication">
                        <option value="Social Skills">
                        <option value="Leadership">
                        <option value="Problem Solving">
                    </datalist>
                </div>

                <div class="aq-form-actions">

                    <button type="submit" class="aq-primary-btn">
                        <i class="bi bi-check-lg"></i>

                        <%= selectedQuestion == null
                                ? "Add Question"
                                : "Save Changes" %>
                    </button>

                    <a href="<%= esc(ctx) %>/admin/assessment-questions" class="aq-secondary-btn">Cancel</a>

                </div>

            </form>

        </section>

        <footer class="aq-footer">
            Career Path Recommendation System · Admin
        </footer>

    </main>

</div>

</body>


</html>
