package com.careerpath.scraper;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Extracts and groups job titles from collected postings.
 * Grouping is based on conservative title normalisation, not broad fuzzy
 * matching, to avoid merging unrelated career specialisations.
 */
public class CareerTitleExtractor {

    private final CareerTitleNormalizer normalizer =
            new CareerTitleNormalizer();

    public List<DiscoveredCareer> extract(List<JobPosting> postings) {

        Map<String, DiscoveredCareer> grouped = new LinkedHashMap<>();

        if (postings == null || postings.isEmpty()) {
            return new ArrayList<>();
        }

        for (JobPosting posting : postings) {
            if (posting == null || posting.getJobTitle() == null
                    || posting.getJobTitle().isBlank()) {
                continue;
            }

            String originalTitle = normalizer.displayName(posting.getJobTitle());
            String normalisedTitle = normalizer.normalise(originalTitle);

            if (normalisedTitle.isBlank()) {
                continue;
            }

            DiscoveredCareer discovered = grouped.computeIfAbsent(
                    normalisedTitle,
                    DiscoveredCareer::new
            );

            discovered.incrementOccurrenceCount();
            discovered.addObservedTitle(originalTitle);
            discovered.addEvidencePosting(posting);

            // Prefer the least-qualified title as the display suggestion.
            if (discovered.getSuggestedCareerName() == null
                    || discovered.getSuggestedCareerName().isBlank()
                    || originalTitle.length()
                            < discovered.getSuggestedCareerName().length()) {
                discovered.setSuggestedCareerName(originalTitle);
            }
        }

        List<DiscoveredCareer> results =
                new ArrayList<>(grouped.values());

        results.sort(
                Comparator.comparingInt(
                        DiscoveredCareer::getOccurrenceCount).reversed()
                .thenComparing(
                        DiscoveredCareer::getSuggestedCareerName,
                        String.CASE_INSENSITIVE_ORDER)
        );

        return results;
    }
}
