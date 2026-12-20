<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List,com.careerpath.model.CareerReport,java.text.SimpleDateFormat" %>
<%!
private static String escReportValue(Object value) {
    if (value == null) return "";
    return String.valueOf(value)
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;");
}
%>
<%
    String ctx = request.getContextPath();
    List<CareerReport> reports = (List<CareerReport>) request.getAttribute("reports");
    if (reports == null) reports = java.util.Collections.emptyList();

    SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy, hh:mm a");
    int totalReports = reports.size();
    int individualReports = 0;
    int combinedReports = 0;

    for (CareerReport item : reports) {
        if ("COMBINED".equalsIgnoreCase(item.getReportType())) {
            combinedReports++;
        } else {
            individualReports++;
        }
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Career Reports - Admin</title>
<link rel="stylesheet" href="<%=ctx%>/style.css">
<link rel="stylesheet" href="<%=ctx%>/adminDashboard.css">
<link rel="stylesheet" href="<%=ctx%>/adminPageConsistency.css">
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
<style>
.ar-owner{display:flex;flex-direction:column;align-items:flex-start;gap:4px;min-width:145px}
.ar-owner strong{color:#40396d;font-size:12px;font-weight:800;line-height:1.4}
.ar-owner small{color:#918ba1;font-size:10px}
.ar-owner .ar-type{margin-top:2px}
.admin-main{min-width:0;flex:1}
.admin-reports-content{max-width:1380px;margin:0 auto;padding:2px 0 42px}
.ar-hero{position:relative;display:flex;align-items:center;justify-content:space-between;gap:24px;overflow:hidden;margin:4px 0 22px;padding:29px 32px;border:1px solid #e9e3fa;border-radius:22px;background:linear-gradient(112deg,#f0edff 0%,#f7eff8 58%,#eaf5f3 100%)}
.ar-hero:after{content:"";position:absolute;right:105px;top:-78px;width:210px;height:210px;border:1px solid rgba(139,123,218,.13);border-radius:50%;box-shadow:0 0 0 28px rgba(255,255,255,.16),0 0 0 58px rgba(255,255,255,.12)}
.ar-eyebrow{display:block;margin-bottom:9px;color:#8875dc;font-size:10px;font-weight:800;letter-spacing:.13em}
.ar-hero h2{margin:0 0 8px;color:#393267;font-size:26px;font-weight:800}
.ar-hero p{max-width:600px;margin:0;color:#85809a;font-size:12px;line-height:1.7}
.ar-hero-icon{z-index:1;display:flex;align-items:center;justify-content:center;flex:0 0 68px;width:68px;height:68px;border-radius:21px;background:rgba(255,255,255,.78);color:#8678d1;font-size:30px;box-shadow:0 8px 22px rgba(88,75,150,.08)}
.ar-stats{display:grid;grid-template-columns:repeat(3,minmax(0,1fr));gap:16px;margin-bottom:21px}
.ar-stat{display:flex;align-items:center;gap:14px;min-height:94px;padding:17px 19px;border:1px solid #efebf5;border-radius:17px;background:#fff;box-shadow:0 5px 18px rgba(52,45,100,.035)}
.ar-stat-icon{display:flex;align-items:center;justify-content:center;flex:0 0 43px;width:43px;height:43px;border-radius:14px;background:#f0edff;color:#8173ce;font-size:19px}
.ar-stat:nth-child(2) .ar-stat-icon{background:#eaf5f1;color:#58a18c}
.ar-stat:nth-child(3) .ar-stat-icon{background:#edf2ff;color:#7392d5}
.ar-stat span{display:block;color:#89839b;font-size:10px;font-weight:600}
.ar-stat strong{display:block;margin-top:3px;color:#393267;font-size:24px;font-weight:800;line-height:1.2}
.ar-panel{padding:22px 23px;border:1px solid #eeeaf4;border-radius:19px;background:#fff;box-shadow:0 5px 20px rgba(52,45,100,.04)}
.ar-panel-head{display:flex;align-items:center;justify-content:space-between;gap:15px;margin-bottom:17px}
.ar-panel-head h3{margin:0 0 4px;color:#393267;font-size:25px;font-weight:800}
.ar-panel-head p{margin:0;color:#918ba1;font-size:13px}
.ar-count{padding:6px 10px;border-radius:20px;background:#f1effb;color:#7669bd;font-size:12px;font-weight:700;white-space:nowrap}
.ar-table-wrap{width:100%;overflow-x:auto}
.ar-table{width:100%;min-width:900px;border-collapse:separate;border-spacing:0;text-align:left}
.ar-table th{padding:12px 13px;background:#faf9fd;color:#827b96;font-size:13px;font-weight:800;letter-spacing:.06em;text-transform:uppercase;white-space:nowrap}
.ar-table th:first-child{border-radius:10px 0 0 10px}.ar-table th:last-child{border-radius:0 10px 10px 0}
.ar-table td{padding:14px 13px;border-bottom:1px solid #f0edf5;color:#69637d;font-size:11px;vertical-align:middle}
.ar-table tbody tr:last-child td{border-bottom:0}
.ar-table tbody tr:hover{background:#fcfbff}
.ar-file{display:flex;align-items:center;gap:11px;min-width:240px}
.ar-file-icon{display:flex;align-items:center;justify-content:center;flex:0 0 37px;width:37px;height:37px;border-radius:11px;background:#fff0f2;color:#d47886;font-size:18px}
.ar-file strong{display:block;max-width:430px;color:#40396d;font-size:13px;font-weight:700;overflow-wrap:anywhere;line-height:1.5}
.ar-file small{display:block;margin-top:3px;color:#a09aab;font-size:9px}
.ar-type{display:inline-flex;padding:6px 9px;border-radius:20px;background:#f0edfb;color:#7165b4;font-size:9px;font-weight:800;white-space:nowrap}
.ar-type.combined{background:#e8f5f0;color:#4b967f}
.ar-download{display:inline-flex;align-items:center;gap:7px;padding:8px 11px;border:1px solid #e8e3fa;border-radius:9px;background:#f5f3ff;color:#6f63b7;text-decoration:none;font-size:10px;font-weight:800;white-space:nowrap;transition:.2s}
.ar-download:hover{transform:translateY(-1px);background:#ece8ff;color:#574a9f}
.ar-empty{text-align:center;padding:52px 20px}
.ar-empty-icon{display:flex;align-items:center;justify-content:center;width:62px;height:62px;margin:0 auto 14px;border-radius:19px;background:#f1efff;color:#8879d7;font-size:26px}
.ar-empty h3{margin:0 0 7px;color:#393267;font-size:15px}
.ar-empty p{max-width:420px;margin:0 auto;color:#918ba1;font-size:11px;line-height:1.7}
@media(max-width:900px){.ar-stats{grid-template-columns:1fr;gap:11px}.ar-stat{min-height:78px}}
@media(max-width:600px){.student-main{padding:18px 15px 30px}.ar-hero{padding:22px}.ar-hero h2{font-size:21px}.ar-hero-icon{display:none}.ar-panel{padding:15px 12px}.ar-panel-head{align-items:flex-start}}
</style>
</head>
<body class="dashboard-body admin-body">
<div class="student-dashboard admin-dashboard-layout">
    <aside class="student-sidebar admin-sidebar" aria-label="Admin navigation">
        <div>
            <div class="dashboard-brand">
                <div class="dashboard-logo dashboard-logo-image">
                    <img src="<%=ctx%>/image/logo.png" alt="Career Path" class="dashboard-logo-img">
                </div>
                <div><h2>Career Path</h2></div>
            </div>
            <p class="sidebar-label">ADMIN PANEL</p>
            <nav class="dashboard-menu">
                <a href="<%=ctx%>/admin/dashboard" class="dashboard-menu-item">
                    <i class="bi bi-grid"></i><span>Dashboard</span>
                </a>
                <a href="<%=ctx%>/admin/assessment-questions" class="dashboard-menu-item">
                    <i class="bi bi-clipboard-check"></i><span>Assessment Questions</span>
                </a>
                <a href="<%=ctx%>/admin/career-requirements" class="dashboard-menu-item">
                    <i class="bi bi-briefcase"></i><span>Career Requirements</span>
                </a>
                <a href="<%=ctx%>/admin/career-reports" class="dashboard-menu-item active" aria-current="page">
                    <i class="bi bi-file-earmark-pdf"></i><span>Career Reports</span>
                </a>
            </nav>
        </div>
        <div class="sidebar-footer">
            <a href="<%=ctx%>/logout" class="dashboard-menu-item" id="adminLogoutLink">
                <i class="bi bi-box-arrow-right"></i><span>Logout</span>
            </a>
        </div>
    </aside>

    <main class="student-main admin-main">
        <header class="dashboard-header admin-header">
            <div class="dashboard-header-left">
                <button type="button" class="sidebar-toggle" id="sidebarToggle" aria-label="Toggle sidebar" aria-expanded="true">
                    <i class="bi bi-list"></i>
                </button>
                <div><h1>Career Reports</h1><p>View reports generated by students and graduates.</p></div>
            </div>
        </header>

        <div class="admin-reports-content">
            <section class="ar-hero">
                <div>
                    <span class="ar-eyebrow">REPORT MANAGEMENT</span>
                    <h2>Generated Career Reports</h2>
                    <p>Identify each report owner and review career analysis documents generated across student and graduate accounts.</p>
                </div>
                <div class="ar-hero-icon"><i class="bi bi-file-earmark-pdf"></i></div>
            </section>

            <section class="ar-stats">
                <article class="ar-stat">
                    <div class="ar-stat-icon"><i class="bi bi-files"></i></div>
                    <div><span>Total Reports</span><strong><%=totalReports%></strong></div>
                </article>
                <article class="ar-stat">
                    <div class="ar-stat-icon"><i class="bi bi-file-earmark-person"></i></div>
                    <div><span>Individual Reports</span><strong><%=individualReports%></strong></div>
                </article>
                <article class="ar-stat">
                    <div class="ar-stat-icon"><i class="bi bi-file-earmark-richtext"></i></div>
                    <div><span>Combined Reports</span><strong><%=combinedReports%></strong></div>
                </article>
            </section>

            <section class="ar-panel">
                <div class="ar-panel-head">
                    <div><h3>Report History</h3><p>Generated PDF documents, grouped by the student or graduate who owns each report.</p></div>
                    <span class="ar-count"><%=totalReports%> report<%=totalReports == 1 ? "" : "s"%></span>
                </div>

                <% if (reports.isEmpty()) { %>
                    <div class="ar-empty">
                        <div class="ar-empty-icon"><i class="bi bi-file-earmark-text"></i></div>
                        <h3>No career reports yet</h3>
                        <p>When students or graduates generate career reports, their name, matric number and account type will appear here.</p>
                    </div>
                <% } else { %>
                    <div class="ar-table-wrap">
                        <table class="ar-table">
                            <thead>
                                <tr><th>Report Owner</th><th>Report File</th><th>Report Type</th><th>Career</th><th>Generated Date</th><th>Action</th></tr>
                            </thead>
                            <tbody>
                            <% for (CareerReport report : reports) { %>
                                <tr>
                                    <td>
                                        <div class="ar-owner">
                                            <strong><%=escReportValue(report.getOwnerName() == null ? "Unknown user" : report.getOwnerName())%></strong>
                                            <small><%=escReportValue(report.getMatricNo() == null || report.getMatricNo().isBlank() ? "No matric number" : report.getMatricNo())%></small>
                                            <span class="ar-type <%= "GRADUATE".equalsIgnoreCase(report.getAccountType()) ? "combined" : "" %>"><%=escReportValue(report.getAccountType() == null ? "USER" : report.getAccountType())%></span>
                                            <% if (report.getGraduateYear() != null) { %><small>Graduated <%=report.getGraduateYear()%></small><% } %>
                                        </div>
                                    </td>
                                    <td>
                                        <div class="ar-file">
                                            <span class="ar-file-icon"><i class="bi bi-file-earmark-pdf"></i></span>
                                            <span>
                                                <strong><%=escReportValue(report.getOriginalFileName())%></strong>
                                                <small>PDF document</small>
                                            </span>
                                        </div>
                                    </td>
                                    <td>
                                        <%
                                            String displayType = report.getReportType();

                                            if ("INDIVIDUAL".equalsIgnoreCase(report.getReportType())
                                                    && report.getCareerName() != null
                                                    && !report.getCareerName().trim().isEmpty()) {

                                                displayType += " (" + report.getCareerName() + ")";
                                            }
                                        %>

                                        <span class="ar-type <%= "COMBINED".equalsIgnoreCase(report.getReportType()) ? "combined" : "" %>">
                                            <%= displayType %>
                                        </span>
                                    </td>
                                    <td><span class="ar-career"><%=report.getCareerId() == null ? "Multiple careers" : "Career-specific"%></span></td>
                                    <td><%=report.getGeneratedAt() == null ? "—" : dateFormat.format(report.getGeneratedAt())%></td>
                                    <td>
                                        <a class="ar-download" href="<%=ctx%>/admin/view-career-report?reportId=<%=report.getReportId()%>">
                                            <i class="bi bi-eye"></i> View Report
                                        </a>
                                    </td>
                                </tr>
                            <% } %>
                            </tbody>
                        </table>
                    </div>
                <% } %>
            </section>
        </div>
    </main>
</div>
<script>
const layout = document.querySelector(".admin-dashboard-layout");
const toggle = document.getElementById("sidebarToggle");
if (layout && toggle) {
    toggle.addEventListener("click", () => {
        const collapsed = layout.classList.toggle("sidebar-collapsed");
        toggle.setAttribute("aria-expanded", String(!collapsed));
    });
}
</script>
</body>
</html>
