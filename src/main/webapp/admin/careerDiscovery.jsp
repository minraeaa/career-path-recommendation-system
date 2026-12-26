
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.careerpath.scraper.CareerDiscoveryBundle" %>
<%@ page import="com.careerpath.scraper.CareerRoleDiscoveryResult" %>
<%@ page import="com.careerpath.scraper.DiscoveredCareer" %>
<%@ page import="com.careerpath.scraper.DiscoveredRequirement" %>

<%!
    // Convert career match type into readable status
    private String careerStatus(Object matchType) {
        if (matchType == null) {
            return "Unknown";
        }

        return formatStatus(matchType.toString());
    }

    // Convert requirement status into readable status
    private String requirementStatus(
        DiscoveredRequirement.Status status
    ) {
        if (status == null) {
            return "Unknown";
        }

        switch (status) {
            case EXISTING_ACTIVE:
                return "Already active";

            case REACTIVATE:
                return "Inactive - review reactivation";

            case MISSING_RULE:
                return "Missing active rule";

            default:
                return "New requirement";
        }
    }

    // Format enum values into readable text
    private String formatStatus(String value) {
        String[] words = value.replace("_", " ")
                              .replace("-", " ")
                              .toLowerCase()
                              .split("\\s+");

        StringBuilder result = new StringBuilder();

        for (String word : words) {
            if (!word.isEmpty()) {
                if (result.length() > 0) {
                    result.append(" ");
                }

                result.append(
                    Character.toUpperCase(word.charAt(0))
                );

                if (word.length() > 1) {
                    result.append(word.substring(1));
                }
            }
        }

        return result.toString();
    }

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

    String adminName =
        (String) request.getAttribute("adminName");

    if (adminName == null || adminName.isBlank()) {
        adminName = "Administrator";
    }

    String csrfToken =
        (String) request.getAttribute("csrfToken");

    String message =
        (String) request.getAttribute("message");

    CareerDiscoveryBundle bundle =
        (CareerDiscoveryBundle) request.getAttribute("discoveryBundle");

    Object expiry =
        request.getAttribute("discoveryExpiry");
%>

<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>Career Discovery | Career Path</title>

    <link rel="icon" type="image/png"
          href="<%=esc(ctx)%>/image/logo.png">

    <link rel="stylesheet"
          href="<%=esc(ctx)%>/style.css">

    <link rel="stylesheet"
          href="<%=esc(ctx)%>/adminDashboard.css">

    <link rel="stylesheet"
          href="<%=esc(ctx)%>/adminPageConsistency.css?v=3">

    <link rel="stylesheet"
          href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">

    <style>
        * {
            box-sizing: border-box;
        }

        body {
            margin: 0;
            background: #F7F6FA;
            color: #342D64;
        }

        .cd-container {
            max-width: 1250px;
            margin: 0 auto;
            padding: 24px 0;
        }

        .cd-hero,
        .cd-card {
            background: #fff;
            border: 1px solid #F0EDF6;
            border-radius: 19px;
            padding: 22px;
            margin-bottom: 18px;
            box-shadow: 0 5px 20px rgba(52, 45, 100, .04);
        }

        .cd-hero {
            background: #EEEAFB;
            border-color: #E6E0F5;
            display: flex;
            justify-content: space-between;
            gap: 18px;
            align-items: center;
        }

        .cd-hero h2 {
            margin: 6px 0 8px;
            font-size: 22px;
        }

        .cd-hero p,
        .muted {
            color: #817B90;
            font-size: 13px;
            line-height: 1.55;
        }

        .cd-btn {
            display: inline-flex;
            align-items: center;
            gap: 8px;
            background: #7768C8;
            color: #fff;
            border: 0;
            border-radius: 9px;
            padding: 11px 16px;
            font-weight: 700;
            cursor: pointer;
            text-decoration: none;
        }

        .cd-btn:hover {
            background: #6556B5;
            color: #fff;
        }

        .cd-stats {
            display: grid;
            grid-template-columns: repeat(4, minmax(0, 1fr));
            gap: 13px;
            margin-bottom: 18px;
        }

        .cd-stat {
            background: #fff;
            border: 1px solid #F0EDF6;
            border-radius: 15px;
            padding: 16px;
        }

        .cd-stat span {
            display: block;
            color: #817B90;
            font-size: 12px;
        }

        .cd-stat strong {
            display: block;
            font-size: 25px;
            margin-top: 7px;
        }

        .cd-table-wrap {
            overflow-x: auto;
        }

        table {
            width: 100%;
            border-collapse: collapse;
            min-width: 700px;
        }

        th,
        td {
            text-align: left;
            padding: 12px;
            border-bottom: 1px solid #F0EDF5;
            font-size: 13px;
            vertical-align: top;
        }

        th {
            background: #F7F6FA;
            color: #77708B;
            font-size: 10px;
            text-transform: uppercase;
            letter-spacing: .4px;
        }

        .pill {
            display: inline-block;
            padding: 5px 9px;
            border-radius: 20px;
            background: #F1EFF6;
            color: #766B88;
            font-size: 11px;
            font-weight: 700;
        }

        .new {
            background: #EAF3FF;
            color: #356EAB;
        }

        .existing {
            background: #E9F7EF;
            color: #27824E;
        }

        .review {
            background: #FFF3DA;
            color: #AD802B;
        }

        .notice {
            background: #F7F5FC;
            border: 1px solid #EEEAF6;
            border-radius: 10px;
            padding: 12px;
            margin-bottom: 16px;
            color: #766D96;
            font-size: 13px;
        }

        .role-title {
            font-weight: 700;
            color: #342D64;
        }

        ul.req-list {
            margin: 0;
            padding-left: 18px;
        }

        ul.req-list li {
            margin: 0 0 7px;
            color: #69627F;
        }

        @media(max-width:800px) {
            .cd-stats {
                grid-template-columns: repeat(2, 1fr);
            }

            .cd-container {
                padding: 15px;
            }
        }

        @media(max-width:520px) {
            .cd-stats {
                grid-template-columns: 1fr;
            }

            .cd-hero {
                display: block;
            }
        }
    </style>
</head>

<body class="dashboard-body admin-body">

    <div class="student-dashboard admin-dashboard-layout"
         id="adminDashboardLayout">

        <!-- SIDEBAR -->
        <aside class="student-sidebar admin-sidebar"
               id="adminSidebar"
               aria-label="Admin navigation">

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
                       class="dashboard-menu-item active">
                        <i class="bi bi-briefcase"></i>
                        <span>Career Requirements</span>
                    </a>

                    <a href="<%=esc(ctx)%>/admin/career-discovery"
                       class="dashboard-menu-item">
                        <i class="bi bi-search"></i>
                        <span>Career Discovery</span>
                    </a>

                    <a href="<%=esc(ctx)%>/admin/career-reports"
                       class="dashboard-menu-item">
                        <i class="bi bi-file-earmark-pdf"></i>
                        <span>Career Reports</span>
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
                        <h1>Career Discovery</h1>

                        <p>
                            Discover career roles and compare their
                            requirements with the CPRS database.
                        </p>
                    </div>

                </div>

                <div class="dashboard-user admin-account">

                    <div class="dashboard-avatar">
                        <i class="bi bi-person-gear"></i>
                    </div>

                    <div>
                        <strong><%=esc(adminName)%></strong>
                        <span>Administrator</span>
                    </div>

                </div>

            </header>

            <div class="cd-container">

                <!-- MESSAGE -->
                <% if (message != null) { %>

                    <div class="notice">
                        <%=esc(message)%>
                    </div>

                <% } %>

                <!-- DISCOVERY HERO -->
                <section class="cd-hero">

                    <div>

                        <span class="muted">
                            AUTOMATED CAREER DISCOVERY
                        </span>

                        <h2>
                            Discover career roles from job postings
                        </h2>

                        <p>
                            Run one scan to identify career titles and compare
                            extracted requirements against existing database
                            records. Suggestions remain temporary until the
                            Admin review and approval workflow is implemented.
                        </p>

                    </div>

                    <form method="post"
                          action="<%=esc(ctx)%>/admin/start-career-discovery">

                        <input type="hidden"
                               name="csrfToken"
                               value="<%=esc(csrfToken)%>">

                        <button class="cd-btn"
                                type="submit"
                                onclick="return confirm('Start career discovery using the currently configured job-posting source?');">

                            <i class="bi bi-search"></i>
                            Discover Careers

                        </button>

                    </form>

                </section>

                <% if (bundle != null) { %>

                    <!-- STATISTICS -->
                    <div class="cd-stats">

                        <div class="cd-stat">

                            <span>Job postings processed</span>

                            <strong>
                                <%=bundle.getTotalPostings()%>
                            </strong>

                        </div>

                        <div class="cd-stat">

                            <span>Career roles discovered</span>

                            <strong>
                                <%=bundle.getCareerResults().size()%>
                            </strong>

                        </div>

                        <div class="cd-stat">

                            <span>New career suggestions</span>

                            <strong>
                                <%=bundle.getNewCareerCount()%>
                            </strong>

                        </div>

                        <div class="cd-stat">

                            <span>Possible duplicates</span>

                            <strong>
                                <%=bundle.getPossibleDuplicateCount()%>
                            </strong>

                        </div>

                    </div>

                    <!-- EXPIRY NOTICE -->
                    <div class="notice">

                        Temporary results expire at

                        <strong>
                            <%=esc(expiry)%>
                        </strong>.

                        These results are not yet approved and have not changed
                        your permanent career or requirement records.

                    </div>

                    <!-- REVIEW BUTTON -->
                    <div style="margin-bottom: 20px;">

                        <a href="<%=esc(ctx)%>/admin/career-discovery-review?discoveryId=<%=esc(request.getParameter("discoveryId"))%>"
                           class="cd-btn">

                            <i class="bi bi-clipboard-check"></i>
                            Review Career Suggestions

                        </a>

                    </div>

                    <!-- CAREER DISCOVERY RESULTS -->
                    <% for (CareerRoleDiscoveryResult role :
                            bundle.getCareerResults()) {

                        DiscoveredCareer career = role.getCareer();

                        String badgeClass =
                            career.getMatchType() == DiscoveredCareer.MatchType.EXISTING
                                ? "existing"
                                : career.getMatchType() == DiscoveredCareer.MatchType.NEW
                                    ? "new"
                                    : "review";
                    %>

                        <section class="cd-card">

                            <!-- CAREER INFORMATION -->
                            <div style="display:flex;
                                        justify-content:space-between;
                                        gap:12px;
                                        flex-wrap:wrap;
                                        align-items:center;">

                                <div>

                                    <div class="role-title">
                                        <%=esc(career.getSuggestedCareerName())%>
                                    </div>

                                    <div class="muted">

                                        Found in
                                        <%=career.getOccurrenceCount()%>
                                        posting(s)

                                        · Observed titles:

                                        <%=esc(String.join(
                                            ", ",
                                            career.getObservedTitles()
                                        ))%>

                                    </div>

                                </div>

                                <span class="pill <%=badgeClass%>">

                                    <%=esc(careerStatus(
                                        career.getMatchType()
                                    ))%>

                                </span>

                            </div>

                            <!-- MATCHED CAREER -->
                            <% if (career.getMatchedCareer() != null) { %>

                                <p class="muted">

                                    Matched database career:

                                    <strong>
                                        <%=esc(
                                            career.getMatchedCareer()
                                                  .getCareerName()
                                        )%>
                                    </strong>

                                </p>

                            <% } %>

                            <!-- REQUIREMENTS TABLE -->
                            <div class="cd-table-wrap">

                                <table>

                                    <thead>

                                        <tr>

                                            <th>Requirement</th>
                                            <th>Type</th>
                                            <th>Frequency</th>
                                            <th>Database comparison</th>

                                        </tr>

                                    </thead>

                                    <tbody>

                                        <% for (DiscoveredRequirement req :
                                                role.getRequirements()) {

                                            String reqClass =
                                                req.getStatus() ==
                                                    DiscoveredRequirement.Status.EXISTING_ACTIVE
                                                        ? "existing"
                                                        : req.getStatus() ==
                                                            DiscoveredRequirement.Status.NEW
                                                                ? "new"
                                                                : "review";
                                        %>

                                            <tr>

                                                <td>
                                                    <strong>
                                                        <%=esc(
                                                            req.getRequirementName()
                                                        )%>
                                                    </strong>
                                                </td>

                                                <td>
                                                    <%=esc(
                                                        req.getRequirementType()
                                                    )%>
                                                </td>

                                                <td>

                                                    <%=req.getOccurrenceCount()%>
                                                    postings

                                                    (

                                                    <%=String.format(
                                                        java.util.Locale.ROOT,
                                                        "%.1f",
                                                        req.getFrequencyPercentage()
                                                    )%>

                                                    %)

                                                </td>

                                                <td>

                                                    <span class="pill <%=reqClass%>">

                                                        <%=esc(
                                                            requirementStatus(
                                                                req.getStatus()
                                                            )
                                                        )%>

                                                    </span>

                                                </td>

                                            </tr>

                                        <% } %>

                                        <!-- EMPTY REQUIREMENTS -->
                                        <% if (role.getRequirements().isEmpty()) { %>

                                            <tr>

                                                <td colspan="4">

                                                    No requirements were extracted
                                                    for this career group.

                                                </td>

                                            </tr>

                                        <% } %>

                                    </tbody>

                                </table>

                            </div>

                        </section>

                    <% } %>

                <% } else { %>

                    <!-- EMPTY DISCOVERY STATE -->
                    <section class="cd-card">

                        <h3>No discovery results yet</h3>

                        <p class="muted">

                            Select Discover Careers to start a scan.
                            The current source is your sample job-posting
                            provider; live job-source integration is not
                            yet connected.

                        </p>

                    </section>

                <% } %>

                <!-- BOTTOM INFORMATION -->
                <section class="cd-card">

                    <p class="muted">

                        <strong>Current stage:</strong>

                        Discovery results are read-only. Career creation,
                        requirement approval and database updates will be
                        implemented in the next stage.

                    </p>

                    <a href="<%=esc(ctx)%>/admin/career-requirements"
                       class="cd-btn">

                        Back to Career Requirements

                    </a>

                </section>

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
