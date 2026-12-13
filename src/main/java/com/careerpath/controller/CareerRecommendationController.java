package com.careerpath.controller;

import com.careerpath.service.CareerRuleScoringService;
import com.careerpath.service.CareerRuleScoringService.ScoreReport;
import com.careerpath.dao.CareerDAO;
import com.careerpath.dao.CareerRecommendationDAO;
import com.careerpath.model.Career;
import com.careerpath.model.CareerRecommendation;
import com.careerpath.dao.StudentDAO;
import com.careerpath.model.Student;
import com.careerpath.service.CareerRankingService;
import com.careerpath.service.CareerReportService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.nio.file.Path;
import java.nio.file.Paths;

@WebServlet("/student/career-recommendations")
public class CareerRecommendationController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final CareerDAO careerDAO = new CareerDAO();

    private final CareerRecommendationDAO recommendationDAO =
        new CareerRecommendationDAO();

    private final CareerRuleScoringService scoringService =
        new CareerRuleScoringService();

    private final CareerRankingService rankingService =
        new CareerRankingService();

    private final CareerReportService reportService =
        new CareerReportService();


    // =====================================================
    // CHECK STUDENT LOGIN
    // =====================================================
       
private HttpSession requireStudent(
        HttpServletRequest request,
        HttpServletResponse response) throws IOException {

    HttpSession session = request.getSession(false);

    if (session == null || session.getAttribute("accountId") == null) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return null;
    }

    String userRole = (String) session.getAttribute("userRole");

    if (!"student".equalsIgnoreCase(userRole)
            && !"graduate".equalsIgnoreCase(userRole)) {
        response.sendError(HttpServletResponse.SC_FORBIDDEN);
        return null;
    }

    return session;
}

    // =====================================================
    // LOAD SOFTWARE DEVELOPER SCORE
    // =====================================================

    private void loadSoftwareDeveloperScore(
            HttpServletRequest request,
            HttpSession session) {

        Object accountIdObject = session.getAttribute("accountId");

        if (!(accountIdObject instanceof Number)) {
            return;
        }

        long accountId = ((Number) accountIdObject).longValue();

        try {

            ScoreReport report =
                scoringService.scoreSoftwareDeveloper(accountId);

            request.setAttribute(
                "softwareDeveloperScore",
                report
            );

        } catch (SQLException
                | IllegalStateException
                | IllegalArgumentException ex) {

            getServletContext().log(
                "Unable to calculate Software Developer score",
                ex
            );
        }
    }


    // =====================================================
    // DISPLAY CAREER RECOMMENDATIONS
    // GET /student/career-recommendations
    // =====================================================

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = requireStudent(request, response);

        if (session == null) {
            return;
        }

        Object accountIdObject = session.getAttribute("accountId");

        if (!(accountIdObject instanceof Number)) {
            response.sendRedirect(
                request.getContextPath() + "/student/login.jsp"
            );
            return;
        }

        long accountId = ((Number) accountIdObject).longValue();

        StudentDAO studentDAO = new StudentDAO();

        Student student = studentDAO.getStudentById(accountId);

        if (student == null) {

            response.sendError(
                HttpServletResponse.SC_NOT_FOUND,
                "Student not found."
            );

            return;
        }

        request.setAttribute("student", student);

        try {

            List<Career> careers = careerDAO.getAllCareers();

            request.setAttribute("careers", careers);

            loadSoftwareDeveloperScore(request, session);

            // Calculate career scores and ranking.
            CareerRankingService.RankingResult ranking =
                rankingService.rank(accountId, careers);

            // Save a historical snapshot when ranking is ready.
            if (ranking.isRankingReady()) {

                List<CareerRecommendation> recommendations =
                    new ArrayList<>();

                Map<Long, ScoreReport> scores =
                    ranking.getScoresByCareerId();

                Map<Long, Integer> ranks =
                    ranking.getRanksByCareerId();

                for (Career career : ranking.getOrderedCareers()) {

                    long careerId = career.getCareerId();

                    ScoreReport score = scores.get(careerId);
                    Integer rank = ranks.get(careerId);

                    if (score == null || rank == null) {
                        continue;
                    }

                    CareerRecommendation recommendation =
                        new CareerRecommendation();

                    recommendation.setCareerId(Math.toIntExact(careerId));

                    recommendation.setSuitabilityScore(
                        score.getSuitabilityPercent()
                    );

                    recommendation.setRanking(rank);

                    recommendations.add(recommendation);
                }

                if (!recommendations.isEmpty()) {

                    // DAO creates recommendation_run first,
                    // then saves all recommendations with its RUN_ID.
                    long runId = recommendationDAO.saveSnapshot(
                        accountId,
                        recommendations
                    );

                    request.setAttribute(
                        "recommendationRunId",
                        runId
                    );
                }
            }

            request.setAttribute(
                "careers",
                ranking.getOrderedCareers()
            );

            request.setAttribute(
                "scoresByCareerId",
                ranking.getScoresByCareerId()
            );

            request.setAttribute(
                "ranksByCareerId",
                ranking.getRanksByCareerId()
            );

            request.setAttribute(
                "rankingReady",
                ranking.isRankingReady()
            );

            System.out.println(
                "Career scores calculated: "
                    + ranking.getScoresByCareerId().size()
            );

            System.out.println(
                "Ranking ready: "
                    + ranking.isRankingReady()
            );

            for (String note : ranking.getDiagnostics()) {
                System.out.println("Ranking diagnostic: " + note);
                getServletContext().log("Career ranking: " + note);
            }

            request.getRequestDispatcher(
                "/student/careerRecommendation.jsp"
            ).forward(request, response);

        } catch (SQLException e) {

            getServletContext().log(
                "Unable to load or save career recommendations.",
                e
            );

            throw new ServletException(
                "Unable to load or save career recommendations.",
                e
            );
        }
    }


    // =====================================================
    // GENERATE CAREER REPORTS
    // POST /student/career-recommendations
    // =====================================================

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = requireStudent(request, response);
        if (session == null) return;

        Object accountIdObject = session.getAttribute("accountId");
        if (!(accountIdObject instanceof Number)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        long accountId = ((Number) accountIdObject).longValue();

        try {
            Student student = new StudentDAO().getStudentById(accountId);
            if (student == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Student not found.");
                return;
            }

            List<Career> careers = careerDAO.getAllCareers();
            CareerRankingService.RankingResult ranking = rankingService.rank(accountId, careers);

            if (!ranking.isRankingReady()) {
                response.sendError(HttpServletResponse.SC_CONFLICT,
                    "Complete the required profile information and assessments before generating career reports.");
                return;
            }

            List<CareerRecommendation> recommendations = new ArrayList<>();
            Map<Long, ScoreReport> scores = ranking.getScoresByCareerId();
            Map<Long, Integer> ranks = ranking.getRanksByCareerId();

            for (Career career : ranking.getOrderedCareers()) {
                long careerId = career.getCareerId();
                ScoreReport score = scores.get(careerId);
                Integer rank = ranks.get(careerId);
                if (score == null || rank == null || score.getSuitabilityPercent() == null) continue;

                CareerRecommendation item = new CareerRecommendation();
                item.setCareerId(Math.toIntExact(careerId));
                item.setSuitabilityScore(score.getSuitabilityPercent());
                item.setRanking(rank);
                recommendations.add(item);
            }

            if (recommendations.isEmpty()) {
                response.sendError(HttpServletResponse.SC_CONFLICT,
                    "No complete career recommendation results are available.");
                return;
            }

            // This returns the matching existing RUN_ID when the snapshot is unchanged.
            long runId = recommendationDAO.saveSnapshot(accountId, recommendations);

            // Files are stored outside the deployed web application.
            String configuredDirectory = System.getenv("CPRS_REPORT_DIR");
            Path reportDirectory;
            if (configuredDirectory != null && !configuredDirectory.isBlank()) {
                reportDirectory = Paths.get(configuredDirectory);
            } else {
                String base = System.getProperty("catalina.base");
                if (base == null || base.isBlank()) base = System.getProperty("user.home");
                reportDirectory = Paths.get(base, "cprs-reports");
            }

            List<com.careerpath.model.CareerReport> generated =
                reportService.generateAllReports(student, ranking, runId, reportDirectory);

            response.sendRedirect(request.getContextPath()
                + "/student/career-recommendations?reportsGenerated=" + generated.size());

        } catch (SQLException ex) {
            getServletContext().log("Unable to prepare recommendation snapshot for report generation.", ex);
            throw new ServletException("Unable to generate career reports.", ex);
        } catch (Exception ex) {
            getServletContext().log("Career report generation failed.", ex);
            throw new ServletException("Unable to generate career reports.", ex);
        }
    }

}
