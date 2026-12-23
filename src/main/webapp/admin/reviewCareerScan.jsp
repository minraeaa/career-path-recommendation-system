
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.careerpath.dao.CareerScanReviewDAO.CareerScanRecord" %>
<%@ page import="com.careerpath.dao.CareerScanReviewDAO.ExtractedRequirementRecord" %>
<%@ page import="com.careerpath.dao.CareerScanReviewDAO.JobPostingRecord" %>

<%!
    private String escapeHtml(Object value) {
        if (value == null) return "";

        return value.toString()
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#x27;");
    }

    private boolean isSupportedPersonalSkill(String name) {
        return name != null && (
            name.equalsIgnoreCase("Teamwork") ||
            name.equalsIgnoreCase("Problem Solving") ||
            name.equalsIgnoreCase("Interpersonal Communication")
        );
    }

    private boolean isEligible(ExtractedRequirementRecord r) {
        String type = r.getRequirementType();
        String name = r.getRequirementName();

        if ("TECHNICAL_SKILL".equals(type) || "TOOL".equals(type)) {
            return true;
        }

        return "PERSONAL_SKILL".equals(type)
            && isSupportedPersonalSkill(name);
    }
%>

<%
    List<CareerScanRecord> scans =
        (List<CareerScanRecord>) request.getAttribute("scans");

    CareerScanRecord selectedScan =
        (CareerScanRecord) request.getAttribute("selectedScan");

    List<ExtractedRequirementRecord> requirements =
        (List<ExtractedRequirementRecord>) request.getAttribute("requirements");

    List<JobPostingRecord> postings =
        (List<JobPostingRecord>) request.getAttribute("postings");

    String csrfToken =
        (String) request.getAttribute("csrfToken");

    int eligibleCount = 0;
    int pendingCount = 0;

    if (requirements != null) {
        for (ExtractedRequirementRecord r : requirements) {
            if ("PENDING".equalsIgnoreCase(r.getApprovalStatus())) {
                pendingCount++;
                if (isEligible(r)) {
                    eligibleCount++;
                }
            }
        }
    }
%>

<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">

<title>Review Career Scan | Career Path</title>
<link rel="icon" type="image/png" href="<%= request.getContextPath() %>/image/logo.png">
<link rel="stylesheet" href="<%= request.getContextPath() %>/style.css">
<link rel="stylesheet" href="<%= request.getContextPath() %>/adminDashboard.css">
<link rel="stylesheet" href="<%= request.getContextPath() %>/adminPageConsistency.css?v=3">
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">

<style>

*{box-sizing:border-box}
body{margin:0;padding:0;background:#F7F6FA;color:#342D64;font-family:inherit}
.container{width:100%;max-width:1250px;margin:0 auto;padding:22px 0}
.page-header{margin-bottom:22px}
.page-header h1{margin:0 0 8px;color:#342D64;font-size:23px}
.page-header p{margin:0;color:#89829C;font-size:13px}
.card{background:#fff;border:1px solid #F0EDF6;border-radius:20px;padding:23px;margin:0 0 20px;box-shadow:0 5px 20px rgba(52,45,100,.045)}
.card h2{margin:0 0 17px;color:#342D64;font-size:17px;font-weight:700}
.table-wrapper{width:100%;overflow-x:auto}
table{width:100%;border-collapse:collapse;min-width:760px}
th,td{text-align:left;padding:13px 12px;border-bottom:1px solid #F0EDF5;font-size:13px;vertical-align:middle}
th{background:#F7F6FA;color:#77708B;font-size:10px;font-weight:700;text-transform:uppercase;letter-spacing:.45px;white-space:nowrap}
td{color:#69627F}
tr:last-child td{border-bottom:none}
.status{display:inline-block;padding:5px 10px;border-radius:20px;font-size:11px;font-weight:700}
.pending{background:#FFF3DA;color:#AD802B}
.approved{background:#E3F3EE;color:#418A77}
.rejected{background:#FBE9EC;color:#B65D6C}
.eligible{color:#418A77;font-weight:700}
.not-eligible{color:#AD802B;font-weight:700}
.btn,button{display:inline-flex;align-items:center;justify-content:center;gap:6px;padding:9px 13px;border:0;border-radius:9px;background:#7768C8;color:#fff;text-decoration:none;font-size:12px;font-weight:700;cursor:pointer;transition:background .15s ease}
.btn:hover,button:hover{background:#6658B5}
button:disabled{opacity:.55;cursor:not-allowed}
.summary-grid{display:grid;grid-template-columns:repeat(4,minmax(0,1fr));gap:14px;margin-bottom:20px}
.summary-box{background:#fff;border:1px solid #F0EDF6;border-radius:16px;padding:17px;box-shadow:0 5px 18px rgba(52,45,100,.035)}
.summary-box span{display:block;color:#77708B;font-size:12px;margin-bottom:8px}
.summary-box strong{font-size:23px;color:#342D64}
.scan-info{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:15px}
.info-item{font-size:13px;color:#89829C}
.info-item strong{display:block;color:#342D64;margin-top:5px}
.frequency-progress{display:block;width:110px;height:8px;margin-top:5px;accent-color:#8176C9}
.description{max-width:420px;white-space:normal;line-height:1.5}
.url{color:#7566BE;word-break:break-all;text-decoration:none}
.url:hover{text-decoration:underline}
.notice{background:#F7F5FC;border:1px solid #EEEAF6;color:#766D96;padding:13px 15px;border-radius:11px;font-size:13px;line-height:1.5;margin-bottom:18px}
.empty{text-align:center;color:#898397;padding:30px}
.bulk-toolbar{display:flex;align-items:center;justify-content:space-between;gap:12px;flex-wrap:wrap;padding:13px 15px;margin-bottom:14px;background:#F7F5FC;border:1px solid #EEEAF6;border-radius:12px}
.bulk-toolbar label{display:flex;align-items:center;gap:8px;color:#5F5878;font-size:13px;font-weight:600}
input[type=checkbox]{accent-color:#7768C8;width:16px;height:16px}
form{margin:0}
td form{display:inline-block;margin:2px 4px 2px 0}
td form button{padding:7px 10px}

/* Approve button - Green */
button.approve-btn {
    background-color: #28A66A;
    color: #FFFFFF;
    border: none;
}

button.approve-btn:hover {
    background-color: #218653;
}

/* Reject button - Red */
button.reject-btn {
    background-color: #DC5555;
    color: #FFFFFF;
    border: none;
}

button.reject-btn:hover {
    background-color: #BD3F3F;
}

@media(max-width:1000px){.container{padding:18px 0}.summary-grid{grid-template-columns:repeat(2,minmax(0,1fr))}}
@media(max-width:700px){.container{padding:14px 0}.card{padding:16px;border-radius:16px}.summary-grid,.scan-info{grid-template-columns:1fr}.admin-main .container{padding:14px}}

</style>
</head>

<body class="dashboard-body admin-body">

<div class="student-dashboard admin-dashboard-layout" id="adminDashboardLayout">
<aside class="student-sidebar admin-sidebar" id="adminSidebar" aria-label="Admin navigation">
    <div>
        <div class="dashboard-brand">
            <div class="dashboard-logo dashboard-logo-image">
                <img src="<%= request.getContextPath() %>/image/logo.png" alt="Career Path" class="dashboard-logo-img">
            </div>
            <div><h2>Career Path</h2></div>
        </div>
        <p class="sidebar-label">ADMIN PANEL</p>
        <nav class="dashboard-menu">
            <a href="<%= request.getContextPath() %>/admin/dashboard" class="dashboard-menu-item"><i class="bi bi-grid"></i><span>Dashboard</span></a>
            <a href="<%= request.getContextPath() %>/admin/assessment-questions" class="dashboard-menu-item"><i class="bi bi-clipboard-check"></i><span>Assessment Questions</span></a>
            <a href="<%= request.getContextPath() %>/admin/career-requirements" class="dashboard-menu-item active" aria-current="page"><i class="bi bi-briefcase"></i><span>Career Requirements</span></a>
            <a href="<%= request.getContextPath() %>/admin/career-reports" class="dashboard-menu-item"><i class="bi bi-file-earmark-pdf"></i><span>Career Reports</span></a>
        </nav>
    </div>
    <div class="sidebar-footer">
        <a href="<%= request.getContextPath() %>/logout" class="dashboard-menu-item"><i class="bi bi-box-arrow-right"></i><span>Logout</span></a>
    </div>
</aside>
<main class="student-main admin-main">
<header class="dashboard-header admin-header">
    <div class="dashboard-header-left">
        <button type="button" class="sidebar-toggle" id="sidebarToggle" aria-label="Toggle sidebar" aria-expanded="true"><i class="bi bi-list"></i></button>
        <div><h1>Review Career Scan</h1><p>Review extracted requirements before adding them to career recommendation criteria.</p></div>
    </div>
    <div class="dashboard-user admin-account">
        <div class="dashboard-avatar"><i class="bi bi-person-gear"></i></div>
        <div><strong>Administrator</strong><span>Administrator</span></div>
    </div>
</header>
<div class="container">

    <div class="page-header" style="display:none">
        <h1>Review Career Scan</h1>
        <p>
            Review extracted career requirements collected from job postings
            before adding them to the career recommendation database.
        </p>
    </div>

    <!-- ========================================= -->
    <!-- SECTION 1: CAREER SCAN HISTORY            -->
    <!-- ========================================= -->

    <div class="card">

        <h2>Career Scan History</h2>

        <div class="table-wrapper">

            <table>
                <thead>
                    <tr>
                        <th>Scan ID</th>
                        <th>Career</th>
                        <th>Scan Date</th>
                        <th>Job Postings</th>
                        <th>Requirements</th>
                        <th>Status</th>
                        <th>Action</th>
                    </tr>
                </thead>

                <tbody>

                <% if (scans != null && !scans.isEmpty()) { %>

                    <% for (CareerScanRecord scan : scans) { %>

                    <tr>
                        <td><%= scan.getScanId() %></td>

                        <td>
                            <strong>
                                <%= escapeHtml(scan.getCareerName()) %>
                            </strong>
                        </td>

                        <td>
                            <%= escapeHtml(scan.getScanDate()) %>
                        </td>

                        <td>
                            <%= scan.getTotalJobsScanned() %>
                        </td>

                        <td>
                            <%= scan.getTotalRequirements() %>
                        </td>

                        <td>
                            <span class="status pending">
                                <%= escapeHtml(scan.getScanStatus()) %>
                            </span>
                        </td>

                        <td>
                            <a class="btn"
                               href="<%= request.getContextPath() %>/admin/review-career-scan?scanId=<%= scan.getScanId() %>">
                                Review
                            </a>
                        </td>
                    </tr>

                    <% } %>

                <% } else { %>

                    <tr>
                        <td colspan="7" class="empty">
                            No career scans found.
                        </td>
                    </tr>

                <% } %>

                </tbody>
            </table>

        </div>
    </div>


    <!-- ========================================= -->
    <!-- SECTION 2: SELECTED SCAN DETAILS          -->
    <!-- ========================================= -->

    <% if (selectedScan != null) { %>

    <div class="card">

        <h2>Scan Information</h2>

        <div class="scan-info">

            <div class="info-item">
                Career
                <strong>
                    <%= escapeHtml(selectedScan.getCareerName()) %>
                </strong>
            </div>

            <div class="info-item">
                Scan ID
                <strong>
                    <%= selectedScan.getScanId() %>
                </strong>
            </div>

            <div class="info-item">
                Scan Date
                <strong>
                    <%= escapeHtml(selectedScan.getScanDate()) %>
                </strong>
            </div>

            <div class="info-item">
                Scan Status
                <strong>
                    <%= escapeHtml(selectedScan.getScanStatus()) %>
                </strong>
            </div>

        </div>

    </div>


    <!-- ========================================= -->
    <!-- SECTION 3: SUMMARY                        -->
    <!-- ========================================= -->

    <div class="summary-grid">

        <div class="summary-box">
            <span>Job Postings Scanned</span>
            <strong>
                <%= selectedScan.getTotalJobsScanned() %>
            </strong>
        </div>

        <div class="summary-box">
            <span>Extracted Requirements</span>
            <strong>
                <%= requirements == null ? 0 : requirements.size() %>
            </strong>
        </div>

        <div class="summary-box">
            <span>Pending Review</span>
            <strong><%= pendingCount %></strong>
        </div>

        <div class="summary-box">
            <span>Eligible for Approval</span>
            <strong><%= eligibleCount %></strong>
        </div>

    </div>


    <!-- ========================================= -->
    <!-- SECTION 4: EXTRACTED REQUIREMENTS         -->
    <!-- ========================================= -->

    <div class="card">

        <h2>Extracted Requirements</h2>

        <div class="notice">
            Requirements are currently displayed for review only.
            Technical skills and tools can proceed to rule configuration.
            Personal skills must match a supported LSAS assessment category.
        </div>

        <form id="bulkApproveForm" method="post"
              action="<%= request.getContextPath() %>/admin/review-career-scan">
            <input type="hidden" name="csrfToken" value="<%= escapeHtml(csrfToken) %>">
            <input type="hidden" name="scanId" value="<%= selectedScan.getScanId() %>">
            <input type="hidden" name="action" value="bulkApprove">
            <div style="display:flex;align-items:center;justify-content:space-between;gap:12px;flex-wrap:wrap;margin:12px 0 16px;">
                <label style="font-size:13px;display:flex;align-items:center;gap:8px;">
                    <input type="checkbox" id="selectAllEligible">
                    Select all eligible pending requirements
                </label>
                <button type="submit" class="approve-btn"
                        onclick="return confirm('Approve all selected requirements?');">
                    Approve Selected
                </button>
            </div>
        </form>

        <div class="table-wrapper">

            <table>

                <thead>
                    <tr>
                        <th>Select</th>
                        <th>No.</th>
                        <th>Requirement</th>
                        <th>Category</th>
                        <th>Occurrence</th>
                        <th>Frequency</th>
                        <th>Eligibility</th>
                        <th>Status</th>
                        <th>Action</th>
                    </tr>
                </thead>

                <tbody>

                <% if (requirements != null && !requirements.isEmpty()) { %>

                    <% int number = 1; %>

                    <% for (ExtractedRequirementRecord r : requirements) { %>

                    <tr>

                        <td>
                            <% if ("PENDING".equalsIgnoreCase(r.getApprovalStatus())
                                    && isEligible(r)) { %>
                                <input type="checkbox"
                                       class="eligible-select"
                                       name="selectedExtractedIds"
                                       value="<%= r.getExtractedId() %>"
                                       form="bulkApproveForm"
                                       aria-label="Select <%= escapeHtml(r.getRequirementName()) %>">
                            <% } else { %>
                                —
                            <% } %>
                        </td>

                        <td><%= number++ %></td>

                        <td>
                            <strong>
                                <%= escapeHtml(r.getRequirementName()) %>
                            </strong>
                        </td>

                        <td>
                            <%= escapeHtml(r.getRequirementType()) %>
                        </td>

                        <td>
                            <%= r.getOccurrenceCount() %>
                            /
                            <%= selectedScan.getTotalJobsScanned() %>
                        </td>

                        <%
                            double frequency = r.getFrequencyPercentage() == null
                                ? 0.0
                                : Math.max(0.0, Math.min(
                                    100.0,
                                    r.getFrequencyPercentage().doubleValue()
                                ));
                        %>

                        <td>
                            <%= String.format("%.2f", frequency) %>%

                            <progress
                                class="frequency-progress"
                                value="<%= frequency %>"
                                max="100">
                            </progress>
                        </td>

                        <td>

                            <% if (isEligible(r)) { %>

                                <span class="eligible">
                                    Eligible
                                </span>

                            <% } else { %>

                                <span class="not-eligible">
                                    Rule Required
                                </span>

                            <% } %>

                        </td>

                        
<td>
    <% String status = r.getApprovalStatus(); %>

    <span class="status
        <%= "APPROVED".equalsIgnoreCase(status)
            ? "approved"
            : "PENDING".equalsIgnoreCase(status)
                ? "pending" : "rejected" %>">

        <%= escapeHtml(status) %>
    </span>
</td>

<td>
    <% if ("PENDING".equalsIgnoreCase(status)
            && isEligible(r)) { %>

        <form method="post"
              action="<%= request.getContextPath() %>/admin/review-career-scan">

            <input type="hidden" name="csrfToken"
                   value="<%= escapeHtml(csrfToken) %>">

            <input type="hidden" name="scanId"
                   value="<%= selectedScan.getScanId() %>">

            <input type="hidden" name="extractedId"
                   value="<%= r.getExtractedId() %>">

            <input type="hidden" name="action" value="approve">

            <button type="submit" class="approve-btn"
                    onclick="return confirm('Approve this requirement?');">
                Approve
            </button>
        </form>

        <form method="post"
      action="<%= request.getContextPath() %>/admin/review-career-scan">

    <input type="hidden" name="csrfToken"
           value="<%= escapeHtml(csrfToken) %>">

    <input type="hidden" name="scanId"
           value="<%= selectedScan.getScanId() %>">

    <input type="hidden" name="extractedId"
           value="<%= r.getExtractedId() %>">

    <input type="hidden" name="action" value="reject">

    <button type="submit" class="reject-btn"
            onclick="return confirm('Reject this requirement?');">
        Reject
    </button>
</form>

    <% } else if ("PENDING".equalsIgnoreCase(status)) { %>

        <span class="not-eligible">Rule Required</span>

    <% } else { %>

        <span>-</span>

    <% } %>
</td>

                    </tr>

                    <% } %>

                <% } else { %>

                    <tr>
                        <td colspan="8" class="empty">
                            No extracted requirements found.
                        </td>
                    </tr>

                <% } %>

                </tbody>

            </table>

        </div>

    </div>


    <!-- ========================================= -->
    <!-- SECTION 5: ORIGINAL JOB POSTINGS          -->
    <!-- ========================================= -->

    <div class="card">

        <h2>Collected Job Postings</h2>

        <div class="table-wrapper">

            <table>

                <thead>
                    <tr>
                        <th>No.</th>
                        <th>Job Title</th>
                        <th>Company</th>
                        <th>Source</th>
                        <th>Job Description</th>
                        <th>Source URL</th>
                    </tr>
                </thead>

                <tbody>

                <% if (postings != null && !postings.isEmpty()) { %>

                    <% int number = 1; %>

                    <% for (JobPostingRecord p : postings) { %>

                    <tr>

                        <td><%= number++ %></td>

                        <td>
                            <strong>
                                <%= escapeHtml(p.getJobTitle()) %>
                            </strong>
                        </td>

                        <td>
                            <%= escapeHtml(p.getCompanyName()) %>
                        </td>

                        <td>
                            <%= escapeHtml(p.getSourceName()) %>
                        </td>

                        <td class="description">
                            <%= escapeHtml(p.getJobDescription()) %>
                        </td>

                        <td>
                            <a class="url"
                               href="<%= escapeHtml(p.getSourceUrl()) %>"
                               target="_blank"
                               rel="noopener noreferrer">
                                View Source
                            </a>
                        </td>

                    </tr>

                    <% } %>

                <% } else { %>

                    <tr>
                        <td colspan="6" class="empty">
                            No job postings found.
                        </td>
                    </tr>

                <% } %>

                </tbody>

            </table>

        </div>

    </div>

    <% } %>

</div>
</main>
</div>

<script>
(function () {
    const sidebarToggle = document.getElementById('sidebarToggle');
    const dashboardLayout = document.getElementById('adminDashboardLayout');
    if (sidebarToggle && dashboardLayout) {
        sidebarToggle.addEventListener('click', function () {
            const collapsed = dashboardLayout.classList.toggle('sidebar-collapsed');
            sidebarToggle.setAttribute('aria-expanded', String(!collapsed));
        });
    }

    const selectAll = document.getElementById('selectAllEligible');
    const items = Array.from(document.querySelectorAll('.eligible-select'));

    if (selectAll) {
        selectAll.addEventListener('change', function () {
            items.forEach(function (item) {
                item.checked = selectAll.checked;
            });
        });

        items.forEach(function (item) {
            item.addEventListener('change', function () {
                selectAll.checked = items.length > 0
                    && items.every(function (checkbox) { return checkbox.checked; });
            });
        });
    }
})();
</script>
</body>
</html>
