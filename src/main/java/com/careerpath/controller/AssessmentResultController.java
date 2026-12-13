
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
public class AssessmentResultController extends HttpServlet {

    private static final long serialVersionUID = 1L;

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

        // GET ASSESSMENT ID

        String assessmentIdParam =
                request.getParameter("assessmentId");

        if (assessmentIdParam == null
                || assessmentIdParam.trim().isEmpty()) {

            response.sendRedirect(
                    request.getContextPath() + "/student/assessment"
            );
            return;
        }

        try {

            int assessmentId =
                    Integer.parseInt(assessmentIdParam);

            // LOAD SHARED PROFILE
            // Do not require an ACTIVE_STUDENT record.
            // Graduates also have their parent record in STUDENT.

            StudentDAO studentDAO = new StudentDAO();

            Student student =
                    studentDAO.getStudentById(accountId);

            if (student == null) {

                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "User profile not found."
                );
                return;
            }

            // LOAD SKILL RESULTS

            SkillResultDAO skillResultDAO =
                    new SkillResultDAO();

            List<SkillResult> skillResults =
                    skillResultDAO.getResultsByAssessmentId(
                            assessmentId,
                            accountId
                    );

            if (skillResults == null || skillResults.isEmpty()) {

                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "No completed skill results found for this assessment."
                );
                return;
            }

            // FIND STRONGEST SKILL

            SkillResult strongestSkill = skillResults.get(0);

            for (SkillResult result : skillResults) {

                if (result.getPercentageScore()
                        > strongestSkill.getPercentageScore()) {

                    strongestSkill = result;
                }
            }

            // SEND DATA TO JSP

            request.setAttribute("student", student);
            request.setAttribute("assessmentId", assessmentId);
            request.setAttribute("skillResults", skillResults);
            request.setAttribute("strongestSkill", strongestSkill);

            request.getRequestDispatcher(
                    "/student/assessmentResult.jsp"
            ).forward(request, response);

        } catch (NumberFormatException e) {

            response.sendRedirect(
                    request.getContextPath() + "/student/assessment"
            );
        }
    }
}
