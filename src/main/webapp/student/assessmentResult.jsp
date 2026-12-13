
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Collections" %>
<%@ page import="java.util.Locale" %>
<%@ page import="com.careerpath.model.SkillResult" %>

<%!
    // Escape user data before displaying in HTML
    private String esc(Object value) {
        if (value == null) return "";

        return String.valueOf(value)
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;");
    }

    // Match skill names to the colours in assessment.css
    private String colorForSkill(String skill) {
        if (skill == null) return "skill-color-5";

        switch (skill.trim().toLowerCase(Locale.ROOT)) {
            case "teamwork":
                return "skill-color-1";
            case "goal setting":
                return "skill-color-2";
            case "time management":
                return "skill-color-3";
            case "emotional skills":
                return "skill-color-4";
            case "interpersonal communication":
            case "interpersonal skills":
                return "skill-color-5";
            case "social skills":
                return "skill-color-6";
            case "leadership":
                return "skill-color-7";
            case "problem solving":
            case "problem solving and decision making":
                return "skill-color-8";
            default:
                return "skill-color-5";
        }
    }

    // Bootstrap icon for each LSAS category
    private String iconForSkill(String skill) {
        if (skill == null) return "bi-stars";

        switch (skill.trim().toLowerCase(Locale.ROOT)) {
            case "teamwork":
                return "bi-people";
            case "goal setting":
                return "bi-bullseye";
            case "time management":
                return "bi-clock-history";
            case "emotional skills":
                return "bi-heart-pulse";
            case "interpersonal communication":
            case "interpersonal skills":
                return "bi-chat-dots";
            case "social skills":
                return "bi-person-hearts";
            case "leadership":
                return "bi-award";
            case "problem solving":
            case "problem solving and decision making":
                return "bi-lightbulb";
            default:
                return "bi-stars";
        }
    }
%>

<%
    List<SkillResult> skillResults =
        (List<SkillResult>)
            request.getAttribute("skillResults");

    if (skillResults == null) {
        skillResults = Collections.emptyList();
    }

    SkillResult strongestSkill =
        (SkillResult)
            request.getAttribute("strongestSkill");

    SkillResult lowestSkill = null;

    for (SkillResult s : skillResults) {
        if (lowestSkill == null ||
                s.getAverageScore() < lowestSkill.getAverageScore()) {
            lowestSkill = s;
        }
    }
%>

<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">
    <link rel="icon" type="image/png" href="${pageContext.request.contextPath}/image/logo.png">

    <title>Skills Assessment Result | Career Path</title>

    <!-- Existing dashboard CSS -->
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/style.css">

    <!-- Your existing assessment CSS -->
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assessment.css">

    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;600;700&display=swap"
          rel="stylesheet">

    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css"
          rel="stylesheet">
</head>

<body class="dashboard-body assessment-result-body">

<div class="student-dashboard result-dashboard-layout"
     id="studentDashboard">

    <% request.setAttribute("activeStudentNav", "assessment"); %>
    <%@ include file="/student/studentSidebar.jspf" %>

    <!-- MAIN CONTENT -->
    <main class="student-main result-main">

        <!-- DASHBOARD HEADER -->
        <header class="dashboard-header result-dashboard-header">

            <div class="dashboard-header-left">

                <button type="button"
                        class="sidebar-toggle"
                        id="sidebarToggle"
                        aria-label="Toggle sidebar">
                    <i class="bi bi-list"></i>
                </button>

                <div>
                    <h1>Skills Assessment Result</h1>
                    <p>
                        Review your personal skills
                        competency results.
                    </p>
                </div>

            </div>

            <div class="dashboard-user">

                <div class="dashboard-avatar">
                    <a href="${pageContext.request.contextPath}/student/profile">
                        <i class="bi bi-person-fill"></i>
                    </a>
                </div>

                <div>
                    <strong>
                        <%= esc(
                            request.getAttribute("student") == null
                                ? session.getAttribute("userName")
                                : ((com.careerpath.model.Student)
                                   request.getAttribute("student"))
                                   .getFullName()
                        ) %>
                    </strong>
                    <span>Student</span>
                </div>

            </div>
        </header>


        <div class="result-page">

            <!-- RESULT INTRO -->
            <section class="result-hero student-feature-hero" aria-labelledby="assessmentResultHeroTitle">
    <span class="result-label student-feature-eyebrow">ASSESSMENT COMPLETED</span>
    <h1 id="assessmentResultHeroTitle">
        Your Personal <span>Skill Profile</span>
    </h1>
    <p>
        Here is how you rated yourself across the eight personal skills
        in the Life Skills Ability Scale (LSAS).
    </p>
    <div class="result-complete-icon student-feature-icon" aria-hidden="true">
        <i class="bi bi-mortarboard-fill"></i>
    </div>
</section>


            <% if (skillResults.isEmpty()
                    || strongestSkill == null) { %>

                <!-- NO RESULTS -->
                <section class="result-section">

                    <div class="result-section-header">
                        <h2>Assessment results unavailable</h2>
                        <p>
                            No completed skill scores could be found.
                        </p>
                    </div>

                    <div class="result-actions">
                        <a href="${pageContext.request.contextPath}/student/assessment"
                           class="result-primary-button">
                            <i class="bi bi-arrow-left"></i>
                            Back to Assessment
                        </a>
                    </div>

                </section>

            <% } else { %>


                <!-- STRONGEST SKILL -->
                <section class="strongest-skill-card <%= colorForSkill(strongestSkill.getSkillName()) %>">

                    <div class="strongest-icon">
                        <i class="bi <%= iconForSkill(strongestSkill.getSkillName()) %>"></i>
                    </div>

                    <div class="strongest-content">

                        <span>YOUR STRONGEST SKILL</span>

                        <h2>
                            <%= esc(
                                strongestSkill.getSkillName()
                            ) %>
                        </h2>

                        <p>
                            Your highest self-reported score
                            among the eight LSAS skills.
                        </p>

                    </div>

                    <div class="strongest-score">

                        <strong>
                            <%= String.format(
                                Locale.US, "%.2f",
                                strongestSkill.getAverageScore()
                            ) %> / 5
                        </strong>

                        <span>
                            <%= esc(
                                strongestSkill.getSkillLevel()
                            ) %>
                        </span>

                    </div>

                </section>


                <!-- ALL EIGHT SKILLS -->
                <section class="result-section">

                    <div class="result-section-header">

                        <span class="result-small-label">
                            YOUR RESULTS
                        </span>

                        <h2>Skills Overview</h2>

                        <p>
                            Your average ratings across all
                            eight LSAS categories (1–5 scale).
                        </p>

                    </div>


                    <div class="skill-result-grid">

                        <% for (SkillResult result : skillResults) {

                            double percentage = Math.max(
                                0,
                                Math.min(
                                    100,
                                    result.getPercentageScore()
                                )
                            );
                        %>

                            <article class="skill-result-card <%= colorForSkill(result.getSkillName()) %>">

                                <!-- ICON -->
                                <div class="skill-result-icon">
                                    <i class="bi <%= iconForSkill(result.getSkillName()) %>"></i>
                                </div>


                                <!-- INFORMATION -->
                                <div class="skill-result-info">

                                    <div class="skill-result-heading">

                                        <div>
                                            <h3>
                                                <%= esc(
                                                    result.getSkillName()
                                                ) %>
                                            </h3>

                                            <span class="skill-level">
                                                <%= esc(
                                                    result.getSkillLevel()
                                                ) %>
                                            </span>
                                        </div>

                                        <strong>
                                            <%= String.format(
                                                Locale.US, "%.0f",
                                                percentage
                                            ) %>%
                                        </strong>

                                    </div>


                                    <!-- PROGRESS -->
                                    <div class="skill-result-progress">
                                    <div class="skill-result-progress-fill"
                                        data-percentage="<%= String.format(
                                            Locale.US, "%.2f", percentage
                                        ) %>">
                                    </div>
                                </div>

                                    <!-- SCORE -->
                                    <p class="skill-result-score">

                                        Average Score:

                                        <strong>
                                            <%= String.format(
                                                Locale.US,
                                                "%.2f",
                                                result.getAverageScore()
                                            ) %>
                                            / 5.00
                                        </strong>

                                    </p>

                                </div>

                            </article>

                        <% } %>

                    </div>

                </section>


                <!-- RESULTS INTERPRETATION -->
                <section class="result-section"
                         style="margin-top: 24px;">

                    <div class="result-section-header">

                        <span class="result-small-label">
                            YOUR NEXT STEP
                        </span>

                        <h2>Understanding Your Results</h2>

                        <p>
                            Your highest-rated skill is

                            <strong>
                                <%= esc(
                                    strongestSkill.getSkillName()
                                ) %>
                            </strong>.

                            <% if (lowestSkill != null) { %>

                                Your lowest-rated skill is

                                <strong>
                                    <%= esc(
                                        lowestSkill.getSkillName()
                                    ) %>
                                </strong>.

                                You may want to prioritize this
                                area for development.

                            <% } %>
                        </p>

                        <p style="margin-top: 12px;">
                            These scores reflect self-perceived
                            abilities. The High, Moderate and Low
                            labels are system-defined descriptions,
                            not validated LSAS proficiency cutoffs.
                        </p>

                    </div>

                </section>


                <!-- ACTION BUTTONS -->
                <div class="result-actions">

                    <a href="${pageContext.request.contextPath}/student/assessment"
                       class="result-secondary-button">
                        <i class="bi bi-arrow-left"></i>
                        Back to Assessment
                    </a>

                    <a href="${pageContext.request.contextPath}/student/assessment?retake=true"
                       class="result-primary-button">
                        <i class="bi bi-arrow-repeat"></i>
                        Retake Assessment
                    </a>

                </div>

            <% } %>

        </div>
    </main>
</div>


<!-- SIDEBAR TOGGLE -->
<script>
    const sidebarToggle =
        document.getElementById("sidebarToggle");

    const dashboard =
        document.getElementById("studentDashboard");

    if (sidebarToggle && dashboard) {
        sidebarToggle.addEventListener("click", function () {
            dashboard.classList.toggle("sidebar-collapsed");
        });
    }

    document.querySelectorAll(".skill-result-progress-fill")
    .forEach(function (bar) {

        const value =
            Number.parseFloat(bar.dataset.percentage);

        const percentage = Number.isFinite(value)
            ? Math.min(100, Math.max(0, value))
            : 0;

        bar.style.width = percentage + "%";
    });
    
    // Set skill progress bar widths
document.querySelectorAll(".skill-result-progress-fill")
    .forEach(function(bar) {

        const percentage =
            Number(bar.getAttribute("data-percentage"));

        bar.style.width =
            Math.max(0, Math.min(100, percentage)) + "%";
    });
</script>

</body>
</html>
