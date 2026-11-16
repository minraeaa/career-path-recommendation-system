package com.careerpath.controller;

import com.careerpath.dao.AcademicDocumentDAO;
import com.careerpath.dao.AcademicResultDAO;
import com.careerpath.dao.DetailsFormDAO;
import com.careerpath.dao.StudentDAO;

import com.careerpath.model.AcademicDocument;
import com.careerpath.model.AcademicResult;
import com.careerpath.model.Student;

import com.careerpath.util.DBConnection;
import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet(urlPatterns = {"/student/profile", "/register"})
public class StudentProfileController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    // =====================================================
    // LOAD STUDENT PROFILE
    // URL: /student/profile
    // METHOD: GET
    // =====================================================

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        // A GET request to /register opens the registration page.
        if ("/register".equals(request.getServletPath())) {
            request.getRequestDispatcher("/register.jsp")
                   .forward(request, response);
            return;
        }

        // 1. CHECK SESSION
        HttpSession session = request.getSession(false);

        if (session == null
                || session.getAttribute("userId") == null) {

            response.sendRedirect(
                request.getContextPath() + "/student/login.jsp"
            );
            return;
        }

        // 2. CHECK ROLE
        String userRole =
                (String) session.getAttribute("userRole");

        if (!"student".equalsIgnoreCase(userRole)) {

            response.sendError(
                HttpServletResponse.SC_FORBIDDEN,
                "Student access only."
            );
            return;
        }

        // 3. GET USER ID
        int userId =
                ((Number) session.getAttribute("userId"))
                    .intValue();

        // 4. LOAD STUDENT PROFILE
        StudentDAO studentDAO = new StudentDAO();

        Student student =
                studentDAO.getStudentById(userId);

        if (student == null) {

            response.sendError(
                HttpServletResponse.SC_NOT_FOUND,
                "Student profile not found."
            );
            return;
        }

        // 5. LOAD ACADEMIC DOCUMENTS
        AcademicDocumentDAO documentDAO =
                new AcademicDocumentDAO();

        AcademicDocument transcriptDocument =
                documentDAO.getLatestDocumentByType(
                    userId, "TRANSCRIPT"
                );

        AcademicDocument resumeDocument =
                documentDAO.getLatestDocumentByType(
                    userId, "RESUME"
                );

        // 6. LOAD ACADEMIC RESULTS
        AcademicResultDAO academicResultDAO =
                new AcademicResultDAO();

        List<AcademicResult> academicResults =
                academicResultDAO.getResultsByUserId(userId);

        int completedCourses =
                academicResultDAO.countCompletedCourses(userId);

        // 7. LOAD DETAILS FORM INFORMATION
        DetailsFormDAO detailsFormDAO =
                new DetailsFormDAO();

        try {

            List<Map<String, Object>> projects =
                    detailsFormDAO.getProjects(userId);

            List<Map<String, Object>> technicalSkills =
                    detailsFormDAO.getSkills(userId, "TECHNICAL");

            List<Map<String, Object>> tools =
                    detailsFormDAO.getSkills(userId, "TOOL");

            List<Map<String, Object>> certifications =
                    detailsFormDAO.getAchievements(
                        userId, "CERTIFICATION"
                    );

            List<Map<String, Object>> experiences =
                    detailsFormDAO.getAchievements(
                        userId, "EXPERIENCE"
                    );

            request.setAttribute("projects", projects);
            request.setAttribute("technicalSkills", technicalSkills);
            request.setAttribute("tools", tools);
            request.setAttribute("certifications", certifications);
            request.setAttribute("experiences", experiences);

        } catch (SQLException ex) {

            throw new ServletException(
                "Unable to load Details Form information",
                ex
            );
        }

        // 8. SEND PROFILE DATA TO JSP
        request.setAttribute("student", student);
        request.setAttribute("transcriptDocument", transcriptDocument);
        request.setAttribute("resumeDocument", resumeDocument);
        request.setAttribute("academicResults", academicResults);
        request.setAttribute("completedCourses", completedCourses);

        // 9. PREVENT CACHE
        response.setHeader(
            "Cache-Control",
            "no-store, no-cache, must-revalidate, max-age=0"
        );

        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        // 10. OPEN PROFILE PAGE
        request.getRequestDispatcher(
            "/student/profileStudent.jsp"
        ).forward(request, response);
    }


    // =====================================================
    // REGISTER STUDENT OR GRADUATE
    // URL: /register
    // METHOD: POST
    // =====================================================

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String status = request.getParameter("status");
        String fullName = request.getParameter("fullName");
        String matricNo = request.getParameter("studentId");
        String semesterValue = request.getParameter("semester");
        String email = request.getParameter("email");
        String programme = request.getParameter("programme");
        String password = request.getParameter("password");
        String confirmPassword =
                request.getParameter("confirmPassword");

        // 1. BASIC VALIDATION
        if (isBlank(status)
                || isBlank(fullName)
                || isBlank(matricNo)
                || isBlank(email)
                || isBlank(programme)
                || isBlank(password)
                || isBlank(confirmPassword)) {

            showRegistrationError(
                request, response,
                "Please fill in all required fields."
            );
            return;
        }

        status = status.trim().toLowerCase();

        if (!status.equals("student")
                && !status.equals("graduate")) {

            showRegistrationError(
                request, response,
                "Invalid account type."
            );
            return;
        }

        if (!password.equals(confirmPassword)) {

            showRegistrationError(
                request, response,
                "Passwords do not match."
            );
            return;
        }

        if (password.length() < 8
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {

            showRegistrationError(
                request, response,
                "Password must be at least 8 characters "
                    + "and no more than 72 UTF-8 bytes."
            );
            return;
        }

        // 2. VALIDATE SEMESTER FOR STUDENTS
        Integer semester = null;

        if (status.equals("student")) {

            try {
                semester = Integer.parseInt(semesterValue);

                if (semester < 1 || semester > 12) {
                    throw new NumberFormatException();
                }

            } catch (NumberFormatException e) {

                showRegistrationError(
                    request, response,
                    "Please select a valid semester."
                );
                return;
            }
        }

        // 3. SQL STATEMENTS
        String checkSql =
            "SELECT USER_ID FROM USER_ACCOUNT "
                + "WHERE LOWER(EMAIL) = LOWER(?) "
                + "OR MATRIC_NO = ?";

        String insertUserSql =
            "INSERT INTO USER_ACCOUNT "
                + "(FULL_NAME, EMAIL, PASSWORD, PROGRAMME, MATRIC_NO) "
                + "VALUES (?, ?, ?, ?, ?)";

        String insertStudentSql =
            "INSERT INTO STUDENT (USER_ID, SEMESTER) "
                + "VALUES (?, ?)";

        String insertGraduateSql =
            "INSERT INTO GRADUATE (USER_ID, GRADUATE_YEAR) "
                + "VALUES (?, NULL)";

        // 4. HASH PASSWORD
        String passwordHash =
                BCrypt.hashpw(password, BCrypt.gensalt(12));

        // 5. INSERT ACCOUNT USING A TRANSACTION
        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                // CHECK FOR DUPLICATE EMAIL OR MATRIC NUMBER
                try (PreparedStatement ps =
                        con.prepareStatement(checkSql)) {

                    ps.setString(1, email.trim());
                    ps.setString(2, matricNo.trim());

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {

                            con.rollback();

                            showRegistrationError(
                                request, response,
                                "Email or matric number "
                                    + "is already registered."
                            );
                            return;
                        }
                    }
                }

                // INSERT USER ACCOUNT
                int userId;

                try (PreparedStatement ps =
                        con.prepareStatement(
                            insertUserSql,
                            Statement.RETURN_GENERATED_KEYS
                        )) {

                    ps.setString(1, fullName.trim());
                    ps.setString(2, email.trim());
                    ps.setString(3, passwordHash);
                    ps.setString(4, programme.trim());
                    ps.setString(5, matricNo.trim());

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                            "Unable to create user account."
                        );
                    }

                    try (ResultSet keys = ps.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException(
                                "Generated user ID is missing."
                            );
                        }

                        userId = keys.getInt(1);
                    }
                }

                // INSERT STUDENT OR GRADUATE RECORD
                if (status.equals("student")) {

                    try (PreparedStatement ps =
                            con.prepareStatement(insertStudentSql)) {

                        ps.setInt(1, userId);
                        ps.setInt(2, semester);
                        ps.executeUpdate();
                    }

                } else {

                    try (PreparedStatement ps =
                            con.prepareStatement(insertGraduateSql)) {

                        ps.setInt(1, userId);
                        ps.executeUpdate();
                    }
                }

                // SAVE BOTH RECORDS
                con.commit();

                response.sendRedirect(
                    request.getContextPath()
                        + "/student/login.jsp?registered=true"
                );

            } catch (SQLException e) {

                try {
                    con.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }

                throw e;
            }

        } catch (SQLException e) {

            getServletContext().log(
                "Registration database error", e
            );

            showRegistrationError(
                request, response,
                "Unable to register. Please try again."
            );
        }
    }


    // =====================================================
    // HELPER METHODS
    // =====================================================

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private void showRegistrationError(
            HttpServletRequest request,
            HttpServletResponse response,
            String message)
            throws ServletException, IOException {

        request.setAttribute("errorMessage", message);

        request.getRequestDispatcher("/register.jsp")
               .forward(request, response);
    }
}
