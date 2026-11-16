package com.careerpath.controller;

import com.careerpath.dao.SkillResultDAO;
import com.careerpath.dao.StudentDAO;
import com.careerpath.model.SkillResult;
import com.careerpath.model.Student;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/student/assessment/result")
public class AssessmentResultController
        extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session =
                request.getSession(false);

        if (session == null
                || session.getAttribute("userId") == null) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/login.jsp"
            );

            return;
        }


        int userId =
                (Integer) session.getAttribute(
                        "userId"
                );

        System.out.println("===== RESULT DEBUG =====");
System.out.println("Session USER_ID: " + userId);
System.out.println("Assessment ID parameter: "
        + request.getParameter("assessmentId"));


        String assessmentIdParam =
                request.getParameter(
                        "assessmentId"
                );


        if (assessmentIdParam == null) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/student/assessment"
            );

            return;
        }


        try {

            int assessmentId =
                    Integer.parseInt(
                            assessmentIdParam
                    );


            StudentDAO studentDAO =
                    new StudentDAO();

            Student student =
                    studentDAO.getStudentById(
                            userId
                    );


            SkillResultDAO skillResultDAO =
                    new SkillResultDAO();

            List<SkillResult> skillResults =
                    skillResultDAO
                    .getResultsByAssessmentId(
                            assessmentId,
                            userId
                    );

                    System.out.println("Skill results count: "
        + skillResults.size());


            if (skillResults.isEmpty()) {

    System.out.println(
        "RESULT ERROR: No skill results found."
    );

    System.out.println(
        "Assessment ID: " + assessmentId
    );

    System.out.println(
        "User ID: " + userId
    );

    response.sendError(
        HttpServletResponse.SC_NOT_FOUND,
        "No completed skill results found for this student and assessment."
    );

    return;
}

            SkillResult strongestSkill =
                    skillResults.get(0);


            for (SkillResult result
                    : skillResults) {

                if (result.getPercentageScore()
                        > strongestSkill
                        .getPercentageScore()) {

                    strongestSkill =
                            result;
                }
            }


            request.setAttribute(
                    "student",
                    student
            );

            request.setAttribute(
                    "assessmentId",
                    assessmentId
            );

            request.setAttribute(
                    "skillResults",
                    skillResults
            );

            request.setAttribute(
                    "strongestSkill",
                    strongestSkill
            );


            request.getRequestDispatcher(
                    "/student/assessmentResult.jsp"
            ).forward(
                    request,
                    response
            );


        } catch (NumberFormatException e) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/student/assessment"
            );
        }
    }
}