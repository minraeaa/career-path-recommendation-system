<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List,java.util.Map" %>
<%@ page import="com.careerpath.model.SkillResult" %>

<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>My Profile</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/style.css?v=20261111-2">

    <link rel="stylesheet"
      href="${pageContext.request.contextPath}/profileCareerDetails.css?v=20261111-2">

    <link rel="stylesheet"
          href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
</head>

<body class="dashboard-body">

<div class="student-dashboard">

    <% request.setAttribute("activeStudentNav", "profile"); %>
    <%@ include file="/student/studentSidebar.jspf" %>


    <!-- MAIN CONTENT -->
    <main class="student-main">

        <!-- HEADER -->
        <header class="dashboard-header">

            <div class="dashboard-header-left">

                <button
                    type="button"
                    class="sidebar-toggle"
                    id="sidebarToggle">

                    <i class="bi bi-list"></i>

                </button>

                <div>
                    <h1>My Profile</h1>

                    <p>
                        View and manage your personal,
                        academic and career information.
                    </p>
                </div>

            </div>

            <div class="dashboard-user">

                <div class="dashboard-avatar">
                    <i class="bi bi-person-fill"></i>
                </div>

                <div>
                    <strong>${student.fullName}</strong>
                    <span>Student</span>
                </div>

            </div>

        </header>


        <!-- PROFILE SUMMARY -->
        <section class="profile-summary-card">

            <div class="profile-summary-left">

                <div class="profile-large-avatar">

                    <i class="bi bi-person-fill"></i>

                </div>

                <div>

                    <h2>${student.fullName}</h2>

<p>
    ${student.programme}
    ·
    Semester ${activeStudent.semester}
</p>

                    <span class="profile-status">
                        ${profileComplete ? 'Profile Complete' : 'Profile Incomplete'}
                    </span>

                </div>

            </div>

            <button class="profile-edit-btn" onclick="openEditProfileModal()">

                <i class="bi bi-pencil"></i>

                Edit Profile

            </button>

        </section>


        <!-- PROFILE GRID -->
        <section class="profile-grid">

            <!-- PERSONAL INFORMATION -->
            <div class="dashboard-panel">

                <div class="dashboard-panel-header">

                    <div>
                        <h2>Personal Information</h2>

                        <p>
                            Basic account information.
                        </p>
                    </div>

                </div>


                <div class="profile-info-list">

                    <div class="profile-info-item">

                        <span>Full Name</span>

                        <strong>
    ${student.fullName}
</strong>

                    </div>


                    <div class="profile-info-item">

                        <span>Matric Number</span>

                        <strong>
                            ${student.matricNo}
                        </strong>

                    </div>


                    <div class="profile-info-item">

                        <span>Email Address</span>

                        <strong>
                            ${student.email}
                        </strong>

                    </div>


                    <div class="profile-info-item">

                        <span>Programme</span>

                        <strong>
                            ${student.programme}
                        </strong>

                    </div>


                    <div class="profile-info-item">

                        <span>Current Semester</span>

                        <strong>
                            Semester ${activeStudent.semester}
                        </strong>

                    </div>

                </div>

            </div>


            <!-- ACADEMIC SUMMARY -->
            <div class="dashboard-panel">

                <div class="dashboard-panel-header">

                    <div>
                        <h2>Academic Overview</h2>

                        <p>
                            Academic information extracted
                            from your transcript.
                        </p>
                    </div>

                </div>


                <div class="profile-academic-summary">

                    <div class="academic-summary-box">

    <span>Current CGPA</span>

    <h2>
        ${empty student.cgpa ? 'Not Available' : student.cgpa}
    </h2>

    <p>
        ${empty student.cgpa
            ? 'Please upload transcript first'
            : 'out of 4.00'}
    </p>

</div>

<div class="academic-summary-box">

    <span>Completed Courses</span>

    <h2>${completedCourses}</h2>

    <p>
        ${completedCourses > 0
            ? 'Courses recorded in your transcript'
            : 'No completed courses recorded yet'}
    </p>

</div>

                </div>

            </div>

        </section>


        <!-- ACADEMIC DETAILS -->
        <section class="dashboard-panel profile-section">

            <div class="dashboard-panel-header">

                <div>

                    <h2>Academic Details</h2>

                    <p>
                        Review the courses and grades extracted
                        from your academic transcript.
                    </p>

                </div>

                <div class="profile-header-actions">
                </div>

            </div>

<%
    java.util.List<com.careerpath.model.AcademicResult> academicResults =
            (java.util.List<com.careerpath.model.AcademicResult>)
                    request.getAttribute("academicResults");

    java.util.LinkedHashSet<Integer> semesters =
            new java.util.LinkedHashSet<>();

    if (academicResults != null) {
        for (com.careerpath.model.AcademicResult result : academicResults) {
            semesters.add(result.getSemester());
        }
    }
%>

<div class="semester-tabs">

    <%
        boolean firstTab = true;

        for (Integer semester : semesters) {
    %>

        <button
            type="button"
            class="semester-tab <%= firstTab ? "active" : "" %>"
            data-semester="<%= semester %>">

            Semester <%= semester %>

        </button>

    <%
            firstTab = false;
        }
    %>

</div>


<%
    boolean firstPanel = true;

    for (Integer semester : semesters) {
%>

<div
    class="semester-panel <%= firstPanel ? "active" : "" %>"
    id="semester-<%= semester %>">

    <table class="academic-table">

        <thead>
            <tr>
                <th>Course Code</th>
                <th>Course Name</th>
                <th>Grade</th>
            </tr>
        </thead>

        <tbody>

        <%
            for (com.careerpath.model.AcademicResult result
                    : academicResults) {

                if (result.getSemester() == semester) {
        %>

            <tr class="course-row">

                <td>
                    <strong>
                        <%= result.getCourseCode() %>
                    </strong>
                </td>

                <td>
                    <%= result.getCourseName() %>
                </td>

                <td>
                    <span class="grade-badge">
                        <%= result.getGrade() %>
                    </span>
                </td>

            </tr>

        <%
                }
            }
        %>

        </tbody>

    </table>

</div>

<%
        firstPanel = false;
    }
%>


<%
    if (academicResults == null
            || academicResults.isEmpty()) {
%>

<div class="academic-empty-state">

    <i class="bi bi-file-earmark-text"></i>

    <p>
        No academic details available yet.
    </p>

</div>

<%
    }
%>

        </section>

        <!-- CAREER DETAILS -->
<%@ include file="/student/profileCareerDetails.jspf" %>


        <!-- DOCUMENTS + SKILLS -->
        <section class="profile-grid">

            <!-- DOCUMENTS -->
            <div class="dashboard-panel">

                <div class="dashboard-panel-header">

                    <div>

                        <h2>Uploaded Documents</h2>

                        <p>
                            Documents used to build your profile.
                        </p>

                    </div>

                </div>


                <div class="document-list">

    <!-- ACADEMIC TRANSCRIPT -->
    <% if (request.getAttribute("transcriptDocument") != null) { %>

        <div class="document-item">

            <div class="document-icon">
                <i class="bi bi-file-earmark-pdf"></i>
            </div>

            <div class="document-info">

                <strong>
                    Academic Transcript
                </strong>

                <span>
                    ${transcriptDocument.documentName}
                </span>

                <small class="document-upload-date">
                    Uploaded on ${transcriptDocument.uploadDate}
                </small>

            </div>


            <a
    href="${pageContext.request.contextPath}/student/viewDocument?id=${transcriptDocument.documentId}"
    class="document-action"
    target="_blank"
    title="View Transcript">

    <i class="bi bi-eye"></i>

</a>

        </div>

    <% } else { %>

        <div class="document-item">

            <div class="document-icon">
                <i class="bi bi-file-earmark-pdf"></i>
            </div>

            <div class="document-info">

                <strong>
                    Academic Transcript
                </strong>

                <span>
                    No transcript uploaded yet
                </span>

            </div>

            <span class="profile-document-status missing">
                Not Uploaded
            </span>

        </div>

    <% } %>
</div>

                <a href="${pageContext.request.contextPath}/student/uploadAcademic"
   class="profile-upload-btn">

    <i class="bi bi-cloud-arrow-up"></i>

    Upload New Document

</a>

            </div>


            <!-- SKILLS SUMMARY -->
            <div class="dashboard-panel">

                <div class="dashboard-panel-header">

                    <div>

                        <h2>Skills Assessment</h2>

                        <p>
                            Latest personal competency results.
                        </p>

                    </div>

                    <a href="#">
                        View Assessment →
                    </a>

                </div>

                <%
                    List<SkillResult> profileSkillResults =
                            (List<SkillResult>) request.getAttribute("skillResults");
                %>

                <div class="profile-skills-list">

                    <% if (profileSkillResults == null || profileSkillResults.isEmpty()) { %>

                        <div class="career-view-empty">
                            No completed skills assessment available yet.
                            Please complete your LSAS assessment.
                        </div>

                    <% } else { %>

                        <% for (SkillResult skill : profileSkillResults) {

                            double percentage = skill.getPercentageScore();

                            // Keep the progress bar within 0–100%.
                            percentage = Math.max(0, Math.min(100, percentage));

                        %>

                            <div class="profile-skill-item">

                                <div>

                                    <span>
                                        <%= skill.getSkillName() %>
                                    </span>

                                    <strong>
                                        <%= Math.round(percentage) %>%
                                    </strong>

                                </div>

                                <div class="profile-skill-progress">

                                   <div class="profile-skill-progress-fill"
                                        data-percentage="<%= percentage %>">
                                </div>

                                </div>

                            </div>

                        <% } %>

                    <% } %>

                </div>

            </div>

        </section>


        <!-- TARGET CAREER -->
        <section class="dashboard-panel profile-section">

            <div class="dashboard-panel-header">

                <div>

                    <h2>Target Career</h2>

                    <p>
                        Career currently selected for your
                        improvement analysis and roadmap.
                    </p>

                </div>

                <a href="#">
                    Change Target →
                </a>

            </div>


            <div class="target-career-card">

                <div class="target-career-icon">

                    <i class="bi bi-code-slash"></i>

                </div>

                <div class="target-career-info">

                    <span>
                        Selected Career
                    </span>

                    <h3>
                        Software Developer
                    </h3>

                    <p>
                        Current suitability:
                        <strong>92%</strong>
                    </p>

                </div>

                <a href="#"
                   class="target-career-action">

                    View Career Details →

                </a>

            </div>

        </section>

    </main>

</div>

<!-- EDIT PROFILE MODAL -->

<div class="profile-modal-overlay"
     id="editProfileModal">

    <div class="profile-modal">

        <div class="profile-modal-header">

            <div>
                <h2>Edit Profile</h2>

                <p>
                    Update your personal information.
                </p>
            </div>

            <button
                type="button"
                class="profile-modal-close"
                onclick="closeEditProfileModal()">

                <i class="bi bi-x-lg"></i>

            </button>

        </div>


        <form
            action="${pageContext.request.contextPath}/student/updateProfile"
            method="post">


            <!-- FULL NAME -->

            <div class="profile-form-group">

                <label for="fullName">
                    Full Name
                </label>

                <input
                    type="text"
                    id="fullName"
                    name="fullName"
                    value="${student.fullName}"
                    required>

            </div>


            <!-- MATRIC NUMBER -->

            <div class="profile-form-group">

                <label>
                    Matric Number
                </label>

                <input
                    type="text"
                    value="${student.matricNo}"
                    readonly>

                <small>
                    Matric number cannot be changed.
                </small>

            </div>


            <!-- EMAIL -->

            <div class="profile-form-group">

                <label for="email">
                    Email Address
                </label>

                <input
                    type="email"
                    id="email"
                    name="email"
                    value="${student.email}"
                    required>

            </div>


            <!-- PROGRAMME -->

            <div class="profile-form-group">

                <label>
                    Programme
                </label>

                <input
                    type="text"
                    value="${student.programme}"
                    readonly>

                <small>
                    Programme cannot be changed.
                </small>

            </div>


            <!-- SEMESTER -->

            <div class="profile-form-group">

                <label for="semester">
                    Current Semester
                </label>

                <select
                    id="semester"
                    name="semester"
                    required>

                    <option value="1"
                        ${activeStudent.semester == 1 ? 'selected' : ''}>
                        Semester 1
                    </option>

                    <option value="2"
                        ${activeStudent.semester == 2 ? 'selected' : ''}>
                        Semester 2
                    </option>

                    <option value="3"
                        ${activeStudent.semester == 3 ? 'selected' : ''}>
                        Semester 3
                    </option>

                    <option value="4"
                        ${activeStudent.semester == 4 ? 'selected' : ''}>
                        Semester 4
                    </option>

                    <option value="5"
                        ${activeStudent.semester == 5 ? 'selected' : ''}>
                        Semester 5
                    </option>

                    <option value="6"
                        ${activeStudent.semester == 6 ? 'selected' : ''}>
                        Semester 6
                    </option>

                    <option value="7"
                        ${activeStudent.semester == 7 ? 'selected' : ''}>
                        Semester 7
                    </option>

                    <option value="8"
                        ${activeStudent.semester == 8 ? 'selected' : ''}>
                        Semester 8
                    </option>

                </select>

            </div>


            <div class="profile-modal-actions">

                <button
                    type="button"
                    class="profile-cancel-btn"
                    onclick="closeEditProfileModal()">

                    Cancel

                </button>

                <button
                    type="submit"
                    class="profile-save-btn">

                    <i class="bi bi-check-lg"></i>

                    Save

                </button>

            </div>

        </form>

    </div>

</div>

<script>

    const sidebarToggle =
        document.getElementById("sidebarToggle");

    const dashboard =
        document.querySelector(".student-dashboard");

    sidebarToggle.addEventListener(
        "click",
        function () {

            dashboard.classList.toggle(
                "sidebar-collapsed"
            );

        }
    );

    function openEditProfileModal() {

    document
        .getElementById("editProfileModal")
        .classList.add("show");
}


function closeEditProfileModal() {

    document
        .getElementById("editProfileModal")
        .classList.remove("show");
}

const editProfileModal =
    document.getElementById("editProfileModal");

editProfileModal.addEventListener(
    "click",
    function (event) {

        if (event.target === editProfileModal) {
            closeEditProfileModal();
        }
    }
);

</script>

<script>
document.addEventListener("DOMContentLoaded", function () {

    const semesterTabs =
            document.querySelectorAll(".semester-tab");

    const semesterPanels =
            document.querySelectorAll(".semester-panel");

    semesterTabs.forEach(tab => {

        tab.addEventListener("click", function () {

            const selectedSemester =
                    this.getAttribute("data-semester");

            // Remove active from all tabs
            semesterTabs.forEach(t => {
                t.classList.remove("active");
            });

            // Completely hide ALL semester panels
            semesterPanels.forEach(panel => {
                panel.classList.remove("active");
                panel.style.display = "none";
            });

            // Activate clicked tab
            this.classList.add("active");

            // Show ONLY selected semester
            const selectedPanel =
                    document.getElementById(
                            "semester-" + selectedSemester
                    );

            if (selectedPanel) {
                selectedPanel.classList.add("active");
                selectedPanel.style.display = "block";
            }
        });
    });

    // Initial display:
    // hide everything except first semester
    semesterPanels.forEach((panel, index) => {

        if (index === 0) {
            panel.style.display = "block";
        } else {
            panel.style.display = "none";
        }
    });

});
</script>

<script>
document.addEventListener("DOMContentLoaded", function () {

    document.querySelectorAll(".profile-skill-progress-fill")
        .forEach(function (bar) {

            let percentage = parseFloat(
                bar.getAttribute("data-percentage")
            ) || 0;

            percentage = Math.max(0, Math.min(100, percentage));

            bar.style.width = percentage + "%";
        });

});
</script>

</body>

</html>