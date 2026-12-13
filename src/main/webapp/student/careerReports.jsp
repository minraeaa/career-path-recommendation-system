<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List,com.careerpath.model.CareerReport,java.text.SimpleDateFormat" %>
<%
    String ctx = request.getContextPath();
    List<CareerReport> reports = (List<CareerReport>) request.getAttribute("reports");
    SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy, hh:mm a");
    request.setAttribute("activeStudentNav", "reports");
%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>My Career Reports</title>
<link rel="stylesheet" href="<%=ctx%>/style.css">
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
<style>
.reports-content{max-width:1200px;margin:0 auto;padding:10px 0 42px}
.reports-hero{display:flex;align-items:center;justify-content:space-between;gap:22px;padding:27px 30px;margin:4px 0 22px;border:1px solid #e8e4f6;border-radius:20px;background:linear-gradient(115deg,#f1efff 0%,#edf3ff 58%,#eef9f7 100%)}
.reports-eyebrow{display:block;margin-bottom:9px;color:#8875dc;font-size:10px;font-weight:800;letter-spacing:.12em;text-transform:uppercase}
.reports-hero h2{margin:0 0 8px;color:#342d64;font-size:25px;font-weight:800}
.reports-hero p{margin:0;color:#81809a;font-size:13px;line-height:1.6}
.reports-hero-icon{display:flex;align-items:center;justify-content:center;flex:0 0 66px;width:66px;height:66px;border-radius:20px;background:#fff;color:#8879d7;font-size:27px;box-shadow:0 7px 18px #6557a015}
.reports-toolbar{display:flex;align-items:center;justify-content:space-between;gap:15px;margin:0 0 15px}
.reports-toolbar h3{margin:0;color:#393267;font-size:25px;font-weight:800}
.reports-toolbar p{margin:4px 0 0;color:#9290a3;font-size:13px}
.generate-btn{display:inline-flex;align-items:center;gap:8px;padding:11px 16px;border:0;border-radius:10px;background:linear-gradient(135deg,#9185e4,#7168c4);color:#fff;text-decoration:none;font-size:13px;font-weight:700;box-shadow:0 7px 16px #7769c42b;transition:.2s}
.generate-btn:hover{transform:translateY(-1px);box-shadow:0 10px 20px #7769c43a;color:#fff}
.reports-panel{padding:20px 22px;border:1px solid #ebe9f2;border-radius:17px;background:#fff;box-shadow:0 6px 20px #342d6409}
.reports-table-wrap{width:100%;overflow-x:auto}
.reports-table{width:100%;min-width:650px;border-collapse:collapse;text-align:left}
.reports-table th{padding:12px 13px;color:#8a859c;background:#faf9fd;font-size:13px;font-weight:800;letter-spacing:.04em;text-transform:uppercase;white-space:nowrap}
.reports-table th:first-child{border-radius:9px 0 0 9px}.reports-table th:last-child{border-radius:0 9px 9px 0}
.reports-table td{padding:15px 13px;color:#5f5a73;border-bottom:1px solid #f0eef5;font-size:12px;vertical-align:middle}
.reports-table tbody tr:last-child td{border-bottom:0}
.report-file{display:flex;align-items:center;gap:10px;min-width:220px}
.report-file-icon{display:flex;align-items:center;justify-content:center;flex:0 0 35px;width:35px;height:35px;border-radius:10px;background:#fff0f1;color:#d46c7a;font-size:17px}
.report-file strong{display:block;color:#393267;font-size: 13px;font-weight:700;overflow-wrap:anywhere}
.report-file small{display:block;margin-top:3px;color:#9993a7;font-size:10px}
.report-type{display:inline-block;padding:5px 9px;border-radius:20px;background:#f0edfb;color:#7165b4;font-size:9px;font-weight:800}
.report-type.combined{background:#eaf5f1;color:#4a9a83}
.download-btn{display:inline-flex;align-items:center;gap:6px;padding:8px 11px;border-radius:8px;background:#f0efff;color:#6d62b7;text-decoration:none;font-size:10px;font-weight:800;white-space:nowrap}
.download-btn:hover{background:#e7e3fb;color:#55499f}
.reports-empty{text-align:center;padding:52px 20px}
.reports-empty-icon{display:flex;align-items:center;justify-content:center;width:64px;height:64px;margin:0 auto 14px;border-radius:20px;background:#f1efff;color:#8a7cda;font-size:26px}
.reports-empty h3{margin:0 0 7px;color:#393267;font-size:16px}
.reports-empty p{max-width:420px;margin:0 auto 18px;color:#8c879e;font-size:12px;line-height:1.7}
.reports-count{color:#938da3;font-size:10px;font-weight:600}
@media(max-width:700px){.student-main{padding:20px 16px}.reports-hero{padding:22px;align-items:flex-start}.reports-hero-icon{display:none}.reports-toolbar{align-items:flex-start;flex-direction:column}.reports-hero h2{font-size:21px}.reports-panel{padding:13px}}
</style>
</head>
<body class="dashboard-body">
<div class="student-dashboard">
    <%@ include file="/student/studentSidebar.jspf" %>
    <main class="student-main">
        <header class="dashboard-header">
            <div class="dashboard-header-left">
                <button type="button" class="sidebar-toggle" id="sidebarToggle" aria-label="Toggle sidebar"><i class="bi bi-list"></i></button>
                <div><h1>Career Reports</h1><p>View and download your previously generated career reports.</p></div>
            </div>
            <div class="dashboard-user">
                <div class="dashboard-avatar"><i class="bi bi-person-fill"></i></div>
                <div><strong>${student.fullName}</strong><span>Student / Graduate</span></div>
            </div>
        </header>

        <div class="reports-content">
            <section class="reports-hero">
                <div>
                    <span class="reports-eyebrow">YOUR CAREER DOCUMENTS</span>
                    <h2>My Career Reports</h2>
                    <p>Open your generated career analysis reports and review them whenever you need.</p>
                </div>
                <div class="reports-hero-icon"><i class="bi bi-file-earmark-pdf"></i></div>
            </section>

            <div class="reports-toolbar">
                <div><h3>Generated Reports</h3><p>Choose a report to open its PDF and overview.</p></div>
                <a class="generate-btn" href="<%=ctx%>/student/generate-career-report"><i class="bi bi-plus-lg"></i> Generate New Report</a>
            </div>

            <section class="reports-panel">
            <% if (reports == null || reports.isEmpty()) { %>
                <div class="reports-empty">
                    <div class="reports-empty-icon"><i class="bi bi-file-earmark-text"></i></div>
                    <h3>No reports generated yet</h3>
                    <p>Generate your first career report to view your personalised career suitability analysis here.</p>
                    <a class="generate-btn" href="<%=ctx%>/student/generate-career-report"><i class="bi bi-file-earmark-plus"></i> Generate Career Report</a>
                </div>
            <% } else { %>
                <div class="reports-table-wrap">
                    <table class="reports-table">
                        <thead><tr><th>Report</th><th>Report Type</th><th>Generated Date</th><th>Action</th></tr></thead>
                        <tbody>
                        <% for (CareerReport report : reports) { %>
                            <tr>
                                <td><div class="report-file"><span class="report-file-icon"><i class="bi bi-file-earmark-pdf"></i></span><span><strong><%=report.getOriginalFileName()%></strong><small><%=report.getCareerId() == null ? "Selected careers" : "Career-specific report"%></small></span></div></td>
                                <td><span class="report-type <%= "COMBINED".equalsIgnoreCase(report.getReportType()) ? "combined" : "" %>"><%=report.getReportType()%></span></td>
                                <td><%=report.getGeneratedAt() == null ? "—" : dateFormat.format(report.getGeneratedAt())%></td>
                                <td><a class="download-btn" href="<%=ctx%>/career-reports/view?reportId=<%=report.getReportId()%>"><i class="bi bi-eye"></i> View Report</a></td>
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
const sidebarToggle=document.getElementById("sidebarToggle");
if(sidebarToggle){sidebarToggle.addEventListener("click",()=>document.querySelector(".student-dashboard").classList.toggle("sidebar-collapsed"));}
</script>
</body>
</html>
