package com.careerpath.controller;

import com.careerpath.dao.CareerDAO;
import com.careerpath.dao.CareerRecommendationDAO;
import com.careerpath.dao.StudentDAO;
import com.careerpath.model.Career;
import com.careerpath.model.CareerRecommendation;
import com.careerpath.model.Student;
import com.careerpath.service.CareerRankingService;
import com.careerpath.service.CareerReportService;
import com.careerpath.service.CareerRuleScoringService.ScoreReport;
import com.careerpath.util.CareerReportStorage;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;

@WebServlet("/student/generate-career-report")
public class GenerateCareerReportController extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final CareerDAO careerDAO = new CareerDAO();
    private final StudentDAO studentDAO = new StudentDAO();
    private final CareerRecommendationDAO recommendationDAO = new CareerRecommendationDAO();
    private final CareerRankingService rankingService = new CareerRankingService();
    private final CareerReportService reportService = new CareerReportService();

    private HttpSession requireStudent(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute("accountId") instanceof Number)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return null;
        }
        String role = String.valueOf(session.getAttribute("userRole"));
        if (!"student".equalsIgnoreCase(role) && !"graduate".equalsIgnoreCase(role)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return null;
        }
        return session;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = requireStudent(request, response);
        if (session == null) return;

        long userId = ((Number) session.getAttribute("accountId")).longValue();
        Student student = studentDAO.getStudentById(userId);
        if (student == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Student profile not found.");
            return;
        }

        try {
            List<Career> careers = careerDAO.getAllCareers();
            CareerRankingService.RankingResult ranking = rankingService.rank(userId, careers);
            request.setAttribute("student", student);
            request.setAttribute("careers", ranking.getOrderedCareers());
            request.setAttribute("scoresByCareerId", ranking.getScoresByCareerId());
            request.setAttribute("rankingReady", ranking.isRankingReady());
            request.setAttribute("diagnostics", ranking.getDiagnostics());
            request.getRequestDispatcher("/student/generateCareerReport.jsp").forward(request, response);
        } catch (Exception ex) {
            getServletContext().log("Unable to load Generate Career Report page.", ex);
            throw new ServletException("Unable to load the report generation page.", ex);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = requireStudent(request, response);
        if (session == null) return;

        long userId = ((Number) session.getAttribute("accountId")).longValue();
        Student student = studentDAO.getStudentById(userId);
        if (student == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Student profile not found.");
            return;
        }

        try {
            List<Career> careers = careerDAO.getAllCareers();
            CareerRankingService.RankingResult ranking = rankingService.rank(userId, careers);
            if (!ranking.isRankingReady()) {
                response.sendError(HttpServletResponse.SC_CONFLICT,
                        "Complete the required profile information and assessments before generating reports.");
                return;
            }

            Map<Long, ScoreReport> scores = ranking.getScoresByCareerId();
            Set<Long> availableIds = new HashSet<>();
            for (Career career : ranking.getOrderedCareers()) {
               if (scores.containsKey((long) career.getCareerId())) {
                    availableIds.add((long) career.getCareerId());
                }
            }

            String[] selectedValues = request.getParameterValues("careerIds");
            if (selectedValues == null || selectedValues.length == 0) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Select at least one career.");
                return;
            }

            List<Long> selectedIds = new ArrayList<>();
            for (String value : selectedValues) {
                long id;
                try {
                    id = Long.parseLong(value);
                } catch (NumberFormatException ex) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid career selection.");
                    return;
                }
                if (!availableIds.contains(id)) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                            "One or more selected careers are not available for this account.");
                    return;
                }
                if (!selectedIds.contains(id)) selectedIds.add(id);
            }

            boolean includeCombined = "yes".equalsIgnoreCase(request.getParameter("includeCombined"));

            
List<CareerRecommendation> snapshot = new ArrayList<>();
Map<Long, Integer> ranks = ranking.getRanksByCareerId();

// Save ALL five recommendations in the snapshot.
// PDF generation will still use only the selected career IDs.
for (Career rankedCareer : ranking.getOrderedCareers()) {

    long id = (long) rankedCareer.getCareerId();

    ScoreReport score = scores.get(id);
    Integer rank = ranks.get(id);

    if (score == null || rank == null
            || score.getSuitabilityPercent() == null) {
        continue;
    }

    CareerRecommendation rec = new CareerRecommendation();
    rec.setCareerId(Math.toIntExact(id));
    rec.setSuitabilityScore(score.getSuitabilityPercent());
    rec.setRanking(rank);

    snapshot.add(rec);
}

if (snapshot.size() != 5) {
    response.sendError(
        HttpServletResponse.SC_CONFLICT,
        "The complete five-career recommendation snapshot is unavailable."
    );
    return;
}

long runId = recommendationDAO.saveSnapshot(userId, snapshot);

// Generate PDFs ONLY for the careers selected by the student.
List<com.careerpath.model.CareerReport> generated =
        reportService.generateSelectedReports(
                student,
                ranking,
                runId,
                CareerReportStorage.getDirectory(),
                selectedIds,
                includeCombined
        );

            response.sendRedirect(request.getContextPath()
                    + "/student/career-reports?generated=" + generated.size());
        } catch (Exception ex) {
            getServletContext().log("Career report generation failed.", ex);
            throw new ServletException("Unable to generate the selected career reports.", ex);
        }
    }
}
