<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.Locale" %>
<%@ page import="com.careerpath.controller.StudentDashboardController.DashboardData" %>
<%@ page import="com.careerpath.controller.StudentDashboardController.CareerPreview" %>
<%@ page import="com.careerpath.controller.StudentDashboardController.SkillPreview" %>
<%@ page import="com.careerpath.controller.StudentDashboardController.SemesterPreview" %>
<%@ page import="com.careerpath.controller.StudentDashboardController.LearningPreview" %>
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
    <title>Student Dashboard | Career Path</title>
    <link rel="stylesheet" href="<%= esc(ctx) %>/style.css">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    <style>
      .dashboard-placeholder { color:#788095; font-size:14px; line-height:1.7; padding:12px 0; }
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
      .dashboard-learning-link { font-size:13px; color:#7967ca; text-decoration:none; }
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

                <!-- STEP 3: FILL DETAILS FORM -->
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

                        <h3>Fill Details Form</h3>

                        <p>
                            <%= ready
                                ? "Your career details have been completed."
                                : "Provide your technical skills, tools and target career preference." %>
                        </p>

                        <% if (!ready) { %>
                            <a href="<%= esc(ctx) %>/user/detailsForm"
                            class="getting-started-btn dashboard-getting-a">
                                Fill Details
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
            <div class="dashboard-stat stat-purple">
                <div class="stat-icon"><i class="bi bi-book"></i></div>
                <div><span>Learning Suggestions</span>
                    <% if (d.learningDataAvailable) { %>
                        <h2><%= d.learningCount %></h2>
                        <p><%= d.learningCount == 0 ? "None generated yet" : "Saved suggestion items" %></p>
                    <% } else { %>
                        <h2 class="stat-pending">Unavailable</h2><p>Learning data could not be loaded</p>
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

            <div class="dashboard-panel">
                <div class="dashboard-panel-header">
                    <h2>Your Skill Profile</h2>
                    <a href="<%= esc(ctx) %>/student/assessment/result">View Details →</a>
                </div>
                <% if (d.skills.isEmpty()) { %>
                    <p class="dashboard-placeholder">No completed LSAS assessment results yet.</p>
                <% } else { %>
                    <div class="skill-list">
                        <% for (SkillPreview skill : d.skills) { %>
                            <div class="skill-dashboard-item">
                                <div><span><%= esc(skill.name) %></span>
                                    <strong><%= num(skill.average) %> / 5</strong>
                                </div>
                                <div class="skill-dashboard-progress">
                                    <div class="dashboard-dynamic-width" data-pct="<%= pct(skill.percentOfMax) %>"></div>
                                </div>
                            </div>
                        <% } %>
                    </div>
                    <p class="dashboard-muted-note">Self-reported LSAS averages (1–5 scale). Bars represent the proportion of the maximum possible score, not externally validated proficiency.</p>
                <% } %>
            </div>
        </section>

        <section class="dashboard-lower-grid">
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
            <div class="dashboard-panel">
                <div class="dashboard-panel-header">
                    <h2>Areas for Development</h2>
                    <a href="<%= esc(ctx) %>/student/profile-analysis">View Analysis →</a>
                </div>
                <% if (d.targetCareerId <= 0) { %>
                    <p class="dashboard-placeholder">Select a target career first to see relevant skills and technologies to develop.</p>
                    <a class="dashboard-learning-link" href="<%= esc(ctx) %>/student/career-recommendations">Select Target Career →</a>
                <% } else if (!d.targetAnalysisReady) { %>
                    <p class="dashboard-placeholder">Analysis is not available yet for <%= esc(d.targetCareerName) %>. Complete your profile or choose a career with finalized rules.</p>
                <% } else if (d.areasToDevelop.isEmpty()) { %>
                    <p class="dashboard-placeholder">All assessed technical skills and tools for your selected career are currently listed in your profile.</p>
                <% } else { %>
                    <p class="dashboard-muted-note dashboard-note-top">Target career: <strong><%= esc(d.targetCareerName) %></strong></p>
                    <div class="improvement-dashboard-list">
                        <% for (String area : d.areasToDevelop) { %>
                            <div class="improvement-dashboard-item">
                                <div class="improvement-dashboard-icon purple"><i class="bi bi-lightbulb"></i></div>
                                <div><h4><%= esc(area) %></h4>
                                    <p>Not currently listed in your career details. Consider reviewing this requirement.</p>
                                </div>
                            </div>
                        <% } %>
                    </div>
                    <p class="dashboard-muted-note">Not listed does not necessarily mean you lack the skill.</p>
                <% } %>
            </div>
        </section>

        <section class="dashboard-panel roadmap-dashboard-panel" id="learningSuggestions">
            <div class="dashboard-panel-header">
                <div><h2>Your Learning Suggestions</h2>
                    <p>Saved recommendations for your selected target career.</p>
                </div>
                <!-- Dedicated Learning Suggestion page has not been implemented yet. -->
            </div>
            <% if (!d.learningDataAvailable) { %>
                <p class="dashboard-placeholder">Learning Suggestion data is currently unavailable. Please check the server logs.</p>
            <% } else if (d.learningItems.isEmpty()) { %>
                <p class="dashboard-placeholder">No learning suggestions have been generated for your selected career yet. Once the Learning Suggestion feature is developed, saved recommendations will appear here.</p>
            <% } else { %>
                <div class="dashboard-roadmap">
                    <% for (int i = 0; i < d.learningItems.size(); i++) {
                        LearningPreview item = d.learningItems.get(i); %>
                        <% if (i > 0) { %><div class="dashboard-roadmap-line"></div><% } %>
                        <div class="dashboard-roadmap-step dashboard-suggest-item <%= i == 0 ? "active" : "" %>">
                            <div class="roadmap-step-number"><%= i + 1 %></div>
                            <h3><%= esc(item.skillName == null || item.skillName.isBlank() ? "Learning item" : item.skillName) %></h3>
                            <% if (item.action != null && !item.action.isBlank()) { %><p><%= esc(item.action) %></p><% } %>
                            <% if (item.title != null && !item.title.isBlank()) { %><p><%= esc(item.title) %></p><% } %>
                        </div>
                    <% } %>
                </div>
            <% } %>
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
