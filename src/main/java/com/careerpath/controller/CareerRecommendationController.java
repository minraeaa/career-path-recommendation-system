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
import java.util.UUID;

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


    // =====================================================
    // CHECK STUDENT LOGIN
    // =====================================================

    private HttpSession requireStudent(
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        HttpSession session = request.getSession(false);

        if (session == null
                || session.getAttribute("userId") == null) {

            response.sendRedirect(
                request.getContextPath() + "/student/login.jsp"
            );

            return null;
        }

        String role = String.valueOf(
            session.getAttribute("userRole")
        );

        if (!"student".equalsIgnoreCase(role)) {

            response.sendError(
                HttpServletResponse.SC_FORBIDDEN,
                "Student access only."
            );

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

        Object userIdObject = session.getAttribute("userId");

        if (!(userIdObject instanceof Number)) {
            return;
        }

        int userId = ((Number) userIdObject).intValue();

        try {

            ScoreReport report =
                scoringService.scoreSoftwareDeveloper(userId);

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

        Object userIdObject = session.getAttribute("userId");

        if (!(userIdObject instanceof Number)) {
            response.sendRedirect(
                request.getContextPath() + "/student/login.jsp"
            );
            return;
        }

        int userId = ((Number) userIdObject).intValue();

        StudentDAO studentDAO = new StudentDAO();

        Student student = studentDAO.getStudentById(userId);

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

            if (session.getAttribute("careerCsrfToken") == null) {

                session.setAttribute(
                    "careerCsrfToken",
                    UUID.randomUUID().toString()
                );
            }

            request.setAttribute("careers", careers);

            request.setAttribute(
                "selectedCareerId",
                session.getAttribute("selectedCareerId")
            );

            loadSoftwareDeveloperScore(request, session);

            // Calculate career scores and ranking.
            CareerRankingService.RankingResult ranking =
                rankingService.rank(userId, careers);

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
                        userId,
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
    // SELECT TARGET CAREER
    // POST /student/career-recommendations
    // =====================================================

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = requireStudent(request, response);

        if (session == null) {
            return;
        }

        request.setCharacterEncoding("UTF-8");

        String expectedToken = (String)
            session.getAttribute("careerCsrfToken");

        String submittedToken =
            request.getParameter("csrfToken");

        if (expectedToken == null
                || !expectedToken.equals(submittedToken)) {

            response.sendError(
                HttpServletResponse.SC_FORBIDDEN,
                "Invalid form token. Reload and retry."
            );

            return;
        }

        try {

            int careerId = Integer.parseInt(
                request.getParameter("careerId")
            );

            if (!careerDAO.exists(careerId)) {

                response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Unknown career."
                );

                return;
            }

            // Keep the selected career in the session,
            // matching the existing implementation.
            session.setAttribute(
                "selectedCareerId",
                careerId
            );

            response.sendRedirect(
                request.getContextPath()
                    + "/student/career-recommendations?saved=1"
            );

        } catch (NumberFormatException e) {

            response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Invalid career ID."
            );

        } catch (SQLException e) {

            throw new ServletException(
                "Unable to validate selected career.",
                e
            );
        }
    }
}
