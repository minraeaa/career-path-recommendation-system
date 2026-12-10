
package com.careerpath.controller;

import com.careerpath.dao.AssessmentQuestionDAO;
import com.careerpath.model.AssessmentQuestion;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@WebServlet("/admin/assessment-questions")
public class ManageAssessmentQuestionsController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final AssessmentQuestionDAO questionDAO =
            new AssessmentQuestionDAO();

    private boolean isAdmin(HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        return session != null
                && session.getAttribute("adminId") instanceof Number
                && "admin".equalsIgnoreCase(
                        String.valueOf(session.getAttribute("userRole")));
    }

    private void redirectWithStatus(
            HttpServletRequest request,
            HttpServletResponse response,
            String status) throws IOException {

        String encodedStatus = URLEncoder.encode(
                status, StandardCharsets.UTF_8);

        response.sendRedirect(
                request.getContextPath()
                + "/admin/assessment-questions?status="
                + encodedStatus);
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setHeader(
                "Cache-Control",
                "no-store, no-cache, must-revalidate, max-age=0");

        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        if (!isAdmin(request)) {
            response.sendRedirect(
                    request.getContextPath() + "/login.jsp");
            return;
        }

        try {
            List<AssessmentQuestion> questions =
                    questionDAO.getAllQuestions();

            request.setAttribute("questions", questions);

            HttpSession session = request.getSession(false);

            request.setAttribute(
                    "adminName",
                    session.getAttribute("adminName"));

            String view = request.getParameter("view");
            String editId = request.getParameter("editId");
            if ("edit".equals(view) && (editId == null || editId.isBlank())) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Assessment question ID is required.");
                return;
            }

            if (editId != null && !editId.isBlank()) {

                try {
                    int questionId = Integer.parseInt(editId);

                    if (questionId <= 0) {
                        throw new NumberFormatException();
                    }

                    AssessmentQuestion selectedQuestion =
                            questionDAO.getQuestionById(questionId);

                    if (selectedQuestion == null) {
                        request.setAttribute(
                                "errorMessage",
                                "Assessment question was not found.");
                    } else {
                        request.setAttribute(
                                "selectedQuestion",
                                selectedQuestion);
                    }

                } catch (NumberFormatException e) {
                    request.setAttribute(
                            "errorMessage",
                            "Invalid assessment question ID.");
                }
            }

            String page = "add".equals(view) ? "/admin/addAssessmentQuestion.jsp"
                    : "edit".equals(view) ? "/admin/editAssessmentQuestion.jsp"
                    : "/admin/manageAssessmentQuestions.jsp";
            request.setAttribute("splitPageMode", "add".equals(view) || "edit".equals(view) ? view : "list");
            request.getRequestDispatcher(page).forward(request, response);

        } catch (RuntimeException e) {

            getServletContext().log(
                    "Unable to load assessment question management page.",
                    e);

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to load assessment questions.");
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        if (!isAdmin(request)) {
            response.sendRedirect(
                    request.getContextPath() + "/login.jsp");
            return;
        }

        String action = request.getParameter("action");

        try {

            if ("add".equals(action)) {

                String questionText =
                        request.getParameter("questionText");

                String category =
                        request.getParameter("skillCategory");

                if (questionText == null
                        || questionText.isBlank()
                        || questionText.length() > 500
                        || category == null
                        || category.isBlank()
                        || category.length() > 100) {

                    redirectWithStatus(
                            request, response, "invalid");
                    return;
                }

                AssessmentQuestion question =
                        new AssessmentQuestion();

                question.setQuestionText(questionText.trim());
                question.setSkillCategory(category.trim());

                // QUESTION_ORDER is assigned by the DAO based on category.
                boolean added =
                        questionDAO.addQuestion(question);

                redirectWithStatus(
                        request,
                        response,
                        added ? "added" : "failed");

            } else if ("update".equals(action)) {

                int questionId =
                        Integer.parseInt(
                                request.getParameter("questionId"));

                int questionOrder =
                        Integer.parseInt(
                                request.getParameter("questionOrder"));

                String questionText =
                        request.getParameter("questionText");

                String category =
                        request.getParameter("skillCategory");

                if (questionId <= 0
                        || questionOrder <= 0
                        || questionText == null
                        || questionText.isBlank()
                        || questionText.length() > 500
                        || category == null
                        || category.isBlank()
                        || category.length() > 100) {

                    redirectWithStatus(
                            request, response, "invalid");
                    return;
                }

                AssessmentQuestion question =
                        new AssessmentQuestion();

                question.setQuestionId(questionId);
                question.setQuestionText(questionText.trim());
                question.setQuestionOrder(questionOrder);
                question.setSkillCategory(category.trim());

                boolean updated =
                        questionDAO.updateQuestion(question);

                redirectWithStatus(
                        request,
                        response,
                        updated ? "updated" : "failed");

            } else if ("deactivate".equals(action)) {

                int questionId =
                        Integer.parseInt(
                                request.getParameter("questionId"));

                if (questionId <= 0) {
                    redirectWithStatus(
                            request, response, "invalid");
                    return;
                }

                boolean updated =
                        questionDAO.setQuestionActive(
                                questionId, false);

                redirectWithStatus(
                        request,
                        response,
                        updated ? "deactivated" : "failed");

            } else if ("activate".equals(action)) {

                int questionId =
                        Integer.parseInt(
                                request.getParameter("questionId"));

                if (questionId <= 0) {
                    redirectWithStatus(
                            request, response, "invalid");
                    return;
                }

                boolean updated =
                        questionDAO.setQuestionActive(
                                questionId, true);

                redirectWithStatus(
                        request,
                        response,
                        updated ? "activated" : "failed");

            } else {

                redirectWithStatus(
                        request, response, "invalid");
            }

        } catch (NumberFormatException e) {

            redirectWithStatus(
                    request, response, "invalid");

        } catch (RuntimeException e) {

            getServletContext().log(
                    "Assessment question management action failed.",
                    e);

            redirectWithStatus(
                    request, response, "failed");
        }
    }
}
