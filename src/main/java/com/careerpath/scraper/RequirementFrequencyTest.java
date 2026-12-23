
package com.careerpath.scraper;

import java.util.List;

public class RequirementFrequencyTest {

    public static void main(String[] args) {

        SampleJobPostingProvider provider =
            new SampleJobPostingProvider();

        List<JobPosting> postings =
            provider.getSampleJobPostings();

        RequirementFrequencyAnalyzer analyzer =
            new RequirementFrequencyAnalyzer();

        List<RequirementFrequency> results =
            analyzer.analyze(postings);

        System.out.println("==============================================");
        System.out.println(" DATA ANALYST REQUIREMENT FREQUENCY ANALYSIS");
        System.out.println("==============================================");

        System.out.println("Total Job Postings: " + postings.size());
        System.out.println();

        System.out.printf(
            "%-28s %-22s %-12s %-12s%n",
            "REQUIREMENT",
            "CATEGORY",
            "COUNT",
            "FREQUENCY"
        );

        System.out.println(
            "--------------------------------------------------------------------------"
        );

        for (RequirementFrequency result : results) {

            System.out.printf(
                "%-28s %-22s %-12d %.2f%%%n",
                result.getRequirementName(),
                result.getRequirementType(),
                result.getOccurrenceCount(),
                result.getFrequencyPercentage()
            );
        }

        System.out.println(
            "=============================================="
        );
    }
}
