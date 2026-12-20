package com.careerpath.controller;

import com.careerpath.dao.CareerDAO;
import com.careerpath.model.Career;
import com.careerpath.service.CareerRankingService;
import com.careerpath.service.CareerRuleScoringService.RuleOutcome;
import com.careerpath.service.CareerRuleScoringService.ScoreReport;
import com.careerpath.util.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/** Dashboard: only data belonging to the logged-in user; no example scores or placeholder skills. */
@WebServlet("/student/dashboard")
public class StudentDashboardController extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final CareerDAO careerDAO = new CareerDAO();
    private final CareerRankingService careerRankingService = new CareerRankingService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute("accountId") instanceof Number)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }
        String role = String.valueOf(session.getAttribute("userRole"));
        if ("admin".equalsIgnoreCase(role)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        long accountId = ((Number) session.getAttribute("accountId")).longValue();
        if (accountId <= 0) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        DashboardData data = new DashboardData();
        try (Connection connection = DBConnection.getConnection()) {
            if (!loadAccount(connection, accountId, data)) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Account not found");
                return;
            }
            data.hasTranscript = hasTranscript(connection, accountId);
            loadLatestAssessment(connection, accountId, data);
            loadLatestProfileAnalysis(connection, accountId, data);
            loadSkillTypes(connection, accountId, data);
            loadCourseCounts(connection, accountId, data);
        } catch (SQLException ex) {
            throw new ServletException("Unable to load dashboard profile data", ex);
        }

        // Reuse exactly the same scoring engine as Career Recommendations.
        try {
            List<Career> careers = careerDAO.getAllCareers();
            CareerRankingService.RankingResult ranking = careerRankingService.rank(accountId, careers);
            data.rankingReady = ranking.isRankingReady();
            for (String note : ranking.getDiagnostics()) {
                getServletContext().log("Dashboard career scoring: " + note);
            }

            Map<Long, ScoreReport> scores = ranking.getScoresByCareerId();
            List<ScoreReport> completed = new ArrayList<>();
            for (ScoreReport report : scores.values()) {
                if (report.isComplete() && report.getSuitabilityPercent() != null
                        && Double.isFinite(report.getSuitabilityPercent())) {
                    completed.add(report);
                }
            }
            completed.sort(Comparator
                    .comparingDouble((ScoreReport r) -> r.getSuitabilityPercent()).reversed()
                    .thenComparingLong(ScoreReport::getCareerId));

            for (int i = 0; i < Math.min(3, completed.size()); i++) {
                ScoreReport report = completed.get(i);
                List<String> reported = new ArrayList<>();
                for (RuleOutcome outcome : report.getRuleOutcomes()) {
                    if ("REPORTED".equals(outcome.getStatus())
                            && reported.size() < 3
                            && !reported.contains(outcome.getRequirementName())) {
                        reported.add(outcome.getRequirementName());
                    }
                }
                data.topCareers.add(new CareerPreview(report.getCareerName(),
                        report.getSuitabilityPercent(), reported));
            }

            if (!completed.isEmpty()) {
                data.bestMatch = data.topCareers.get(0);
            }

        } catch (SQLException | IllegalStateException ex) {
            getServletContext().log("Career dashboard preview unavailable", ex);
        }

        request.setAttribute("dashboard", data);
        request.getRequestDispatcher("/student/dashboardStudent.jsp").forward(request, response);
    }

    private static boolean loadAccount(Connection con, long accountId, DashboardData d) throws SQLException {
        String sql = "SELECT FULL_NAME, CGPA FROM STUDENT WHERE USER_ID=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return false;
                d.fullName = rs.getString("FULL_NAME");
                Object cgpa = rs.getObject("CGPA");
                if (cgpa instanceof Number) {
                    double v = ((Number) cgpa).doubleValue();
                    if (v >= 0 && v <= 4) d.cgpa = v;
                }
                return true;
            }
        }
    }

    private static boolean hasTranscript(Connection con, long accountId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT 1 FROM ACADEMIC_DOCUMENT WHERE USER_ID=? "
                + "AND UPPER(DOCUMENT_TYPE)='TRANSCRIPT' LIMIT 1")) {
            ps.setLong(1, accountId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    private static void loadLatestAssessment(Connection con, long accountId, DashboardData d)
            throws SQLException {
        String sql = "SELECT TEAMWORK_SCORE, GOAL_SETTING_SCORE, TIME_MANAGE_SCORE, "
                + "EMOTIONAL_SCORE, SOCIAL_SCORE, LEADERSHIP_SCORE, "
                + "PROBLEM_SOLVE_SCORE, INTERPERSONAL_SCORE FROM SKILLS_ASSESSMENT "
                + "WHERE USER_ID=? AND ASSESSMENT_STATUS='COMPLETED' "
                + "ORDER BY ASSESSMENT_DATE DESC, ASSESSMENT_ID DESC LIMIT 1";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return;
                d.hasAssessment = true;
                String[][] categories = {
                    {"Teamwork", "TEAMWORK_SCORE"},
                    {"Goal Setting", "GOAL_SETTING_SCORE"},
                    {"Time Management", "TIME_MANAGE_SCORE"},
                    {"Emotional Skills", "EMOTIONAL_SCORE"},
                    {"Social Skills", "SOCIAL_SCORE"},
                    {"Leadership", "LEADERSHIP_SCORE"},
                    {"Problem Solving", "PROBLEM_SOLVE_SCORE"},
                    {"Interpersonal Skills", "INTERPERSONAL_SCORE"}
                };
                double total = 0;
                for (String[] category : categories) {
                    double average = rs.getDouble(category[1]);
                    if (!rs.wasNull() && average >= 1 && average <= 5) {
                        d.skills.add(new SkillPreview(category[0], average));
                        total += average;
                    }
                }
                if (!d.skills.isEmpty()) d.assessmentAverage = total / d.skills.size();
            }
        }
    }


    private static void loadLatestProfileAnalysis(Connection con, long accountId, DashboardData d)
            throws SQLException {
        String sql = "SELECT pa.STRENGTH, pa.WEAKNESS, c.CAREER_NAME, pa.ANALYSIS_DATE "
                + "FROM profile_analysis pa LEFT JOIN CAREER c ON pa.CAREER_ID=c.CAREER_ID "
                + "WHERE pa.USER_ID=? ORDER BY pa.ANALYSIS_DATE DESC, pa.ANALYSIS_ID DESC LIMIT 1";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    d.hasProfileAnalysis = true;
                    d.analysisCareerName = rs.getString("CAREER_NAME");
                    d.analysisStrengths = rs.getString("STRENGTH");
                    d.analysisWeaknesses = rs.getString("WEAKNESS");
                    d.analysisDate = rs.getTimestamp("ANALYSIS_DATE") == null
                            ? null : rs.getTimestamp("ANALYSIS_DATE").toString();
                }
            }
        }
    }

    private static void loadSkillTypes(Connection con, long accountId, DashboardData d) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT SKILL_TYPE, COUNT(*) AS N FROM USER_SKILL WHERE USER_ID=? GROUP BY SKILL_TYPE")) {
            ps.setLong(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if ("TECHNICAL".equalsIgnoreCase(rs.getString("SKILL_TYPE"))) {
                        d.hasTechnicalSkills = rs.getInt("N") > 0;
                    } else if ("TOOL".equalsIgnoreCase(rs.getString("SKILL_TYPE"))) {
                        d.hasTools = rs.getInt("N") > 0;
                    }
                }
            }
        }
    }

    private static void loadCourseCounts(Connection con, long accountId, DashboardData d) throws SQLException {
        String sql = "SELECT SEMESTER, COUNT(*) AS COURSE_COUNT FROM ACADEMIC_RESULT "
                + "WHERE USER_ID=? AND SEMESTER IS NOT NULL AND SEMESTER>0 "
                + "GROUP BY SEMESTER ORDER BY SEMESTER";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    d.semesters.add(new SemesterPreview(rs.getInt("SEMESTER"), rs.getInt("COURSE_COUNT")));
                }
            }
        }
    }

    // Simple read-only view models for JSP; no synthetic scores or example content.
    public static final class DashboardData {
        public String fullName;
        public Double cgpa;
        public boolean hasTranscript;
        public boolean hasAssessment;
        public boolean hasProfileAnalysis;
        public String analysisCareerName;
        public String analysisStrengths;
        public String analysisWeaknesses;
        public String analysisDate;
        public boolean hasTechnicalSkills;
        public boolean hasTools;
        public Double assessmentAverage;
        public boolean rankingReady;
        public CareerPreview bestMatch;
        public final List<CareerPreview> topCareers = new ArrayList<>();
        public final List<SkillPreview> skills = new ArrayList<>();
        public final List<SemesterPreview> semesters = new ArrayList<>();
        public boolean isProfileReadyForScoring() {
            return cgpa != null && hasAssessment && hasTechnicalSkills && hasTools;
        }
    }
    public static final class CareerPreview {
        public final String name;
        public final double score;
        public final List<String> matchedSkills;
        CareerPreview(String name, double score, List<String> matchedSkills) {
            this.name = name; this.score = score; this.matchedSkills = matchedSkills;
        }
    }
    public static final class SkillPreview {
        public final String name;
        public final double average;
        public final double percentOfMax;
        SkillPreview(String name, double average) {
            this.name = name; this.average = average; this.percentOfMax = average / 5.0 * 100.0;
        }
    }
    public static final class SemesterPreview {
        public final int semester;
        public final int count;
        SemesterPreview(int semester, int count) { this.semester = semester; this.count = count; }
    }
}
