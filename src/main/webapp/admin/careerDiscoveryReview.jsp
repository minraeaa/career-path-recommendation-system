
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.Map" %>
<%@ page import="com.careerpath.scraper.CareerDiscoveryBundle" %>
<%@ page import="com.careerpath.scraper.CareerRoleDiscoveryResult" %>
<%@ page import="com.careerpath.scraper.DiscoveredCareer" %>
<%@ page import="com.careerpath.scraper.DiscoveredRequirement" %>
<%@ page import="com.careerpath.scraper.CareerDiscoveryCache" %>
<%@ page import="com.careerpath.dao.CareerDiscoveryApprovalDAO" %>

<%!
    // Escape HTML output
    private String esc(Object value) {
        if (value == null) {
            return "";
        }

        return value.toString()
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;");
    }
%>

<%
    String ctx = request.getContextPath();

    String csrf = (String) request.getAttribute("csrfToken");

    String discoveryId = request.getParameter("discoveryId");

    Object adminIdObject = session.getAttribute("adminId");

    long adminId = adminIdObject instanceof Number
        ? ((Number) adminIdObject).longValue()
        : 0L;

    CareerDiscoveryBundle bundle =
        (CareerDiscoveryBundle) request.getAttribute("discoveryBundle");

    Map<String, String> decisions =
        bundle == null || adminId == 0L
            ? java.util.Collections.emptyMap()
            : CareerDiscoveryCache.getInstance()
                .getDecisions(discoveryId, adminId);

    String message = (String) request.getAttribute("message");
%>

<!DOCTYPE html>
<html lang="en">

<head>

    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>Career Discovery Review | Career Path</title>

    <link rel="stylesheet" href="<%=esc(ctx)%>/style.css">
    <link rel="stylesheet" href="<%=esc(ctx)%>/adminDashboard.css">
    <link rel="stylesheet" href="<%=esc(ctx)%>/adminPageConsistency.css?v=3">

    <link rel="stylesheet"
          href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">

    <style>

        .review-wrap {
            max-width: 1250px;
            margin: 0 auto;
            padding: 18px 0;
        }

        .review-card {
            background: #fff;
            border: 1px solid #eeeaf5;
            border-radius: 16px;
            padding: 17px 20px;
            margin: 0 0 13px;
            box-shadow: 0 5px 20px rgba(52, 45, 100, .04);
        }

        .review-head {
            display: flex;
            justify-content: space-between;
            align-items: flex-start;
            gap: 12px;
            flex-wrap: wrap;
        }

        .section-title {
            color: #342d64;
            margin: 0 0 4px;
            font-size: 18px;
            font-weight: 800;
        }

        .muted {
            color: #817b90;
            font-size: 12px;
            margin: 3px 0;
        }

        .career-match {
            margin: 5px 0 8px;
            color: #817b90;
            font-size: 12px;
        }

        .career-decision-line {
            display: flex;
            align-items: center;
            flex-wrap: wrap;
            gap: 9px;
            margin: 8px 0 10px;
        }

        .decision-explanation {
            color: #77718a;
            font-size: 11px;
        }

        .pill {
            display: inline-flex;
            align-items: center;
            gap: 5px;
            padding: 5px 10px;
            border-radius: 18px;
            background: #f1eff6;
            color: #766b88;
            font-size: 10px;
            font-weight: 800;
            letter-spacing: .2px;
            white-space: nowrap;
        }

        .new {
            background: #eaf3ff;
            color: #356eab;
        }

        .existing {
            background: #e9f7ef;
            color: #27824e;
        }

        .warning {
            background: #fff3da;
            color: #986d18;
        }

        .status-approved {
            background: #e5f6ec;
            color: #187a43;
            border: 1px solid #bce7cb;
        }

        .status-rejected {
            background: #fdebed;
            color: #ad3445;
            border: 1px solid #f3c4cb;
        }

        .status-pending {
            background: #fff5df;
            color: #946b16;
            border: 1px solid #f1dfae;
        }

        .review-btn {
            display: inline-flex;
            align-items: center;
            gap: 6px;
            border: 0;
            border-radius: 8px;
            padding: 7px 11px;
            color: white;
            background: #6f61b5;
            font-size: 12px;
            font-weight: 700;
            cursor: pointer;
            text-decoration: none;
        }

        .review-btn:hover {
            background: #5c4da5;
            color: white;
        }

        .reject-btn {
            background: #bd5361;
        }

        .reject-btn:hover {
            background: #a94351;
        }

        .decision-form {
            display: inline-block;
            margin: 3px 5px 3px 0;
        }

        .table-wrap {
            width: 100%;
            overflow-x: auto;
        }

        table {
            width: 100%;
            border-collapse: collapse;
            margin-top: 10px;
            min-width: 620px;
        }

        th,
        td {
            text-align: left;
            padding: 9px 10px;
            border-bottom: 1px solid #f0edf5;
            font-size: 12px;
            vertical-align: middle;
        }

        th {
            background: #f7f6fa;
            color: #77708b;
            font-size: 9px;
            text-transform: uppercase;
            letter-spacing: .35px;
        }

        .requirement-name {
            color: #342d64;
            font-weight: 700;
        }

        .requirement-type {
            color: #6e6880;
            font-size: 11px;
        }

        .frequency-compact {
            color: #514b69;
            font-weight: 600;
            white-space: nowrap;
        }

        .db-status {
            color: #77718a;
            font-size: 11px;
        }

        .career-actions {
            margin: 7px 0 10px;
        }

        .notice {
            background: #f7f5fc;
            border: 1px solid #eeeaf6;
            border-radius: 10px;
            padding: 12px;
            margin-bottom: 15px;
            color: #766d96;
            font-size: 13px;
        }

        @media(max-width: 800px) {
            .review-wrap {
                padding: 15px;
            }
            .review-card {
                padding: 15px;
            }
        }

    </style>

</head>

<body class="dashboard-body admin-body">

<div class="student-dashboard admin-dashboard-layout"
     id="adminDashboardLayout">

    <!-- SIDEBAR -->
    <aside class="student-sidebar admin-sidebar"
           id="adminSidebar">

        <div>

            <div class="dashboard-brand">

                <div class="dashboard-logo dashboard-logo-image">
                    <img src="<%=esc(ctx)%>/image/logo.png"
                         alt="Career Path"
                         class="dashboard-logo-img">
                </div>

                <div>
                    <h2>Career Path</h2>
                </div>

            </div>

            <p class="sidebar-label">ADMIN PANEL</p>

            <nav class="dashboard-menu">

                <a href="<%=esc(ctx)%>/admin/dashboard"
                   class="dashboard-menu-item">
                    <i class="bi bi-grid"></i>
                    <span>Dashboard</span>
                </a>

                <a href="<%=esc(ctx)%>/admin/assessment-questions"
                   class="dashboard-menu-item">
                    <i class="bi bi-clipboard-check"></i>
                    <span>Assessment Questions</span>
                </a>

                <a href="<%=esc(ctx)%>/admin/career-requirements"
                   class="dashboard-menu-item">
                    <i class="bi bi-briefcase"></i>
                    <span>Career Requirements</span>
                </a>

                <a href="<%=esc(ctx)%>/admin/career-discovery"
                   class="dashboard-menu-item active">
                    <i class="bi bi-search"></i>
                    <span>Career Discovery</span>
                </a>

            </nav>

        </div>

        <div class="sidebar-footer">

            <a href="<%=esc(ctx)%>/logout"
               class="dashboard-menu-item">

                <i class="bi bi-box-arrow-right"></i>
                <span>Logout</span>

            </a>

        </div>

    </aside>

    <!-- MAIN CONTENT -->
    <main class="student-main admin-main">

        <!-- HEADER -->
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

                    <h1>Career Discovery Review</h1>

                    <p>
                        Review suggestions before any permanent database changes.
                    </p>

                </div>

            </div>

        </header>

        <div class="review-wrap">

            <!-- MESSAGE -->
            <% if (message != null) { %>

                <div class="notice">
                    <%=esc(message)%>
                </div>

            <% } %>

            <!-- NO DISCOVERY RESULT -->
            <% if (bundle == null) { %>

                <section class="review-card">

                    <h3 class="section-title">
                        No active discovery result
                    </h3>

                    <p class="muted">
                        Run a new discovery scan to continue.
                    </p>

                    <a class="review-btn"
                       href="<%=esc(ctx)%>/admin/career-discovery">

                        Back to Career Discovery

                    </a>

                </section>

            <% } else { %>

                <!-- INFORMATION -->
                <div class="notice">

                    Decisions are temporarily stored for this Admin
                    and discovery run.

                    They do not change MySQL yet. Results expire
                    according to the discovery cache policy.

                </div>

                <!-- CAREER RESULTS -->
                <% for (int ci = 0;
                        ci < bundle.getCareerResults().size();
                        ci++) {

                    CareerRoleDiscoveryResult role =
                        bundle.getCareerResults().get(ci);

                    DiscoveredCareer career = role.getCareer();

                    String careerKey = "career:" + ci;

                    String careerDecision = decisions.get(careerKey);

                    boolean existing =
                        career.getMatchType() ==
                        DiscoveredCareer.MatchType.EXISTING;

                    String careerBadgeClass =
                        existing
                            ? "existing"
                            : career.getMatchType() ==
                                DiscoveredCareer.MatchType.NEW
                                    ? "new"
                                    : "warning";

                    String careerLabel =
                        existing
                            ? "Existing career"
                            : career.getMatchType() ==
                                DiscoveredCareer.MatchType.NEW
                                    ? "New career"
                                    : "Possible duplicate";
                %>

                    <section class="review-card">

                        <!-- CAREER HEADER -->
                        <div class="review-head">

                            <div>

                                <h3 class="section-title">

                                    <%=esc(career.getSuggestedCareerName())%>

                                </h3>

                                <p class="muted">
                                    <%=career.getOccurrenceCount()%> job posting(s)
                                    <% if (career.getObservedTitles() != null
                                            && !career.getObservedTitles().isEmpty()) { %>
                                        · Titles: <%=esc(String.join(", ", career.getObservedTitles()))%>
                                    <% } %>
                                </p>

                            </div>

                            <span class="pill <%=careerBadgeClass%>">

                                <%=esc(careerLabel)%>

                            </span>

                        </div>

                        <!-- SIMILAR CAREER -->
                        <% if (career.getMatchedCareer() != null) { %>

                            <p class="career-match">
                                Similar to <strong><%=esc(career.getMatchedCareer().getCareerName())%></strong>
                                · <strong><%=String.format(java.util.Locale.ROOT, "%.0f",
                                    career.getMatchSimilarity() * 100)%>% match</strong>
                            </p>

                        <% } %>

                        <!-- CAREER APPROVAL -->
                        <% if (!existing) { %>

                            <div class="career-decision-line">
                                <% if ("APPROVED".equals(careerDecision)) { %>
                                    <span class="pill status-approved"><i class="bi bi-check-circle-fill"></i> CAREER APPROVED</span>
                                    <span class="decision-explanation">Eligible for database integration after finalization.</span>
                                <% } else if ("REJECTED".equals(careerDecision)) { %>
                                    <span class="pill status-rejected"><i class="bi bi-x-circle-fill"></i> CAREER REJECTED</span>
                                    <span class="decision-explanation">This career and its requirements will be excluded.</span>
                                <% } else { %>
                                    <span class="pill status-pending"><i class="bi bi-clock"></i> PENDING REVIEW</span>
                                    <span class="decision-explanation">Choose whether to add this career.</span>
                                <% } %>
                            </div>

                            <% if (careerDecision == null) { %>

                                <form class="decision-form career-actions"
                                      method="post"
                                      action="<%=esc(ctx)%>/admin/review-career-discovery">

                                    <input type="hidden"
                                           name="csrfToken"
                                           value="<%=esc(csrf)%>">

                                    <input type="hidden"
                                           name="discoveryId"
                                           value="<%=esc(discoveryId)%>">

                                    <input type="hidden"
                                           name="target"
                                           value="<%=esc(careerKey)%>">

                                    <input type="hidden"
                                           name="decision"
                                           value="APPROVED">

                                    <button class="review-btn" type="submit">

                                        <i class="bi bi-check-circle"></i>
                                        Approve career suggestion

                                    </button>

                                </form>

                                <form class="decision-form"
                                      method="post"
                                      action="<%=esc(ctx)%>/admin/review-career-discovery">

                                    <input type="hidden"
                                           name="csrfToken"
                                           value="<%=esc(csrf)%>">

                                    <input type="hidden"
                                           name="discoveryId"
                                           value="<%=esc(discoveryId)%>">

                                    <input type="hidden"
                                           name="target"
                                           value="<%=esc(careerKey)%>">

                                    <input type="hidden"
                                           name="decision"
                                           value="REJECTED">

                                    <button class="review-btn reject-btn"
                                            type="submit">

                                        <i class="bi bi-x-circle"></i>
                                        Reject career

                                    </button>

                                </form>

                            <% } %>

                        <% } else { %>

                            <p class="muted">
                                Existing career · No duplicate will be created. Review new or inactive requirements below.
                            </p>

                        <% } %>

                        <!-- REQUIREMENTS TABLE -->
                        <div class="table-wrap">

                            <table>

                                <thead>

                                    <tr>

                                        <th>Requirement</th>
                                        <th>Type</th>
                                        <th>Found</th>
                                        <th>Status</th>
                                        <th>Decision</th>

                                    </tr>

                                </thead>

                                <tbody>

                                    <% for (int ri = 0;
                                            ri < role.getRequirements().size();
                                            ri++) {

                                        DiscoveredRequirement req =
                                            role.getRequirements().get(ri);

                                        String reqKey =
                                            "requirement:" + ci + ":" + ri;

                                        String reqDecision =
                                            decisions.get(reqKey);

                                        boolean unsupportedPersonalSkill =
                                            "PERSONAL_SKILL".equalsIgnoreCase(req.getRequirementType())
                                            && !CareerDiscoveryApprovalDAO.isSupportedPersonalSkill(
                                                req.getRequirementName());

                                        boolean canReview =
                                            !unsupportedPersonalSkill
                                            && req.getStatus() !=
                                                DiscoveredRequirement.Status.EXISTING_ACTIVE
                                            && (existing ||
                                                "APPROVED".equals(careerDecision));

                                        String statusLabel =
                                            req.getStatus() ==
                                                DiscoveredRequirement.Status.EXISTING_ACTIVE
                                                    ? "Active"
                                                    : req.getStatus() ==
                                                        DiscoveredRequirement.Status.REACTIVATE
                                                            ? "Inactive"
                                                            : req.getStatus() ==
                                                                DiscoveredRequirement.Status.MISSING_RULE
                                                                    ? "Rule needed"
                                                                    : "New";
                                    %>

                                        <tr>

                                            <td>

                                                <span class="requirement-name">
                                                    <%=esc(req.getRequirementName())%>
                                                </span>

                                            </td>

                                            <td>
                                                <span class="requirement-type"><%=esc(req.getRequirementType().replace("_", " "))%></span>
                                            </td>

                                            <td>

                                                <span class="frequency-compact">
                                                    <%=req.getOccurrenceCount()%> · <%=String.format(
                                                        java.util.Locale.ROOT, "%.0f",
                                                        req.getFrequencyPercentage())%>%
                                                </span>

                                            </td>

                                            <td>
                                                <span class="db-status"><%=esc(statusLabel)%></span>
                                            </td>

                                            <td>

                                                <% if (req.getStatus() ==
                                                    DiscoveredRequirement.Status.EXISTING_ACTIVE) { %>

                                                    <span class="pill existing"><i class="bi bi-check-circle"></i> Active</span>

                                                <% } else if (req.getStatus() ==
                                                    DiscoveredRequirement.Status.MISSING_RULE) { %>

                                                    <span class="pill warning"><i class="bi bi-exclamation-circle"></i> Rule needed</span>

                                                <% } else if ("REJECTED".equals(careerDecision) && !existing) { %>

                                                    <span class="pill status-rejected"><i class="bi bi-x-circle"></i> Career rejected</span>
                                                    <span class="decision-explanation">Requirement excluded.</span>

                                                <% } else if (unsupportedPersonalSkill) { %>

                                                    <span class="pill warning"><i class="bi bi-slash-circle"></i> UNSUPPORTED</span>
                                                    <span class="decision-explanation">Not assessed by the current eight LSAS categories; excluded from approval.</span>

                                                <% } else if (!canReview) { %>

                                                    <span class="pill status-pending"><i class="bi bi-lock"></i> Waiting for career approval</span>

                                                <% } else if (reqDecision != null) { %>

                                                    <% if ("APPROVED".equals(reqDecision)) { %>
                                                        <span class="pill status-approved"><i class="bi bi-check-circle-fill"></i> APPROVED</span>
                                                        <span class="decision-explanation">Will be added or reactivated.</span>
                                                    <% } else { %>
                                                        <span class="pill status-rejected"><i class="bi bi-x-circle-fill"></i> REJECTED</span>
                                                        <span class="decision-explanation">Will not be added.</span>
                                                    <% } %>

                                                <% } else { %>

                                                    <!-- APPROVE REQUIREMENT -->
                                                    <form class="decision-form"
                                                          method="post"
                                                          action="<%=esc(ctx)%>/admin/review-career-discovery">

                                                        <input type="hidden"
                                                               name="csrfToken"
                                                               value="<%=esc(csrf)%>">

                                                        <input type="hidden"
                                                               name="discoveryId"
                                                               value="<%=esc(discoveryId)%>">

                                                        <input type="hidden"
                                                               name="target"
                                                               value="<%=esc(reqKey)%>">

                                                        <input type="hidden"
                                                               name="decision"
                                                               value="APPROVED">

                                                        <button class="review-btn"
                                                                type="submit">

                                                            <%=req.getStatus() ==
                                                                DiscoveredRequirement.Status.REACTIVATE
                                                                    ? "Approve reactivation"
                                                                    : "Approve"%>

                                                        </button>

                                                    </form>

                                                    <!-- REJECT REQUIREMENT -->
                                                    <form class="decision-form"
                                                          method="post"
                                                          action="<%=esc(ctx)%>/admin/review-career-discovery">

                                                        <input type="hidden"
                                                               name="csrfToken"
                                                               value="<%=esc(csrf)%>">

                                                        <input type="hidden"
                                                               name="discoveryId"
                                                               value="<%=esc(discoveryId)%>">

                                                        <input type="hidden"
                                                               name="target"
                                                               value="<%=esc(reqKey)%>">

                                                        <input type="hidden"
                                                               name="decision"
                                                               value="REJECTED">

                                                        <button class="review-btn reject-btn"
                                                                type="submit">

                                                            Reject

                                                        </button>

                                                    </form>

                                                <% } %>

                                            </td>

                                        </tr>

                                    <% } %>

                                    <% if (role.getRequirements().isEmpty()) { %>

                                        <tr>

                                            <td colspan="5">
                                                No requirements were discovered
                                                for this career.
                                            </td>

                                        </tr>

                                    <% } %>

                                </tbody>

                            </table>

                        </div>

                    </section>

                <% } %>

                <!-- STAGE 8: DATABASE FINALIZATION -->
                <form method="post"
                      action="<%=esc(ctx)%>/admin/finalize-career-discovery"
                      onsubmit="return confirm('Save all approved changes to the database?');"
                      style="margin:20px 0;">

                    <input type="hidden"
                           name="csrfToken"
                           value="<%=esc(csrf)%>">

                    <input type="hidden"
                           name="discoveryId"
                           value="<%=esc(discoveryId)%>">

                    <button type="submit" class="review-btn">

                        <i class="bi bi-database-check"></i>

                        Save Approved Changes to Database

                    </button>

                </form>

            <% } %>

        </div>

    </main>

</div>

<!-- SIDEBAR SCRIPT -->
<script>

    const toggle =
        document.getElementById('sidebarToggle');

    const layout =
        document.getElementById('adminDashboardLayout');

    if (toggle && layout) {

        toggle.addEventListener('click', () => {

            layout.classList.toggle('sidebar-collapsed');

            toggle.setAttribute(
                'aria-expanded',
                String(
                    !layout.classList.contains('sidebar-collapsed')
                )
            );

        });

    }

</script>

</body>
</html>
