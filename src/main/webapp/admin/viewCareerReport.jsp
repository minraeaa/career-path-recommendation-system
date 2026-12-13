<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.careerpath.model.CareerReport,java.text.SimpleDateFormat" %>
<%
    String ctx = request.getContextPath();
    CareerReport report = (CareerReport) request.getAttribute("report");
    SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy, hh:mm a");
    String reportType = report == null ? "" : report.getReportType();
    boolean combined = "COMBINED".equalsIgnoreCase(reportType);
    String backUrl = ctx + "/admin/career-reports";
%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>View Career Report</title>
<link rel="stylesheet" href="<%=ctx%>/style.css">
<link rel="stylesheet" href="<%=ctx%>/adminDashboard.css">
<link rel="stylesheet" href="<%=ctx%>/adminPageConsistency.css">
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
<style>
.view-report-main{flex:1;min-width:0;padding:0 0 34px}
.view-report-wrap{max-width:1450px;margin:0 auto;padding:4px 0 30px}
.vr-topbar{display:flex;align-items:center;justify-content:space-between;gap:14px;margin:0 0 18px}
.vr-back{display:inline-flex;align-items:center;gap:8px;color:#7065b8;text-decoration:none;font-size:13px;font-weight:800}
.vr-back:hover{color:#51458f}
.vr-heading h2{margin:0;color:#393267;font-size:22px;font-weight:800}
.vr-heading p{margin:5px 0 0;color:#908aa1;font-size:13px}
.vr-download{display:inline-flex;align-items:center;gap:8px;padding:10px 14px;border-radius:10px;background:linear-gradient(135deg,#9185e4,#7168c4);color:white;text-decoration:none;font-size:13px;font-weight:800}
.vr-grid{display:grid;grid-template-columns:minmax(0,1.7fr) minmax(290px,.8fr);gap:19px;align-items:start}
.vr-pdf-card,.vr-overview-card{overflow:hidden;border:1px solid #eae7f2;border-radius:17px;background:#fff;box-shadow:0 6px 22px #342d6409}
.vr-card-head{display:flex;align-items:center;justify-content:space-between;gap:10px;padding:15px 18px;border-bottom:1px solid #f0edf5}
.vr-card-head h3{margin:0;color:#393267;font-size:13px;font-weight:800}
.vr-card-head span{color:#9690a4;font-size:12px}
.vr-pdf-frame{display:block;width:100%;height:calc(100vh - 245px);min-height:650px;border:0;background:#f0eff4}
.vr-overview-body{padding:18px}
.vr-file-summary{display:flex;align-items:center;gap:12px;padding:14px;border-radius:13px;background:linear-gradient(120deg,#f3f0ff,#f0f6ff)}
.vr-file-icon{display:flex;align-items:center;justify-content:center;flex:0 0 43px;width:43px;height:43px;border-radius:12px;background:#fff;color:#d47786;font-size:21px}
.vr-file-summary strong{display:block;color:#393267;font-size:11px;line-height:1.5;overflow-wrap:anywhere}
.vr-file-summary small{display:block;margin-top:3px;color:#918ba1;font-size:9px}
.vr-type{display:inline-flex;margin-top:14px;padding:6px 10px;border-radius:20px;background:#f0edfb;color:#7165b4;font-size:9px;font-weight:800}
.vr-type.combined{background:#e8f5f0;color:#4b967f}
.vr-details{margin:18px 0 0}
.vr-detail{display:flex;justify-content:space-between;gap:16px;padding:12px 0;border-bottom:1px solid #f0edf5}
.vr-detail:last-child{border-bottom:0}
.vr-detail dt{color:#918ba1;font-size:12px}
.vr-detail dd{max-width:58%;margin:0;color:#4b456e;font-size:12px;font-weight:700;text-align:right;overflow-wrap:anywhere}
.vr-note{margin-top:16px;padding:13px;border-radius:11px;background:#faf9fd;color:#858097;font-size:12px;line-height:1.7}
.vr-note strong{display:block;margin-bottom:4px;color:#514a79}
.vr-actions{display:flex;gap:9px;margin-top:17px}
.vr-actions a{display:inline-flex;align-items:center;justify-content:center;gap:7px;flex:1;padding:10px;border:1px solid #e9e5f4;border-radius:9px;color:#7065b8;text-decoration:none;font-size:12px;font-weight:800}
.vr-actions a:hover{background:#f6f4ff}
@media(max-width:1000px){.vr-grid{grid-template-columns:1fr}.vr-pdf-frame{height:75vh;min-height:560px}}
@media(max-width:650px){.student-main{padding:18px 14px}.vr-topbar{align-items:flex-start;flex-direction:column}.vr-heading h2{font-size:19px}.vr-pdf-frame{height:68vh;min-height:460px}}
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
                <a href="<%=ctx%>/admin/dashboard" class="dashboard-menu-item"><i class="bi bi-grid"></i><span>Dashboard</span></a>
                <a href="<%=ctx%>/admin/assessment-questions" class="dashboard-menu-item"><i class="bi bi-clipboard-check"></i><span>Assessment Questions</span></a>
                <a href="<%=ctx%>/admin/career-requirements" class="dashboard-menu-item"><i class="bi bi-briefcase"></i><span>Career Requirements</span></a>
                <a href="<%=ctx%>/admin/career-reports" class="dashboard-menu-item active" aria-current="page"><i class="bi bi-file-earmark-pdf"></i><span>Career Reports</span></a>
            </nav>
        </div>
        <div class="sidebar-footer">
            <a href="<%=ctx%>/logout" class="dashboard-menu-item"><i class="bi bi-box-arrow-right"></i><span>Logout</span></a>
        </div>
    </aside>
    <main class="student-main view-report-main admin-main">
        <header class="dashboard-header">
            <div class="dashboard-header-left">
                <button type="button" class="sidebar-toggle" id="sidebarToggle" aria-label="Toggle sidebar"><i class="bi bi-list"></i></button>
                <div><h1>View Career Report</h1><p>Preview the generated student or graduate career report and review its summary.</p></div>
            </div>
        </header>

        <div class="view-report-wrap">
            <div class="vr-topbar">
                <div>
                    <a class="vr-back" href="<%=backUrl%>"><i class="bi bi-arrow-left"></i> Back</a>
                    <div class="vr-heading" style="margin-top:12px"><h2>Report Preview</h2><p>The original PDF is displayed alongside its report information.</p></div>
                </div>
                <a class="vr-download" href="<%=ctx%>/career-reports/download?reportId=<%=report.getReportId()%>"><i class="bi bi-download"></i> Download PDF</a>
            </div>

            <div class="vr-grid">
                <section class="vr-pdf-card">
                    <div class="vr-card-head"><h3><i class="bi bi-file-earmark-pdf"></i> PDF Document</h3><span>Use the PDF viewer controls to zoom or print</span></div>
                    <iframe class="vr-pdf-frame" title="Career report PDF"
                        src="<%=ctx%>/career-reports/preview?reportId=<%=report.getReportId()%>"></iframe>
                </section>

                <aside class="vr-overview-card">
                    <div class="vr-card-head"><h3><i class="bi bi-card-text"></i> Report Overview</h3><span>Summary</span></div>
                    <div class="vr-overview-body">
                        <div class="vr-file-summary">
                            <span class="vr-file-icon"><i class="bi bi-file-earmark-pdf"></i></span>
                            <span><strong><%=report.getOriginalFileName()%></strong><small>PDF document</small></span>
                        </div>
                        <span class="vr-type <%=combined ? "combined" : ""%>"><%=reportType%> REPORT</span>

                        <dl class="vr-details">
                            <div class="vr-detail"><dt>Report category</dt><dd><%=combined ? "Combined career analysis" : "Individual career analysis"%></dd></div>
                            <div class="vr-detail"><dt>Career</dt><dd><%=report.getCareerId() == null ? "Multiple selected careers" : "Career-specific report"%></dd></div>
                            <div class="vr-detail"><dt>Generated on</dt><dd><%=report.getGeneratedAt() == null ? "—" : dateFormat.format(report.getGeneratedAt())%></dd></div>
                            <div class="vr-detail"><dt>Document format</dt><dd>PDF</dd></div>
                        </dl>

                        <div class="vr-note">
                            <strong>About this report</strong>
                            <%=combined
                                ? "This document contains the combined career analysis for the careers selected during report generation."
                                : "This document contains the individual career analysis generated for the selected career."%>
                            The PDF on the left is the original saved report generated by the student or graduate.
                        </div>
                        <div class="vr-actions">
                            <a href="<%=backUrl%>"><i class="bi bi-list-ul"></i> Report History</a>
                            <a href="<%=ctx%>/career-reports/download?reportId=<%=report.getReportId()%>"><i class="bi bi-download"></i> Download</a>
                        </div>
                    </div>
                </aside>
            </div>
        </div>
    </main>
</div>
<script>
const toggle=document.getElementById("sidebarToggle");
if(toggle){toggle.addEventListener("click",()=>document.querySelector(".admin-dashboard-layout").classList.toggle("sidebar-collapsed"));}
</script>
</body>
</html>
