
package com.careerpath.scraper;

import com.careerpath.dao.CareerScanDAO;

import java.util.List;

public class CareerScanDatabaseTest {

    public static void main(String[] args) {

        try {

            // 1. Collect sample postings.
            SampleJobPostingProvider provider =
                new SampleJobPostingProvider();

            List<JobPosting> postings =
                provider.getSampleJobPostings();

            // 2. Analyse requirements.
            RequirementFrequencyAnalyzer analyzer =
                new RequirementFrequencyAnalyzer();

            List<RequirementFrequency> requirements =
                analyzer.analyze(postings);

            // 3. Save scan into MySQL.
            CareerScanDAO dao = new CareerScanDAO();

            long scanId = dao.saveScan(
                11,              // Data Analyst CAREER_ID
                1,               // Admin ADMIN_ID
                postings,
                requirements
            );

            System.out.println("==================================");
            System.out.println("CAREER SCAN SAVED SUCCESSFULLY");
            System.out.println("==================================");
            System.out.println("Scan ID: " + scanId);
            System.out.println("Career: Data Analyst");
            System.out.println("Job Postings Saved: " + postings.size());
            System.out.println("Requirements Saved: " + requirements.size());
            System.out.println("Approval Status: PENDING");

        } catch (Exception e) {

            System.out.println("Failed to save career scan.");
            e.printStackTrace();
        }
    }
}
