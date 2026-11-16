
<%@ page import="java.util.Locale" %>
<%@ page import="com.careerpath.service.CareerRuleScoringService.ScoreReport" %>
<%@ page import="java.util.Map" %>

<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>

<%@ page import="java.util.List" %>
<%@ page import="java.util.Collections" %>
<%@ page import="java.util.Objects" %>
<%@ page import="java.util.Set" %>
<%@ page import="java.util.TreeSet" %>
<%@ page import="com.careerpath.model.Career" %>

<%!
    private String esc(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }

    private String getCareerIcon(String name) {
        if (name == null) return "bi-laptop";

        String n = name.toLowerCase();

        if (n.contains("full stack")) return "bi-layers";
        if (n.contains("backend")) return "bi-database";
        if (n.contains("frontend")) return "bi-window";
        if (n.contains("mobile")) return "bi-phone";
        if (n.contains("software engineer") || n.contains("software developer"))
            return "bi-code-slash";
        if (n.contains("system analyst")) return "bi-diagram-3";
        if (n.contains("business analyst")) return "bi-briefcase";
        if (n.contains("data analyst")) return "bi-bar-chart";
        if (n.contains("data engineer")) return "bi-database-gear";
        if (n.contains("machine learning") || n.contains("ai /"))
            return "bi-cpu";
        if (n.contains("network")) return "bi-hdd-network";
        if (n.contains("cloud") || n.contains("devops")) return "bi-cloud";
        if (n.contains("cybersecurity")) return "bi-shield-lock";
        if (n.contains("qa") || n.contains("test engineer")) return "bi-bug";
        if (n.contains("ui/ux")) return "bi-palette";

        return "bi-laptop";
    }
%>

<%
    String ctx = request.getContextPath();

    List<Career> careers =
        (List<Career>) request.getAttribute("careers");

    if (careers == null) {
        careers = Collections.emptyList();
    }

    Integer selectedCareerId =
        (Integer) request.getAttribute("selectedCareerId");

    String csrfToken =
        (String) session.getAttribute("careerCsrfToken");

    Set<String> domains = new TreeSet<>();

    for (Career career : careers) {
        if (career.getCareerDomain() != null) {
            domains.add(career.getCareerDomain());
        }
    }

    
Map<Long, ScoreReport> scoresByCareerId =
    (Map<Long, ScoreReport>)
        request.getAttribute("scoresByCareerId");

if (scoresByCareerId == null) {
    scoresByCareerId = Collections.emptyMap();
}

Map<Long, Integer> ranksByCareerId =
    (Map<Long, Integer>)
        request.getAttribute("ranksByCareerId");

if (ranksByCareerId == null) {
    ranksByCareerId = Collections.emptyMap();
}

boolean rankingReady = Boolean.TRUE.equals(
    request.getAttribute("rankingReady")
);


%>

<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Career Recommendations</title>

    <link rel="stylesheet"
          href="<%= esc(ctx) %>/style.css">

    <link rel="stylesheet"
          href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
</head>

<body class="dashboard-body">

<div class="student-dashboard">

    <% request.setAttribute("activeStudentNav", "careers"); %>
    <%@ include file="/student/studentSidebar.jspf" %>


    <!-- =====================================
         MAIN CONTENT - SAME AS DASHBOARD
    ====================================== -->

    <main class="student-main">

        <!-- HEADER - SAME AS DASHBOARD -->

        <header class="dashboard-header">

            <div class="dashboard-header-left">

                <button type="button"
                        class="sidebar-toggle"
                        id="sidebarToggle"
                        aria-label="Toggle sidebar">

                    <i class="bi bi-list"></i>
                </button>

                <div>

                    <h1>Career Recommendations</h1>

                    <p>
                        Discover IT career paths that match
                        your interests and skills.
                    </p>

                </div>

            </div>


            <div class="dashboard-user">

                <div class="dashboard-avatar">

                    <a href="<%= esc(ctx) %>/student/profile">
                        <i class="bi bi-person-fill"></i>
                    </a>

                </div>

                <div>
                    <strong>${student.fullName}</strong>
                    <span>Student</span>
                </div>

            </div>

        </header>


        <!-- =====================================
             CENTERED PAGE HEADING
        ====================================== -->

        <section class="rec-hero">

            <span class="rec-eyebrow">
                EXPLORE YOUR FUTURE
            </span>

            <h2>
                Career
                <span>Recommendations</span>
            </h2>

            <p>
                Discover IT career paths that interest you
                and select a target career to work toward.
            </p>

            <div class="rec-hero-icon">
                <i class="bi bi-stars"></i>
            </div>

        </section>


        <!-- SUCCESS MESSAGE -->

        <% if ("1".equals(request.getParameter("saved"))) { %>

            <div class="rec-success">
                <i class="bi bi-check-circle-fill"></i>
                Target career selected successfully
            </div>

        <% } %>


        <!-- =====================================
             EXPLORE CAREERS
        ====================================== -->

        <section class="rec-section">

            <div class="rec-section-header">

                <div>

                    <span class="rec-eyebrow">
                        DISCOVER CAREERS
                    </span>

                    <h2>Explore IT Career Paths</h2>

                    <p>
                        Browse available careers and find
                        the direction that inspires you.
                    </p>

                </div>

                <span class="rec-career-count"
                      id="careerCount">

                    <%= careers.size() %> Careers

                </span>

            </div>


            <!-- SEARCH AND DOMAIN FILTER -->

            <div class="rec-filters">

                <div class="rec-search">

                    <i class="bi bi-search"></i>

                    <input type="search"
                           id="careerSearch"
                           placeholder="Search IT careers..."
                           aria-label="Search IT careers">

                </div>


                <div class="rec-domain-filter">

                    <i class="bi bi-funnel"></i>

                    <select id="careerDomain"
                            aria-label="Filter careers by domain">

                        <option value="">All Domains</option>

                        <% for (String domain : domains) { %>

                            <option value="<%= esc(domain) %>">
                                <%= esc(domain) %>
                            </option>

                        <% } %>

                    </select>

                </div>

            </div>


            <!-- =====================================
                 CAREER CARDS
            ====================================== -->

            <div class="rec-career-grid">

                <% for (Career career : careers) {

                    boolean selected = Objects.equals(
                        selectedCareerId,
                        career.getCareerId()
                    );

                    String icon = getCareerIcon(
                        career.getCareerName()
                    );

                    String theme =
                        "rec-theme-" +
                        ((career.getCareerId() - 1) % 6 + 1);
                %>

                <article class="rec-career-card <%= theme %>"
                         data-name="<%= esc(career.getCareerName()) %>"
                         data-domain="<%= esc(career.getCareerDomain()) %>">

                    <!-- FADED ICON BACKGROUND -->

                    <i class="bi <%= icon %> rec-watermark"
                       aria-hidden="true"></i>


                    <!-- SMALL ICON -->

                    <div class="rec-card-icon">
                        <i class="bi <%= icon %>"></i>
                    </div>


                    <!-- SELECTED BADGE -->

                    <% if (selected) { %>

                        <span class="rec-selected-badge">
                            <i class="bi bi-check-circle-fill"></i>
                            My Target
                        </span>

                    <% } %>


                    <span class="rec-card-domain">
                        <%= esc(career.getCareerDomain()) %>
                    </span>


                    <h3>
                        <%= esc(career.getCareerName()) %>
                    </h3>


                    <p class="rec-card-description">
                        <%= esc(career.getDescription()) %>
                    </p>

                    
<!-- CAREER SUITABILITY -->

<!-- =========================================
     CAREER SUITABILITY - ALL FIVE CAREERS
========================================= -->

<%
    long cardCareerId = career.getCareerId();

    ScoreReport cardScore =
        scoresByCareerId.get(cardCareerId);

    Integer careerRank =
        ranksByCareerId.get(cardCareerId);
%>

<% if (cardScore != null) { %>

    <% if (cardScore.isComplete()
            && cardScore.getSuitabilityPercent() != null) {

        double score = Math.max(
            0,
            Math.min(
                100,
                cardScore.getSuitabilityPercent()
            )
        );

        String scoreText = String.format(
            java.util.Locale.US,
            "%.2f",
            score
        );
    %>

        <div class="rec-match-section">

            <div class="rec-match-top">

                <span class="rec-match-label">
                    <i class="bi bi-stars"></i>
                    Career Suitability
                </span>

                <span class="rec-match-percentage">
                    <%= scoreText %>%
                </span>

            </div>

            
<!-- PROGRESS BAR -->
<div class="rec-match-progress">

    <div class="rec-match-fill"
         data-score="<%= scoreText %>">
    </div>

</div>

            <p class="rec-match-description">
                Based on your academic performance,
                technical skills, tools and
                personal competencies.
            </p>

            <% if (rankingReady
                    && careerRank != null) { %>

                <div class="rec-rank">

                    <i class="bi bi-trophy"></i>

                    <% if (careerRank == 1) { %>
                        Top Match ·
                    <% } %>

                    Rank #<%= careerRank %> of 5

                </div>

            <% } else { %>

                <span class="rec-prototype-label">
                    Prototype score
                </span>

            <% } %>

        </div>

    <% } else { %>

        <div class="rec-match-pending">

            <i class="bi bi-info-circle"></i>

            Complete your academic details,
            technical skills, tools and LSAS
            assessment to view your suitability score.

        </div>

    <% } %>

<% } %>

                    <div class="rec-requirements">

                        <% if (career.getRequirementCount() > 0) { %>

                            <i class="bi bi-list-check"></i>

                            <%= career.getRequirementCount() %>
                            requirements recorded

                        <% } else { %>

                            <i class="bi bi-clock-history"></i>

                            Requirements pending

                        <% } %>

                    </div>


                    <form action="<%= esc(ctx) %>/student/career-recommendations"
                          method="post">

                        <input type="hidden"
                               name="careerId"
                               value="<%= career.getCareerId() %>">

                        <input type="hidden"
                               name="csrfToken"
                               value="<%= esc(csrfToken) %>">

                        <button type="submit"
                                class="rec-select-button"
                                <%= selected ? "disabled" : "" %>>

                            <% if (selected) { %>

                                <i class="bi bi-check2"></i>
                                Current Target

                            <% } else { %>

                                Select Target Career
                                <i class="bi bi-arrow-right"></i>

                            <% } %>

                        </button>

                    </form>

                </article>

                <% } %>

            </div>


            <div class="rec-empty" id="careerEmpty" hidden>

                <i class="bi bi-search"></i>

                <h3>No careers found</h3>

                <p>Try another keyword or domain.</p>

            </div>

        </section>


        <!-- FOOTER NOTE -->

        <div class="rec-info-note">

            <i class="bi bi-info-circle"></i>

            Personalized suitability scores will appear
            once the career requirements knowledge base
            has been completed.

        </div>

    </main>

</div>


<script>

    // SAME SIDEBAR BEHAVIOR AS DASHBOARD

    const sidebarToggle =
        document.getElementById("sidebarToggle");

    const dashboard =
        document.querySelector(".student-dashboard");

    sidebarToggle.addEventListener("click", function () {
        dashboard.classList.toggle("sidebar-collapsed");
    });


    // SEARCH AND FILTER

    const searchInput =
        document.getElementById("careerSearch");

    const domainSelect =
        document.getElementById("careerDomain");

    const careerCards =
        document.querySelectorAll(".rec-career-card");

    const careerCount =
        document.getElementById("careerCount");

    const emptyMessage =
        document.getElementById("careerEmpty");


    function filterCareers() {

        const search =
            searchInput.value.trim().toLowerCase();

        const domain =
            domainSelect.value;

        let visibleCount = 0;

        careerCards.forEach(function (card) {

            const matchesName =
                card.dataset.name.toLowerCase()
                    .includes(search);

            const matchesDomain =
                domain === "" ||
                card.dataset.domain === domain;

            const visible =
                matchesName && matchesDomain;

            card.hidden = !visible;

            if (visible) {
                visibleCount++;
            }

        });

        careerCount.textContent =
            visibleCount + " Careers";

        emptyMessage.hidden =
            visibleCount !== 0;
    }


    searchInput.addEventListener(
        "input", filterCareers
    );

    domainSelect.addEventListener(
        "change", filterCareers
    );

    
/* CAREER SUITABILITY PROGRESS BAR */

document.querySelectorAll(".rec-match-fill")
    .forEach(function (bar) {

        const score = Number(
            bar.getAttribute("data-score")
        );

        const percentage = Number.isFinite(score)
            ? Math.max(0, Math.min(100, score))
            : 0;

        bar.style.width = percentage + "%";
    });


</script>

</body>
</html>
