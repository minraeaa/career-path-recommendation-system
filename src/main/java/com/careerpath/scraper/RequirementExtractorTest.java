
package com.careerpath.scraper;

import java.util.Map;

public class RequirementExtractorTest {

    public static void main(String[] args) {

        RequirementExtractor extractor = new RequirementExtractor();

        String sampleJobDescription =
                "We are looking for a Data Analyst with experience in "
                + "SQL, Python, Microsoft Excel and Power BI. "
                + "The candidate should have strong data analysis, "
                + "data cleaning, statistical analysis and "
                + "data visualisation skills. "
                + "Experience with Tableau and Google BigQuery is an advantage. "
                + "Good communication, problem-solving and analytical thinking "
                + "skills are required.";

        Map<String, Integer> results =
                extractor.extractRequirements(sampleJobDescription);

        System.out.println("=== DATA ANALYST REQUIREMENT EXTRACTION ===");

        for (Map.Entry<String, Integer> entry : results.entrySet()) {

            System.out.println(
                    entry.getKey()
                    + " | "
                    + extractor.getRequirementType(entry.getKey())
                    + " | Occurrences: "
                    + entry.getValue()
            );
        }
    }
}
