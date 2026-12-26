package com.careerpath.scraper;

import java.util.ArrayList;
import java.util.List;

/**
 * Simple manual test for title extraction and grouping.
 * Run this class from the IDE or Maven exec configuration.
 */
public class CareerTitleDiscoveryTest {

    public static void main(String[] args) {

        List<JobPosting> postings = new ArrayList<>();

        postings.add(sample("Junior Data Analyst"));
        postings.add(sample("Data Analyst"));
        postings.add(sample("Graduate Data Analyst"));
        postings.add(sample("Business Intelligence Analyst"));
        postings.add(sample("UI/UX Designer"));
        postings.add(sample("Senior Software Developer"));
        postings.add(sample("Software Developer"));

        CareerTitleExtractor extractor = new CareerTitleExtractor();
        List<DiscoveredCareer> results = extractor.extract(postings);

        System.out.println("Discovered career title groups:");
        for (DiscoveredCareer career : results) {
            System.out.println(
                    career.getSuggestedCareerName()
                    + " | count=" + career.getOccurrenceCount()
                    + " | observed=" + career.getObservedTitles()
            );
        }
    }

    private static JobPosting sample(String title) {
        return new JobPosting(
                "Test Source",
                title,
                "Test Company",
                "Sample job description.",
                "https://example.com/" + title.toLowerCase()
                        .replaceAll("[^a-z0-9]+", "-")
        );
    }
}
