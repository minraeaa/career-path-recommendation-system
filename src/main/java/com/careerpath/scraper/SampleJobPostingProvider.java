package com.careerpath.scraper;

import java.util.ArrayList;
import java.util.List;

/**
 * Fictional job-posting data for testing multi-career discovery.
 *
 * These postings are synthetic and use example.com URLs. They are not
 * real vacancies and must not be presented as live market evidence.
 */
public class SampleJobPostingProvider {

    public List<JobPosting> getSampleJobPostings() {

        List<JobPosting> postings = new ArrayList<>();

        // -------------------------------------------------
        // DATA ANALYST - existing-career / title grouping test
        // -------------------------------------------------
        postings.add(new JobPosting(
            "Synthetic Sample Source",
            "Junior Data Analyst",
            "Sample Analytics Sdn. Bhd.",
            """
            We are looking for a Junior Data Analyst with knowledge of SQL,
            Python and Microsoft Excel. Responsibilities include data analysis,
            data cleaning, data visualisation and statistical analysis.
            Experience with Power BI and Tableau is useful. Strong communication,
            problem-solving and analytical thinking skills are required.
            """,
            "https://example.com/synthetic/data-analyst-01"
        ));

        postings.add(new JobPosting(
            "Synthetic Sample Source",
            "Data Analyst",
            "Sample Insights Sdn. Bhd.",
            """
            Candidates should be proficient in SQL, Python and Microsoft Excel.
            The role involves data analysis, data transformation and preparing
            reports using Power BI. Experience with Google BigQuery is preferred.
            Good communication and attention to detail are important.
            """,
            "https://example.com/synthetic/data-analyst-02"
        ));

        postings.add(new JobPosting(
            "Synthetic Sample Source",
            "Graduate Data Analyst",
            "Sample Data Services Sdn. Bhd.",
            """
            Fresh graduates with knowledge of SQL, Python and Microsoft Excel
            are encouraged to apply. The role involves data cleaning, data
            analysis and data visualisation. Familiarity with Looker Studio
            and Google Sheets is an advantage. Communication skills and
            problem-solving are important.
            """,
            "https://example.com/synthetic/data-analyst-03"
        ));

        // -------------------------------------------------
        // BUSINESS INTELLIGENCE ANALYST
        // -------------------------------------------------
        postings.add(new JobPosting(
            "Synthetic Sample Source",
            "Business Intelligence Analyst",
            "Sample BI Solutions Sdn. Bhd.",
            """
            The Business Intelligence Analyst uses SQL and Microsoft Excel
            to analyse business data and build dashboards. Experience with
            Power BI, Tableau, data modelling, data visualisation and
            Google BigQuery is preferred. Analytical thinking,
            communication and problem-solving skills are required.
            """,
            "https://example.com/synthetic/business-intelligence-01"
        ));

        postings.add(new JobPosting(
            "Synthetic Sample Source",
            "Junior Business Intelligence Analyst",
            "Sample BI Consulting Sdn. Bhd.",
            """
            Support business reporting through SQL, Python, Microsoft Excel
            and Power BI. Assist with data cleaning, data transformation,
            data modelling and statistical analysis. Good communication,
            attention to detail and problem-solving skills are needed.
            """,
            "https://example.com/synthetic/business-intelligence-02"
        ));

        // -------------------------------------------------
        // UI/UX DESIGNER
        // -------------------------------------------------
        postings.add(new JobPosting(
            "Synthetic Sample Source",
            "UI/UX Designer",
            "Sample Creative Studio Sdn. Bhd.",
            """
            Design user interfaces and improve user experience for web
            and mobile applications. The candidate should understand
            wireframing, prototyping, user research, usability testing,
            visual design, Figma and communication with developers.
            Creativity, teamwork and problem-solving are important.
            """,
            "https://example.com/synthetic/ui-ux-designer-01"
        ));

        postings.add(new JobPosting(
            "Synthetic Sample Source",
            "UX Designer",
            "Sample Digital Product Sdn. Bhd.",
            """
            Conduct user research, create wireframes and prototypes,
            perform usability testing and improve user experience.
            Familiarity with Figma, visual design, analytical thinking,
            communication and teamwork is preferred.
            """,
            "https://example.com/synthetic/ux-designer-02"
        ));

        // -------------------------------------------------
        // CYBERSECURITY ANALYST
        // -------------------------------------------------
        postings.add(new JobPosting(
            "Synthetic Sample Source",
            "Cybersecurity Analyst",
            "Sample SecureTech Sdn. Bhd.",
            """
            Monitor security events, perform vulnerability assessment,
            analyse security logs and support incident response.
            Knowledge of network security, risk assessment, Linux,
            Python and security monitoring tools is beneficial.
            Analytical thinking, attention to detail and problem-solving
            skills are required.
            """,
            "https://example.com/synthetic/cybersecurity-analyst-01"
        ));

        // -------------------------------------------------
        // CLOUD ENGINEER
        // -------------------------------------------------
        postings.add(new JobPosting(
            "Synthetic Sample Source",
            "Cloud Engineer",
            "Sample Cloud Services Sdn. Bhd.",
            """
            Assist with cloud infrastructure deployment, cloud computing,
            Linux administration, networking, automation and monitoring.
            Knowledge of Python, scripting, problem-solving, teamwork
            and communication is preferred.
            """,
            "https://example.com/synthetic/cloud-engineer-01"
        ));

        // -------------------------------------------------
        // QA / SOFTWARE TESTER
        // -------------------------------------------------
        postings.add(new JobPosting(
            "Synthetic Sample Source",
            "Software QA Engineer",
            "Sample Software Labs Sdn. Bhd.",
            """
            Create and execute test cases, perform software testing,
            identify defects and document test results. Knowledge of
            manual testing, automation testing, SQL, Python, attention
            to detail, communication and problem-solving is required.
            """,
            "https://example.com/synthetic/software-qa-engineer-01"
        ));

        // -------------------------------------------------
        // DIGITAL MARKETING SPECIALIST
        // -------------------------------------------------
        postings.add(new JobPosting(
            "Synthetic Sample Source",
            "Digital Marketing Specialist",
            "Sample Digital Media Sdn. Bhd.",
            """
            Plan digital marketing campaigns, analyse campaign performance,
            prepare reports and support search engine optimisation.
            Knowledge of Google Analytics, Microsoft Excel, data analysis,
            communication, creativity and problem-solving is useful.
            """,
            "https://example.com/synthetic/digital-marketing-01"
        ));

        // -------------------------------------------------
        // SOFTWARE DEVELOPER - existing-career comparison test
        // -------------------------------------------------
        postings.add(new JobPosting(
            "Synthetic Sample Source",
            "Software Developer",
            "Sample Application Systems Sdn. Bhd.",
            """
            Develop and maintain web applications using Java, SQL and
            object-oriented programming. Work with databases, API development,
            software testing and debugging. Problem-solving, teamwork and
            communication skills are important.
            """,
            "https://example.com/synthetic/software-developer-01"
        ));

        postings.add(new JobPosting(
            "Synthetic Sample Source",
            "Junior Software Developer",
            "Sample Technology Group Sdn. Bhd.",
            """
            Assist in application development using Java and SQL.
            Understand object-oriented programming, API development,
            debugging and software testing. Good teamwork and
            problem-solving skills are required.
            """,
            "https://example.com/synthetic/software-developer-02"
        ));

        return postings;
    }
}
