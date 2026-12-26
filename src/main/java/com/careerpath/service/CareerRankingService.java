package com.careerpath.service;

import com.careerpath.model.Career;
import com.careerpath.service.CareerRuleScoringService.ScoreReport;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Dynamically ranks all careers that have a complete, valid scoring report.
 *
 * Career names and the total number of careers are not hardcoded.
 * Requirement-level calculations remain in CareerRuleScoringService.
 */
public final class CareerRankingService {

    private final CareerRuleScoringService scoringService =
            new CareerRuleScoringService();

    public RankingResult rank(long accountId, List<Career> sourceCareers) {

        List<Career> careers = new ArrayList<>();
        Map<Long, ScoreReport> reports = new LinkedHashMap<>();
        List<String> diagnostics = new ArrayList<>();
        Set<Long> seenCareerIds = new HashSet<>();

        if (sourceCareers == null || sourceCareers.isEmpty()) {
            diagnostics.add("No career records were provided for ranking.");
            return new RankingResult(
                    Collections.emptyList(),
                    Collections.emptyMap(),
                    Collections.emptyMap(),
                    false,
                    Collections.unmodifiableList(diagnostics));
        }

        for (Career career : sourceCareers) {

            if (career == null) {
                diagnostics.add("A null career record was skipped.");
                continue;
            }

            long careerId = career.getCareerId();

            if (careerId <= 0) {
                diagnostics.add("Career with an invalid ID was skipped.");
                continue;
            }

            if (!seenCareerIds.add(careerId)) {
                diagnostics.add("Duplicate career ID was skipped: " + careerId);
                continue;
            }

            careers.add(career);

            try {
                ScoreReport report =
                        scoringService.scoreCareer(accountId, careerId);

                if (report == null) {
                    diagnostics.add(career.getCareerName()
                            + ": scoring service returned no report.");
                    continue;
                }

                Double suitability = report.getSuitabilityPercent();

                if (!report.isComplete()
                        || suitability == null
                        || !Double.isFinite(suitability)
                        || suitability < 0
                        || suitability > 100.005) {

                    diagnostics.add(career.getCareerName()
                            + ": career scoring is incomplete or invalid; "
                            + "this career was excluded from ranking.");
                    continue;
                }

                reports.put(careerId, report);

            } catch (SQLException | IllegalStateException
                    | IllegalArgumentException ex) {

                diagnostics.add(career.getCareerName()
                        + ": " + ex.getMessage());
            }
        }

        // Rank only careers with complete and valid scoring reports.
        List<ScoreReport> sortedReports = new ArrayList<>(reports.values());

        sortedReports.sort(
                Comparator
                        .comparingDouble(
                                (ScoreReport report) ->
                                        report.getSuitabilityPercent())
                        .reversed()
                        .thenComparingLong(ScoreReport::getCareerId));

        Map<Long, Integer> ranks = new LinkedHashMap<>();

        for (int i = 0; i < sortedReports.size(); i++) {
            ranks.put(sortedReports.get(i).getCareerId(), i + 1);
        }

        // Keep every valid career record in the result, with ranked careers
        // first. Careers that could not be scored remain available to callers
        // but do not receive a rank.
        careers.sort(
                Comparator
                        .comparingInt((Career career) ->
                                ranks.getOrDefault(
                                        (long) career.getCareerId(),
                                        Integer.MAX_VALUE))
                        .thenComparingLong(career ->
                                (long) career.getCareerId()));

        boolean rankingReady = !sortedReports.isEmpty();

        if (!rankingReady) {
            diagnostics.add(
                    "No careers have a complete, valid scoring report. "
                    + "Check their active requirements, rules and student data.");
        }

        return new RankingResult(
                Collections.unmodifiableList(careers),
                Collections.unmodifiableMap(reports),
                Collections.unmodifiableMap(ranks),
                rankingReady,
                Collections.unmodifiableList(diagnostics));
    }

    public static final class RankingResult {

        private final List<Career> orderedCareers;
        private final Map<Long, ScoreReport> scoresByCareerId;
        private final Map<Long, Integer> ranksByCareerId;
        private final boolean rankingReady;
        private final List<String> diagnostics;

        private RankingResult(
                List<Career> orderedCareers,
                Map<Long, ScoreReport> scoresByCareerId,
                Map<Long, Integer> ranksByCareerId,
                boolean rankingReady,
                List<String> diagnostics) {

            this.orderedCareers = orderedCareers;
            this.scoresByCareerId = scoresByCareerId;
            this.ranksByCareerId = ranksByCareerId;
            this.rankingReady = rankingReady;
            this.diagnostics = diagnostics;
        }

        public List<Career> getOrderedCareers() {
            return orderedCareers;
        }

        public Map<Long, ScoreReport> getScoresByCareerId() {
            return scoresByCareerId;
        }

        public Map<Long, Integer> getRanksByCareerId() {
            return ranksByCareerId;
        }

        public boolean isRankingReady() {
            return rankingReady;
        }

        public List<String> getDiagnostics() {
            return diagnostics;
        }
    }
}
