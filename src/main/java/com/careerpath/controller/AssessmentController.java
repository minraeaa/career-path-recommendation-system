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
public class AssessmentController
        extends HttpServlet {

    private static final long serialVersionUID = 1L;


    // =====================================================
    // DISPLAY ASSESSMENT
    // =====================================================

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {


        HttpSession session =
                request.getSession(false);


        // =========================================
        // CHECK LOGIN
        // =========================================

        if (session == null
                || session.getAttribute("userId") == null) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/login.jsp"
            );

            return;
        }


        String userRole =
                (String) session.getAttribute(
                        "userRole"
                );


        if (!"student".equalsIgnoreCase(userRole)) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Student access only."
            );

            return;
        }


        int userId =
                (Integer) session.getAttribute(
                        "userId"
                );


        // =========================================
        // LOAD STUDENT
        // =========================================

        StudentDAO studentDAO =
                new StudentDAO();


        Student student =
                studentDAO.getStudentById(
                        userId
                );


        if (student == null) {

            response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "Student not found."
            );

            return;
        }


        // =========================================
        // LOAD QUESTIONS
        // =========================================

        AssessmentQuestionDAO questionDAO =
                new AssessmentQuestionDAO();


        List<AssessmentQuestion> questions =
                questionDAO.getAllQuestions();


        // =========================================
        // ASSESSMENT INFORMATION
        // =========================================

        AssessmentDAO assessmentDAO =
                new AssessmentDAO();


        Integer latestCompletedAssessmentId =
                assessmentDAO
                        .getLatestCompletedAssessmentId(
                                userId
                        );


        Integer inProgressAssessmentId =
                assessmentDAO
                        .getInProgressAssessmentId(
                                userId
                        );


        boolean hasCompletedAssessment =
                latestCompletedAssessmentId != null;


        boolean retakeRequested =
                "true".equalsIgnoreCase(
                        request.getParameter(
                                "retake"
                        )
                );


        Integer assessmentId = null;


        // =========================================
        // RESUME / CREATE ASSESSMENT
        // =========================================

        if (inProgressAssessmentId != null) {

            // Resume unfinished assessment
            assessmentId =
                    inProgressAssessmentId;

        } else if (
                !hasCompletedAssessment
                || retakeRequested
        ) {

            // New assessment / Retake
            assessmentId =
                    assessmentDAO
                            .createInProgressAssessment(
                                    userId
                            );


            if (assessmentId == null
                    || assessmentId <= 0) {

                response.sendError(
                        HttpServletResponse
                                .SC_INTERNAL_SERVER_ERROR,
                        "Unable to start assessment."
                );

                return;
            }
        }


        // =========================================
        // LOAD SAVED ANSWERS
        // =========================================

        Map<Integer, Integer> savedResponses =
                new LinkedHashMap<>();


        if (assessmentId != null) {

            savedResponses =
                    assessmentDAO
                            .getSavedResponses(
                                    assessmentId,
                                    userId
                            );
        }


        // =========================================
        // SEND DATA TO JSP
        // =========================================

        request.setAttribute(
                "student",
                student
        );


        request.setAttribute(
                "questions",
                questions
        );


        request.setAttribute(
                "assessmentId",
                assessmentId
        );


        request.setAttribute(
                "savedResponses",
                savedResponses
        );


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
        ).forward(
                request,
                response
        );
    }


    // =====================================================
    // AUTOSAVE / SUBMIT
    // =====================================================

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {


        request.setCharacterEncoding(
                "UTF-8"
        );


        HttpSession session =
                request.getSession(false);


        // =========================================
        // CHECK LOGIN
        // =========================================

        if (session == null
                || session.getAttribute("userId") == null) {

            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED
            );

            return;
        }


        int userId =
                (Integer) session.getAttribute(
                        "userId"
                );


        // =========================================
        // GET ASSESSMENT ID
        // =========================================

        String assessmentIdValue =
                request.getParameter(
                        "assessmentId"
                );


        if (assessmentIdValue == null
                || assessmentIdValue
                        .trim()
                        .isEmpty()) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Assessment ID is missing."
            );

            return;
        }


        int assessmentId;


        try {

            assessmentId =
                    Integer.parseInt(
                            assessmentIdValue
                    );

        } catch (NumberFormatException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid assessment ID."
            );

            return;
        }


        // =========================================
        // ACTION
        // =========================================

        String action =
                request.getParameter(
                        "action"
                );


        if (action == null) {
            action = "autosave";
        }


        // =========================================
        // LOAD QUESTIONS
        // =========================================

        AssessmentQuestionDAO questionDAO =
                new AssessmentQuestionDAO();


        List<AssessmentQuestion> questions =
                questionDAO.getAllQuestions();


        // =========================================
        // READ ANSWERED QUESTIONS ONLY
        // =========================================

        Map<Integer, Integer> responses =
                new LinkedHashMap<>();


        for (AssessmentQuestion question
                : questions) {


            String value =
                    request.getParameter(
                            "answer_"
                            + question.getQuestionId()
                    );


            /*
             * IMPORTANT:
             * Missing answers are allowed during autosave.
             */
            if (value == null
                    || value.trim().isEmpty()) {

                continue;
            }


            try {

                int score =
                        Integer.parseInt(
                                value
                        );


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


        AssessmentDAO assessmentDAO =
                new AssessmentDAO();


        // =========================================
        // AUTO SAVE
        // =========================================

        if ("autosave".equalsIgnoreCase(
                action)) {


            System.out.println(
                    "AUTO SAVE CALLED"
            );

            System.out.println(
                    "Assessment ID = "
                    + assessmentId
            );

            System.out.println(
                    "User ID = "
                    + userId
            );

            System.out.println(
                    "Responses = "
                    + responses.size()
            );


            boolean saved =
                    assessmentDAO.saveProgress(
                            assessmentId,
                            userId,
                            responses
                    );


            System.out.println(
                    "AUTO SAVE RESULT = "
                    + saved
            );


            if (saved) {

                /*
                 * 204 = successful request,
                 * no page content needed.
                 */
                response.setStatus(
                        HttpServletResponse.SC_NO_CONTENT
                );

            } else {

                response.sendError(
                        HttpServletResponse
                                .SC_INTERNAL_SERVER_ERROR,
                        "Unable to auto-save assessment."
                );
            }


            return;
        }


        // =========================================
        // FINAL SUBMISSION
        // =========================================

        if ("submit".equalsIgnoreCase(
                action)) {


            /*
             * First save whatever was submitted.
             */
            boolean progressSaved =
                    assessmentDAO.saveProgress(
                            assessmentId,
                            userId,
                            responses
                    );


            if (!progressSaved) {

                response.sendRedirect(
                        request.getContextPath()
                        + "/student/assessment"
                        + "?error=save"
                );

                return;
            }


            // All 43 questions required
            if (responses.size()
                    != questions.size()) {

                response.sendRedirect(
                        request.getContextPath()
                        + "/student/assessment"
                        + "?error=incomplete"
                );

                return;
            }


            boolean completed =
                    assessmentDAO
                            .completeAssessment(
                                    assessmentId,
                                    userId,
                                    questions,
                                    responses
                            );


            if (completed) {

                response.sendRedirect(
                        request.getContextPath()
                        + "/student/assessment/result"
                        + "?assessmentId="
                        + assessmentId
                );

            } else {

                response.sendRedirect(
                        request.getContextPath()
                        + "/student/assessment"
                        + "?error=submit"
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