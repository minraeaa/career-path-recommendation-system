
package com.careerpath.scraper;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class RequirementFrequencyAnalyzer {

    public List<RequirementFrequency> analyze(
            List<JobPosting> postings) {

        Map<String, RequirementFrequency> results =
            new LinkedHashMap<>();

        RequirementExtractor extractor =
            new RequirementExtractor();

        for (JobPosting posting : postings) {

            Map<String, Integer> extracted =
                extractor.extractRequirements(
                    posting.getJobDescription()
                );

            // One requirement can only count once per posting.
            Set<String> uniqueRequirements =
                new LinkedHashSet<>(extracted.keySet());

            for (String requirementName : uniqueRequirements) {

                RequirementFrequency frequency =
                    results.get(requirementName);

                if (frequency == null) {
                    frequency = new RequirementFrequency(
                        requirementName,
                        extractor.getRequirementType(requirementName)
                    );

                    results.put(requirementName, frequency);
                }

                frequency.incrementOccurrence();
            }
        }

        for (RequirementFrequency frequency : results.values()) {
            frequency.calculatePercentage(postings.size());
        }

        return results.values().stream()
            .sorted((a, b) -> Integer.compare(
                b.getOccurrenceCount(),
                a.getOccurrenceCount()
            ))
            .toList();
    }
}
