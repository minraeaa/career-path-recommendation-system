<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List,java.util.Map,java.util.Collections" %>
<%@ page import="com.careerpath.model.Career,com.careerpath.model.CareerRequirement,com.careerpath.model.CareerRequirementRule" %>
<%!
private String esc(Object v) {
    if (v == null) return "";
    return String.valueOf(v).replace("&","&amp;").replace("<","&lt;")
        .replace(">","&gt;").replace("\"","&quot;").replace("'","&#39;");
}
private String category(String type) {
    if ("ACADEMIC".equals(type)) return "Academic Performance";
    if ("PERSONAL_SKILL".equals(type)) return "Personal Skills";
    if ("TECHNICAL_SKILL".equals(type)) return "Technical Skills";
    if ("TOOL".equals(type)) return "Tools";
    return type == null ? "Other" : type;
}
%>
<%
List<Career> careers = (List<Career>) request.getAttribute("careers");
List<CareerRequirement> requirements = (List<CareerRequirement>) request.getAttribute("requirements");
Map<Long,CareerRequirementRule> rules = (Map<Long,CareerRequirementRule>) request.getAttribute("rulesByRequirementId");
Long selectedCareerId = (Long) request.getAttribute("selectedCareerId");
String adminName = (String) request.getAttribute("adminName");
if (adminName == null || adminName.isBlank()) adminName = "Administrator";
String ctx = request.getContextPath();
String careerRequirementCsrfToken =
    (String) session.getAttribute("careerRequirementCsrfToken");
if (careerRequirementCsrfToken == null) {
    careerRequirementCsrfToken = java.util.UUID.randomUUID().toString();
    session.setAttribute("careerRequirementCsrfToken", careerRequirementCsrfToken);
}

if (careers == null || requirements == null || selectedCareerId == null) {
    response.sendError(500, "Career requirement data is unavailable.");
    return;
}
if (rules == null) rules = Collections.emptyMap();
String selectedCareerName = "Select a career";
int active = 0, inactive = 0, rulesReady = 0;
int academic = 0, personal = 0, technical = 0, tools = 0;
for (Career c : careers) if (c.getCareerId() == selectedCareerId) selectedCareerName = c.getCareerName();
for (CareerRequirement r : requirements) {
    if (r.isActive()) active++; else inactive++;
    if (rules.containsKey(r.getRequirementId()) && rules.get(r.getRequirementId()).isActive() && r.isActive()) rulesReady++;
    if ("ACADEMIC".equals(r.getRequirementType())) academic++;
    else if ("PERSONAL_SKILL".equals(r.getRequirementType())) personal++;
    else if ("TECHNICAL_SKILL".equals(r.getRequirementType())) technical++;
    else if ("TOOL".equals(r.getRequirementType())) tools++;
}
%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Career Requirement Discovery | Career Path</title>
<link rel="icon" type="image/png" href="<%=esc(ctx)%>/image/logo.png">
<link rel="stylesheet" href="<%=esc(ctx)%>/style.css">
<link rel="stylesheet" href="<%=esc(ctx)%>/adminDashboard.css">
<link rel="stylesheet" href="<%=esc(ctx)%>/adminPageConsistency.css?v=3">
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
<style>

.cr-page{max-width:1250px;margin:0 auto}
.cr-hero{display:flex;justify-content:space-between;gap:24px;align-items:center;padding:28px;border-radius:20px;background:#EEEAFB;border:1px solid #E6E0F5;margin:22px 0;box-shadow:0 5px 18px rgba(52,45,100,.045)}
.cr-eyebrow{font-size:11px;font-weight:800;letter-spacing:1.2px;color:#7468BB}
.cr-hero h2{margin:8px 0 10px;font-size:22px;color:#342D64}
.cr-hero p{margin:0;color:#777184;max-width:650px;line-height:1.6;font-size:13px}
.cr-hero-icon{width:74px;height:74px;border-radius:20px;background:#fff;color:#8069bd;display:grid;place-items:center;font-size:32px;flex-shrink:0}
.cr-panel{background:#fff;border:1px solid #F0EDF6;border-radius:20px;padding:23px;margin:20px 0;box-shadow:0 5px 20px rgba(52,45,100,.045)}
.cr-panel-head{display:flex;justify-content:space-between;align-items:center;gap:15px;flex-wrap:wrap;margin-bottom:16px}
.cr-panel h3{margin:0;color:#342D64;font-size:17px}
.cr-muted{color:#898397;font-size:12px}
.cr-stats{display:grid;grid-template-columns:repeat(3,minmax(0,1fr));gap:14px;margin:20px 0}
.cr-stat{border:1px solid #F0EDF6;border-radius:19px;padding:18px;background:#fff;box-shadow:0 5px 18px rgba(52,45,100,.045)}
.cr-stat span{display:block;color:#817b90;font-size:12px}
.cr-stat strong{display:block;font-size:27px;color:#342D64;margin-top:7px}
.cr-stat i{float:right;color:#8176C9;font-size:20px}
.cr-scan-box{display:flex;align-items:center;justify-content:space-between;gap:20px;flex-wrap:wrap}
.cr-scan-copy{max-width:650px;flex:1 1 300px}
.cr-scan-copy p{color:#777184;line-height:1.55;margin:7px 0 0;font-size:13px}
.cr-select{min-width:230px;padding:11px 13px;border:1px solid #E5E1ED;border-radius:9px;background:#fff;color:#4B4564;font:inherit}
.cr-primary{display:inline-flex;align-items:center;justify-content:center;gap:9px;padding:12px 17px;border:0;border-radius:9px;background:#7768C8;color:#fff;text-decoration:none;font-weight:700;cursor:pointer;font:inherit}
.cr-primary:hover{background:#6658B5}
.cr-note{margin-top:14px;padding:11px 13px;border-radius:11px;background:#F7F5FC;color:#766D96;font-size:12px;line-height:1.5}
.cr-chips{display:flex;gap:8px;flex-wrap:wrap}
.cr-chip{font-size:11px;font-weight:700;padding:6px 10px;border-radius:30px;background:#F2EFFA;color:#665B99}
.cr-table-wrap{overflow-x:auto;margin-top:14px}
.cr-table{width:100%;border-collapse:collapse;min-width:680px}
.cr-table th{text-align:left;background:#F7F6FA;color:#77708B;font-size:10px;text-transform:uppercase;letter-spacing:.5px;padding:12px;border-bottom:1px solid #F0EDF5}
.cr-table td{padding:14px 12px;border-bottom:1px solid #F0EDF5;color:#69627F;font-size:13px;vertical-align:middle}
.cr-pill{display:inline-block;padding:5px 9px;border-radius:20px;font-size:11px;font-weight:700;background:#F1EFF6;color:#766B88}
.cr-active{background:#E9F7EF;color:#27824E}
.cr-inactive{background:#F5F1E9;color:#95723B}
.cr-empty{text-align:center;padding:30px;color:#898397}
.cr-filter{display:flex;gap:8px;flex-wrap:wrap;margin-top:14px}
.cr-filter button{border:1px solid #E6E1ED;border-radius:20px;background:#fff;padding:7px 12px;color:#777184;cursor:pointer;font:inherit;font-size:12px}
.cr-filter button.active{background:#EEEAFB;border-color:#DDD6F2;color:#6659A8}
@media(max-width:700px){.cr-stats{grid-template-columns:1fr}.cr-hero{padding:20px}.cr-hero-icon{display:none}.cr-panel{padding:17px}.cr-scan-box{align-items:stretch}.cr-select{width:100%;min-width:0}.cr-primary{width:100%}}

</style>
</head>
<body class="dashboard-body admin-body">
<div class="student-dashboard admin-dashboard-layout" id="adminDashboardLayout">
<aside class="student-sidebar admin-sidebar" id="adminSidebar" aria-label="Admin navigation">
<div>
<div class="dashboard-brand"><div class="dashboard-logo dashboard-logo-image"><img src="<%=esc(ctx)%>/image/logo.png" alt="Career Path" class="dashboard-logo-img"></div><div><h2>Career Path</h2></div></div>
<p class="sidebar-label">ADMIN PANEL</p>
<nav class="dashboard-menu">
<a href="<%=esc(ctx)%>/admin/dashboard" class="dashboard-menu-item"><i class="bi bi-grid"></i><span>Dashboard</span></a>
<a href="<%=esc(ctx)%>/admin/assessment-questions" class="dashboard-menu-item"><i class="bi bi-clipboard-check"></i><span>Assessment Questions</span></a>

<button type="button"
        class="dashboard-menu-item active"
        id="careerRequirementsToggle"
        aria-expanded="true"
        aria-controls="careerRequirementsSubmenu"
        style="width:100%;border:0;background:transparent;text-align:left;cursor:pointer;">
    <i class="bi bi-briefcase"></i>
    <span>Career Requirements</span>
    <i class="bi bi-chevron-down" id="careerRequirementsArrow" style="margin-left:auto;"></i>
</button>

<div id="careerRequirementsSubmenu">
    <a href="<%=esc(ctx)%>/admin/career-requirements"
       class="dashboard-menu-item active"
       aria-current="page"
       style="padding-left:42px;">
        <i class="bi bi-list-check"></i><span>Manage Requirements</span>
    </a>
    <a href="<%=esc(ctx)%>/admin/career-discovery"
       class="dashboard-menu-item"
       style="padding-left:42px;">
        <i class="bi bi-search"></i><span>Career Discovery</span>
    </a>
</div>

<a href="<%=esc(ctx)%>/admin/career-reports" class="dashboard-menu-item"><i class="bi bi-file-earmark-pdf"></i><span>Career Reports</span></a>
</nav></div>
<div class="sidebar-footer"><a href="<%=esc(ctx)%>/logout" class="dashboard-menu-item"><i class="bi bi-box-arrow-right"></i><span>Logout</span></a></div>
</aside>
<main class="student-main admin-main">
<header class="dashboard-header admin-header">
<div class="dashboard-header-left"><button type="button" class="sidebar-toggle" id="sidebarToggle" aria-label="Toggle sidebar" aria-expanded="true"><i class="bi bi-list"></i></button><div><h1>Career Requirement Discovery</h1><p>Discover and review career requirements collected from job postings.</p></div></div>
<div class="dashboard-user admin-account"><div class="dashboard-avatar"><i class="bi bi-person-gear"></i></div><div><strong><%=esc(adminName)%></strong><span>Administrator</span></div></div>
</header>
<div class="cr-page">
    <%
String scanMessage =
    (String) session.getAttribute("careerScanMessage");

String scanMessageType =
    (String) session.getAttribute("careerScanMessageType");

session.removeAttribute("careerScanMessage");
session.removeAttribute("careerScanMessageType");
%>

<% if (scanMessage != null) { %>
    <div class="cr-note">
        <strong><%=esc(scanMessageType)%>:</strong>
        <%=esc(scanMessage)%>
    </div>
<% } %>

<section class="cr-hero"><div><span class="cr-eyebrow">CAREER REQUIREMENT MANAGEMENT</span><h2>Keep career requirements up to date</h2><p>Collect job-posting information, identify frequently requested skills and tools, then review extracted requirements before adding them to the recommendation criteria.</p></div><div class="cr-hero-icon"><i class="bi bi-globe2"></i></div></section>
<section class="cr-panel">
<div class="cr-scan-box"><div class="cr-scan-copy"><h3><i class="bi bi-search"></i> Career Requirement Discovery</h3><p>Select a career and start a scan to extract potential requirements from the available job-posting dataset. Review the extracted results before approval.</p></div>
<form method="get" action="<%=esc(ctx)%>/admin/career-requirements">
<select class="cr-select" name="careerId" aria-label="Select career" onchange="this.form.submit()">
<% for (Career c : careers) { %><option value="<%=c.getCareerId()%>" <%=c.getCareerId()==selectedCareerId?"selected":""%>><%=esc(c.getCareerName())%></option><% } %>
</select>
</form>
<form method="post"
      action="<%=esc(ctx)%>/admin/start-career-scan">

    <input type="hidden"
           name="careerId"
           value="<%=selectedCareerId%>">

    <input type="hidden"
           name="csrfToken"
           value="<%=esc(careerRequirementCsrfToken)%>">

    <button type="submit"
            class="cr-primary"
            onclick="return confirm('Start a career scan for <%=esc(selectedCareerName)%>?');">

        <i class="bi bi-search"></i>
        Start Career Scan
    </button>

</form>
</div>
<div class="cr-note"><i class="bi bi-info-circle"></i> The current prototype uses sample job postings. It does not yet collect live vacancies from external job websites.</div>
</section>
<section class="cr-stats" aria-label="Requirement summary">
<div class="cr-stat"><i class="bi bi-list-check"></i><span>Total requirements · <%=esc(selectedCareerName)%></span><strong><%=requirements.size()%></strong></div>
<div class="cr-stat"><i class="bi bi-check-circle"></i><span>Active requirements</span><strong><%=active%></strong></div>
<div class="cr-stat"><i class="bi bi-gear"></i><span>Active evaluation rules</span><strong><%=rulesReady%></strong></div>
</section>
<section class="cr-panel">
<div class="cr-panel-head"><div><h3>Recorded Career Requirements</h3><span class="cr-muted">Approved criteria currently stored for <%=esc(selectedCareerName)%>.</span></div>
<div class="cr-chips"><span class="cr-chip">Academic <%=academic%></span><span class="cr-chip">Personal <%=personal%></span><span class="cr-chip">Technical <%=technical%></span><span class="cr-chip">Tools <%=tools%></span></div></div>
<div class="cr-filter" aria-label="Filter requirements">
<button type="button" class="active" data-filter="ALL">All (<%=requirements.size()%>)</button>
<button type="button" data-filter="ACADEMIC">Academic</button><button type="button" data-filter="PERSONAL_SKILL">Personal skills</button><button type="button" data-filter="TECHNICAL_SKILL">Technical skills</button><button type="button" data-filter="TOOL">Tools</button>
</div>
<div class="cr-table-wrap"><table class="cr-table"><thead><tr><th>Requirement</th><th>Category</th><th>Evaluation rule</th><th>Expected value / range</th><th>Status</th></tr></thead><tbody id="requirementRows">
<% if (requirements.isEmpty()) { %><tr><td colspan="5" class="cr-empty">No requirements have been recorded for this career yet. Review a career scan to identify new requirements.</td></tr>
<% } else { for (CareerRequirement r : requirements) { CareerRequirementRule rule = rules.get(r.getRequirementId()); String type = r.getRequirementType(); String expected = rule == null ? "Not configured" : (rule.getExpectedValue() != null && !rule.getExpectedValue().isBlank() ? rule.getExpectedValue() : (rule.getMinValue()!=null || rule.getMaxValue()!=null ? (rule.getMinValue()==null?"—":rule.getMinValue().toPlainString()) + " – " + (rule.getMaxValue()==null?"—":rule.getMaxValue().toPlainString()) : "—")); %>
<tr data-type="<%=esc(type)%>"><td><strong><%=esc(r.getRequirementName())%></strong><% if (r.getDescription()!=null && !r.getDescription().isBlank()) { %><div class="cr-muted"><%=esc(r.getDescription())%></div><% } %></td><td><%=esc(category(type))%></td><td><%=rule==null?"Not configured":esc(rule.getEvaluateType())+" · "+esc(rule.getMatchMethod())%></td><td><%=esc(expected)%></td><td><span class="cr-pill <%=r.isActive()?"cr-active":"cr-inactive"%>"><%=r.isActive()?"Active":"Inactive"%></span><% if (rule!=null && !rule.isActive()) { %> <span class="cr-pill cr-inactive">Rule inactive</span><% } %></td></tr>
<% } } %>
</tbody></table></div>
</section>
</div>
</main></div>
<script>
(function(){
 const toggle=document.getElementById('sidebarToggle');
 if(toggle){toggle.addEventListener('click',function(){document.getElementById('adminDashboardLayout').classList.toggle('sidebar-collapsed');toggle.setAttribute('aria-expanded',String(!document.getElementById('adminDashboardLayout').classList.contains('sidebar-collapsed')));});}
 const careerToggle=document.getElementById('careerRequirementsToggle');
 const careerSubmenu=document.getElementById('careerRequirementsSubmenu');
 const careerArrow=document.getElementById('careerRequirementsArrow');

 if(careerToggle && careerSubmenu){
   careerToggle.addEventListener('click',function(){
     const isOpen=careerSubmenu.style.display!=='none';
     careerSubmenu.style.display=isOpen?'none':'block';
     careerToggle.setAttribute('aria-expanded',String(!isOpen));
     if(careerArrow){
       careerArrow.classList.toggle('bi-chevron-down',isOpen);
       careerArrow.classList.toggle('bi-chevron-up',!isOpen);
     }
   });
 }

 const buttons=document.querySelectorAll('[data-filter]');
 const rows=document.querySelectorAll('#requirementRows tr[data-type]');
 buttons.forEach(button=>button.addEventListener('click',function(){
   buttons.forEach(b=>b.classList.remove('active'));button.classList.add('active');
   const filter=button.dataset.filter;
   rows.forEach(row=>row.style.display=(filter==='ALL'||row.dataset.type===filter)?'':'none');
 }));
})();
</script>
</body></html>
