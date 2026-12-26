
package com.careerpath.scraper;

import java.util.*;

public class RequirementExtractor {

    private static final Map<String, List<String>> REQUIREMENT_KEYWORDS =
            new LinkedHashMap<>();

    static {
        // Technical Skills
        REQUIREMENT_KEYWORDS.put("SQL", List.of(
                "sql", "structured query language"
        ));

        REQUIREMENT_KEYWORDS.put("Python", List.of(
                "python"
        ));

        REQUIREMENT_KEYWORDS.put("Data Analysis", List.of(
                "data analysis", "data analytics", "analyse data",
                "analyze data"
        ));

        REQUIREMENT_KEYWORDS.put("Data Cleaning", List.of(
                "data cleaning", "data cleansing", "cleaning data"
        ));

        REQUIREMENT_KEYWORDS.put("Data Visualisation", List.of(
                "data visualization", "data visualisation",
                "data visualization techniques"
        ));

        REQUIREMENT_KEYWORDS.put("Statistical Analysis", List.of(
                "statistical analysis", "statistics",
                "statistical modelling", "statistical modeling"
        ));

        REQUIREMENT_KEYWORDS.put("Data Modelling", List.of(
                "data modelling", "data modeling"
        ));

        REQUIREMENT_KEYWORDS.put("Data Transformation", List.of(
                "data transformation", "transform data"
        ));

        REQUIREMENT_KEYWORDS.put("Problem Solving", List.of(
                "problem solving", "problem-solving"
        ));

        REQUIREMENT_KEYWORDS.put("Communication", List.of(
                "communication skills", "verbal communication",
                "written communication"
        ));

        REQUIREMENT_KEYWORDS.put("Analytical Thinking", List.of(
                "analytical thinking", "analytical skills",
                "critical thinking"
        ));

        REQUIREMENT_KEYWORDS.put("Attention to Detail", List.of(
                "attention to detail", "detail-oriented",
                "detail oriented"
        ));

        REQUIREMENT_KEYWORDS.put("Creativity", List.of(
        "creativity", "creative thinking", "creative skills"
));

        // Tools
        REQUIREMENT_KEYWORDS.put("Microsoft Excel", List.of(
                "microsoft excel", "ms excel", "excel"
        ));

        REQUIREMENT_KEYWORDS.put("Power BI", List.of(
                "power bi", "powerbi"
        ));

        REQUIREMENT_KEYWORDS.put("Tableau", List.of(
                "tableau"
        ));

        REQUIREMENT_KEYWORDS.put("Google BigQuery", List.of(
                "google bigquery", "bigquery"
        ));

        REQUIREMENT_KEYWORDS.put("Looker Studio", List.of(
                "looker studio", "google data studio"
        ));

        REQUIREMENT_KEYWORDS.put("Snowflake", List.of(
                "snowflake"
        ));

        REQUIREMENT_KEYWORDS.put("Google Sheets", List.of(
                "google sheets"
        ));


        // Existing LSAS Personal Skills

        REQUIREMENT_KEYWORDS.put("Teamwork", List.of(
                "teamwork", "team work"
        ));

        REQUIREMENT_KEYWORDS.put("Goal Setting", List.of(
                "goal setting", "goal-setting"
        ));

        REQUIREMENT_KEYWORDS.put("Time Management", List.of(
                "time management", "time-management"
        ));

        REQUIREMENT_KEYWORDS.put("Emotional Skills", List.of(
                "emotional skills"
        ));

        REQUIREMENT_KEYWORDS.put("Interpersonal Communication", List.of(
                "interpersonal communication"
        ));

        REQUIREMENT_KEYWORDS.put("Social Skills", List.of(
                "social skills"
        ));

        REQUIREMENT_KEYWORDS.put("Leadership", List.of(
                "leadership skills", "leadership"
        ));

    }

    public Map<String, Integer> extractRequirements(String description) {

        Map<String, Integer> extracted = new LinkedHashMap<>();

        if (description == null || description.isBlank()) {
            return extracted;
        }

        String text = description.toLowerCase(Locale.ROOT);

        for (Map.Entry<String, List<String>> entry
                : REQUIREMENT_KEYWORDS.entrySet()) {

            String requirementName = entry.getKey();

            int occurrences = 0;

            for (String keyword : entry.getValue()) {
                occurrences += countOccurrences(text, keyword);
            }

            if (occurrences > 0) {
                extracted.put(requirementName, occurrences);
            }
        }

        return extracted;
    }

    private int countOccurrences(String text, String keyword) {

        String escapedKeyword = java.util.regex.Pattern.quote(keyword);

        java.util.regex.Pattern pattern =
                java.util.regex.Pattern.compile(
                        "(?<![a-z0-9])" + escapedKeyword
                                + "(?![a-z0-9])",
                        java.util.regex.Pattern.CASE_INSENSITIVE
                );

        java.util.regex.Matcher matcher = pattern.matcher(text);

        int count = 0;

        while (matcher.find()) {
            count++;
        }

        return count;
    }

    

public String getRequirementType(String requirementName) {

    switch (requirementName) {

        // Personal skills supported by LSAS
        case "Teamwork":
        case "Goal Setting":
        case "Time Management":
        case "Emotional Skills":
        case "Interpersonal Communication":
        case "Social Skills":
        case "Leadership":
        case "Problem Solving":

        // Extracted personal skills that will be filtered out
        case "Communication":
        case "Analytical Thinking":
        case "Attention to Detail":
        case "Creativity":
            return "PERSONAL_SKILL";

        case "Microsoft Excel":
        case "Power BI":
        case "Tableau":
        case "Google BigQuery":
        case "Looker Studio":
        case "Snowflake":
        case "Google Sheets":
            return "TOOL";

        default:
            return "TECHNICAL_SKILL";
    }
}

}
