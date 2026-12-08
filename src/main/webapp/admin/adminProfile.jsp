<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.careerpath.model.Admin" %>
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
    Admin admin = (Admin) request.getAttribute("admin");
    if (admin == null) {
        response.sendError(500, "Admin profile data is unavailable.");
        return;
    }

    String adminName = admin.getFullName() == null
            ? "Administrator" : admin.getFullName();
    String firstName = adminName.trim().isEmpty()
            ? "Administrator" : adminName.trim().split("\\s+")[0];
    String error = request.getParameter("error");
    boolean success = "updated".equals(request.getParameter("success"));
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Profile | Career Path</title>
    <link rel="stylesheet" href="<%= esc(ctx) %>/style.css">
    <link rel="stylesheet" href="<%= esc(ctx) %>/adminDashboard.css">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">

    <style>
        .admin-profile-content { display:grid; gap:22px; }
        .admin-profile-summary {
            display:flex; align-items:center; justify-content:space-between;
            gap:20px; padding:26px 30px; border-radius:20px;
            background:linear-gradient(115deg,#f1edff 0%,#f3f8ff 58%,#eaf8f5 100%);
            border:1px solid #e9e4f5;
        }
        .admin-profile-identity { display:flex; align-items:center; gap:18px; min-width:0; }
        .admin-profile-avatar {
            width:72px; height:72px; flex:0 0 72px; display:grid; place-items:center;
            border-radius:22px; background:#e4dcff; color:#6650a4; font-size:30px;
        }
        .admin-profile-summary h2 { margin:0 0 5px; color:#30284a; font-size:22px; }
        .admin-profile-summary p { margin:0 0 10px; color:#716b80; }
        .admin-profile-id {
            display:inline-flex; align-items:center; gap:6px; padding:6px 11px;
            border-radius:20px; background:#fff; color:#6650a4; font-size:12px; font-weight:700;
        }
        .admin-profile-edit {
            border:0; border-radius:12px; padding:11px 16px; cursor:pointer;
            background:#7259b5; color:#fff; font-weight:700; white-space:nowrap;
        }
        .admin-profile-edit:hover { background:#60489f; }
        .admin-profile-card {
            background:#fff; border:1px solid #ebe7f2; border-radius:18px;
            padding:24px; box-shadow:0 4px 18px rgba(65,51,105,.04);
        }
        .admin-profile-card h2 { margin:0 0 5px; color:#352d4c; font-size:18px; }
        .admin-profile-card .admin-profile-subtitle { margin:0 0 20px; color:#817b8d; font-size:13px; }
        .admin-profile-info-grid { display:grid; grid-template-columns:repeat(2,minmax(0,1fr)); gap:16px; }
        .admin-profile-info {
            padding:16px; border-radius:12px; background:#faf9fd;
            border:1px solid #f0edf5; min-width:0;
        }
        .admin-profile-info span { display:block; margin-bottom:7px; color:#827b91; font-size:12px; }
        .admin-profile-info strong { display:block; color:#39324d; font-size:14px; overflow-wrap:anywhere; }
        .admin-profile-notice { padding:13px 16px; border-radius:12px; font-size:13px; }
        .admin-profile-notice.success { color:#236b4b; background:#edf8f1; border:1px solid #d8efdf; }
        .admin-profile-notice.error { color:#a34242; background:#fff1f0; border:1px solid #f5d9d6; }
        .admin-profile-modal {
            display:none; position:fixed; inset:0; z-index:1000; padding:20px;
            align-items:center; justify-content:center; background:rgba(35,28,53,.48);
        }
        .admin-profile-modal.show { display:flex; }
        .admin-profile-modal-box {
            width:min(100%,500px); padding:26px; border-radius:18px;
            background:#fff; box-shadow:0 18px 55px rgba(20,15,35,.2);
        }
        .admin-profile-modal-head { display:flex; align-items:center; justify-content:space-between; gap:12px; margin-bottom:8px; }
        .admin-profile-modal-head h2 { margin:0; color:#352d4c; font-size:20px; }
        .admin-profile-close { border:0; background:transparent; color:#777; font-size:22px; cursor:pointer; }
        .admin-profile-modal-box p { margin:0 0 20px; color:#817b8d; font-size:13px; }
        .admin-profile-field { display:grid; gap:7px; margin-bottom:16px; }
        .admin-profile-field label { color:#4a435b; font-size:13px; font-weight:700; }
        .admin-profile-field input {
            width:100%; box-sizing:border-box; border:1px solid #ddd7e9; border-radius:10px;
            padding:12px 13px; color:#352d4c; font:inherit; outline:none;
        }
        .admin-profile-field input:focus { border-color:#8b75c5; box-shadow:0 0 0 3px rgba(114,89,181,.12); }
        .admin-profile-readonly { background:#f5f3f8 !important; color:#898394 !important; }
        .admin-profile-actions { display:flex; justify-content:flex-end; gap:10px; margin-top:22px; }
        .admin-profile-cancel, .admin-profile-save {
            border:0; border-radius:10px; padding:11px 16px; cursor:pointer; font-weight:700;
        }
        .admin-profile-cancel { background:#f1eff5; color:#625b70; }
        .admin-profile-save { background:#7259b5; color:#fff; }
        @media(max-width:700px) {
            .admin-profile-summary { align-items:flex-start; flex-direction:column; padding:22px; }
            .admin-profile-info-grid { grid-template-columns:1fr; }
            .admin-profile-card { padding:19px; }
        }
    </style>
</head>
<body class="dashboard-body admin-body">
<div class="student-dashboard admin-dashboard-layout">
    <aside class="student-sidebar admin-sidebar" aria-label="Admin navigation">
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
                <a href="<%= esc(ctx) %>/admin/career-requirements" class="dashboard-menu-item">
                    <i class="bi bi-briefcase"></i><span>Career Requirements</span>
                </a>
                <a href="<%= esc(ctx) %>/admin/dashboard#learning-resources" class="dashboard-menu-item">
                    <i class="bi bi-journal-bookmark"></i><span>Learning Resources</span>
                </a>
                <a href="<%= esc(ctx) %>/admin/dashboard#career-report" class="dashboard-menu-item">
                    <i class="bi bi-file-earmark"></i><span>Career Report</span>
                </a>
                <a href="<%= esc(ctx) %>/admin/profile" class="dashboard-menu-item active" aria-current="page">
                    <i class="bi bi-person-circle"></i><span>My Profile</span>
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
                    <h1>My Profile</h1>
                    <p>View and manage your administrator account details.</p>
                </div>
            </div>
            <div class="dashboard-user admin-account">
                <div class="dashboard-avatar"><i class="bi bi-person-gear"></i></div>
                <div><strong><%= esc(adminName) %></strong><span>Administrator</span></div>
            </div>
        </header>

        <section class="admin-profile-content">
            <% if (success) { %>
                <div class="admin-profile-notice success"><i class="bi bi-check-circle"></i> Your profile details have been updated successfully.</div>
            <% } %>
            <% if ("required".equals(error)) { %>
                <div class="admin-profile-notice error">Please enter both your full name and email address.</div>
            <% } else if ("invalid".equals(error)) { %>
                <div class="admin-profile-notice error">Please enter a valid name and email address.</div>
            <% } else if ("email".equals(error)) { %>
                <div class="admin-profile-notice error">That email address is already used by another admin account.</div>
            <% } else if ("failed".equals(error) || "database".equals(error)) { %>
                <div class="admin-profile-notice error">Your profile could not be updated. Please try again.</div>
            <% } %>

            <section class="admin-profile-summary">
                <div class="admin-profile-identity">
                    <div class="admin-profile-avatar"><i class="bi bi-person-gear"></i></div>
                    <div>
                        <h2><%= esc(admin.getFullName()) %></h2>
                        <p><%= esc(admin.getEmail()) %></p>
                        <span class="admin-profile-id"><i class="bi bi-shield-check"></i> Administrator · ID #<%= admin.getAdminId() %></span>
                    </div>
                </div>
                <button type="button" class="admin-profile-edit" id="openEditProfile">
                    <i class="bi bi-pencil"></i> Edit Profile
                </button>
            </section>

            <section class="admin-profile-card">
                <h2>Personal Information</h2>
                <p class="admin-profile-subtitle">Basic information associated with your administrator account.</p>
                <div class="admin-profile-info-grid">
                    <div class="admin-profile-info">
                        <span>Full Name</span>
                        <strong><%= esc(admin.getFullName()) %></strong>
                    </div>
                    <div class="admin-profile-info">
                        <span>Email Address</span>
                        <strong><%= esc(admin.getEmail()) %></strong>
                    </div>
                    <div class="admin-profile-info">
                        <span>Admin ID</span>
                        <strong>#<%= admin.getAdminId() %></strong>
                    </div>
                    <div class="admin-profile-info">
                        <span>Account Role</span>
                        <strong>Administrator</strong>
                    </div>
                </div>
            </section>
        </section>
    </main>
</div>

<div class="admin-profile-modal" id="editProfileModal" role="dialog"
     aria-modal="true" aria-labelledby="editProfileTitle">
    <div class="admin-profile-modal-box">
        <div class="admin-profile-modal-head">
            <h2 id="editProfileTitle">Edit Profile</h2>
            <button type="button" class="admin-profile-close" id="closeEditProfile" aria-label="Close">&times;</button>
        </div>
        <p>Update your administrator name and email address.</p>
        <form method="post" action="<%= esc(ctx) %>/admin/profile">
            <div class="admin-profile-field">
                <label for="adminFullName">Full Name</label>
                <input type="text" id="adminFullName" name="fullName"
                       value="<%= esc(admin.getFullName()) %>" maxlength="150" required>
            </div>
            <div class="admin-profile-field">
                <label for="adminEmail">Email Address</label>
                <input type="email" id="adminEmail" name="email"
                       value="<%= esc(admin.getEmail()) %>" maxlength="255" required>
            </div>
            <div class="admin-profile-field">
                <label for="adminId">Admin ID</label>
                <input type="text" id="adminId" value="<%= admin.getAdminId() %>"
                       class="admin-profile-readonly" readonly>
            </div>
            <div class="admin-profile-actions">
                <button type="button" class="admin-profile-cancel" id="cancelEditProfile">Cancel</button>
                <button type="submit" class="admin-profile-save"><i class="bi bi-check2"></i> Save Changes</button>
            </div>
        </form>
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

    const modal = document.getElementById('editProfileModal');
    const open = document.getElementById('openEditProfile');
    const close = document.getElementById('closeEditProfile');
    const cancel = document.getElementById('cancelEditProfile');

    function showModal() {
        if (modal) {
            modal.classList.add('show');
            const nameInput = document.getElementById('adminFullName');
            if (nameInput) nameInput.focus();
        }
    }
    function hideModal() {
        if (modal) modal.classList.remove('show');
    }

    if (open) open.addEventListener('click', showModal);
    if (close) close.addEventListener('click', hideModal);
    if (cancel) cancel.addEventListener('click', hideModal);
    if (modal) {
        modal.addEventListener('click', function (event) {
            if (event.target === modal) hideModal();
        });
    }
    document.addEventListener('keydown', function (event) {
        if (event.key === 'Escape') hideModal();
    });
})();
</script>
</body>
</html>
