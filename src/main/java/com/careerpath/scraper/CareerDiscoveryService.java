package com.careerpath.scraper;

import com.careerpath.dao.CareerDAO;
import com.careerpath.model.Career;

import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Compares temporarily discovered job-title groups against existing careers.
 *
 * Exact normalised matches are classified as EXISTING.
 * High textual similarity is flagged as POSSIBLE_DUPLICATE for Admin review.
 * Other titles are classified as NEW.
 *
 * This service never inserts, updates, merges or deletes database records.
 */
public class CareerDiscoveryService {

    // Conservative text-similarity threshold; this is a review flag, not
    // an automatic merge decision.
    private static final double POSSIBLE_DUPLICATE_THRESHOLD = 0.60;

    private final CareerDAO careerDAO;
    private final CareerTitleExtractor titleExtractor;
    private final CareerTitleNormalizer normalizer;

    public CareerDiscoveryService() {
        this(new CareerDAO(),
             new CareerTitleExtractor(),
             new CareerTitleNormalizer());
    }

    public CareerDiscoveryService(
            CareerDAO careerDAO,
            CareerTitleExtractor titleExtractor,
            CareerTitleNormalizer normalizer) {

        this.careerDAO = careerDAO;
        this.titleExtractor = titleExtractor;
        this.normalizer = normalizer;
    }

    public List<DiscoveredCareer> discover(List<JobPosting> postings)
            throws SQLException {

        List<Career> existingCareers = careerDAO.getAllCareers();
        List<DiscoveredCareer> discovered = titleExtractor.extract(postings);

        for (DiscoveredCareer suggestion : discovered) {
            Career exactMatch = findExactMatch(
                    suggestion.getNormalisedTitle(), existingCareers);

            if (exactMatch != null) {
                suggestion.setMatchType(DiscoveredCareer.MatchType.EXISTING);
                suggestion.setMatchedCareer(exactMatch);
                suggestion.setSuggestedCareerName(exactMatch.getCareerName());
                suggestion.setMatchSimilarity(1.0);
                continue;
            }

            MatchCandidate candidate = findPossibleDuplicate(
                    suggestion.getNormalisedTitle(), existingCareers);

            if (candidate != null
                    && candidate.similarity >= POSSIBLE_DUPLICATE_THRESHOLD) {
                suggestion.setMatchType(
                        DiscoveredCareer.MatchType.POSSIBLE_DUPLICATE);
                suggestion.setMatchedCareer(candidate.career);
                suggestion.setMatchSimilarity(candidate.similarity);
            } else {
                suggestion.setMatchType(DiscoveredCareer.MatchType.NEW);
                suggestion.setMatchedCareer(null);
                suggestion.setMatchSimilarity(0.0);
            }
        }

        return discovered;
    }

    private Career findExactMatch(
            String discoveredTitle,
            List<Career> existingCareers) {

        for (Career career : existingCareers) {
            if (career != null
                    && normalizer.normalise(career.getCareerName())
                            .equals(discoveredTitle)) {
                return career;
            }
        }
        return null;
    }

    private MatchCandidate findPossibleDuplicate(
            String discoveredTitle,
            List<Career> existingCareers) {

        MatchCandidate best = null;

        for (Career career : existingCareers) {
            if (career == null || career.getCareerName() == null) {
                continue;
            }

            String existingTitle =
                    normalizer.normalise(career.getCareerName());

            double similarity = tokenJaccard(discoveredTitle, existingTitle);

            if (best == null || similarity > best.similarity) {
                best = new MatchCandidate(career, similarity);
            }
        }

        return best;
    }

    /**
     * Calculates Jaccard similarity over title words.
     * It only flags candidates for human review; it does not decide equivalence.
     */
    private double tokenJaccard(String first, String second) {
        Set<String> firstTokens = tokens(first);
        Set<String> secondTokens = tokens(second);

        if (firstTokens.isEmpty() || secondTokens.isEmpty()) {
            return 0.0;
        }

        Set<String> intersection = new HashSet<>(firstTokens);
        intersection.retainAll(secondTokens);

        Set<String> union = new HashSet<>(firstTokens);
        union.addAll(secondTokens);

        return (double) intersection.size() / union.size();
    }

    private Set<String> tokens(String value) {
        Set<String> result = new HashSet<>();
        if (value != null && !value.isBlank()) {
            for (String token : value.split("\\s+")) {
                if (!token.isBlank()) {
                    result.add(token);
                }
            }
        }
        return result;
    }

    private static final class MatchCandidate {
        private final Career career;
        private final double similarity;

        private MatchCandidate(Career career, double similarity) {
            this.career = career;
            this.similarity = similarity;
        }
    }
}
