<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="java.util.ArrayList" %>
<%@ page import="java.util.LinkedHashMap" %>

<%@ page import="com.careerpath.model.AssessmentQuestion" %>

<%
    List<AssessmentQuestion> questions =
            (List<AssessmentQuestion>)
                    request.getAttribute("questions");

    Map<Integer, Integer> savedResponses =
            (Map<Integer, Integer>)
                    request.getAttribute("savedResponses");

    Integer assessmentId =
            (Integer)
                    request.getAttribute("assessmentId");

    Integer latestAssessmentId =
            (Integer)
                    request.getAttribute("latestAssessmentId");

    Boolean hasCompletedAssessment =
            (Boolean)
                    request.getAttribute("hasCompletedAssessment");

    /*
     * Category name -> questions
     */
    LinkedHashMap<String, List<AssessmentQuestion>>
            categoryQuestions =
            new LinkedHashMap<>();

    /*
     * Category name -> display/style number
     *
     * We keep numeric IDs only for your existing
     * skill-color-1, skill-color-2, etc. CSS classes.
     */
    LinkedHashMap<String, Integer>
            categoryIds =
            new LinkedHashMap<>();

    if (questions != null) {

        int categoryNumber = 1;

        for (AssessmentQuestion question : questions) {

            String category =
                    question.getSkillCategory();

            if (category == null
                    || category.trim().isEmpty()) {

                category = "Other";
            }

            if (!categoryQuestions.containsKey(category)) {

                categoryQuestions.put(
                        category,
                        new ArrayList<>()
                );

                categoryIds.put(
                        category,
                        categoryNumber++
                );
            }

            categoryQuestions
                    .get(category)
                    .add(question);
        }
    }

    int totalQuestions =
            questions == null
                    ? 0
                    : questions.size();

    int totalCategories =
            categoryQuestions.size();

    int savedCount =
            savedResponses == null
                    ? 0
                    : savedResponses.size();

    boolean hasCompleted =
            Boolean.TRUE.equals(
                    hasCompletedAssessment
            );

    boolean hasActiveAssessment =
            assessmentId != null;
%>

<!DOCTYPE html>

<html lang="en">

<head>
    <meta charset="UTF-8">

    <meta
        name="viewport"
        content="width=device-width, initial-scale=1.0">

    <title>Skills Assessment</title>
    <link rel="icon" type="image/png" href="${pageContext.request.contextPath}/image/logo.png">

    <!-- Poppins -->
    <link
        href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;600;700&display=swap"
        rel="stylesheet">

    <!-- Bootstrap Icons -->
    <link
        rel="stylesheet"
        href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">

    <link
        rel="stylesheet"
        href="${pageContext.request.contextPath}/style.css">

    <!-- Existing Assessment CSS -->
    <link
        rel="stylesheet"
        href="${pageContext.request.contextPath}/assessment.css">

    <!-- Small additions only for auto-save feedback -->
    <style>
        .assessment-autosave-note {
            display: inline-flex;
            align-items: center;
            gap: 7px;
            margin-top: 12px;
            font-size: 0.86rem;
            color: #7a7a7a;
        }

        .assessment-autosave-note.saving {
            color: #8a6d3b;
        }

        .assessment-autosave-note.saved {
            color: #4d8b67;
        }

        .assessment-autosave-note.error {
            color: #b45555;
        }

        .assessment-resume-note {
            margin-top: 12px;
            font-size: 0.9rem;
            color: #6f6f6f;
        }

        .assessment-celebration {
    position: fixed;
    inset: 0;
    z-index: 9998;
    display: none;
    align-items: center;
    justify-content: center;
    background: rgba(248, 246, 252, 0.8);
    backdrop-filter: blur(6px);
}

.assessment-celebration.show {
    display: flex;
    animation: celebrationFade 0.3s ease;
}

.assessment-celebration-card {
    width: min(420px, 90vw);
    text-align: center;
    padding: 44px 40px 36px;
    border-radius: 28px;
    background: #fff;
    border: 1px solid #efe9f7;
    box-shadow: 0 24px 70px rgba(98, 80, 160, 0.14);
    animation: celebrationPop 0.5s cubic-bezier(0.34, 1.56, 0.64, 1);
}

/* Soft mint circle, same as the results page */
.celebration-check {
    position: relative;
    width: 84px;
    height: 84px;
    margin: 0 auto 22px;
    border-radius: 50%;
    background: #dff4ef;
    display: flex;
    align-items: center;
    justify-content: center;
}

/* Expanding ripple rings */
.celebration-check::before,
.celebration-check::after {
    content: "";
    position: absolute;
    inset: 0;
    border-radius: 50%;
    border: 2px solid #bfe6dc;
    opacity: 0;
    animation: celebrationRipple 1.8s ease-out infinite;
}

.celebration-check::after {
    animation-delay: 0.6s;
}

/* Thin outlined check that draws itself */
.celebration-check svg {
    width: 38px;
    height: 38px;
    position: relative;
    z-index: 1;
}

.celebration-check path {
    fill: none;
    stroke: #3f7d6b;
    stroke-width: 3;
    stroke-linecap: round;
    stroke-linejoin: round;
    stroke-dasharray: 40;
    stroke-dashoffset: 40;
    animation: celebrationDraw 0.5s ease 0.35s forwards;
}

.celebration-overline {
    margin: 0 0 8px;
    font-size: 0.72rem;
    font-weight: 600;
    letter-spacing: 0.14em;
    text-transform: uppercase;
    color: #8b7fd0;
}

.assessment-celebration-card h2 {
    margin: 0 0 8px;
    font-family: "Poppins", sans-serif;
    font-size: 1.6rem;
    font-weight: 700;
    color: #2e2661;
}

.assessment-celebration-card p.celebration-text {
    margin: 0;
    color: #7a7a8a;
    font-size: 0.95rem;
}

/* Progress bar */
.celebration-progress {
    margin-top: 26px;
    height: 6px;
    border-radius: 999px;
    background: #efeaf8;
    overflow: hidden;
}

.celebration-progress span {
    display: block;
    height: 100%;
    width: 0;
    border-radius: 999px;
    background: linear-gradient(90deg, #a99cf0, #8b7fd0);
    animation: celebrationLoad 2.6s ease-in-out forwards;
}

@keyframes celebrationFade {
    from { opacity: 0; }
    to   { opacity: 1; }
}

@keyframes celebrationPop {
    from { transform: scale(0.7); opacity: 0; }
    to   { transform: scale(1);   opacity: 1; }
}

@keyframes celebrationDraw {
    to { stroke-dashoffset: 0; }
}

@keyframes celebrationRipple {
    0%   { transform: scale(1);   opacity: 0.7; }
    100% { transform: scale(1.8); opacity: 0; }
}

@keyframes celebrationLoad {
    to { width: 100%; }
}

@media (prefers-reduced-motion: reduce) {
    .celebration-check::before,
    .celebration-check::after,
    .celebration-progress span {
        animation: none;
    }
    .celebration-progress span { width: 100%; }
    .celebration-check path {
        animation: none;
        stroke-dashoffset: 0;
    }
}

    </style>

</head>

<body class="assessment-body">

<div class="assessment-layout">
    <% request.setAttribute("activeStudentNav", "assessment"); %>

    <!-- =====================================================
         LEFT SIDE
         ===================================================== -->

    <main class="assessment-main">
        <!-- TOP BAR -->

        <header class="assessment-topbar">

            <a
                href="${pageContext.request.contextPath}/student/dashboard"
                class="assessment-brand">

                <div class="assessment-brand-icon assessment-brand-image">
                    <img src="${pageContext.request.contextPath}/image/logo.png" alt="Career Path">
                </div>

                <span>
                    CareerPath
                </span>

            </a>


            <!--
                Answers are already auto-saved whenever the
                student selects a response. pagehide below
                also performs one final save attempt.
            -->
            <a
                href="${pageContext.request.contextPath}/student/dashboard"
                class="assessment-close-button"
                title="Exit assessment">

                <i class="bi bi-x-lg"></i>

            </a>

        </header>



        <!-- =================================================
             START SCREEN
             ================================================= -->

        <section
            class="assessment-start-screen"
            id="startScreen">

            <div class="assessment-start-content">


                <span class="assessment-tag">
                    LSAS Skills Assessment
                </span>


                <h1>
                    Discover Your Personal Skills
                </h1>


                <p class="assessment-description">

                    Understand your strengths across important
                    personal skill areas before generating your
                    career recommendations.

                </p>


                <!-- START STATISTICS -->

                <div class="assessment-stat-grid">


                    <div class="assessment-stat-card">

                        <div class="stat-icon pink">
                            <i class="bi bi-clock"></i>
                        </div>

                        <div>

                            <strong>
                                10–15 minutes
                            </strong>

                            <span>
                                Estimated time
                            </span>

                        </div>

                    </div>


                    <div class="assessment-stat-card">

                        <div class="stat-icon mint">
                            <i class="bi bi-ui-checks-grid"></i>
                        </div>

                        <div>

                            <strong>
                                <%= totalQuestions %> questions
                            </strong>

                            <span>
                                Skills assessment
                            </span>

                        </div>

                    </div>


                    <div class="assessment-stat-card">

                        <div class="stat-icon yellow">
                            <i class="bi bi-bar-chart"></i>
                        </div>

                        <div>

                            <strong>
                                <%= totalCategories %> skill areas
                            </strong>

                            <span>
                                Personal skill profile
                            </span>

                        </div>

                    </div>


                </div>



                <!-- =========================================
                     COMPLETED WITH NO ACTIVE RETAKE
                     ========================================= -->

                <% if (hasCompleted && !hasActiveAssessment) { %>

                    <div class="assessment-completed-box">

                        <div class="assessment-completed-icon">
                            <i class="bi bi-check-circle-fill"></i>
                        </div>

                        <div>

                            <strong>
                                Skills Assessment Completed
                            </strong>

                            <p>
                                You can view your latest results
                                or retake the assessment.
                            </p>

                        </div>

                    </div>


                    <div class="assessment-start-actions">

                        <a
                            href="${pageContext.request.contextPath}/student/assessment/result?assessmentId=<%= latestAssessmentId %>"
                            class="assessment-result-button">

                            <i class="bi bi-bar-chart-fill"></i>

                            View Results

                        </a>


                        <a
                            href="${pageContext.request.contextPath}/student/assessment?retake=true"
                            class="assessment-retake-button">

                            <i class="bi bi-arrow-repeat"></i>

                            Retake Assessment

                        </a>

                    </div>


                <% } else { %>


                    <!-- =====================================
                         NEW / IN-PROGRESS ASSESSMENT
                         ===================================== -->

                    <button
                        type="button"
                        class="assessment-start-button"
                        id="startAssessmentButton">

                        <% if (savedCount > 0) { %>

                            Resume Assessment

                        <% } else if (hasCompleted) { %>

                            Start Retake

                        <% } else { %>

                            Start the Assessment

                        <% } %>

                        <i class="bi bi-arrow-right"></i>

                    </button>


                    <% if (savedCount > 0) { %>

                        <p class="assessment-resume-note">

                            <i class="bi bi-cloud-check"></i>

                            Answers were
                            saved automatically. You can continue
                            where you left off.

                        </p>

                    <% } %>

                <% } %>


                <!-- INFORMATION BOX -->

                <div class="assessment-info-box">

                    <div class="assessment-info-icon">
                        <i class="bi bi-lightbulb"></i>
                    </div>

                    <div>

                        <h3>
                            How does it work?
                        </h3>

                        <p>

                            For every statement, select a response
                            from Strongly Disagree to Strongly Agree.
                            There are no right or wrong answers, so
                            choose the response that best represents you.

                        </p>

                    </div>

                </div>


            </div>

        </section>



        <!-- =================================================
             ASSESSMENT FORM
             Only rendered when there is an active assessment.
             ================================================= -->

        <% if (hasActiveAssessment) { %>

        <form
            id="assessmentForm"
            action="${pageContext.request.contextPath}/student/assessment"
            method="post">


            <input
                type="hidden"
                name="assessmentId"
                value="<%= assessmentId %>">


            <section
                class="assessment-question-screen"
                id="questionScreen">


                <%
                    int categoryIndex = 0;

                    for (
                        Map.Entry<String, List<AssessmentQuestion>>
                                entry
                                : categoryQuestions.entrySet()
                    ) {

                        String skillName =
                                entry.getKey();

                        int skillId =
                                categoryIds.get(skillName);

                        List<AssessmentQuestion> skillQuestions =
                                entry.getValue();
                %>


                <!-- =========================================
                     ONE CATEGORY
                     ========================================= -->

                <div
                    class="assessment-category-panel
                           skill-color-<%= skillId %>
                           <%= categoryIndex == 0
                                   ? "active"
                                   : "" %>"
                    data-category-index="<%= categoryIndex %>"
                    data-skill-id="<%= skillId %>">


                    <!-- CATEGORY HEADER -->

                    <div class="category-header">

                        <p class="category-overline">
                            Skills Assessment
                        </p>


                        <div class="category-title-row">


                            <div class="category-icon">

                                <%
                                    if ("Teamwork".equalsIgnoreCase(
                                            skillName)) {
                                %>

                                    <i class="bi bi-people"></i>

                                <%
                                    } else if (
                                            "Goal Setting"
                                                    .equalsIgnoreCase(
                                                            skillName)) {
                                %>

                                    <i class="bi bi-bullseye"></i>

                                <%
                                    } else if (
                                            "Time Management"
                                                    .equalsIgnoreCase(
                                                            skillName)) {
                                %>

                                    <i class="bi bi-clock"></i>

                                <%
                                    } else if (
                                            "Emotional Skills"
                                                    .equalsIgnoreCase(
                                                            skillName)
                                            || "Emotional"
                                                    .equalsIgnoreCase(
                                                            skillName)) {
                                %>

                                    <i class="bi bi-heart"></i>

                                <%
                                    } else if (
                                            "Interpersonal Communication"
                                                    .equalsIgnoreCase(
                                                            skillName)
                                            || "Interpersonal"
                                                    .equalsIgnoreCase(
                                                            skillName)) {
                                %>

                                    <i class="bi bi-chat-dots"></i>

                                <%
                                    } else if (
                                            "Social Skills"
                                                    .equalsIgnoreCase(
                                                            skillName)
                                            || "Social"
                                                    .equalsIgnoreCase(
                                                            skillName)) {
                                %>

                                    <i class="bi bi-person-hearts"></i>

                                <%
                                    } else if (
                                            "Leadership"
                                                    .equalsIgnoreCase(
                                                            skillName)) {
                                %>

                                    <i class="bi bi-star"></i>

                                <%
                                    } else if (
                                            "Problem Solving & Decision Making"
                                                    .equalsIgnoreCase(
                                                            skillName)
                                            || "Problem Solving and Decision Making"
                                                    .equalsIgnoreCase(
                                                            skillName)
                                            || "Problem Solving"
                                                    .equalsIgnoreCase(
                                                            skillName)) {
                                %>

                                    <i class="bi bi-puzzle"></i>

                                <%
                                    } else {
                                %>

                                    <i class="bi bi-lightbulb"></i>

                                <%
                                    }
                                %>

                            </div>


                            <div>

                                <h1>
                                    <%= skillName %>
                                </h1>

                                <p>
                                    I am able to...
                                </p>

                            </div>


                        </div>

                    </div>



                    <!-- =====================================
                         QUESTIONS
                         ===================================== -->

                    <div class="category-question-list">


                        <%
                            int categoryQuestionNumber = 1;

                            for (
                                AssessmentQuestion question
                                    : skillQuestions
                            ) {

                                Integer savedValue =
                                        savedResponses == null
                                                ? null
                                                : savedResponses.get(
                                                        question.getQuestionId()
                                                );
                        %>


                        <div
                            class="assessment-question-card">


                            <!-- QUESTION NUMBER -->

                            <div class="question-number">
                                <%= categoryQuestionNumber %>
                            </div>


                            <div class="question-content">


                                <!-- QUESTION -->

                                <h3>
                                    <%= question.getQuestionText() %>
                                </h3>



                                <!-- =========================
                                     ANSWER OPTIONS
                                     ========================= -->

                                <div class="answer-options">


                                    <!-- 1 -->

                                    <label class="answer-option">

                                        <input
                                            type="radio"
                                            name="answer_<%= question.getQuestionId() %>"
                                            value="1"
                                            <%= Integer.valueOf(1)
                                                    .equals(savedValue)
                                                    ? "checked"
                                                    : "" %>>

                                        <span class="answer-box">

                                            <strong>1</strong>

                                            <small>
                                                Strongly Disagree
                                            </small>

                                        </span>

                                    </label>



                                    <!-- 2 -->

                                    <label class="answer-option">

                                        <input
                                            type="radio"
                                            name="answer_<%= question.getQuestionId() %>"
                                            value="2"
                                            <%= Integer.valueOf(2)
                                                    .equals(savedValue)
                                                    ? "checked"
                                                    : "" %>>

                                        <span class="answer-box">

                                            <strong>2</strong>

                                            <small>
                                                Disagree
                                            </small>

                                        </span>

                                    </label>



                                    <!-- 3 -->

                                    <label class="answer-option">

                                        <input
                                            type="radio"
                                            name="answer_<%= question.getQuestionId() %>"
                                            value="3"
                                            <%= Integer.valueOf(3)
                                                    .equals(savedValue)
                                                    ? "checked"
                                                    : "" %>>

                                        <span class="answer-box">

                                            <strong>3</strong>

                                            <small>
                                                Neutral
                                            </small>

                                        </span>

                                    </label>



                                    <!-- 4 -->

                                    <label class="answer-option">

                                        <input
                                            type="radio"
                                            name="answer_<%= question.getQuestionId() %>"
                                            value="4"
                                            <%= Integer.valueOf(4)
                                                    .equals(savedValue)
                                                    ? "checked"
                                                    : "" %>>

                                        <span class="answer-box">

                                            <strong>4</strong>

                                            <small>
                                                Agree
                                            </small>

                                        </span>

                                    </label>



                                    <!-- 5 -->

                                    <label class="answer-option">

                                        <input
                                            type="radio"
                                            name="answer_<%= question.getQuestionId() %>"
                                            value="5"
                                            <%= Integer.valueOf(5)
                                                    .equals(savedValue)
                                                    ? "checked"
                                                    : "" %>>

                                        <span class="answer-box">

                                            <strong>5</strong>

                                            <small>
                                                Strongly Agree
                                            </small>

                                        </span>

                                    </label>


                                </div>


                            </div>


                        </div>


                        <%
                                categoryQuestionNumber++;
                            }
                        %>


                    </div>

                </div>


                <%
                        categoryIndex++;
                    }
                %>



                <!-- =========================================
                     BOTTOM NAVIGATION
                     No manual save button is needed.
                     ========================================= -->

                <div class="assessment-navigation">


                    <button
                        type="button"
                        class="assessment-previous-button"
                        id="previousButton">

                        <i class="bi bi-arrow-left"></i>

                        Previous

                    </button>


                    <span
                        class="assessment-section-counter"
                        id="sectionCounter">

                        Section 1 of
                        <%= totalCategories %>

                    </span>


                    <button
                        type="button"
                        class="assessment-next-button"
                        id="nextButton">

                        Next

                        <i class="bi bi-arrow-right"></i>

                    </button>


                    <button
                        type="submit"
                        name="action"
                        value="submit"
                        class="assessment-submit-button"
                        id="submitButton">

                        Submit

                        <i class="bi bi-check-circle"></i>

                    </button>


                </div>


            </section>

        </form>

        <% } %>

<div class="assessment-celebration" id="celebrationOverlay">
    <div class="assessment-celebration-card">

        <div class="celebration-check">
            <svg viewBox="0 0 24 24">
                <path d="M5 12.5l4.5 4.5L19 7.5"/>
            </svg>
        </div>

        <p class="celebration-overline">Assessment Completed</p>

        <h2>Great job!</h2>

        <p class="celebration-text">
            Preparing your personal skill profile...
        </p>

        <div class="celebration-progress">
            <span></span>
        </div>

    </div>
</div>

    </main>



    <!-- =====================================================
         RIGHT SIDEBAR
         ===================================================== -->

    <aside class="assessment-sidebar">


        <!-- PROFILE -->

        <div class="assessment-sidebar-profile">

            <div class="assessment-avatar">

                <a
                    href="${pageContext.request.contextPath}/student/profile">

                    <i class="bi bi-person-fill"></i>

                </a>

            </div>


            <div>

                <strong>
                    ${student.fullName}
                </strong>

                <span>
                    Student
                </span>

            </div>


        </div>



        <!-- TIMELINE -->

        <div class="assessment-timeline">


            <!-- START -->

            <div
                class="timeline-item active"
                id="timelineStart">

                <span class="timeline-dot">
                    <i class="bi bi-check"></i>
                </span>

                <div class="timeline-text">

                    <strong>
                        START
                    </strong>

                    <small>
                        Skills assessment
                    </small>

                </div>

            </div>



            <!-- SKILL CATEGORIES -->

            <%
                for (
                    Map.Entry<String, Integer>
                            skill
                            : categoryIds.entrySet()
                ) {
            %>


            <div
                class="timeline-item skill-color-<%= skill.getValue() %>"
                data-timeline-skill="<%= skill.getValue() %>">

                <span class="timeline-dot"></span>

                <div class="timeline-text">

                    <strong>
                        <%= skill.getKey().toUpperCase() %>
                    </strong>

                    <small class="timeline-status">
                        Not started
                    </small>

                </div>

            </div>


            <%
                }
            %>



            <!-- RESULTS -->

            <div
                class="timeline-item"
                id="timelineResults">

                <span class="timeline-dot"></span>

                <div class="timeline-text">

                    <strong>
                        YOUR RESULTS
                    </strong>

                    <small>
                        Personal skill profile
                    </small>

                </div>

            </div>


        </div>


    </aside>


</div>



<!-- =========================================================
     JAVASCRIPT
     No JSP expressions are embedded inside JavaScript.
     ========================================================= -->

<script src="https://cdn.jsdelivr.net/npm/canvas-confetti@1.9.3/dist/confetti.browser.min.js"></script>

<script>

document.addEventListener(
    "DOMContentLoaded",
    function () {


        const startScreen =
            document.getElementById(
                "startScreen"
            );


        const questionScreen =
            document.getElementById(
                "questionScreen"
            );


        const startButton =
            document.getElementById(
                "startAssessmentButton"
            );


        const panels =
            document.querySelectorAll(
                ".assessment-category-panel"
            );


        const previousButton =
            document.getElementById(
                "previousButton"
            );


        const nextButton =
            document.getElementById(
                "nextButton"
            );


        const submitButton =
            document.getElementById(
                "submitButton"
            );


        const sectionCounter =
            document.getElementById(
                "sectionCounter"
            );


        const timelineStart =
            document.getElementById(
                "timelineStart"
            );


        const timelineItems =
            document.querySelectorAll(
                "[data-timeline-skill]"
            );


        const form =
            document.getElementById(
                "assessmentForm"
            );

            const assessmentUrl =
    form
    ? form.getAttribute("action")
    : null;


        const autosaveStatus =
            document.getElementById(
                "autosaveStatus"
            );


        let currentCategory = 0;

        let autoSaveTimer = null;

        let isSubmitting = false;



        /*
         * Completed assessment with no active retake
         * has no assessment form.
         */
        if (!form || !questionScreen) {
            return;
        }



        /*
         * Start with introduction page.
         */
        questionScreen.style.display =
            "none";


        if (submitButton) {

            submitButton.style.display =
                "none";
        }



        /*
         * Status message shown on the start screen.
         */
        function setAutoSaveStatus(
            state,
            message
        ) {

            if (!autosaveStatus) {
                return;
            }


            autosaveStatus.classList.remove(
                "saving",
                "saved",
                "error"
            );


            autosaveStatus.classList.add(
                state
            );


            const text =
                autosaveStatus.querySelector(
                    "span"
                );


            if (text) {
                text.textContent = message;
            }


            const icon =
                autosaveStatus.querySelector(
                    "i"
                );


            if (icon) {

                if (state === "saving") {

                    icon.className =
                        "bi bi-cloud-arrow-up";

                } else if (state === "error") {

                    icon.className =
                        "bi bi-exclamation-circle";

                } else {

                    icon.className =
                        "bi bi-cloud-check";
                }
            }
        }



        /*
         * Create URL encoded data so the servlet
         * can read it through request.getParameter().
         */
        function createAutoSaveBody() {

            const formData =
                new FormData(form);


            formData.set(
                "action",
                "autosave"
            );


            const params =
                new URLSearchParams();


            formData.forEach(
                function (value, key) {

                    params.append(
                        key,
                        value
                    );
                }
            );


            return params;
        }



        function autoSaveAssessment() {

    console.log(
        "AUTO SAVE FUNCTION CALLED"
    );


    if (isSubmitting) {

        console.log(
            "Auto-save skipped because submitting."
        );

        return;
    }


    const formData =
        new FormData(form);


    formData.set(
        "action",
        "autosave"
    );


    console.log(
        "Assessment ID:",
        formData.get("assessmentId")
    );


    console.log(
        "Action:",
        formData.get("action")
    );


    for (
        const pair of formData.entries()
    ) {

        console.log(
            pair[0],
            "=",
            pair[1]
        );
    }


    const params =
        new URLSearchParams();


    formData.forEach(
        function (value, key) {

            params.append(
                key,
                value
            );
        }
    );


    fetch(
    assessmentUrl,
    {
            method: "POST",

            headers: {
                "Content-Type":
                    "application/x-www-form-urlencoded;charset=UTF-8"
            },

            body:
                params.toString(),

            credentials:
                "same-origin"
        }
    )
    .then(
        function (response) {

            console.log(
                "AUTO SAVE HTTP STATUS:",
                response.status
            );


            if (!response.ok) {

                throw new Error(
                    "Auto-save failed: "
                    + response.status
                );
            }


            console.log(
                "AUTO SAVE SUCCESS"
            );
        }
    )
    .catch(
        function (error) {

            console.error(
                "AUTO SAVE ERROR:",
                error
            );
        }
    );
}

        /*
         * Small delay prevents several requests if
         * the student changes answers quickly.
         */
        function scheduleAutoSave() {

            clearTimeout(
                autoSaveTimer
            );


            autoSaveTimer =
                setTimeout(
                    autoSaveAssessment,
                    400
                );
        }



        /*
         * Check whether every question inside
         * one category is answered.
         */
        function categoryComplete(
            index,
            showError
        ) {

            if (!panels[index]) {
                return false;
            }


            const questionCards =
                panels[index]
                    .querySelectorAll(
                        ".assessment-question-card"
                    );


            let complete = true;

            let firstMissing = null;


            questionCards.forEach(
                function (card) {

                    const selected =
                        card.querySelector(
                            'input[type="radio"]:checked'
                        );


                    if (!selected) {

                        complete = false;


                        if (showError) {

                            card.classList.add(
                                "question-error"
                            );
                        }


                        if (!firstMissing) {

                            firstMissing =
                                card;
                        }

                    } else {

                        card.classList.remove(
                            "question-error"
                        );
                    }
                }
            );


            if (
                showError
                && firstMissing
            ) {

                firstMissing
                    .scrollIntoView(
                        {
                            behavior:
                                "smooth",

                            block:
                                "center"
                        }
                    );
            }


            return complete;
        }



        /*
         * Check category using the numeric style ID.
         */
        function isCategoryCompleteBySkill(
            skillId
        ) {

            for (
                let i = 0;
                i < panels.length;
                i++
            ) {

                const panelSkill =
                    parseInt(
                        panels[i]
                            .getAttribute(
                                "data-skill-id"
                            ),
                        10
                    );


                if (
                    panelSkill === skillId
                ) {

                    return categoryComplete(
                        i,
                        false
                    );
                }
            }


            return false;
        }



        /*
         * Check whether a category has at least
         * one answered question.
         */
        function categoryStartedBySkill(
            skillId
        ) {

            for (
                let i = 0;
                i < panels.length;
                i++
            ) {

                const panelSkill =
                    parseInt(
                        panels[i]
                            .getAttribute(
                                "data-skill-id"
                            ),
                        10
                    );


                if (
                    panelSkill === skillId
                ) {

                    return panels[i]
                        .querySelector(
                            'input[type="radio"]:checked'
                        ) !== null;
                }
            }


            return false;
        }



        /*
         * Refresh statuses shown on the right timeline.
         */
        function refreshTimeline() {

            timelineItems.forEach(
                function (item) {

                    const skillId =
                        parseInt(
                            item.getAttribute(
                                "data-timeline-skill"
                            ),
                            10
                        );


                    const status =
                        item.querySelector(
                            ".timeline-status"
                        );


                    item.classList.remove(
                        "completed"
                    );


                    if (
                        isCategoryCompleteBySkill(
                            skillId
                        )
                    ) {

                        item.classList.add(
                            "completed"
                        );


                        if (status) {

                            status.textContent =
                                "Completed";
                        }

                    } else if (
                        categoryStartedBySkill(
                            skillId
                        )
                    ) {

                        if (status) {

                            status.textContent =
                                "In progress";
                        }

                    } else {

                        if (status) {

                            status.textContent =
                                "Not started";
                        }
                    }
                }
            );
        }



        /*
         * Display selected category.
         */
        function showCategory(index) {

            if (
                index < 0
                || index >= panels.length
            ) {
                return;
            }


            currentCategory =
                index;


            panels.forEach(
                function (
                    panel,
                    panelIndex
                ) {

                    panel.classList.toggle(
                        "active",
                        panelIndex === index
                    );
                }
            );


            const activePanel =
                panels[index];


            const currentSkill =
                parseInt(
                    activePanel.getAttribute(
                        "data-skill-id"
                    ),
                    10
                );



            /*
             * Timeline
             */
            if (timelineStart) {

                timelineStart
                    .classList
                    .remove(
                        "active"
                    );
            }


            refreshTimeline();


            timelineItems.forEach(
                function (item) {

                    const skillId =
                        parseInt(
                            item.getAttribute(
                                "data-timeline-skill"
                            ),
                            10
                        );


                    const status =
                        item.querySelector(
                            ".timeline-status"
                        );


                    item.classList.remove(
                        "active"
                    );


                    if (
                        skillId === currentSkill
                    ) {

                        item.classList.remove(
                            "completed"
                        );


                        item.classList.add(
                            "active"
                        );


                        if (status) {

                            status.textContent =
                                "In progress";
                        }
                    }
                }
            );



            /*
             * Previous button
             */
            if (previousButton) {

                previousButton.style.visibility =
                    index === 0
                        ? "hidden"
                        : "visible";
            }



            /*
             * Next / Submit
             */
            if (
                index === panels.length - 1
            ) {

                if (nextButton) {

                    nextButton.style.display =
                        "none";
                }


                if (submitButton) {

                    submitButton.style.display =
                        "inline-flex";
                }

            } else {

                if (nextButton) {

                    nextButton.style.display =
                        "inline-flex";
                }


                if (submitButton) {

                    submitButton.style.display =
                        "none";
                }
            }



            /*
             * Section counter
             */
            if (sectionCounter) {

                sectionCounter.textContent =
                    "Section "
                    + (index + 1)
                    + " of "
                    + panels.length;
            }



            /*
             * Scroll to top
             */
            window.scrollTo(
                {
                    top: 0,
                    behavior: "smooth"
                }
            );
        }



        /*
         * Start / resume assessment.
         */
        if (startButton) {

            startButton.addEventListener(
                "click",
                function () {

                    if (startScreen) {

                        startScreen.style.display =
                            "none";
                    }


                    questionScreen.style.display =
                        "block";


                    /*
                     * If there are saved answers,
                     * open the first incomplete section.
                     */
                    let firstIncomplete =
                        0;


                    for (
                        let i = 0;
                        i < panels.length;
                        i++
                    ) {

                        if (
                            !categoryComplete(
                                i,
                                false
                            )
                        ) {

                            firstIncomplete =
                                i;

                            break;
                        }


                        /*
                         * All sections completed:
                         * open the last section.
                         */
                        firstIncomplete =
                            panels.length - 1;
                    }


                    showCategory(
                        firstIncomplete
                    );
                }
            );
        }



        /*
         * Next category.
         */
        if (nextButton) {

            nextButton.addEventListener(
                "click",
                function () {

                    if (
                        !categoryComplete(
                            currentCategory,
                            true
                        )
                    ) {

                        alert(
                            "Please answer all questions in this section before continuing."
                        );

                        return;
                    }


                    /*
                     * Save before moving forward.
                     */
                    autoSaveAssessment();


                    if (
                        currentCategory
                        < panels.length - 1
                    ) {

                        showCategory(
                            currentCategory + 1
                        );
                    }
                }
            );
        }



        /*
         * Previous category.
         */
        if (previousButton) {

            previousButton.addEventListener(
                "click",
                function () {

                    /*
                     * Save current answers before moving.
                     */
                    autoSaveAssessment();


                    if (
                        currentCategory > 0
                    ) {

                        showCategory(
                            currentCategory - 1
                        );
                    }
                }
            );
        }



        /*
         * Auto-save whenever an answer changes.
         */
        document
    .querySelectorAll(
        ".answer-option input"
    )
    .forEach(
        function (radio) {

            radio.addEventListener(
                "change",
                function () {

                    console.log(
                        "ANSWER CHANGED:",
                        this.name,
                        this.value
                    );

                    const card =
                        this.closest(
                            ".assessment-question-card"
                        );

                    if (card) {

                        card.classList.remove(
                            "question-error"
                        );
                    }

                    refreshTimeline();

                    scheduleAutoSave();
                }
            );
        }
    );

    const celebrationOverlay =
    document.getElementById("celebrationOverlay");

function launchConfetti() {

    if (typeof confetti !== "function") {
        return;
    }

    // Respect users who prefer reduced motion
    if (window.matchMedia(
            "(prefers-reduced-motion: reduce)").matches) {
        return;
    }

    const colors = [
        "#f9a8c9", "#a8e6cf", "#ffe29a",
        "#b5c7ff", "#ffb88c"
    ];

    // Big burst from the center
    confetti({
        particleCount: 120,
        spread: 90,
        origin: { y: 0.6 },
        colors: colors,
        zIndex: 9999
    });

    // Continuous cannons from both sides
    const end = Date.now() + 2000;

    (function frame() {

        confetti({
            particleCount: 4,
            angle: 60,
            spread: 60,
            origin: { x: 0, y: 0.7 },
            colors: colors,
            zIndex: 9999
        });

        confetti({
            particleCount: 4,
            angle: 120,
            spread: 60,
            origin: { x: 1, y: 0.7 },
            colors: colors,
            zIndex: 9999
        });

        if (Date.now() < end) {
            requestAnimationFrame(frame);
        }
    })();
}

        /*
         * Final validation.
         *
         * Only the Submit button performs a normal
         * form submission. Auto-save uses fetch().
         */
        form.addEventListener(
    "submit",
    function (event) {

        // Validate every section first (same as before)
        for (let i = 0; i < panels.length; i++) {

            if (!categoryComplete(i, true)) {

                event.preventDefault();
                isSubmitting = false;
                showCategory(i);

                alert(
                    "Please answer all questions before submitting the assessment."
                );

                return;
            }
        }

        // Stop the normal submit so we can celebrate first
        event.preventDefault();

        clearTimeout(autoSaveTimer);
        isSubmitting = true;   // also blocks the pagehide auto-save

        if (celebrationOverlay) {
            celebrationOverlay.classList.add("show");
        }

        launchConfetti();

        // Submit after the celebration
        setTimeout(function () {

            // form.submit() does NOT include the clicked button's
            // name/value, so add action=submit manually
            const actionInput =
                document.createElement("input");

            actionInput.type = "hidden";
            actionInput.name = "action";
            actionInput.value = "submit";
            form.appendChild(actionInput);

            HTMLFormElement.prototype.submit.call(form);

        }, 2800);
    }
);

        /*
         * One last save attempt when the student
         * exits, closes, refreshes, or navigates away.
         *
         * URL-encoded data is used so the servlet can
         * still read request.getParameter().
         */
        window.addEventListener(
            "pagehide",
            function () {

                if (
                    isSubmitting
                    || !form
                ) {
                    return;
                }


                clearTimeout(
                    autoSaveTimer
                );


                const params =
                    createAutoSaveBody();


                const body =
                    new Blob(
                        [
                            params.toString()
                        ],
                        {
                            type:
                                "application/x-www-form-urlencoded;charset=UTF-8"
                        }
                    );


                navigator.sendBeacon(
    assessmentUrl,
    body
);
            }
        );



        /*
         * Show saved/completed timeline state
         * before the assessment starts.
         */
        refreshTimeline();

    }
);

</script>


</body>

</html>
