<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.*,com.careerpath.model.Career,com.careerpath.service.CareerRuleScoringService.ScoreReport" %>
<%!
    private String escReport(String s) {
        if (s == null) return "";
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;")
                .replace("\"","&quot;").replace("'","&#39;");
    }
%>
<%
    String ctx = request.getContextPath();
    List<Career> careers = (List<Career>) request.getAttribute("careers");
    Map<Long, ScoreReport> scores = (Map<Long, ScoreReport>) request.getAttribute("scoresByCareerId");
    boolean rankingReady = Boolean.TRUE.equals(request.getAttribute("rankingReady"));
    if (careers == null) careers = Collections.emptyList();
    if (scores == null) scores = Collections.emptyMap();
%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Generate Career Report</title>
<link rel="stylesheet" href="<%=escReport(ctx)%>/style.css">
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
<style>
.report-page{max-width:1050px;margin:0 auto;padding:28px 24px 55px}
.report-hero{padding:28px 30px;border-radius:18px;background:linear-gradient(120deg,#edf1ff,#f7f8ff);margin-bottom:24px}
.report-hero h2{font-size:27px;margin:8px 0}.report-hero p{color:#657087;max-width:680px;margin:0}
.report-panel{background:#fff;border:1px solid #e6e9f0;border-radius:16px;padding:24px;margin-bottom:20px}
.report-panel h3{margin:0 0 7px}.report-sub{color:#69758a;margin:0 0 20px}
.report-options{display:grid;grid-template-columns:repeat(auto-fit,minmax(260px,1fr));gap:14px}
.report-option{display:flex;gap:13px;align-items:flex-start;border:1px solid #e5e8ef;border-radius:12px;padding:16px;cursor:pointer}
.report-option:has(input:checked){border-color:#6477c4;background:#f6f7ff}
.report-option input{margin-top:5px;width:17px;height:17px;accent-color:#596bb7}
.report-option strong{display:block;margin-bottom:5px}.report-option small{color:#718096;line-height:1.45}
.report-actions{display:flex;gap:12px;align-items:center;flex-wrap:wrap;margin-top:20px}
.report-submit{border:0;border-radius:9px;background:#596bb7;color:white;padding:12px 18px;font-weight:700;cursor:pointer}.report-submit:disabled{opacity:.5;cursor:not-allowed}
.report-link{color:#596bb7;text-decoration:none;font-weight:600}
.report-note{padding:14px 16px;border-radius:10px;background:#f3f5fb;color:#56627a;margin:14px 0}
.report-select-all{display:flex;align-items:center;gap:8px;margin:0 0 14px;color:#596bb7;font-weight:600;cursor:pointer}
.report-select-all input{accent-color:#596bb7}
@media(max-width:600px){.report-page{padding:18px 14px}.report-panel{padding:18px}.report-hero{padding:22px}}
</style>
</head>
<body class="dashboard-body">
<div class="student-dashboard">
<% request.setAttribute("activeStudentNav", "careers"); %>
<%@ include file="/student/studentSidebar.jspf" %>
<main class="student-main">
<header class="dashboard-header">
 <div class="dashboard-header-left">
  <button type="button" class="sidebar-toggle" id="sidebarToggle" aria-label="Toggle sidebar"><i class="bi bi-list"></i></button>
  <div><h1>Generate Career Report</h1><p>Select the career reports you want to create.</p></div>
 </div>
 <div class="dashboard-user"><div class="dashboard-avatar"><i class="bi bi-person-fill"></i></div>
  <div><strong>${student.fullName}</strong><span>Student / Graduate</span></div></div>
</header>
<div class="report-page">
<section class="report-hero">
 <span class="rec-eyebrow">PERSONALISED CAREER ANALYSIS</span>
 <h2>Generate Your Career Report</h2>
 <p>Choose one or more careers to create individual PDF reports. You may also include a combined PDF covering your selected careers.</p>
</section>

<% if (!rankingReady) { %>
    <div class="report-note">
        <h3>Career Ranking Not Ready</h3>
        <p>Please complete the required profile information and assessments before generating reports.</p>
        <ul>
        <%
            Object diagnostics = request.getAttribute("diagnostics");
            if (diagnostics instanceof Iterable<?>) {
                for (Object diagnostic : (Iterable<?>) diagnostics) {
                    out.println("<li>" + escReport(String.valueOf(diagnostic)) + "</li>");
                }
            } else if (diagnostics != null) {
                out.println("<li>" + escReport(diagnostics.toString()) + "</li>");
            } else {
                out.println("<li>No diagnostic information available.</li>");
            }
        %>
        </ul>
    </div>
<% } else { %>
    <form method="post" action="<%=escReport(ctx)%>/student/generate-career-report" id="generateReportForm">
        <section class="report-panel">
            <h3><i class="bi bi-briefcase"></i> Select Careers</h3>
            <p class="report-sub">Choose one or more careers. Each selected career will have its own individual PDF report.</p>

            <label class="report-select-all">
                <input type="checkbox" id="selectAll">
                Select all available careers
            </label>

            <div class="report-options">
                <%
                    int availableCareerCount = 0;
                    for (Career career : careers) {
                        long careerId = (long) career.getCareerId();
                        ScoreReport score = scores.get(careerId);
                        if (score == null || !score.isComplete()
                                || score.getSuitabilityPercent() == null) {
                            continue;
                        }
                        availableCareerCount++;
                %>
                    <label class="report-option">
                        <input type="checkbox"
                               name="careerIds"
                               value="<%=careerId%>"
                               class="career-choice">
                        <span>
                            <strong><%=escReport(career.getCareerName())%></strong>
                            <small>Suitability: <%=String.format(Locale.US, "%.2f",
                                    score.getSuitabilityPercent())%>%</small>
                        </span>
                    </label>
                <%
                    }
                    if (availableCareerCount == 0) {
                %>
                    <p class="report-note">No completed career evaluations are currently available for report generation.</p>
                <%
                    }
                %>
            </div>
        </section>

        <section class="report-panel">
            <h3><i class="bi bi-file-earmark-pdf"></i> Report Format</h3>
            <p class="report-sub">Choose whether to create an additional combined PDF.</p>
            <label class="report-option">
                <input type="checkbox" name="includeCombined" value="yes" checked>
                <span>
                    <strong>Include combined report</strong>
                    <small>Generate one additional PDF containing all the careers selected above.</small>
                </span>
            </label>
            <div class="report-actions">
                <button class="report-submit" type="submit"
                    <%= availableCareerCount == 0 ? "disabled" : "" %>>
                    <i class="bi bi-file-earmark-pdf"></i> Generate Selected Reports
                </button>
                <a class="report-link" href="<%=escReport(ctx)%>/student/career-reports">View Report History</a>
            </div>
        </section>
    </form>
<% } %>
</div>
</main>
</div>
<script>
const toggle=document.getElementById("sidebarToggle");
if(toggle){toggle.addEventListener("click",()=>document.querySelector(".student-dashboard").classList.toggle("sidebar-collapsed"));}
const all=document.getElementById("selectAll");
if(all){all.addEventListener("change",()=>document.querySelectorAll(".career-choice").forEach(c=>c.checked=all.checked));}
const form=document.getElementById("generateReportForm");
if(form){form.addEventListener("submit",e=>{if(!document.querySelector(".career-choice:checked")){e.preventDefault();alert("Please select at least one career.");}});}
</script>
</body></html>
