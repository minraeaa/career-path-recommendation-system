<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.Locale" %>
<%@ page import="com.careerpath.dao.AdminDashboardDAO" %>

<%!
    private static String esc(Object value) {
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
    AdminDashboardDAO.Snapshot d =
            (AdminDashboardDAO.Snapshot) request.getAttribute("dashboard");
    if (d == null) {
        response.sendError(500, "Admin dashboard data is unavailable.");
        return;
    }
    String ctx = request.getContextPath();
    String adminName = (String) request.getAttribute("adminName");
    if (adminName == null || adminName.isBlank()) adminName = "Administrator";
    String displayName = adminName.trim().split("\\s+")[0];
    String previewCareerName = d.getSelectedCareer() == null
            ? "" : d.getSelectedCareer().getName();
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Dashboard | Career Path</title>
    <link rel="stylesheet" href="<%= esc(ctx) %>/style.css">
    <link rel="stylesheet" href="<%= esc(ctx) %>/adminDashboard.css">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    <style>
        .admin-profile-link {
            color: inherit;
            text-decoration: none;
            cursor: pointer;
            border-radius: 14px;
            transition: background-color .2s ease, transform .2s ease;
        }
        .admin-profile-link:hover {
            background: rgba(126, 104, 190, .08);
            transform: translateY(-1px);
        }
        .admin-profile-link:focus-visible {
            outline: 2px solid #8b78c8;
            outline-offset: 4px;
        }
        .admin-profile-arrow {
            margin-left: 8px;
            color: #8b78c8;
            font-size: .85rem;
        }
    </style>
</head>
<body class="dashboard-body admin-body">
<div class="student-dashboard admin-dashboard-layout">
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
                <a href="<%= esc(ctx) %>/admin/dashboard" class="dashboard-menu-item active" aria-current="page">
                    <i class="bi bi-grid"></i><span>Dashboard</span>
                </a>
                <a href="<%= esc(ctx) %>/admin/assessment-questions" class="dashboard-menu-item">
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
            <a href="<%= esc(ctx) %>/logout" class="dashboard-menu-item" id="adminLogoutLink">
                <i class="bi bi-box-arrow-right"></i><span>Logout</span>
            </a>
        </div>
    </aside>

    <main class="student-main admin-main">
        <header class="dashboard-header admin-header">
            <div class="dashboard-header-left">
                <button type="button" class="sidebar-toggle" id="sidebarToggle" aria-label="Toggle sidebar" aria-expanded="true">
                    <i class="bi bi-list"></i>
                </button>
                <div>
                    <h1>Admin Dashboard</h1>
                    <p>Manage the data for the career recommendation system.</p>
                </div>
            </div>
            <a href="<%= esc(ctx) %>/admin/profile"
               class="dashboard-user admin-account admin-profile-link"
               aria-label="View admin profile"
               title="View my profile">
                <div class="dashboard-avatar"><i class="bi bi-person-gear"></i></div>
                <div>
                    <strong><%= esc(adminName) %></strong>
                    <span>Administrator</span>
                </div>
            </a>
        </header>

        <section class="admin-welcome">
            <div>
                <span class="admin-eyebrow">ADMIN WORKSPACE</span>
                <h2>Welcome back, <%= esc(displayName) %>!</h2>
                <p>Monitor your career data and review the IT requirements used in recommendations.</p>
            </div>
            <div class="admin-welcome-art" aria-hidden="true"><i class="bi bi-kanban"></i></div>
        </section>

        
<!-- SYSTEM OVERVIEW -->
<section class="admin-stat-grid" aria-label="System overview">

    <!-- IT Careers -->
    <div class="admin-stat admin-stat-purple">
        <div class="admin-stat-icon">
            <i class="bi bi-briefcase"></i>
        </div>
        <span>IT Careers</span>
        <strong><%= d.getCareerCount() %></strong>
        <small>
            <%= d.getConfiguredCareerCount() %> configured careers
        </small>
    </div>

    <!-- User Overview -->
    <div class="admin-stat admin-stat-blue admin-user-stat">
        <div class="admin-stat-icon">
            <i class="bi bi-people"></i>
        </div>

        <span>User Overview</span>

        <div class="admin-user-counts">
            <div>
                <strong><%= d.getStudentCount() %></strong>
                <small>Students</small>
            </div>

            <div class="admin-user-divider"></div>

            <div>
                <strong><%= d.getGraduateCount() %></strong>
                <small>Graduates</small>
            </div>
        </div>
    </div>

    <!-- Learning Resources -->
    <div class="admin-stat admin-stat-pink">
        <div class="admin-stat-icon">
            <i class="bi bi-book"></i>
        </div>
        <span>Learning Resources</span>

        <strong>
            <%= d.getActiveResourceCount() == null
                ? "—" : d.getActiveResourceCount() %>
        </strong>

        <small>
            <%= d.getActiveResourceCount() == null
                ? "Table unavailable" : "Active resources" %>
        </small>
    </div>

    <!-- Assessment Questions -->
    <div class="admin-stat admin-stat-mint">
        <div class="admin-stat-icon">
            <i class="bi bi-clipboard-check"></i>
        </div>

        <span>Assessment Questions</span>
        <strong><%= d.getAssessmentQuestionCount() %></strong>
        <small>Questions stored in MySQL</small>
    </div>

</section>

        <section class="admin-overview-grid">
            <article class="admin-panel" id="career-overview">
                <div class="admin-panel-heading">
                    <div>
                        <h2>Career Requirements Overview</h2>
                        <p>Review the recorded requirements for each supported IT career.</p>
                    </div>
                    <span class="admin-panel-counter"><%= d.getRequirementCount() %> requirements</span>
                </div>
                <div class="admin-table-scroll">
                    <table class="admin-career-table">
                        <thead><tr>
                            <th>Career</th><th>Requirements</th><th>Status</th><th>Details</th>
                        </tr></thead>
                        <tbody>
                        <% if (d.getCareers().isEmpty()) { %>
                            <tr><td colspan="4" class="admin-empty">No supported careers are stored yet.</td></tr>
                        <% } else { %>
                            <% for (AdminDashboardDAO.CareerOverview career : d.getCareers()) { %>
                            <tr>
                                <td>
                                    <strong><%= esc(career.getName()) %></strong>
                                    <span class="admin-domain"><%= esc(career.getDomain()) %></span>
                                </td>
                                <td><%= career.getTotalRequirements() %></td>
                                <td><span class="admin-status <%= career.isConfigured() ? "ready" : "pending" %>">
                                    <%= esc(career.getStatus()) %></span>
                                </td>
                                <td>
                                    <a class="admin-detail-link" href="<%= esc(ctx) %>/admin/dashboard?careerId=<%= career.getId() %>#career-detail">
                                        Review <i class="bi bi-arrow-up-right"></i>
                                    </a>
                                    <a class="admin-detail-link" href="<%= esc(ctx) %>/admin/career-requirements?careerId=<%= career.getId() %>">
                                        Manage
                                    </a>
                                </td>
                            </tr>
                            <% } %>
                        <% } %>
                        </tbody>
                    </table>
                </div>
                <p class="admin-table-footnote">Suitability scoring is available only when all four requirement categories and student inputs are present.</p>
            </article>

            <div class="admin-side-column">
                <article class="admin-panel admin-work-panel">
                    <div class="admin-panel-heading"><div><h2>System Activity</h2><p>Current registered usage</p></div></div>
                    <div class="admin-activity-row"><span><i class="bi bi-clipboard2-check"></i> Students with completed LSAS</span><strong><%= d.getCompletedAssessmentUsers() %></strong></div>
                    <div class="admin-activity-row"><span><i class="bi bi-mortarboard"></i> Graduate profiles</span><strong><%= d.getGraduateCount() %></strong></div>
                    <div class="admin-activity-row"><span><i class="bi bi-list-check"></i> Requirement records</span><strong><%= d.getRequirementCount() %></strong></div>
                </article>
                <article class="admin-panel admin-work-panel" id="learning-resources">
                    <div class="admin-panel-heading"><div><h2>Learning Resources</h2><p>Curated material for skill-based suggestions</p></div></div>
                    <% if (d.getActiveResourceCount() == null) { %>
                        <p class="admin-muted"><%= esc(d.getResourceNote()) %></p>
                    <% } else if (d.getActiveResourceCount() == 0) { %>
                        <p class="admin-muted">No active learning resources yet. Add verified materials to LEARNING_RESOURCE when the management screen is developed.</p>
                    <% } else { %>
                        <p class="admin-muted"><strong><%= d.getActiveResourceCount() %></strong> active resource(s) are available to the Learning Suggestion feature.</p>
                    <% } %>
                    
<div class="admin-note">
    <i class="bi bi-info-circle"></i>
    Manage your learning materials and skill-based resources.
</div>

<a href="<%= esc(ctx) %>/admin/learning-resources"
   class="admin-detail-link">
    Manage Learning Resources
    <i class="bi bi-arrow-up-right"></i>
</a>

                </article>

<article class="admin-panel admin-work-panel">
    <div class="admin-panel-heading">
        <div>
            <h2>Assessment Questions</h2>
            <p>Manage questions used in the personal skills assessment.</p>
        </div>
    </div>

    <p class="admin-muted">
        <strong><%= d.getAssessmentQuestionCount() %></strong>
        assessment questions are currently stored in the system.
    </p>

    <a href="<%= esc(ctx) %>/admin/assessment-questions"
       class="admin-detail-link">
        Manage Assessment Questions
        <i class="bi bi-arrow-up-right"></i>
    </a>
</article>

            </div>
        </section>

        <% if (d.getSelectedCareer() != null) { %>
            <section class="admin-panel admin-rules-panel" id="career-detail">
                <div class="admin-panel-heading">
                    <div>
                        <span class="admin-eyebrow">CAREER RULE REVIEW</span>
                        <h2><%= esc(previewCareerName) %></h2>
                        <p>Read-only preview of this career's recorded requirements.</p>
                    </div>
                    <a href="<%= esc(ctx) %>/admin/dashboard#career-overview" class="admin-back">Close preview</a>
                </div>
                <% if (d.getSelectedRequirements().isEmpty()) { %>
                    <p class="admin-empty">No finalized scoring rules are stored for this career.</p>
                <% } else { %>
                    <div class="admin-table-scroll">
                        <table class="admin-career-table">
                            <thead><tr><th>Requirement type</th><th>Requirement</th><th>Description</th></tr></thead>
                            <tbody>
                            <% for (AdminDashboardDAO.RequirementOverview req : d.getSelectedRequirements()) { %>
                                <tr><td><span class="admin-type"><%= esc(req.getType().replace('_',' ')) %></span></td>
                                    <td><strong><%= esc(req.getName()) %></strong></td>
                                    <td><%= esc(req.getDescription()) %></td>
                                </tr>
                            <% } %>
                            </tbody>
                        </table>
                    </div>
                <% } %>
            </section>
        <% } %>
        <p class="admin-footer-note">Administrative overview • Each recommendation category contributes equally to suitability scores.</p>
    </main>
</div>

<!-- Logout modal: confirms before using the existing /logout route. -->
<div class="logout-modal-overlay" id="logoutModal" aria-hidden="true">
    <div class="logout-modal" role="dialog" aria-modal="true" aria-labelledby="logoutModalTitle">
        <div class="logout-modal-icon"><i class="bi bi-box-arrow-right"></i></div>
        <h2 id="logoutModalTitle">Ready to log out?</h2>
        <p>Are you sure you want to log out of the admin panel?</p>
        <div class="logout-modal-actions">
            <button type="button" class="logout-cancel-btn" id="cancelLogout">Cancel</button>
            <a class="logout-confirm-btn" href="<%= esc(ctx) %>/logout">Yes, Log Out</a>
        </div>
    </div>
</div>
<script>
(function () {
    const layout = document.querySelector('.admin-dashboard-layout');
    const toggle = document.getElementById('sidebarToggle');
    if (layout && toggle) {
        toggle.addEventListener('click', function () {
            const collapsed = layout.classList.toggle('sidebar-collapsed');
            toggle.setAttribute('aria-expanded', String(!collapsed));
        });
    }

    document.querySelectorAll('.admin-progress-fill').forEach(function (bar) {
        const n = Number(bar.getAttribute('data-percent'));
        bar.style.width = (Number.isFinite(n) ? Math.max(0, Math.min(100, n)) : 0) + '%';
    });

    const modal = document.getElementById('logoutModal');
    const logoutLink = document.getElementById('adminLogoutLink');
    const cancelButton = document.getElementById('cancelLogout');
    function closeModal() {
        modal.classList.remove('show');
        modal.setAttribute('aria-hidden','true');
        if (logoutLink) logoutLink.focus();
    }
    if (logoutLink && modal) {
        logoutLink.addEventListener('click', function(e) {
            e.preventDefault();
            modal.classList.add('show');
            modal.setAttribute('aria-hidden','false');  
            cancelButton.focus();
        });
        cancelButton.addEventListener('click', closeModal);
        modal.addEventListener('click', function(e) { if (e.target === modal) closeModal(); });
        document.addEventListener('keydown', function(e) {
            if (e.key === 'Escape' && modal.classList.contains('show')) closeModal();
        });
    }
})();
</script>
</body>
</html>
