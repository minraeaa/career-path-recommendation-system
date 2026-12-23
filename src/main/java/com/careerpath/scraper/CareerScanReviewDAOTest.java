
package com.careerpath.scraper;

import com.careerpath.dao.CareerScanReviewDAO;
import com.careerpath.dao.CareerScanReviewDAO.CareerScanRecord;
import com.careerpath.dao.CareerScanReviewDAO.ExtractedRequirementRecord;
import com.careerpath.dao.CareerScanReviewDAO.JobPostingRecord;

import java.util.List;

public class CareerScanReviewDAOTest {

    public static void main(String[] args) {

        try {

            CareerScanReviewDAO dao = new CareerScanReviewDAO();

            // Retrieve all scans.
            List<CareerScanRecord> scans = dao.getAllScans();

            System.out.println("===== CAREER SCAN RECORDS =====");

            for (CareerScanRecord scan : scans) {

                System.out.println("Scan ID: " + scan.getScanId());
                System.out.println("Career: " + scan.getCareerName());
                System.out.println(
                    "Total Jobs: " + scan.getTotalJobsScanned()
                );
                System.out.println(
                    "Total Requirements: " + scan.getTotalRequirements()
                );
                System.out.println("Status: " + scan.getScanStatus());
                System.out.println("--------------------------------");
            }

            // Retrieve requirements for Scan ID 1.
            long scanId = 1;

            List<ExtractedRequirementRecord> requirements =
                dao.getRequirementsByScanId(scanId);

            System.out.println("\n===== EXTRACTED REQUIREMENTS =====");

            for (ExtractedRequirementRecord requirement : requirements) {

                System.out.println(
                    requirement.getRequirementName()
                    + " | "
                    + requirement.getRequirementType()
                    + " | "
                    + requirement.getFrequencyPercentage()
                    + "%"
                    + " | "
                    + requirement.getApprovalStatus()
                );
            }

            // Retrieve job postings for Scan ID 1.
            List<JobPostingRecord> postings =
                dao.getJobPostingsByScanId(scanId);

            System.out.println("\n===== JOB POSTINGS =====");

            for (JobPostingRecord posting : postings) {

                System.out.println(
                    posting.getJobTitle()
                    + " - "
                    + posting.getCompanyName()
                );
            }

        } catch (Exception e) {

            System.out.println("Failed to retrieve career scan data.");
            e.printStackTrace();
        }
    }
}
