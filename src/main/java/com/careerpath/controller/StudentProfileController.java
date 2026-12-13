package com.careerpath.controller;

import com.careerpath.dao.AcademicDocumentDAO;
import com.careerpath.dao.AcademicResultDAO;
import com.careerpath.dao.ActiveStudentDAO;
import com.careerpath.dao.AssessmentDAO;
import com.careerpath.dao.DetailsFormDAO;
import com.careerpath.dao.GraduateDAO;
import com.careerpath.dao.SkillResultDAO;
import com.careerpath.dao.StudentDAO;

import com.careerpath.model.AcademicDocument;
import com.careerpath.model.AcademicResult;
import com.careerpath.model.ActiveStudent;
import com.careerpath.model.Graduate;
import com.careerpath.model.SkillResult;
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
import java.time.Year;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet(urlPatterns = {
    "/student/profile",
    "/student/updateProfile",
    "/register"
})
public class StudentProfileController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final StudentDAO studentDAO = new StudentDAO();
    private final ActiveStudentDAO activeStudentDAO = new ActiveStudentDAO();
    private final GraduateDAO graduateDAO = new GraduateDAO();

    // =====================================================
    // GET: PROFILE PAGE OR REGISTRATION PAGE
    // =====================================================
    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        if ("/register".equals(request.getServletPath())) {
            request.getRequestDispatcher("/register.jsp")
                   .forward(request, response);
            return;
        }

        HttpSession session = request.getSession(false);

        if (session == null || !(session.getAttribute("accountId") instanceof Number)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String userRole = normalizeRole((String) session.getAttribute("userRole"));
        if (!"student".equals(userRole) && !"graduate".equals(userRole)
                && !"active_student".equals(userRole)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Student or graduate access only.");
            return;
        }

        long accountId = ((Number) session.getAttribute("accountId")).longValue();

        Student student = studentDAO.getStudentById(accountId);
        if (student == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Profile not found.");
            return;
        }

        // The child table determines which academic profile belongs to this account.
        ActiveStudent activeStudent = activeStudentDAO.getByAccountId(accountId);
        Graduate graduate = graduateDAO.getGraduateById(accountId);

        boolean hasActiveRecord = activeStudent != null;
        boolean hasGraduateRecord = graduate != null;

        if (hasActiveRecord == hasGraduateRecord) {
            // Both true means conflicting child records; both false means missing child record.
            getServletContext().log(
                "Invalid profile child records for USER_ID=" + accountId
            );
            response.sendError(
                HttpServletResponse.SC_NOT_FOUND,
                "The account must have exactly one active-student or graduate profile."
            );
            return;
        }

        if (hasGraduateRecord && !"graduate".equals(userRole)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Graduate account role mismatch.");
            return;
        }

        if (hasActiveRecord
                && !("student".equals(userRole) || "active_student".equals(userRole))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Active-student account role mismatch.");
            return;
        }

        // Load documents.
        AcademicDocumentDAO documentDAO = new AcademicDocumentDAO();

        AcademicDocument transcriptDocument =
                documentDAO.getLatestDocumentByType(accountId, "TRANSCRIPT");

        AcademicDocument resumeDocument =
                documentDAO.getLatestDocumentByType(accountId, "RESUME");

        // Load academic results.
        AcademicResultDAO academicResultDAO = new AcademicResultDAO();

        List<AcademicResult> academicResults =
                academicResultDAO.getResultsByAccountId(accountId);

        int completedCourses =
                academicResultDAO.countCompletedCourses(accountId);

        
// Load the latest completed LSAS assessment.
AssessmentDAO assessmentDAO = new AssessmentDAO();
SkillResultDAO skillResultDAO = new SkillResultDAO();

Integer latestAssessmentId =
        assessmentDAO.getLatestCompletedAssessmentId(accountId);

List<SkillResult> skillResults = Collections.emptyList();

if (latestAssessmentId != null) {
    skillResults = skillResultDAO.getResultsByAssessmentId(
            latestAssessmentId,
            accountId
    );
}

// Determine whether the basic profile information is complete.
boolean basicInformationComplete =
        student.getFullName() != null
        && !student.getFullName().trim().isEmpty()
        && student.getEmail() != null
        && !student.getEmail().trim().isEmpty()
        && student.getProgramme() != null
        && !student.getProgramme().trim().isEmpty();

Integer savedGraduateYear = hasGraduateRecord ? graduate.getGraduateYear() : null;

boolean academicInformationComplete = hasGraduateRecord
        ? savedGraduateYear != null && savedGraduateYear > 0
        : activeStudent.getSemester() > 0;

boolean profileComplete =
        basicInformationComplete && academicInformationComplete;


        // Load details form information.
        DetailsFormDAO detailsFormDAO = new DetailsFormDAO();

        try {
            List<Map<String, Object>> projects =
                    detailsFormDAO.getProjects(accountId);

            List<Map<String, Object>> technicalSkills =
                    detailsFormDAO.getSkills(accountId, "TECHNICAL");

            List<Map<String, Object>> tools =
                    detailsFormDAO.getSkills(accountId, "TOOL");

            List<Map<String, Object>> certifications =
                    detailsFormDAO.getAchievements(accountId, "CERTIFICATION");

            List<Map<String, Object>> experiences =
                    detailsFormDAO.getAchievements(accountId, "EXPERIENCE");

            request.setAttribute("projects", projects);
            request.setAttribute("technicalSkills", technicalSkills);
            request.setAttribute("tools", tools);
            request.setAttribute("certifications", certifications);
            request.setAttribute("experiences", experiences);

        } catch (SQLException ex) {
            throw new ServletException("Unable to load Details Form information", ex);
        }

        request.setAttribute("student", student);
        request.setAttribute("activeStudent", activeStudent);
        request.setAttribute("graduate", graduate);
        request.setAttribute("profileType", hasGraduateRecord ? "GRADUATE" : "ACTIVE_STUDENT");

        request.setAttribute("transcriptDocument", transcriptDocument);
        request.setAttribute("resumeDocument", resumeDocument);
        request.setAttribute("academicResults", academicResults);
        request.setAttribute("completedCourses", completedCourses);

        request.setAttribute("skillResults", skillResults);

        request.setAttribute("latestAssessmentId", latestAssessmentId);
        
        request.setAttribute("profileComplete", profileComplete);

        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        String profilePage = hasGraduateRecord
        ? "/student/graduateProfile.jsp"
        : "/student/profileStudent.jsp";

request.getRequestDispatcher(profilePage)
       .forward(request, response);
    }

    // =====================================================
    // POST: REGISTRATION OR PROFILE UPDATE
    // =====================================================
    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        if ("/register".equals(request.getServletPath())) {
            handleRegistration(request, response);
        } else if ("/student/updateProfile".equals(request.getServletPath())) {
            handleProfileUpdate(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    // =====================================================
    // UPDATE ACTIVE STUDENT OR GRADUATE PROFILE
    // =====================================================
    private void handleProfileUpdate(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || !(session.getAttribute("accountId") instanceof Number)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String userRole = normalizeRole((String) session.getAttribute("userRole"));
        if (!"student".equals(userRole) && !"graduate".equals(userRole)
                && !"active_student".equals(userRole)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Student or graduate access only.");
            return;
        }

        long accountId = ((Number) session.getAttribute("accountId")).longValue();

        String fullName = trimToNull(request.getParameter("fullName"));
        String email = trimToNull(request.getParameter("email"));

        if (fullName == null || email == null) {
            redirectProfileError(request, response, "invalid");
            return;
        }

        // Determine the account type from its actual child-table record.
        boolean isActiveStudent = activeStudentDAO.isStudent(accountId);
        boolean isGraduate = graduateDAO.isGraduate(accountId);

        if (isActiveStudent == isGraduate) {
            getServletContext().log(
                "Invalid profile child records during update for USER_ID=" + accountId
            );
            redirectProfileError(request, response, "profile");
            return;
        }

        Integer semester = null;
        Integer graduateYear = null;

        if (isActiveStudent) {
            if (!("student".equals(userRole) || "active_student".equals(userRole))) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Active-student account role mismatch.");
                return;
            }

            String semesterValue = trimToNull(request.getParameter("semester"));
            try {
                semester = Integer.valueOf(semesterValue);
            } catch (Exception ex) {
                redirectProfileError(request, response, "semester");
                return;
            }

            // Keep the same 1-12 range used by the registration controller.
            if (semester < 1 || semester > 12) {
                redirectProfileError(request, response, "semester");
                return;
            }

        } else {
            if (!"graduate".equals(userRole)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Graduate account role mismatch.");
                return;
            }

            String graduateYearValue = trimToNull(request.getParameter("graduateYear"));
            try {
                graduateYear = Integer.valueOf(graduateYearValue);
            } catch (Exception ex) {
                redirectProfileError(request, response, "graduateYear");
                return;
            }

            int currentYear = Year.now().getValue();
            if (graduateYear < 1900 || graduateYear > currentYear) {
                redirectProfileError(request, response, "graduateYear");
                return;
            }
        }

        boolean updated = studentDAO.updateProfile(
                accountId,
                fullName,
                email,
                semester,
                graduateYear,
                isGraduate
        );

        if (!updated) {
            redirectProfileError(request, response, "update");
            return;
        }

        session.setAttribute("userName", fullName);
        session.setAttribute("userEmail", email);

        response.sendRedirect(
            request.getContextPath() + "/student/profile?updated=true"
        );
    }

    // =====================================================
    // REGISTRATION
    // =====================================================
    private void handleRegistration(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String status = trimToNull(request.getParameter("status"));
        String fullName = trimToNull(request.getParameter("fullName"));
        String matricNo = trimToNull(request.getParameter("matricNo"));
        String semesterValue = trimToNull(request.getParameter("semester"));
        String graduateYearValue = trimToNull(request.getParameter("graduateYear"));
        String email = trimToNull(request.getParameter("email"));
        String programme = trimToNull(request.getParameter("programme"));
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        if (status == null || fullName == null || email == null
                || programme == null || isBlank(password) || isBlank(confirmPassword)) {
            showRegistrationError(request, response, "Please fill in all required fields.");
            return;
        }

        status = status.toLowerCase();

        if (!"student".equals(status) && !"graduate".equals(status)) {
            showRegistrationError(request, response, "Invalid account type.");
            return;
        }

        if ("student".equals(status) && matricNo == null) {
            showRegistrationError(request, response, "Please enter your matric number.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showRegistrationError(request, response, "Passwords do not match.");
            return;
        }

        if (password.length() < 8
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            showRegistrationError(
                request, response,
                "Password must be at least 8 characters and no more than 72 UTF-8 bytes."
            );
            return;
        }

        Integer semester = null;
        Integer graduateYear = null;

        if ("student".equals(status)) {
            try {
                semester = Integer.valueOf(semesterValue);
            } catch (Exception ex) {
                showRegistrationError(request, response, "Please select a valid semester.");
                return;
            }

            if (semester < 1 || semester > 12) {
                showRegistrationError(request, response, "Please select a valid semester.");
                return;
            }
        } else {
            try {
                graduateYear = Integer.valueOf(graduateYearValue);
            } catch (Exception ex) {
                showRegistrationError(request, response, "Please enter your graduation year.");
                return;
            }

            int currentYear = Year.now().getValue();
            if (graduateYear < 1900 || graduateYear > currentYear) {
                showRegistrationError(
                    request, response,
                    "Graduation year must be between 1900 and " + currentYear + "."
                );
                return;
            }
        }

        String checkSql =
            "SELECT USER_ID FROM STUDENT "
            + "WHERE LOWER(EMAIL) = LOWER(?) "
            + "OR (? IS NOT NULL AND UPPER(MATRIC_NO) = UPPER(?))";

        // MATRIC_NO belongs to STUDENT in the supplied database structure.
        String insertStudentAccountSql =
            "INSERT INTO STUDENT "
            + "(FULL_NAME, EMAIL, PASSWORD, PROGRAMME, MATRIC_NO) "
            + "VALUES (?, ?, ?, ?, ?)";

        // ACTIVE_STUDENT contains only USER_ID and SEMESTER.
        String insertActiveStudentSql =
            "INSERT INTO ACTIVE_STUDENT (USER_ID, SEMESTER) VALUES (?, ?)";

        String insertGraduateSql =
            "INSERT INTO GRADUATE (USER_ID, GRADUATE_YEAR) VALUES (?, ?)";

        String passwordHash = BCrypt.hashpw(password, BCrypt.gensalt(12));

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                try (PreparedStatement ps = con.prepareStatement(checkSql)) {
                    ps.setString(1, email);
                    ps.setString(2, "student".equals(status) ? matricNo : null);
                    ps.setString(3, "student".equals(status) ? matricNo : null);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            con.rollback();
                            showRegistrationError(
                                request, response,
                                "Email or matric number is already registered."
                            );
                            return;
                        }
                    }
                }

                long accountId;

                try (PreparedStatement ps = con.prepareStatement(
                        insertStudentAccountSql,
                        Statement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, fullName);
                    ps.setString(2, email);
                    ps.setString(3, passwordHash);
                    ps.setString(4, programme);
                    ps.setString(5, "student".equals(status) ? matricNo : null);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("Unable to create user account.");
                    }

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Generated user ID is missing.");
                        }
                        accountId = keys.getInt(1);
                    }
                }

                if ("student".equals(status)) {
                    try (PreparedStatement ps = con.prepareStatement(insertActiveStudentSql)) {
                        ps.setLong(1, accountId);
                        ps.setInt(2, semester);
                        ps.executeUpdate();
                    }
                } else {
                    try (PreparedStatement ps = con.prepareStatement(insertGraduateSql)) {
                        ps.setLong(1, accountId);
                        ps.setInt(2, graduateYear);
                        ps.executeUpdate();
                    }
                }

                con.commit();

                response.sendRedirect(
                    request.getContextPath() + "/login.jsp?registered=true"
                );

            } catch (SQLException ex) {
                try {
                    con.rollback();
                } catch (SQLException rollbackException) {
                    ex.addSuppressed(rollbackException);
                }
                throw ex;
            }

        } catch (SQLException ex) {
            getServletContext().log("Registration database error", ex);
            showRegistrationError(request, response, "Unable to register. Please try again.");
        }
    }

    // =====================================================
    // HELPERS
    // =====================================================
    private String normalizeRole(String role) {
        return role == null ? "" : role.trim().toLowerCase().replace('-', '_').replace(' ', '_');
    }

    private String trimToNull(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private void redirectProfileError(
            HttpServletRequest request,
            HttpServletResponse response,
            String error)
            throws IOException {
        response.sendRedirect(
            request.getContextPath() + "/student/profile?error=" + error
        );
    }

    private void showRegistrationError(
            HttpServletRequest request,
            HttpServletResponse response,
            String message)
            throws ServletException, IOException {
        request.setAttribute("errorMessage", message);
        request.getRequestDispatcher("/register.jsp").forward(request, response);
    }
}
