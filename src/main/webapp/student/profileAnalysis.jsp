<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Collections" %>
<%@ page import="java.util.Locale" %>
<%@ page import="com.careerpath.service.CareerRuleScoringService.RuleOutcome" %>
<%@ page import="com.careerpath.service.CareerRuleScoringService.ScoreReport" %>
<%!
    private String escapeHtml(Object value) {
        if (value == null) return "";
        return String.valueOf(value).replace("&", "&amp;")
                .replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
%>
<%
    String ctx = request.getContextPath();
    String headerName = (String) session.getAttribute("userName");
    String headerRole = (String) session.getAttribute("userRole");
    if (headerRole == null || headerRole.isBlank()) headerRole = "Student";
    String targetCareer = (String) request.getAttribute("targetCareerName");
    String message = (String) request.getAttribute("analysisMessage");
    ScoreReport report = (ScoreReport) request.getAttribute("analysisReport");
    List<RuleOutcome> strengths = (List<RuleOutcome>) request.getAttribute("strengths");
    List<RuleOutcome> notListed = (List<RuleOutcome>) request.getAttribute("notListed");
    List<RuleOutcome> personal = (List<RuleOutcome>) request.getAttribute("personalSkills");
    RuleOutcome academic = (RuleOutcome) request.getAttribute("academicOutcome");
    if (strengths == null) strengths = Collections.emptyList();
    if (notListed == null) notListed = Collections.emptyList();
    if (personal == null) personal = Collections.emptyList();
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Profile Analysis | Career Path</title>
    <link rel="stylesheet" href="<%= escapeHtml(ctx) %>/style.css">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    <style>
        .ia-wrap { max-width: 1180px; margin: 0 auto; padding: 20px 24px 60px; }
        .ia-card p {color:#746e86;line-height:1.7;}
        .ia-grid {display:grid;grid-template-columns:1fr 1fr;gap:20px;}
        .ia-card {background:#fff;border-radius:20px;padding:24px;box-shadow:0 8px 28px rgba(60,48,96,.055);margin-bottom:20px;}
        .ia-card h3 {color:#3f386d;display:flex;align-items:center;gap:10px;font-size:20px;margin:0 0 12px;}
        .ia-card h3 i{color:#8a79d1;}
        .ia-percent{font-size:42px;font-weight:800;color:#8372cf;}
        .ia-track {height:12px;background:#e9e5f2;border-radius:999px;overflow:hidden;margin:12px 0;}
        .ia-fill{height:100%;width:0;border-radius:999px;background:linear-gradient(90deg,#a69aeb,#82cdb9);}
        .ia-chips{display:flex;flex-wrap:wrap;gap:9px;margin-top:14px;}
        .ia-chip{padding:9px 12px;border-radius:999px;font-size:13px;font-weight:600;background:#edf9f4;color:#377b6b;}
        .ia-chip.tool{background:#f0edff;color:#6d60ab;}
        .ia-item{padding:13px 2px;border-bottom:1px solid #f1eef6;display:flex;align-items:flex-start;justify-content:space-between;gap:15px;}
        .ia-item:last-child{border-bottom:none;}
        /* Areas to Develop - 2 column layout */
.ia-development-grid {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    column-gap: 22px;
}

.ia-development-grid .ia-item {
    min-width: 0;
}

/* Single column on small screens */
@media (max-width: 600px) {
    .ia-development-grid {
        grid-template-columns: 1fr;
    }
}
        .ia-item strong{color:#4a426b;font-size:14px;}
        .ia-item small{display:block;margin-top:4px;color:#878096;}
        .ia-dot{color:#8575d2;margin-right:7px;}
        .ia-score{white-space:nowrap;font-size:13px;color:#796bb4;font-weight:750;}
        .ia-note{font-size:13px;color:#756e85;background:#f8f6fd;border-radius:12px;padding:12px 15px;line-height:1.65;margin-top:16px;}
        .ia-link{display:inline-flex;align-items:center;gap:8px;background:#8274d3;color:white;text-decoration:none;
            padding:12px 17px;border-radius:12px;font-weight:700;font-size:14px;margin-top:15px;}
        .ia-secondary{background:#f0edfb;color:#6459a5;}
        .ia-actions{display:flex;flex-wrap:wrap;gap:12px;}
        .ia-muted{font-size:14px; color:#746e86;line-height:1.75;}
        .ia-empty{display:flex;gap:12px;align-items:flex-start;border-radius:15px;padding:19px;background:#f6f3fd; color:#59507e;}
        .ia-empty i{font-size:22px;color:#8e7dcb;}
        @media(max-width:850px){.ia-grid{grid-template-columns:1fr;}.ia-wrap{padding:16px;}}

        /* Same centered hero language as Skills Assessment Result */
        .feature-result-hero {
            padding: 48px 16px 40px;
            margin: 12px auto 8px;
            text-align: center;
        }
        .feature-result-overline {
            display: block;
            color: #746EB5;
            font-size: 11px;
            font-weight: 700;
            letter-spacing: 1.5px;
        }
        .feature-result-hero h1 {
            margin: 13px 0 14px;
            font-size: clamp(30px, 3.4vw, 45px);
            font-weight: 700;
            line-height: 1.2;
            letter-spacing: -0.8px;
            color: #342D64;
        }
        .feature-result-hero h1 span { color: #948AF3; }
        .feature-result-hero p {
            max-width: 660px;
            margin: 0 auto;
            font-size: 14px;
            line-height: 1.8;
            color: #837D91;
        }
        .feature-result-icon {
            width: 60px;
            height: 60px;
            margin: 26px auto 0;
            border-radius: 50%;
            background: #DDF3F2;
            color: #477D74;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 26px;
        }
        .feature-career-context {
            display: flex;
            align-items: center;
            gap: 19px;
            margin: 0 0 26px;
            padding: 24px 28px;
            border: 1px solid #E6E0F2;
            border-radius: 23px;
            background: #FFFFFF;
            box-shadow: 0 8px 26px rgba(52,45,100,0.05);
        }
        .feature-career-icon {
            width: 64px;
            height: 64px;
            flex: 0 0 64px;
            display: grid;
            place-items: center;
            border-radius: 18px;
            background: #EEEAFD;
            color: #8174CA;
            font-size: 27px;
        }
        .feature-career-copy { flex: 1; min-width: 0; }
        .feature-career-copy .feature-career-label {
            display: block;
            color: #8D8797;
            font-size: 11px;
            font-weight: 700;
            letter-spacing: 1px;
        }
        .feature-career-copy h2 {
            color: #342D64;
            font-size: 25px;
            line-height: 1.3;
            margin: 5px 0 4px;
            overflow-wrap: anywhere;
        }
        .feature-career-copy p {
            font-size: 13px;
            line-height: 1.6;
            color: #837D91;
            margin: 0;
        }
        .feature-career-change {
            display: inline-flex;
            align-items: center;
            gap: 8px;
            flex-shrink: 0;
            color: #675EC2;
            background: #F2EFFB;
            border-radius: 12px;
            padding: 11px 15px;
            font-size: 12px;
            font-weight: 700;
            text-decoration: none;
        }
        .feature-career-change:hover { background: #E6DFF9; }
        .feature-header-user .dashboard-avatar a {
            display: flex;
            width: 100%;
            height: 100%;
            justify-content: center;
            align-items: center;
            text-decoration: none;
            color: white;
        }
        @media (max-width: 700px) {
            .feature-result-hero { padding: 35px 7px 30px; }
            .feature-career-context { align-items: flex-start; flex-wrap: wrap; padding: 20px; }
            .feature-career-icon { width: 50px; height: 50px; flex-basis: 50px; font-size: 22px; }
            .feature-career-copy h2 { font-size: 21px; }
            .feature-career-change { margin-left: 0; }
            .feature-header-user > div:last-child { display: none; }
        }
    </style>
</head>
<body class="dashboard-body">
<div class="student-dashboard">
    <% request.setAttribute("activeStudentNav", "analysis"); %>
    <%@ include file="/student/studentSidebar.jspf" %>
    <main class="student-main">
        <div class="ia-wrap">
            <header class="dashboard-header">
                <div class="dashboard-header-left">
                    <button type="button" class="sidebar-toggle" id="sidebarToggle" aria-label="Toggle sidebar"><i class="bi bi-list"></i></button>
                    <div><h1>Profile Analysis</h1><p>Understand your strengths and plan your next steps.</p></div>
                </div>
                <% if (headerName != null && !headerName.isBlank()) { %>
                <div class="dashboard-user feature-header-user">
                    <div class="dashboard-avatar">
                        <a href="<%= escapeHtml(ctx) %>/student/profile" aria-label="Open my profile"><i class="bi bi-person-fill"></i></a>
                    </div>
                    <div><strong><%= escapeHtml(headerName) %></strong><span><%= escapeHtml(headerRole) %></span></div>
                </div>
                <% } %>
            </header>
            <!-- Centered intro inspired by the Skills Assessment Result page -->
            <section class="feature-result-hero" aria-labelledby="profileHeroTitle">
                <span class="feature-result-overline">YOUR CAREER PROFILE</span>
                <h1 id="profileHeroTitle">Your <span>Profile Analysis</span></h1>
                <p>Explore how your current academic performance, reported technical skills
                   and personal skills align with your chosen IT career.</p>
                <div class="feature-result-icon" aria-hidden="true"><i class="bi bi-bar-chart-line"></i></div>
            </section>

            <!-- Selected target career remains database-driven -->
            <section class="feature-career-context">
                <div class="feature-career-icon" aria-hidden="true"><i class="bi bi-bullseye"></i></div>
                <div class="feature-career-copy">
                    <span class="feature-career-label">YOUR TARGET CAREER</span>
                    <h2><%= targetCareer == null ? "No target career selected" : escapeHtml(targetCareer) %></h2>
                    <p>Compare your current profile with the requirements for this career.</p>
                </div>
                <a class="feature-career-change" href="<%= escapeHtml(ctx) %>/student/career-recommendations">
                    Change career <i class="bi bi-arrow-right"></i>
                </a>
            </section>

            <% if (message != null) { %>
                <section class="ia-card">
                    <div class="ia-empty"><i class="bi bi-info-circle"></i><div><strong>Analysis not available yet</strong><p class="ia-muted"><%= escapeHtml(message) %></p></div></div>
                    <a class="ia-link" href="<%= escapeHtml(ctx) %>/student/career-recommendations"><i class="bi bi-arrow-left"></i> Choose Target Career</a>
                </section>
            <% } else if (report != null && !report.isComplete()) { %>
                <section class="ia-card">
                    <h3><i class="bi bi-clipboard2-check"></i> Complete your profile</h3>
                    <p>We need these details before interpreting your career suitability.</p>
                    <% for (String missing : report.getMissingInputs()) { %>
                        <div class="ia-item"><span><i class="bi bi-exclamation-circle ia-dot"></i><%= escapeHtml(missing) %></span></div>
                    <% } %>
                    <div class="ia-actions">
                        <a class="ia-link" href="<%= escapeHtml(ctx) %>/student/profile">My Profile</a>
                        <a class="ia-link ia-secondary" href="<%= escapeHtml(ctx) %>/user/detailsForm">Career Details</a>
                        <a class="ia-link ia-secondary" href="<%= escapeHtml(ctx) %>/student/assessment">Skills Assessment</a>
                    </div>
                </section>
            <% } else if (report != null && report.isComplete() && report.getSuitabilityPercent() != null) {
                String percent = String.format(Locale.US,"%.2f",report.getSuitabilityPercent()); %>
                <section class="ia-card">
                    <h3><i class="bi bi-stars"></i> Current Career Suitability</h3>
                    <div class="ia-percent"><%= percent %>%</div>
                    <div class="ia-track"><div class="ia-fill" data-value="<%= percent %>"></div></div>
                    <p class="ia-muted">Your current profile alignment for <strong><%= escapeHtml(targetCareer) %></strong>. This is not a prediction of getting hired.</p>
                </section>
                <div class="ia-grid">
                    <section class="ia-card">
                        <h3><i class="bi bi-check-circle"></i> Demonstrated Strengths</h3>
                        <p class="ia-muted">Technical skills and tools you have reported that match this career's requirements.</p>
                        <% if (strengths.isEmpty()) { %>
                            <p class="ia-muted">No matching technical skills or tools are currently listed. You can update your Career Details form.</p>
                        <% } else { %>
                            <div class="ia-chips">
                                <% for (RuleOutcome item : strengths) { %>
                                    <span class="ia-chip <%= "TOOL".equals(item.getRequirementType()) ? "tool" : "" %>"><%= escapeHtml(item.getRequirementName()) %></span>
                                <% } %>
                            </div>
                        <% } %>
                    </section>
                    <section class="ia-card">
                        <h3><i class="bi bi-lightbulb"></i> Areas to Develop</h3>
                        <p class="ia-muted">These career-related skills or tools aren't currently listed in your profile. Explore them or add them if you already know them.</p>
                        <% if (notListed.isEmpty()) { %>
                            <p class="ia-muted">All assessed technical skills and tools for this career are listed in your profile.</p>
                        <% } else { %>
    <div class="ia-development-grid">
        <% for (RuleOutcome item : notListed) { %>
            <div class="ia-item">
                <div>
                    <strong>
                        <i class="bi bi-plus-circle ia-dot"></i>
                        <%= escapeHtml(item.getRequirementName()) %>
                    </strong>

                    <small>
                        <%= "TOOL".equals(item.getRequirementType())
                            ? "Tool or technology"
                            : "Technical skill" %>
                    </small>
                </div>
            </div>
        <% } %>
    </div>
<% } %>
                        <p class="ia-note">Not listed does not mean you lack the skill. This list is based on your self-reported details.</p>
                    </section>
                    <section class="ia-card">
                        <h3><i class="bi bi-people"></i> Personal Skills Snapshot</h3>
                        <p class="ia-muted">Your latest completed LSAS assessment results. Scores are shown descriptively, without unvalidated pass/fail thresholds.</p>
                        <% for (RuleOutcome item : personal) {
                            double lsasAverage = 1.0 + 4.0 * item.getMatchFactor(); %>
                            <div class="ia-item"><strong><%= escapeHtml(item.getRequirementName()) %></strong>
                                <span class="ia-score"><%= String.format(Locale.US,"%.2f",lsasAverage) %> / 5</span></div>
                        <% } %>
                    </section>
                    <section class="ia-card">
                        <h3><i class="bi bi-mortarboard"></i> Academic Performance</h3>
                        <% if (academic != null) { %>
                            <div class="ia-item"><strong>Recorded CGPA</strong>
                                <span class="ia-score"><%= String.format(Locale.US,"%.2f",academic.getMatchFactor()*4.0) %> / 4.00</span></div>
                            <p class="ia-note">The current prototype uses CGPA as a general academic factor. Career-specific course alignment has not been evaluated yet.</p>
                        <% } else { %>
                            <p class="ia-muted">No academic factor is available for this career.</p>
                        <% } %>
                    </section>
                </div>
                <section class="ia-card">
                    <h3><i class="bi bi-signpost-split"></i> Your Next Steps</h3>
                    <p class="ia-muted">Start with the skills and technologies above, keep your details updated, and reassess your progress after learning something new.</p>
                    <div class="ia-actions">
                        <a class="ia-link" href="<%= escapeHtml(ctx) %>/user/detailsForm"><i class="bi bi-pencil-square"></i> Update Career Details</a>
                        <a class="ia-link ia-secondary" href="<%= escapeHtml(ctx) %>/student/career-recommendations"><i class="bi bi-arrow-left"></i> Career Recommendations</a>
                    </div>
                    <p class="ia-note">Prototype analysis based on sampled job advertisements and sample AHP weights. It is a learning aid, not a formal measure of employability.</p>
                </section>
            <% } else { %>
                <section class="ia-card"><p class="ia-muted">The analysis is not available. Please return to Career Recommendations.</p></section>
            <% } %>
        </div>
    </main>
</div>
<script>
    const toggle = document.getElementById("sidebarToggle");
    const dashboard = document.querySelector(".student-dashboard");
    if (toggle && dashboard) {
        toggle.addEventListener("click", () => dashboard.classList.toggle("sidebar-collapsed"));
    }
    document.querySelectorAll(".ia-fill").forEach(bar => {
        const n = Number(bar.dataset.value);
        bar.style.width = (Number.isFinite(n) ? Math.max(0,Math.min(100,n)) : 0) + "%";
    });
</script>
</body>
</html>
