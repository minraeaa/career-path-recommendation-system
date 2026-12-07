
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.Locale" %>
<%@ page import="com.careerpath.service.CareerRuleScoringService.ScoreReport" %>

<%!
    private String esc(Object val) {
        if (val == null) return "";
        return String.valueOf(val)
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;");
    }
%>

<%
    String context = request.getContextPath();

    ScoreReport report =
        (ScoreReport) request.getAttribute("scoreReport");

    String error =
        (String) request.getAttribute("scoringError");
%>

<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Software Developer - Career Recommendation</title>

    <link rel="stylesheet"
          href="<%= context %>/style.css">

    <link rel="stylesheet"
          href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">

    <style>
        .score-preview-wrap {
            max-width: 1150px;
            margin: 0 auto;
            padding: 24px 22px 55px;
        }

        .score-preview-hero {
            background: linear-gradient(
                110deg,
                #e9dff8,
                #fceaf1,
                #e9f5f8
            );
            padding: 30px;
            border-radius: 22px;
            color: #393462;
            margin: 18px 0 22px;
        }

        .score-preview-hero h1 {
            font-size: 29px;
            margin: 0 0 8px;
        }

        .score-preview-card {
            background: rgba(255, 255, 255, 0.94);
            border-radius: 20px;
            padding: 30px;
            margin-bottom: 18px;
            box-shadow: 0 12px 30px rgba(69, 56, 100, 0.05);
        }

        .score-preview-score {
            font-size: 46px;
            font-weight: 800;
            color: #7569c3;
            margin-bottom: 15px;
        }

        .score-preview-track {
            height: 14px;
            background: #efedf5;
            border-radius: 99px;
            overflow: hidden;
        }

        .score-preview-fill {
            width: 0;
            height: 100%;
            background: linear-gradient(
                90deg,
                #a49ce9,
                #84caba
            );
            border-radius: inherit;
            transition: width 0.7s ease;
        }

        .score-preview-score-caption {
            color: #655e79;
            font-size: 16px;
            margin-bottom: 6px;
            font-weight: 600;
        }

        .score-preview-tags {
            display: flex;
            flex-wrap: wrap;
            gap: 10px;
            margin-top: 20px;
        }

        .score-preview-tag {
            display: inline-flex;
            align-items: center;
            gap: 8px;
            border-radius: 999px;
            background: #f4f0fc;
            color: #6356a5;
            font-size: 13px;
            padding: 10px 14px;
            font-weight: 600;
        }

        .score-preview-actions {
            display: flex;
            flex-wrap: wrap;
            gap: 12px;
            margin-top: 24px;
        }

        .score-preview-actions a {
            text-decoration: none;
            display: inline-flex;
            align-items: center;
            gap: 8px;
            font-size: 14px;
            font-weight: 700;
            border-radius: 13px;
            padding: 13px 18px;
        }

        .score-preview-actions .primary {
            background: #8176d3;
            color: #ffffff;
        }

        .score-preview-actions .secondary {
            background: #f1eefb;
            color: #655ba9;
        }

        .score-preview-notice {
            color: #706781;
            line-height: 1.7;
            font-size: 15px;
        }

        .score-preview-notice a {
            color: #7466c7;
            font-weight: 600;
        }

        .career-description {
            margin-top: 12px;
        }

        .score-preview-card h2,
        .score-preview-card h3 {
            color: #393462;
            margin-top: 0;
        }

        @media (max-width: 750px) {
            .score-preview-wrap {
                padding: 14px;
            }

            .score-preview-score {
                font-size: 39px;
            }

            .score-preview-card {
                padding: 22px;
            }
        }
    </style>

</head>

<body class="dashboard-body">

<div class="student-dashboard">

    <% request.setAttribute("activeStudentNav", "careers"); %>
    <%@ include file="/student/studentSidebar.jspf" %>


    <!-- MAIN CONTENT -->
    <main class="student-main">

        <div class="score-preview-wrap">

            <!-- HEADER -->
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
                            Discover IT careers that match your profile.
                        </p>
                    </div>

                </div>

            </header>


            <!-- HERO SECTION -->
            <section class="score-preview-hero">

                <div style="
                    font-size: 12px;
                    letter-spacing: 1.7px;
                    font-weight: 800;
                    color: #8475c5;
                    margin-bottom: 9px;
                ">
                    YOUR CAREER MATCH
                </div>

                <h1>Software Developer</h1>

                <p>
                    Discover how your academic performance,
                    technical skills, tools and personal
                    skills align with a career in software development.
                </p>

            </section>


            <!-- CAREER SUITABILITY -->
            <% if (error != null) { %>

                <section class="score-preview-card">

                    <h2>Career Recommendation Unavailable</h2>

                    <p class="score-preview-notice">
                        <%= esc(error) %>
                    </p>

                </section>

            <% } else if (report == null) { %>

                <section class="score-preview-card">

                    <h2>Unable to Retrieve Recommendation</h2>

                    <p class="score-preview-notice">
                        We could not retrieve your career
                        suitability result.
                    </p>

                </section>

            <% } else if (!report.isComplete()) { %>

                <section class="score-preview-card">

                    <h2>Complete Your Profile</h2>

                    <p class="score-preview-notice">
                        Please complete the following information
                        before generating your career recommendation.
                    </p>

                    <ul class="score-preview-notice">

                        <% for (String item : report.getMissingInputs()) { %>

                            <li><%= esc(item) %></li>

                        <% } %>

                    </ul>

                    <div class="score-preview-actions">

                        <a class="primary"
                           href="<%= context %>/student/profile">
                            <i class="bi bi-person"></i>
                            My Profile
                        </a>

                        <a class="secondary"
                           href="<%= context %>/user/detailsForm">
                            <i class="bi bi-pencil-square"></i>
                            Career Details
                        </a>

                        <a class="secondary"
                           href="<%= context %>/student/assessment">
                            <i class="bi bi-clipboard-check"></i>
                            Skills Assessment
                        </a>

                    </div>

                </section>

            <% } else { %>

                <section class="score-preview-card">

                    <div class="score-preview-score-caption">
                        Your Career Suitability
                    </div>

                    <div class="score-preview-score">

                        <%= String.format(
                            Locale.US,
                            "%.2f",
                            report.getSuitabilityPercent()
                        ) %>%

                    </div>

                    <!-- PROGRESS BAR -->
                    <div class="score-preview-track">

                        <div class="score-preview-fill"
                             data-width="<%= String.format(
                                 Locale.US,
                                 "%.2f",
                                 report.getSuitabilityPercent()
                             ) %>">
                        </div>

                    </div>

                    <p class="score-preview-notice"
                       style="margin-top: 18px;">

                        This result represents how closely your
                        current academic performance, technical
                        skills, tools and personal competencies
                        align with Software Developer career
                        requirements.

                    </p>

                    <!-- FACTORS CONSIDERED -->
                    <div class="score-preview-tags">

                        <span class="score-preview-tag">
                            <i class="bi bi-mortarboard"></i>
                            Academic Performance
                        </span>

                        <span class="score-preview-tag">
                            <i class="bi bi-code-slash"></i>
                            Technical Skills
                        </span>

                        <span class="score-preview-tag">
                            <i class="bi bi-tools"></i>
                            Tools &amp; Technologies
                        </span>

                        <span class="score-preview-tag">
                            <i class="bi bi-people"></i>
                            Personal Skills
                        </span>

                    </div>

                    <!-- ACTIONS -->
                    <div class="score-preview-actions">

                        <a class="primary"
                           href="<%= context %>/user/detailsForm">

                            <i class="bi bi-pencil-square"></i>
                            Update Career Details

                        </a>

                        <a class="secondary"
                           href="<%= context %>/student/dashboard">

                            <i class="bi bi-arrow-left"></i>
                            Back to Dashboard

                        </a>

                    </div>

                </section>

            <% } %>


            <!-- CAREER DESCRIPTION -->
            <section class="score-preview-card">

                <h3>
                    <i class="bi bi-briefcase"></i>
                    About Software Developer
                </h3>

                <p class="score-preview-notice career-description">

                    Software developers design, develop,
                    test and maintain software applications
                    that meet user and business needs.

                    This career commonly involves programming,
                    problem solving, collaborating with
                    development teams and using modern
                    development technologies.

                </p>

                <p class="score-preview-notice">

                    <small>
                        Each of the four recommendation categories
                        contributes equally. Career suitability
                        represents profile alignment, not the
                        probability of receiving a job offer.
                    </small>

                </p>

            </section>

        </div>

    </main>

</div>


<!-- JAVASCRIPT -->
<script>

    // UPDATE PROGRESS BAR WIDTH
    document.querySelectorAll(".score-preview-fill")
        .forEach(function(bar) {

            const value = Number(
                bar.getAttribute("data-width")
            );

            const percentage = Number.isFinite(value)
                ? Math.min(100, Math.max(0, value))
                : 0;

            bar.style.width = percentage + "%";

        });


    // SIDEBAR TOGGLE
    const sidebarToggle =
        document.getElementById("sidebarToggle");

    const dashboard =
        document.querySelector(".student-dashboard");

    if (sidebarToggle && dashboard) {

        sidebarToggle.addEventListener(
            "click",
            function() {
                dashboard.classList.toggle(
                    "sidebar-collapsed"
                );
            }
        );

    }

</script>

</body>
</html>
