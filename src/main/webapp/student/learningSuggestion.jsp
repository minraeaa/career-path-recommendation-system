<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.Locale" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="com.careerpath.service.CareerRuleScoringService.ScoreReport" %>
<%@ page import="com.careerpath.service.LearningSuggestionService.LearningPlan" %>
<%@ page import="com.careerpath.service.LearningSuggestionService.SkillSuggestion" %>
<%@ page import="com.careerpath.service.LearningSuggestionService.Resource" %>
<%!
    private String esc(Object val) {
        if (val == null) return "";
        return String.valueOf(val).replace("&", "&amp;")
                .replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
%>
<%
    String ctx = request.getContextPath();
    String selectedCareerName = (String) request.getAttribute("selectedCareerName");
    String learningMessage = (String) request.getAttribute("learningMessage");
    List<Map<String, Object>> careerOptions =
            (List<Map<String, Object>>) request.getAttribute("careerOptions");
    Long selectedCareerId = (Long) request.getAttribute("selectedCareerId");
    String careerQuery = selectedCareerId == null ? "" : "?careerId=" + selectedCareerId;
    if (careerOptions == null) careerOptions = java.util.Collections.emptyList();
    ScoreReport report = (ScoreReport) request.getAttribute("learningScoreReport");
    LearningPlan plan = (LearningPlan) request.getAttribute("learningPlan");
    String userRole = String.valueOf(session.getAttribute("userRole"));
    if ("null".equalsIgnoreCase(userRole)) userRole = "Student";
    String headerName = (String) session.getAttribute("userName");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Learning Suggestion | Career Path</title>
    <link rel="stylesheet" href="<%= esc(ctx) %>/style.css">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    <style>
        .ls-page {max-width:1180px;margin:0 auto;padding:20px 24px 65px;}
        .ls-panel {background:#fff;border:1px solid #f0ecf6;border-radius:20px;
            padding:25px;margin-bottom:20px;box-shadow:0 8px 26px rgba(68,54,99,.04);}
        .ls-panel h3 {color:#3e3768;font-size:20px;margin:0 0 10px;}
        .ls-muted {color:#767188;font-size:14px;line-height:1.7;}
        .ls-stats {display:flex;gap:12px;flex-wrap:wrap;margin:0 0 25px;}
        .ls-stat {background:#fff;border:1px solid #E6E0F2;
            border-radius:14px;padding:14px 18px;min-width:135px;}
        .ls-stat strong {display:block;color:#51478e;font-size:23px;line-height:1.2;}
        .ls-stat span {font-size:12px;color:#777188;display:block;margin-top:5px;}
        .ls-grid {display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:18px;}
        .ls-item {border:1px solid #ece8f3;background:#fff;border-radius:18px;padding:22px;
            min-width:0;box-shadow:0 7px 24px rgba(70,57,103,.035);}
        .ls-item-head {display:flex;align-items:flex-start;gap:13px;margin-bottom:13px;}
        .ls-number {width:33px;height:33px;flex:0 0 33px;display:grid;place-items:center;
            background:#eae5fb;border-radius:10px;color:#7466bb;font-size:13px;font-weight:800;}
        .ls-item h4 {font-size:17px;line-height:1.45;color:#3b3566;margin:0 0 4px;overflow-wrap:anywhere;}
        .ls-kind {font-size:12px;color:#88809a;}
        .ls-resources {border-top:1px solid #f1edf7;padding-top:13px;margin-top:15px;}
        .ls-resources-title {font-size:12px;font-weight:800;color:#7166a7;margin:0 0 8px;}
        .ls-resource {border-radius:12px;background:#f8f7fd;padding:13px;margin:10px 0;}
        .ls-resource a {text-decoration:none;color:#6654b3;font-weight:700;
            display:inline-flex;align-items:center;gap:7px;overflow-wrap:anywhere;}
        .ls-resource strong {color:#4d4675;overflow-wrap:anywhere;}
        .ls-resource small {display:block;color:#878198;margin-top:5px;}
        .ls-resource p {margin:6px 0 0;color:#777188;font-size:12px;line-height:1.6;}
        .ls-quiet {border-radius:12px;background:#f8f7fc;padding:14px;color:#807a8e;
            font-size:13px;line-height:1.6;}
        .ls-action-row {display:flex;gap:11px;flex-wrap:wrap;margin-top:18px;}
        .ls-button {display:inline-flex;align-items:center;gap:8px;text-decoration:none;
            background:#8374d2;color:#fff;padding:12px 16px;border-radius:12px;
            font-size:14px;font-weight:700;}
        .ls-button.secondary {color:#6254ab;background:#f0edfb;}
        .ls-note {font-size:12px;color:#7a748c;line-height:1.7;margin:12px 0 0;}
        @media(max-width:850px){.ls-grid{grid-template-columns:1fr;}.ls-page{padding:15px;}}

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

        .career-analysis-form {
            margin-top: 14px;
            max-width: 420px;
        }

        .career-analysis-form label {
            display: block;
            margin-bottom: 7px;
            color: #746e86;
            font-size: 12px;
            font-weight: 600;
        }

        .career-analysis-form select {
            width: 100%;
            padding: 12px 14px;
            border: 1px solid #e2dcef;
            border-radius: 11px;
            background: #faf9ff;
            color: #40386e;
            font-family: inherit;
            font-size: 13px;
            outline: none;
            cursor: pointer;
        }

        .career-analysis-form select:focus {
            border-color: #9283dc;
            box-shadow: 0 0 0 3px rgba(146, 131, 220, 0.12);
        }

        .feature-career-context {
            align-items: flex-start;
        }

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
    <% request.setAttribute("activeStudentNav", "learning"); %>
    <%@ include file="/student/studentSidebar.jspf" %>

    <main class="student-main">
        <div class="ls-page">
            <header class="dashboard-header">
                <div class="dashboard-header-left">
                    <button type="button" class="sidebar-toggle" id="sidebarToggle" aria-label="Toggle sidebar"><i class="bi bi-list"></i></button>
                    <div><h1>Learning Suggestion</h1><p>Explore skills to develop and learning resources for your selected IT career.</p></div>
                </div>
                <% if (headerName != null && !headerName.isBlank()) { %>
                <div class="dashboard-user feature-header-user">
                    <div class="dashboard-avatar">
                        <a href="<%= esc(ctx) %>/student/profile" aria-label="Open my profile"><i class="bi bi-person-fill"></i></a>
                    </div>
                    <div><strong><%= esc(headerName) %></strong><span><%= esc(userRole) %></span></div>
                </div>
                <% } %>
            </header>

            <!-- Centered intro inspired by the Skills Assessment Result page -->
            <section class="feature-result-hero" aria-labelledby="learningHeroTitle">
                <span class="feature-result-overline">PERSONALIZED LEARNING</span>
                <h1 id="learningHeroTitle">Your <span>Learning Suggestions</span></h1>
                <p>Explore skills to develop and curated learning resources that may help
                   you develop skills for the IT career you select.</p>
                <div class="feature-result-icon" aria-hidden="true"><i class="bi bi-journal-bookmark"></i></div>
            </section>
            
<!-- User-selected career for learning suggestions. No saved Target Career is used. -->
<section class="feature-career-context">

    <div class="feature-career-icon" aria-hidden="true">
        <i class="bi bi-journal-bookmark"></i>
    </div>

    <div class="feature-career-copy">

        <span class="feature-career-label">
            CAREER SELECTED
        </span>

        <h2>
            <%= selectedCareerName == null
                ? "Select a career"
                : esc(selectedCareerName) %>
        </h2>

        <p>
            Choose any available IT career to view its development
            areas and matching learning resources.
        </p>

        <form method="get"
              action="<%= esc(ctx) %>/student/learning-suggestion"
              class="career-analysis-form">

            <label for="learningCareer">
                Select a career
            </label>

            <select id="learningCareer"
                    name="careerId"
                    onchange="this.form.submit()"
                    required>

                <option value="">Select a career</option>

                <% for (Map<String, Object> option : careerOptions) {

                    long optionId =
                        ((Number) option.get("id")).longValue();

                    String optionName =
                        String.valueOf(option.get("name"));

                %>

                    <option value="<%= optionId %>"
                        <%= selectedCareerId != null
                            && selectedCareerId.longValue() == optionId
                            ? "selected"
                            : "" %>>

                        <%= esc(optionName) %>

                    </option>

                <% } %>

            </select>

            <noscript>
                <button type="submit" class="feature-career-change">
                    View Suggestions
                </button>
            </noscript>

        </form>

    </div>

</section>

            <% if (plan != null) { %>
                <div class="ls-stats" aria-label="Learning suggestion summary">
                    <div class="ls-stat"><strong><%= plan.getAreaCount() %></strong><span>Areas to explore</span></div>
                    <div class="ls-stat"><strong><%= plan.getCuratedResourceCount() %></strong><span>Curated resource matches</span></div>
                    <% if (plan.getSuitabilityPercent() != null) { %>
                        <div class="ls-stat"><strong><%= String.format(Locale.US,"%.1f%%",plan.getSuitabilityPercent()) %></strong><span>Career suitability</span></div>
                    <% } %>
                </div>
            <% } %>

            <% if (learningMessage != null) { %>
                <section class="ls-panel">
                    <h3><i class="bi bi-info-circle"></i> Learning suggestions not available</h3>
                    <p class="ls-muted"><%= esc(learningMessage) %></p>
                    <p class="ls-muted">Use the career selector above to choose a different career.</p>
                </section>
            <% } else if (report != null && !report.isComplete()) { %>
                <section class="ls-panel">
                    <h3>Complete your profile first</h3>
                    <p class="ls-muted">The same information used in Career Recommendations is required for reliable learning suggestions:</p>
                    <% for (String missing : report.getMissingInputs()) { %>
                        <p class="ls-muted"><i class="bi bi-exclamation-circle"></i> <%= esc(missing) %></p>
                    <% } %>
                    <div class="ls-action-row">
                        <a class="ls-button" href="<%= esc(ctx) %>/student/profile">My Profile</a>
                        <a class="ls-button secondary" href="<%= esc(ctx) %>/user/detailsForm">Career Details</a>
                        <a class="ls-button secondary" href="<%= esc(ctx) %>/student/assessment">Skills Assessment</a>
                    </div>
                </section>
            <% } else if (plan != null) { %>
                <% if (!plan.isResourceCatalogAvailable()) { %>
                    <div class="ls-quiet" style="margin-bottom:18px">The learning resource catalog could not be loaded. Your career-based development areas are still shown below.</div>
                <% } %>

                <% if (plan.getSuggestions().isEmpty()) { %>
                    <section class="ls-panel">
                        <h3><i class="bi bi-check-circle"></i> No unlisted requirements</h3>
                        <p class="ls-muted">All technical skills and tools evaluated for this selected career are currently listed in your profile. This does not independently verify proficiency.</p>
                        <a class="ls-button secondary" href="<%= esc(ctx) %>/student/profile-analysis<%= careerQuery %>">View Profile Analysis</a>
                    </section>
                <% } else { %>
                    <section class="ls-panel">
                        <h3>Suggested learning priorities</h3>
                        <p class="ls-muted">These are ordered using the sampled job-ad evidence for your chosen career. A skill being absent from your profile does not mean you lack it.</p>
                    </section>
                    <div class="ls-grid">
                        <% int index = 0;
                           for (SkillSuggestion item : plan.getSuggestions()) {
                               index++; %>
                            <article class="ls-item">
                                <div class="ls-item-head">
                                    <div class="ls-number"><%= index %></div>
                                    <div><h4><%= esc(item.getSkillName()) %></h4><span class="ls-kind"><%= esc(item.getTypeLabel()) %></span></div>
                                </div>
                                <p class="ls-muted">This requirement is not currently listed in your Career Details profile. Consider exploring it, or update your profile if you already have experience.</p>
                                <div class="ls-resources">
                                    <p class="ls-resources-title">LEARNING RESOURCES</p>
                                    <% if (item.getResources().isEmpty()) { %>
                                        <div class="ls-quiet">No curated learning resource has been added for this skill yet.</div>
                                    <% } else {
                                        for (Resource resource : item.getResources()) { %>
                                            <div class="ls-resource">
                                                <% if (resource.getUrl() != null) { %>
                                                    <a href="<%= esc(resource.getUrl()) %>" target="_blank" rel="noopener noreferrer"><%= esc(resource.getTitle()) %> <i class="bi bi-box-arrow-up-right"></i></a>
                                                <% } else { %>
                                                    <strong><%= esc(resource.getTitle()) %></strong>
                                                <% } %>
                                                <% if (resource.getType() != null && !resource.getType().isBlank()) { %>
                                                    <small><%= esc(resource.getType()) %></small>
                                                <% } %>
                                                <% if (resource.getDescription() != null && !resource.getDescription().isBlank()) { %>
                                                    <p><%= esc(resource.getDescription()) %></p>
                                                <% } %>
                                            </div>
                                        <% }
                                       } %>
                                </div>
                            </article>
                        <% } %>
                    </div>
                <% } %>
                <section class="ls-panel" style="margin-top:20px">
                    <h3>Your next steps</h3>
                    <p class="ls-muted">Explore the relevant skills, record new competencies when you have gained them, and revisit your career suitability and Profile Analysis.</p>
                    <div class="ls-action-row">
                        <a class="ls-button" href="<%= esc(ctx) %>/user/detailsForm"><i class="bi bi-pencil-square"></i> Update Career Details</a>
                        <a class="ls-button secondary" href="<%= esc(ctx) %>/student/profile-analysis<%= careerQuery %>"><i class="bi bi-bar-chart"></i> Profile Analysis</a>
                    </div>
                    <p class="ls-note">Suggestions are guidance, not course enrollment, proof of skill proficiency, or a hiring prediction. Only active learning resources entered in the system are linked.</p>
                </section>
            <% } else { %>
                <section class="ls-panel"><p class="ls-muted">Your learning suggestions are not available yet.</p></section>
            <% } %>
        </div>
    </main>
</div>
<script>
    const toggle = document.getElementById('sidebarToggle');
    const dashboard = document.querySelector('.student-dashboard');
    if (toggle && dashboard) {
        toggle.addEventListener('click', function(){ dashboard.classList.toggle('sidebar-collapsed'); });
    }
</script>
</body>
</html>
