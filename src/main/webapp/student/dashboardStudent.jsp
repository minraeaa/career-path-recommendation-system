<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.Locale" %>
<%@ page import="com.careerpath.controller.StudentDashboardController.DashboardData" %>
<%@ page import="com.careerpath.controller.StudentDashboardController.CareerPreview" %>
<%@ page import="com.careerpath.controller.StudentDashboardController.SemesterPreview" %>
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
    private String num(double number) {
        return String.format(Locale.US, "%.2f", number);
    }
    private String pct(double number) {
        return String.format(Locale.US, "%.1f", Math.max(0, Math.min(100, number)));
    }
    private String iconForCareer(String name) {
        if (name == null) return "bi-laptop";
        String n = name.toLowerCase(Locale.ROOT);
        if (n.contains("backend")) return "bi-database";
        if (n.contains("frontend")) return "bi-window";
        if (n.contains("full stack")) return "bi-layers";
        if (n.contains("mobile")) return "bi-phone";
        if (n.contains("software")) return "bi-code-slash";
        return "bi-laptop";
    }
%>
<%
    DashboardData d = (DashboardData) request.getAttribute("dashboard");
    if (d == null) {
        response.sendError(500, "Dashboard data not available. Open /student/dashboard.");
        return;
    }
    String ctx = request.getContextPath();
    String fullName = (d.fullName == null || d.fullName.isBlank()) ? "Student" : d.fullName;
    String userRole = String.valueOf(session.getAttribute("userRole"));
    
    boolean ready = d.isProfileReadyForScoring();

    // Show Getting Started only if a required step is incomplete
    boolean showGettingStarted =
        !d.hasTranscript ||
        !ready ||
        !d.hasAssessment;

    int maxCourseCount = 1;
    for (SemesterPreview s : d.semesters) maxCourseCount = Math.max(maxCourseCount, s.count);
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="icon" type="image/png" href="${pageContext.request.contextPath}/image/logo.png">
    <title>Student Dashboard | Career Path</title>
    <link rel="stylesheet" href="<%= esc(ctx) %>/style.css">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    <style>
      .dashboard-placeholder { color:#788095; font-size:14px; line-height:1.7; padding:12px 0; }
      .student-main, .dashboard-panel, .dashboard-summary, .dashboard-content-grid,
      .dashboard-lower-grid, .career-dashboard-grid { min-width:0; max-width:100%; }
      .dashboard-stat, .career-dashboard-card { overflow-wrap:anywhere; }
      .profile-analysis-result-grid { display:grid; grid-template-columns:repeat(2,minmax(0,1fr)); gap:16px; margin-top:18px; }
      .profile-analysis-result-section { min-width:0; padding:16px; border:1px solid #eee9f7; border-radius:16px; background:#fcfbff; }
      .profile-analysis-result-section h3 { margin:0 0 12px; font-size:15px; color:#342d64; }
      .profile-analysis-result-section h3 i { margin-right:6px; color:#69b99d; }
      .profile-analysis-result-section.development h3 i { color:#d69b55; }
      .profile-analysis-tags { display:flex; flex-wrap:wrap; gap:8px; }
      .profile-analysis-tags span { display:inline-flex; max-width:100%; padding:7px 11px; border-radius:20px; background:#f0edfb; color:#625b85; font-size:12px; overflow-wrap:anywhere; }
      .profile-analysis-result-section.development .profile-analysis-tags span { background:#fff4e4; color:#86653a; }
      @media(max-width:850px) { .profile-analysis-result-grid { grid-template-columns:minmax(0,1fr); } }
      .dashboard-muted-note { color:#85809b; font-size:12px; margin-top:10px; line-height:1.5; }
      .dashboard-card-link { text-decoration:none; color:inherit; }
      .dashboard-card-link:hover h3 { color:#7869cb; }
      .dashboard-stat .stat-long { line-height:1.35; overflow-wrap:anywhere; }
      .dashboard-stat h2.stat-pending { font-size:16px; }
      .dashboard-profile-hint { color:#7467a8; font-size:13px; margin:12px 0; }
      .dashboard-suggest-item { min-width:0; }
      .dashboard-suggest-item h3 { overflow-wrap:anywhere; }
      .dashboard-suggest-item p { overflow-wrap:anywhere; }
      .semester-bar-item { min-width:35px; }
      .semester-bar-item .semester-bar { min-height:5px; }
      .semester-bar-item .semester-label { white-space:nowrap; }
      .dashboard-note-top { margin-bottom:10px; }
      .dashboard-getting-a { display:inline-flex; margin-top:8px; }
      @media (max-width:700px) { .semester-chart { overflow-x:auto; justify-content:flex-start; gap:12px; } }
    </style>
</head>
<body class="dashboard-body">
<div class="student-dashboard">
    <% request.setAttribute("activeStudentNav", "dashboard"); %>
    <%@ include file="/student/studentSidebar.jspf" %>

    <main class="student-main">
        <header class="dashboard-header">
            <div class="dashboard-header-left">
                <button type="button" class="sidebar-toggle" id="sidebarToggle" aria-label="Toggle sidebar">
                    <i class="bi bi-list"></i>
                </button>
                <div>
                    <h1>Welcome back!</h1>
                    <p>Continue building your future career in IT.</p>
                </div>
            </div>
            <div class="dashboard-user">
                <div class="dashboard-avatar">
                    <a href="<%= esc(ctx) %>/student/profile"><i class="bi bi-person-fill"></i></a>
                </div>
                <div><strong><%= esc(fullName) %></strong>
                    <span><%= "graduate".equalsIgnoreCase(userRole) ? "Graduate" : "Student" %></span>
                </div>
            </div>
        </header>
        
        <% if (showGettingStarted) { %>

        <section class="getting-started-section">

            <div class="getting-started-header">
                <div>
                    <span class="getting-started-label">GETTING STARTED</span>
                    <h2>Your Career Profile</h2>
                    <p>Complete these steps to unlock your personalized IT career recommendations.</p>
                </div>
            </div>

            <div class="getting-started-grid">

                <!-- STEP 1: ACCOUNT CREATED -->
                <div class="getting-started-card completed">

                    <div class="getting-step-number">
                        <i class="bi bi-check-lg"></i>
                    </div>

                    <div>
                        <span class="step-status">COMPLETED</span>
                        <h3>Account Created</h3>
                        <p>Your account is ready.</p>
                    </div>

                </div>


                <!-- STEP 2: UPLOAD TRANSCRIPT -->
                <div class="getting-started-card <%= d.hasTranscript ? "completed" : "current" %>">

                    <div class="getting-step-number">
                        <% if (d.hasTranscript) { %>
                            <i class="bi bi-check-lg"></i>
                        <% } else { %>
                            2
                        <% } %>
                    </div>

                    <div>
                        <span class="step-status">
                            <%= d.hasTranscript ? "COMPLETED" : "TO DO" %>
                        </span>

                        <h3>Upload Academic Transcript</h3>

                        <p>
                            <%= d.hasTranscript
                                ? "Transcript recorded in your profile."
                                : "Upload your transcript to provide your academic records." %>
                        </p>

                        <% if (!d.hasTranscript) { %>
                            <a href="<%= esc(ctx) %>/student/uploadAcademic"
                            class="getting-started-btn dashboard-getting-a">
                                Upload Transcript
                                <i class="bi bi-arrow-right"></i>
                            </a>
                        <% } %>
                    </div>

                </div>

                <!-- STEP 3: BUILD PORTFOLIO -->
                <div class="getting-started-card <%= ready ? "completed" : "current" %>">

                    <div class="getting-step-number">
                        <% if (ready) { %>
                            <i class="bi bi-check-lg"></i>
                        <% } else { %>
                            3
                        <% } %>
                    </div>

                    <div>
                        <span class="step-status">
                            <%= ready ? "COMPLETED" : "TO DO" %>
                        </span>

                        <h3>Build Your Portfolio</h3>

                        <p>
                            <%= ready
                                ? "Your portfolio information has been completed."
                                : "Add your projects, technical skills, tools, certifications and experience." %>
                        </p>

                        <% if (!ready) { %>
                            <a href="<%= esc(ctx) %>/user/detailsForm"
                            class="getting-started-btn dashboard-getting-a">
                                Build Portfolio
                                <i class="bi bi-arrow-right"></i>
                            </a>
                        <% } %>
                    </div>

                </div>


                <!-- STEP 4: COMPLETE SKILLS ASSESSMENT -->
                <div class="getting-started-card <%= d.hasAssessment ? "completed" : "current" %>">

                    <div class="getting-step-number">
                        <% if (d.hasAssessment) { %>
                            <i class="bi bi-check-lg"></i>
                        <% } else { %>
                            4
                        <% } %>
                    </div>

                    <div>
                        <span class="step-status">
                            <%= d.hasAssessment ? "COMPLETED" : "TO DO" %>
                        </span>

                        <h3>Complete Skills Assessment</h3>

                        <p>
                            <%= d.hasAssessment
                                ? "Your LSAS assessment results have been recorded."
                                : "Evaluate your teamwork, problem-solving and other personal skills." %>
                        </p>

                        <% if (!d.hasAssessment) { %>
                            <a href="<%= esc(ctx) %>/student/assessment"
                            class="getting-started-btn dashboard-getting-a">
                                Take Assessment
                                <i class="bi bi-arrow-right"></i>
                            </a>
                        <% } %>
                    </div>

                </div>

            </div>

        </section>

        <% } %>

        <!-- TOP SUMMARY: all live data or explicit empty states -->
        <section class="dashboard-summary">
            <div class="dashboard-stat stat-blue">
                <div class="stat-icon"><i class="bi bi-mortarboard"></i></div>
                <div><span>Current CGPA</span>
                    <% if (d.cgpa != null) { %>
                        <h2><%= num(d.cgpa) %></h2><p>out of 4.00</p>
                    <% } else { %>
                        <h2 class="stat-pending">Not recorded</h2><p>Update My Profile</p>
                    <% } %>
                </div>
            </div>
            <div class="dashboard-stat stat-green">
                <div class="stat-icon"><i class="bi bi-award"></i></div>
                <div><span>LSAS Skills Assessment</span>
                    <% if (d.assessmentAverage != null) { %>
                        <h2><%= num(d.assessmentAverage) %> / 5</h2><p>Average of <%= d.skills.size() %> recorded categories</p>
                    <% } else { %>
                        <h2 class="stat-pending">Not completed</h2><p>Take Skills Assessment</p>
                    <% } %>
                </div>
            </div>
<div class="dashboard-stat stat-orange">
                <div class="stat-icon"><i class="bi bi-bullseye"></i></div>
                <div><span><%= d.rankingReady ? "Top Career Match" : "Highest Available Match" %></span>
                    <% if (d.bestMatch != null) { %>
                        <h3 class="stat-long"><%= esc(d.bestMatch.name) %></h3>
                        <p class="green-text"><%= pct(d.bestMatch.score) %>% suitability</p>
                    <% } else { %>
                        <h2 class="stat-pending">Not available</h2><p>Complete your scoring inputs</p>
                    <% } %>
                </div>
            </div>
        </section>

        <section class="dashboard-content-grid">
            <div class="dashboard-panel career-panel">
                <div class="dashboard-panel-header">
                    <div><h2>Top Career Recommendations</h2>
                        <p><%= d.rankingReady ? "Ranked using your completed profile." : "Complete the required profile inputs to enable all five career scores." %></p>
                    </div>
                    <a href="<%= esc(ctx) %>/student/career-recommendations">View All →</a>
                </div>
                <% if (d.topCareers.isEmpty()) { %>
                    <p class="dashboard-placeholder">No complete career suitability results yet. Add your CGPA, technical skills and tools, then complete the LSAS assessment.</p>
                <% } else { %>
                    <div class="career-dashboard-grid">
                        <% for (int i = 0; i < d.topCareers.size(); i++) {
                            CareerPreview career = d.topCareers.get(i); %>
                            <div class="career-dashboard-card">
                                <% if (d.rankingReady) { %>
                                <span class="career-position <%= i == 1 ? "second" : (i == 2 ? "third" : "") %>"><%= i + 1 %></span>
                                <% } %>
                                <div class="career-dashboard-icon <%= i == 1 ? "purple-icon" : (i == 2 ? "green-icon" : "") %>">
                                    <i class="bi <%= iconForCareer(career.name) %>"></i>
                                </div>
                                <h3><%= esc(career.name) %></h3>
                                <strong><%= pct(career.score) %>% Match</strong>
                                <div class="dashboard-progress <%= i == 1 ? "purple-progress" : (i == 2 ? "green-progress" : "") %>">
                                    <div class="dashboard-dynamic-width" data-pct="<%= pct(career.score) %>"></div>
                                </div>
                                <% if (!career.matchedSkills.isEmpty()) { %>
                                    <div class="dashboard-tags">
                                        <% for (String skill : career.matchedSkills) { %>
                                            <span><%= esc(skill) %></span>
                                        <% } %>
                                    </div>
                                <% } %>
                            </div>
                        <% } %>
                    </div>
                    <% if (!d.rankingReady) { %><p class="dashboard-muted-note">Not all five careers have complete scores yet; a final ranking is not available.</p><% } %>
                <% } %>
            </div>

            <div class="dashboard-panel profile-analysis-dashboard">
                <div class="dashboard-panel-header">
                    <div>
                        <h2>Profile Analysis Result</h2>
                        <p class="dashboard-muted-note">
                            <% if (d.hasProfileAnalysis) { %>
                                Latest saved analysis<%= d.analysisCareerName == null ? "" : " for " + esc(d.analysisCareerName) %>
                            <% } else { %>
                                Your saved career profile analysis
                            <% } %>
                        </p>
                    </div>
                    <a href="<%= esc(ctx) %>/student/profile-analysis">View Analysis →</a>
                </div>
                <% if (!d.hasProfileAnalysis) { %>
                    <p class="dashboard-placeholder">
                        No completed profile analysis is available yet. Select a career and complete its profile analysis to see your strengths and development areas here.
                    </p>
                <% } else { %>
                    <div class="profile-analysis-result-grid">
                        <div class="profile-analysis-result-section">
                            <h3><i class="bi bi-check-circle-fill"></i> Strengths</h3>
                            <% if (d.analysisStrengths == null || d.analysisStrengths.isBlank()) { %>
                                <p class="dashboard-placeholder">No technical strengths were recorded in this analysis.</p>
                            <% } else { %>
                                <div class="profile-analysis-tags">
                                    <% for (String item : d.analysisStrengths.split("\\s*,\\s*")) { if (!item.isBlank()) { %>
                                        <span><%= esc(item) %></span>
                                    <% }} %>
                                </div>
                            <% } %>
                        </div>
                        <div class="profile-analysis-result-section development">
                            <h3><i class="bi bi-lightbulb-fill"></i> Areas for Development</h3>
                            <% if (d.analysisWeaknesses == null || d.analysisWeaknesses.isBlank()) { %>
                                <p class="dashboard-placeholder">No missing technical skills or tools were recorded in this analysis.</p>
                            <% } else { %>
                                <div class="profile-analysis-tags">
                                    <% for (String item : d.analysisWeaknesses.split("\\s*,\\s*")) { if (!item.isBlank()) { %>
                                        <span><%= esc(item) %></span>
                                    <% }} %>
                                </div>
                            <% } %>
                        </div>
                    </div>
                <% } %>
            </div>
        </section>

        <section class="dashboard-lower-grid dashboard-academic-only">
            <div class="dashboard-panel">
                <div class="dashboard-panel-header">
                    <h2>Academic Overview</h2>
                    <a href="<%= esc(ctx) %>/student/profile">View Academic Details →</a>
                </div>
                <div class="academic-dashboard-score">
                    <span>Current CGPA</span>
                    <h2><%= d.cgpa == null ? "Not recorded" : num(d.cgpa) + " / 4.00" %></h2>
                </div>
                <% if (d.semesters.isEmpty()) { %>
                    <p class="dashboard-placeholder">No individual course results are recorded yet.</p>
                <% } else { %>
                    <p class="dashboard-muted-note dashboard-note-top">Number of recorded courses by semester (not GPA).</p>
                    <div class="semester-chart">
                        <% for (SemesterPreview sem : d.semesters) { %>
                            <div class="semester-bar-item">
                                <div class="semester-bar dashboard-semester-height" data-pct="<%= pct(100.0 * sem.count / maxCourseCount) %>"
                                     title="<%= sem.count %> recorded courses"></div>
                                <span class="semester-label">Sem <%= sem.semester %></span>
                                <span class="semester-label"><%= sem.count %> courses</span>
                            </div>
                        <% } %>
                    </div>
                <% } %>
            </div>

        </section>
    </main>
</div>
<script>
    // Dynamic percentages are applied in JS so the JSP does not create CSS-validator warnings.
    document.querySelectorAll('.dashboard-dynamic-width').forEach(function(bar) {
        const n = Number(bar.dataset.pct);
        bar.style.width = (Number.isFinite(n) ? Math.max(0, Math.min(100, n)) : 0) + '%';
    });
    document.querySelectorAll('.dashboard-semester-height').forEach(function(bar) {
        const n = Number(bar.dataset.pct);
        bar.style.height = (Number.isFinite(n) ? Math.max(0, Math.min(100, n)) : 0) + '%';
    });
    const toggle = document.getElementById('sidebarToggle');
    const dashboard = document.querySelector('.student-dashboard');
    if (toggle && dashboard) {
        toggle.addEventListener('click', function() { dashboard.classList.toggle('sidebar-collapsed'); });
    }
</script>


<!-- LOGOUT CONFIRMATION MODAL -->
<div class="logout-modal-overlay" id="logoutModal">

    <div class="logout-modal" role="dialog"
         aria-modal="true"
         aria-labelledby="logoutModalTitle">

        <div class="logout-modal-icon">
            <i class="bi bi-box-arrow-right"></i>
        </div>

        <h2 id="logoutModalTitle">Ready to log out?</h2>

        <p>
            Are you sure you want to log out
            of your account?
        </p>

        <div class="logout-modal-actions">

            <button type="button"
                    class="logout-cancel-btn"
                    onclick="closeLogoutModal()">
                Cancel
            </button>

            <button type="button"
                    class="logout-confirm-btn"
                    onclick="performLogout()">
                Yes, Log Out
            </button>

        </div>

    </div>

</div>


<script>
    let logoutUrl = "";

    function confirmLogout(event) {
        event.preventDefault();

        logoutUrl = event.currentTarget.href;

        document.getElementById("logoutModal")
            .classList.add("show");

        return false;
    }

    function closeLogoutModal() {
        document.getElementById("logoutModal")
            .classList.remove("show");
    }

    function performLogout() {
        if (logoutUrl) {
            window.location.href = logoutUrl;
        }
    }

    // Close when clicking outside the modal
    document.getElementById("logoutModal")
        .addEventListener("click", function(event) {
            if (event.target === this) {
                closeLogoutModal();
            }
        });

    // Close using Escape key
    document.addEventListener("keydown", function(event) {
        if (event.key === "Escape") {
            closeLogoutModal();
        }
    });
</script>

</body>
</html>
