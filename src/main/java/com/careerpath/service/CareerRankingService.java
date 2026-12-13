package com.careerpath.service;

import com.careerpath.model.Career;
import com.careerpath.service.CareerRuleScoringService.ScoreReport;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Ranks exactly the five supported recommendation careers.
 * Does not alter target-career selection. Completed ranking snapshots are
 * persisted by the career recommendation controller.
 * Ranking is shown only if ALL FIVE roles can be scored completely.
 */
public final class CareerRankingService {

    private static final int EXPECTED_ROLE_COUNT = 5;
    private static final List<String> EXPECTED_CAREERS = List.of(
            "Software Developer", "Full Stack Developer", "Backend Developer",
            "Frontend Developer", "Mobile Application Developer");
    private final CareerRuleScoringService scoringService = new CareerRuleScoringService();

    public RankingResult rank(long accountId, List<Career> sourceCareers) {
        List<Career> allCareers = new ArrayList<>();
        Map<Long, ScoreReport> reports = new LinkedHashMap<>();
        List<String> diagnostics = new ArrayList<>();
        java.util.Set<String> recognisedCareers = new java.util.HashSet<>();

        for (Career career : sourceCareers) {
            if (!EXPECTED_CAREERS.contains(career.getCareerName())) {
                continue;
            }
            if (!recognisedCareers.add(career.getCareerName())) {
                diagnostics.add("Duplicate career record: " + career.getCareerName());
                continue;
            }
            allCareers.add(career);
            long id = career.getCareerId();
            try {
                ScoreReport report = scoringService.scoreCareer(accountId, id);
                reports.put(id, report);
            } catch (SQLException | IllegalStateException | IllegalArgumentException ex) {
                diagnostics.add(career.getCareerName() + ": " + ex.getMessage());
            }
        }

        boolean complete = recognisedCareers.size() == EXPECTED_ROLE_COUNT
                && reports.size() == EXPECTED_ROLE_COUNT
                && reports.values().stream().allMatch(r -> r.isComplete()
                   && r.getSuitabilityPercent() != null
                   && Double.isFinite(r.getSuitabilityPercent())
                   && r.getSuitabilityPercent() >= 0
                   && r.getSuitabilityPercent() <= 100.005);

        Map<Long, Integer> ranks = new HashMap<>();
        if (complete) {
            List<ScoreReport> sorted = new ArrayList<>(reports.values());
            sorted.sort(Comparator
                    .comparingDouble((ScoreReport r) -> r.getSuitabilityPercent()).reversed()
                    .thenComparingLong(ScoreReport::getCareerId));
            for (int i = 0; i < sorted.size(); i++) {
                ranks.put(sorted.get(i).getCareerId(), i + 1);
            }
            allCareers.sort(Comparator.comparingInt((Career c) ->
                    ranks.getOrDefault((long) c.getCareerId(), Integer.MAX_VALUE)));
        }
        if (recognisedCareers.size() != EXPECTED_ROLE_COUNT) {
            diagnostics.add(String.format(Locale.US,
                    "Expected the five supported career records; found %d. Check CAREER names.",
                    recognisedCareers.size()));
        }

        return new RankingResult(
                Collections.unmodifiableList(allCareers),
                Collections.unmodifiableMap(reports),
                Collections.unmodifiableMap(ranks),
                complete,
                Collections.unmodifiableList(diagnostics));
    }

    public static final class RankingResult {
        private final List<Career> orderedCareers;
        private final Map<Long, ScoreReport> scoresByCareerId;
        private final Map<Long, Integer> ranksByCareerId;
        private final boolean rankingReady;
        private final List<String> diagnostics;

        private RankingResult(List<Career> orderedCareers,
                              Map<Long, ScoreReport> scoresByCareerId,
                              Map<Long, Integer> ranksByCareerId,
                              boolean rankingReady, List<String> diagnostics) {
            this.orderedCareers = orderedCareers;
            this.scoresByCareerId = scoresByCareerId;
            this.ranksByCareerId = ranksByCareerId;
            this.rankingReady = rankingReady;
            this.diagnostics = diagnostics;
        }
        public List<Career> getOrderedCareers() { return orderedCareers; }
        public Map<Long, ScoreReport> getScoresByCareerId() { return scoresByCareerId; }
        public Map<Long, Integer> getRanksByCareerId() { return ranksByCareerId; }
        public boolean isRankingReady() { return rankingReady; }
        public List<String> getDiagnostics() { return diagnostics; }
    }
}
