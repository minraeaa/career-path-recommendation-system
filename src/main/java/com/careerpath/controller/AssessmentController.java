
package com.careerpath.controller;

import com.careerpath.dao.AssessmentDAO;
import com.careerpath.dao.AssessmentQuestionDAO;
import com.careerpath.dao.StudentDAO;

import com.careerpath.model.AssessmentQuestion;
import com.careerpath.model.Student;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/student/assessment")
public class AssessmentController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    // =====================================================
    // DISPLAY ASSESSMENT
    // =====================================================

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // CHECK LOGIN
        if (session == null
                || session.getAttribute("accountId") == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );
            return;
        }

        // ALLOW STUDENT AND GRADUATE
        String userRole = (String) session.getAttribute("userRole");

        if (!"student".equalsIgnoreCase(userRole)
                && !"graduate".equalsIgnoreCase(userRole)) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Student or graduate access only."
            );
            return;
        }

        long accountId = ((Number) session.getAttribute("accountId")).longValue();

        // LOAD SHARED STUDENT PROFILE
        // Both Active Students and Graduates exist in STUDENT.
        // Do not require an ACTIVE_STUDENT child record.

        StudentDAO studentDAO = new StudentDAO();

        Student student = studentDAO.getStudentById(accountId);

        if (student == null) {

            response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "User profile not found."
            );
            return;
        }

        // LOAD ACTIVE QUESTIONS

        AssessmentQuestionDAO questionDAO =
                new AssessmentQuestionDAO();

        List<AssessmentQuestion> questions =
                questionDAO.getActiveQuestions();

        // ASSESSMENT INFORMATION

        AssessmentDAO assessmentDAO = new AssessmentDAO();

        Integer latestCompletedAssessmentId =
                assessmentDAO.getLatestCompletedAssessmentId(accountId);

        Integer inProgressAssessmentId =
                assessmentDAO.getInProgressAssessmentId(accountId);

        boolean hasCompletedAssessment =
                latestCompletedAssessmentId != null;

        boolean retakeRequested =
                "true".equalsIgnoreCase(
                        request.getParameter("retake")
                );

        Integer assessmentId = null;

        // RESUME OR CREATE ASSESSMENT

        if (inProgressAssessmentId != null) {

            // Resume unfinished assessment
            assessmentId = inProgressAssessmentId;

        } else if (!hasCompletedAssessment || retakeRequested) {

            // Create new assessment or retake
            assessmentId =
                    assessmentDAO.createInProgressAssessment(accountId);

            if (assessmentId == null || assessmentId <= 0) {

                response.sendError(
                        HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Unable to start assessment."
                );
                return;
            }
        }

        // LOAD SAVED ANSWERS

        Map<Integer, Integer> savedResponses =
                new LinkedHashMap<>();

        if (assessmentId != null) {

            savedResponses =
                    assessmentDAO.getSavedResponses(
                            assessmentId,
                            accountId
                    );
        }

        // SEND DATA TO JSP

        request.setAttribute("student", student);
        request.setAttribute("questions", questions);
        request.setAttribute("assessmentId", assessmentId);
        request.setAttribute("savedResponses", savedResponses);
        request.setAttribute(
                "latestAssessmentId",
                latestCompletedAssessmentId
        );
        request.setAttribute(
                "hasCompletedAssessment",
                hasCompletedAssessment
        );

        request.getRequestDispatcher(
                "/student/assessment.jsp"
        ).forward(request, response);
    }

    // =====================================================
    // AUTOSAVE / SUBMIT
    // =====================================================

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        // CHECK LOGIN

        if (session == null
                || session.getAttribute("accountId") == null) {

            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED
            );
            return;
        }

        // ALLOW STUDENT AND GRADUATE

        String userRole = (String) session.getAttribute("userRole");

        if (!"student".equalsIgnoreCase(userRole)
                && !"graduate".equalsIgnoreCase(userRole)) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Student or graduate access only."
            );
            return;
        }

        long accountId = ((Number) session.getAttribute("accountId")).longValue();

        // GET ASSESSMENT ID

        String assessmentIdValue =
                request.getParameter("assessmentId");

        if (assessmentIdValue == null
                || assessmentIdValue.trim().isEmpty()) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Assessment ID is missing."
            );
            return;
        }

        int assessmentId;

        try {

            assessmentId = Integer.parseInt(assessmentIdValue);

        } catch (NumberFormatException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid assessment ID."
            );
            return;
        }

        // ACTION

        String action = request.getParameter("action");

        if (action == null) {
            action = "autosave";
        }

        // LOAD ACTIVE QUESTIONS

        AssessmentQuestionDAO questionDAO =
                new AssessmentQuestionDAO();

        List<AssessmentQuestion> questions =
                questionDAO.getActiveQuestions();

        // READ ANSWERS

        Map<Integer, Integer> responses =
                new LinkedHashMap<>();

        for (AssessmentQuestion question : questions) {

            String value = request.getParameter(
                    "answer_" + question.getQuestionId()
            );

            // Missing answers are allowed during autosave.
            if (value == null || value.trim().isEmpty()) {
                continue;
            }

            try {

                int score = Integer.parseInt(value);

                if (score < 1 || score > 5) {

                    response.sendError(
                            HttpServletResponse.SC_BAD_REQUEST,
                            "Invalid response value."
                    );
                    return;
                }

                responses.put(
                        question.getQuestionId(),
                        score
                );

            } catch (NumberFormatException e) {

                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid response value."
                );
                return;
            }
        }

        AssessmentDAO assessmentDAO = new AssessmentDAO();

        // AUTO SAVE

        if ("autosave".equalsIgnoreCase(action)) {

            boolean saved = assessmentDAO.saveProgress(
                    assessmentId,
                    accountId,
                    responses
            );

            if (saved) {

                response.setStatus(
                        HttpServletResponse.SC_NO_CONTENT
                );

            } else {

                response.sendError(
                        HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Unable to auto-save assessment."
                );
            }

            return;
        }

        // FINAL SUBMISSION

        if ("submit".equalsIgnoreCase(action)) {

            // Save submitted answers first.
            boolean progressSaved = assessmentDAO.saveProgress(
                    assessmentId,
                    accountId,
                    responses
            );

            if (!progressSaved) {

                response.sendRedirect(
                        request.getContextPath()
                        + "/student/assessment?error=save"
                );
                return;
            }

            // All active questions must be answered.
            if (responses.size() != questions.size()) {

                response.sendRedirect(
                        request.getContextPath()
                        + "/student/assessment?error=incomplete"
                );
                return;
            }

            boolean completed =
                    assessmentDAO.completeAssessment(
                            assessmentId,
                            accountId,
                            questions,
                            responses
                    );

            if (completed) {

                response.sendRedirect(
                        request.getContextPath()
                        + "/student/assessment/result?assessmentId="
                        + assessmentId
                );

            } else {

                response.sendRedirect(
                        request.getContextPath()
                        + "/student/assessment?error=submit"
                );
            }

            return;
        }

        response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Unknown assessment action."
        );
    }
}
