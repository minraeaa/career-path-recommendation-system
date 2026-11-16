<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<%
    if (session.getAttribute("studentId") == null) {

        response.sendRedirect(
            request.getContextPath()
            + "/login.jsp"
        );

        return;
    }
%>

<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Upload Academic Documents</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/style.css">

    <link rel="stylesheet"
          href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
</head>

<body class="dashboard-body">

<div class="student-dashboard">

    <% request.setAttribute("activeStudentNav", "profile"); %>
    <%@ include file="/student/studentSidebar.jspf" %>

    <!-- MAIN CONTENT -->
    <main class="student-main">

        <header class="dashboard-header">

            <div class="dashboard-header-left">

                <button
                    type="button"
                    class="sidebar-toggle"
                    id="sidebarToggle">

                    <i class="bi bi-list"></i>

                </button>

                <div>
                    <h1>Upload Academic Documents</h1>

                    <p>
                        Upload your latest academic transcript
                        and resume to update your profile.
                    </p>
                </div>

            </div>

            <div class="dashboard-user">

                <div class="dashboard-avatar">
                    <i class="bi bi-person-fill"></i>
                </div>

                <div>
                    <strong>${sessionScope.studentName}</strong>
                    <span>Student</span>
                </div>

            </div>

        </header>

        <%
    String uploadStatus =
            request.getParameter("upload");

    if ("success".equals(uploadStatus)) {
%>

<div class="upload-success-message">

    <i class="bi bi-check-circle-fill"></i>

    Academic transcript uploaded successfully.

</div>

<%
    }
%>

        <%
    String uploadError =
            request.getParameter("error");

    if ("nofile".equals(uploadError)) {
%>

    <div class="error-message">
        Please select a transcript before uploading.
    </div>

<%
    } else if ("type".equals(uploadError)) {
%>

    <div class="error-message">
        Only PDF files are allowed.
    </div>

<%
    } else if ("database".equals(uploadError)) {
%>

    <div class="error-message">
        The document could not be saved.
        Please try again.
    </div>

<%
    }
%>


        <!-- INFO CARD -->
        <section class="upload-info-card">

            <div class="upload-info-icon">
                <i class="bi bi-info-circle"></i>
            </div>

            <div>
                <h3>Before uploading</h3>

                <p>
                    Make sure your documents are clear,
                    complete and saved in PDF format.
                </p>
            </div>

        </section>


        <!-- UPLOAD GRID -->
        <section class="academic-upload-grid">

            <!-- TRANSCRIPT -->
            <div class="upload-document-card">

                <div class="upload-document-header">

                    <div class="upload-document-icon transcript-icon">

                       <i class="bi bi-file-earmark-pdf"></i>

                    </div>

                    <div>
                        <h2>Academic Transcript</h2>

                        <p>
                            Used to extract courses, grades and CGPA.
                        </p>
                    </div>

                </div>


               <form
    action="${pageContext.request.contextPath}/student/uploadAcademic"
    method="post"
    enctype="multipart/form-data">

    <label
        class="upload-drop-zone"
        for="transcript">

        <i class="bi bi-cloud-arrow-up"></i>

        <h3>Choose Academic Transcript</h3>

        <p>
            Click to select a PDF file
        </p>

        <span>
            Maximum file size: 5 MB
        </span>

    </label>

    <input
        type="file"
        id="transcript"
        name="transcript"
        class="hidden-file-input"
        accept=".pdf,application/pdf"
        required>

    <div
        class="selected-file"
        id="transcriptName">

        No file selected

    </div>

    <button
    type="submit"
    class="upload-primary-btn">

    <% if (request.getAttribute(
            "transcriptDocument") != null) { %>

        <i class="bi bi-arrow-repeat"></i>
        Update Transcript

    <% } else { %>

        <i class="bi bi-upload"></i>
        Upload Transcript

    <% } %>

</button>

</form>

            </div>


            <!-- RESUME -->
            <div class="upload-document-card">

                <div class="upload-document-header">

                    <div class="upload-document-icon resume-upload-icon">

                        <i class="bi bi-file-earmark-person"></i>

                    </div>

                    <div>
                        <h2>Resume</h2>

                        <p>
                            Used to identify projects,
                            experience and technical skills.
                        </p>
                    </div>

                </div>


                <form
    id="resumeForm"
    action="${pageContext.request.contextPath}/student/uploadResume"
    method="post"
    enctype="multipart/form-data">

    <label
        class="upload-drop-zone"
        for="resume">

        <i class="bi bi-cloud-arrow-up"></i>

        <h3>Choose Resume</h3>

        <p>
            Click to select a PDF file
        </p>

        <span>
            Maximum file size: 5 MB
        </span>

    </label>

    <input
        type="file"
        id="resume"
        name="resume"
        class="hidden-file-input"
        accept=".pdf,application/pdf">

    <div
        class="selected-file"
        id="resumeName">

        No file selected

    </div>

    <button
        type="submit"
        class="upload-primary-btn">

        <% if (request.getAttribute(
                "resumeDocument") != null) { %>

            <i class="bi bi-arrow-repeat"></i>
            Update Resume

        <% } else { %>

            <i class="bi bi-upload"></i>
            Upload Resume

        <% } %>

    </button>

</form>

            </div>

        </section>

        <section class="dashboard-panel upload-current-documents">

            <div class="dashboard-panel-header">

                <div>
                    <h2>Current Documents</h2>

                    <p>
                        Documents currently connected to your profile.
                    </p>
                </div>

            </div>


            <div class="current-document-list">

                <div class="current-document-item">

    <div class="current-document-left">

        <div class="document-icon">

            <i class="bi bi-file-earmark-pdf"></i>

        </div>

        <div>

            <strong>
                Academic Transcript
            </strong>


            <% if (request.getAttribute(
                    "transcriptDocument") != null) { %>

                <span>
                    ${transcriptDocument.documentName}
                </span>

            <% } else { %>

                <span>
                    No transcript uploaded yet
                </span>

            <% } %>

        </div>

    </div>


    <% if (request.getAttribute(
            "transcriptDocument") != null) { %>

        <span class="document-status uploaded">
            Uploaded
        </span>

    <% } else { %>

        <span class="document-status not-uploaded">
            Not Uploaded
        </span>

    <% } %>

</div> 
            </div>

        </section>

    </main>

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


    const transcript =
    document.getElementById("transcript");

const transcriptName =
    document.getElementById("transcriptName");

transcript.addEventListener(
    "change",
    function () {

        if (this.files.length === 0) {

            transcriptName.textContent =
                "No file selected";

            return;
        }

        const file =
            this.files[0];

        const maxSize =
            5 * 1024 * 1024;

        if (file.size > maxSize) {

            alert(
                "The file must be 5 MB or smaller."
            );

            this.value = "";

            transcriptName.textContent =
                "No file selected";

            return;
        }

        if (!file.name
                .toLowerCase()
                .endsWith(".pdf")) {

            alert(
                "Only PDF files are allowed."
            );

            this.value = "";

            transcriptName.textContent =
                "No file selected";

            return; 
        }

        transcriptName.textContent =
            file.name;
    }
);


    const resume =
        document.getElementById("resume");

    const resumeName =
        document.getElementById("resumeName");

    resume.addEventListener(
        "change",
        function () {

            if (this.files.length > 0) {

                resumeName.textContent =
                    this.files[0].name;

            }

        }
    );

    const transcriptForm =
    document.getElementById("transcriptForm");

transcriptForm.addEventListener(
    "submit",
    function () {

        console.log(
            "Transcript form submitted"
        );
    }
);

</script>

</body>

</html>