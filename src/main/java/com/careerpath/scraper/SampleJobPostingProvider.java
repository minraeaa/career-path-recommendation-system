
package com.careerpath.scraper;

import java.util.ArrayList;
import java.util.List;

public class SampleJobPostingProvider {

    public List<JobPosting> getSampleJobPostings() {

        List<JobPosting> postings = new ArrayList<>();

        postings.add(new JobPosting(
            "Sample Source",
            "Junior Data Analyst",
            "ABC Technology Sdn. Bhd.",
            """
            We are looking for a Junior Data Analyst with knowledge of SQL,
            Python and Microsoft Excel. The candidate should have experience
            in data analysis, data cleaning and statistical analysis.
            Knowledge of Power BI and Tableau is an advantage.
            Strong communication, problem-solving and analytical thinking
            skills are required.
            """,
            "https://example.com/jobs/junior-data-analyst"
        ));

        postings.add(new JobPosting(
            "Sample Source",
            "Data Analyst",
            "XYZ Solutions Sdn. Bhd.",
            """
            Candidates should be proficient in SQL, Python and Microsoft Excel.
            Responsibilities include data analysis, data visualisation,
            data transformation and preparing reports using Power BI.
            Experience with Google BigQuery is preferred.
            Good communication and attention to detail are important.
            """,
            "https://example.com/jobs/data-analyst"
        ));

        postings.add(new JobPosting(
            "Sample Source",
            "Business Intelligence Analyst",
            "Digital Insights Sdn. Bhd.",
            """
            The successful candidate will use SQL and Python to analyse
            business data. Experience with Tableau, Power BI and Microsoft
            Excel is required. Knowledge of data modelling, statistical
            analysis and Google BigQuery is beneficial.
            Strong analytical thinking and problem-solving skills are needed.
            """,
            "https://example.com/jobs/business-intelligence-analyst"
        ));

        postings.add(new JobPosting(
            "Sample Source",
            "Graduate Data Analyst",
            "NextGen Analytics Sdn. Bhd.",
            """
            Fresh graduates with knowledge of SQL, Python and Excel are
            encouraged to apply. The role involves data cleaning, data
            analysis and data visualisation. Familiarity with Looker Studio
            and Google Sheets is an advantage. Candidates should demonstrate
            communication skills and attention to detail.
            """,
            "https://example.com/jobs/graduate-data-analyst"
        ));

        postings.add(new JobPosting(
            "Sample Source",
            "Data Reporting Analyst",
            "Future Data Sdn. Bhd.",
            """
            Applicants should have experience in SQL, Microsoft Excel and
            Power BI. Responsibilities include preparing reports,
            data transformation, data analysis and statistical analysis.
            Knowledge of Snowflake and Tableau is an advantage.
            Good problem-solving and communication skills are required.
            """,
            "https://example.com/jobs/data-reporting-analyst"
        ));

        return postings;
    }
}
