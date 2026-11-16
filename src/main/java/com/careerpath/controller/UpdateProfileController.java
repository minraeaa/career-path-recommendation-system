package com.careerpath.controller;

import com.careerpath.dao.StudentDAO;
import com.careerpath.dao.UserDAO;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/student/updateProfile")
public class UpdateProfileController
        extends HttpServlet {

    private static final long serialVersionUID = 1L;


    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");


        // =========================================
        // CHECK SESSION
        // =========================================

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


        // =========================================
        // CHECK ROLE
        // =========================================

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


        // =========================================
        // GET USER ID
        // =========================================

        int userId =
                (Integer) session.getAttribute(
                        "userId"
                );


        // =========================================
        // GET FORM DATA
        // =========================================

        String fullName =
                request.getParameter(
                        "fullName"
                );

        String email =
                request.getParameter(
                        "email"
                );

        String semesterValue =
                request.getParameter(
                        "semester"
                );


        // =========================================
        // VALIDATION
        // =========================================

        if (fullName == null
                || fullName.trim().isEmpty()
                || email == null
                || email.trim().isEmpty()
                || semesterValue == null
                || semesterValue.trim().isEmpty()) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/student/profile?error=invalid"
            );

            return;
        }


        int semester;


        try {

            semester =
                    Integer.parseInt(
                            semesterValue
                    );

        } catch (NumberFormatException e) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/student/profile?error=semester"
            );

            return;
        }


        // Semester validation
        if (semester < 1 || semester > 6) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/student/profile?error=semester"
            );

            return;
        }


        // =========================================
        // UPDATE USER ACCOUNT
        // =========================================

        UserDAO userDAO =
                new UserDAO();


        boolean userUpdated =
                userDAO.updateUserProfile(
                        userId,
                        fullName.trim(),
                        email.trim()
                );


        // =========================================
        // UPDATE STUDENT
        // =========================================

        StudentDAO studentDAO =
                new StudentDAO();


        boolean studentUpdated =
                studentDAO.updateSemester(
                        userId,
                        semester
                );


        // =========================================
        // RESULT
        // =========================================

        if (userUpdated && studentUpdated) {


            // Update session values
            session.setAttribute(
                    "userName",
                    fullName.trim()
            );


            session.setAttribute(
                    "userEmail",
                    email.trim()
            );


            response.sendRedirect(
                    request.getContextPath()
                    + "/student/profile?updated=true"
            );


        } else {

            response.sendRedirect(
                    request.getContextPath()
                    + "/student/profile?error=update"
            );
        }
    }
}