
package com.careerpath.dao;

import com.careerpath.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class CareerScanReviewDAO {

    // =====================================================
    // 1. GET ALL CAREER SCANS
    // =====================================================

    public List<CareerScanRecord> getAllScans() throws SQLException {

        String sql =
            "SELECT cs.SCAN_ID, cs.CAREER_ID, c.CAREER_NAME, " +
            "cs.ADMIN_ID, cs.SCAN_DATE, cs.TOTAL_JOBS_SCANNED, " +
            "cs.SCAN_STATUS, " +
            "(SELECT COUNT(*) FROM extracted_requirement er " +
            " WHERE er.SCAN_ID = cs.SCAN_ID) AS TOTAL_REQUIREMENTS " +
            "FROM career_scan cs " +
            "JOIN career c ON cs.CAREER_ID = c.CAREER_ID " +
            "ORDER BY cs.SCAN_DATE DESC";

        List<CareerScanRecord> scans = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                CareerScanRecord scan = new CareerScanRecord();

                scan.setScanId(rs.getLong("SCAN_ID"));
                scan.setCareerId(rs.getLong("CAREER_ID"));
                scan.setCareerName(rs.getString("CAREER_NAME"));
                scan.setAdminId(rs.getLong("ADMIN_ID"));
                scan.setScanDate(rs.getTimestamp("SCAN_DATE"));
                scan.setTotalJobsScanned(
                    rs.getInt("TOTAL_JOBS_SCANNED")
                );
                scan.setScanStatus(rs.getString("SCAN_STATUS"));
                scan.setTotalRequirements(
                    rs.getInt("TOTAL_REQUIREMENTS")
                );

                scans.add(scan);
            }
        }

        return scans;
    }


    // =====================================================
    // 2. GET ONE SCAN BY ID
    // =====================================================

    public CareerScanRecord getScanById(long scanId)
            throws SQLException {

        String sql =
            "SELECT cs.SCAN_ID, cs.CAREER_ID, c.CAREER_NAME, " +
            "cs.ADMIN_ID, cs.SCAN_DATE, cs.TOTAL_JOBS_SCANNED, " +
            "cs.SCAN_STATUS, " +
            "(SELECT COUNT(*) FROM extracted_requirement er " +
            " WHERE er.SCAN_ID = cs.SCAN_ID) AS TOTAL_REQUIREMENTS " +
            "FROM career_scan cs " +
            "JOIN career c ON cs.CAREER_ID = c.CAREER_ID " +
            "WHERE cs.SCAN_ID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, scanId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    CareerScanRecord scan = new CareerScanRecord();

                    scan.setScanId(rs.getLong("SCAN_ID"));
                    scan.setCareerId(rs.getLong("CAREER_ID"));
                    scan.setCareerName(rs.getString("CAREER_NAME"));
                    scan.setAdminId(rs.getLong("ADMIN_ID"));
                    scan.setScanDate(rs.getTimestamp("SCAN_DATE"));
                    scan.setTotalJobsScanned(
                        rs.getInt("TOTAL_JOBS_SCANNED")
                    );
                    scan.setScanStatus(rs.getString("SCAN_STATUS"));
                    scan.setTotalRequirements(
                        rs.getInt("TOTAL_REQUIREMENTS")
                    );

                    return scan;
                }
            }
        }

        return null;
    }


    // =====================================================
    // 3. GET EXTRACTED REQUIREMENTS FOR A SCAN
    // =====================================================

    public List<ExtractedRequirementRecord> getRequirementsByScanId(
            long scanId) throws SQLException {

        String sql =
            "SELECT EXTRACTED_ID, SCAN_ID, REQUIREMENT_NAME, " +
            "REQUIREMENT_TYPE, OCCURRENCE_COUNT, " +
            "FREQUENCY_PERCENTAGE, APPROVAL_STATUS, " +
            "REVIEWED_BY, REVIEWED_AT " +
            "FROM extracted_requirement " +
            "WHERE SCAN_ID = ? " +
            "ORDER BY FREQUENCY_PERCENTAGE DESC, REQUIREMENT_NAME";

        List<ExtractedRequirementRecord> requirements =
            new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, scanId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    ExtractedRequirementRecord requirement =
                        new ExtractedRequirementRecord();

                    requirement.setExtractedId(
                        rs.getLong("EXTRACTED_ID")
                    );
                    requirement.setScanId(rs.getLong("SCAN_ID"));
                    requirement.setRequirementName(
                        rs.getString("REQUIREMENT_NAME")
                    );
                    requirement.setRequirementType(
                        rs.getString("REQUIREMENT_TYPE")
                    );
                    requirement.setOccurrenceCount(
                        rs.getInt("OCCURRENCE_COUNT")
                    );
                    requirement.setFrequencyPercentage(
                        rs.getBigDecimal("FREQUENCY_PERCENTAGE")
                    );
                    requirement.setApprovalStatus(
                        rs.getString("APPROVAL_STATUS")
                    );

                    long reviewedBy = rs.getLong("REVIEWED_BY");

                    if (!rs.wasNull()) {
                        requirement.setReviewedBy(reviewedBy);
                    }

                    requirement.setReviewedAt(
                        rs.getTimestamp("REVIEWED_AT")
                    );

                    requirements.add(requirement);
                }
            }
        }

        return requirements;
    }


    // =====================================================
    // 4. GET JOB POSTINGS FOR A SCAN
    // =====================================================

    public List<JobPostingRecord> getJobPostingsByScanId(
            long scanId) throws SQLException {

        String sql =
            "SELECT JOB_ID, SCAN_ID, SOURCE_NAME, JOB_TITLE, " +
            "COMPANY_NAME, JOB_DESCRIPTION, SOURCE_URL, COLLECTED_DATE " +
            "FROM job_posting " +
            "WHERE SCAN_ID = ? " +
            "ORDER BY JOB_ID";

        List<JobPostingRecord> postings = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, scanId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    JobPostingRecord posting = new JobPostingRecord();

                    posting.setJobId(rs.getLong("JOB_ID"));
                    posting.setScanId(rs.getLong("SCAN_ID"));
                    posting.setSourceName(rs.getString("SOURCE_NAME"));
                    posting.setJobTitle(rs.getString("JOB_TITLE"));
                    posting.setCompanyName(rs.getString("COMPANY_NAME"));
                    posting.setJobDescription(
                        rs.getString("JOB_DESCRIPTION")
                    );
                    posting.setSourceUrl(rs.getString("SOURCE_URL"));
                    posting.setCollectedDate(
                        rs.getTimestamp("COLLECTED_DATE")
                    );

                    postings.add(posting);
                }
            }
        }

        return postings;
    }


    // =====================================================
    // INNER CLASS: CAREER SCAN
    // =====================================================

    public static class CareerScanRecord {

        private long scanId;
        private long careerId;
        private String careerName;
        private long adminId;
        private Timestamp scanDate;
        private int totalJobsScanned;
        private int totalRequirements;
        private String scanStatus;

        public long getScanId() { return scanId; }
        public void setScanId(long value) { scanId = value; }

        public long getCareerId() { return careerId; }
        public void setCareerId(long value) { careerId = value; }

        public String getCareerName() { return careerName; }
        public void setCareerName(String value) { careerName = value; }

        public long getAdminId() { return adminId; }
        public void setAdminId(long value) { adminId = value; }

        public Timestamp getScanDate() { return scanDate; }
        public void setScanDate(Timestamp value) { scanDate = value; }

        public int getTotalJobsScanned() { return totalJobsScanned; }
        public void setTotalJobsScanned(int value) {
            totalJobsScanned = value;
        }

        public int getTotalRequirements() { return totalRequirements; }
        public void setTotalRequirements(int value) {
            totalRequirements = value;
        }

        public String getScanStatus() { return scanStatus; }
        public void setScanStatus(String value) { scanStatus = value; }
    }


    // =====================================================
    // INNER CLASS: EXTRACTED REQUIREMENT
    // =====================================================

    public static class ExtractedRequirementRecord {

        private long extractedId;
        private long scanId;
        private String requirementName;
        private String requirementType;
        private int occurrenceCount;
        private java.math.BigDecimal frequencyPercentage;
        private String approvalStatus;
        private Long reviewedBy;
        private Timestamp reviewedAt;

        public long getExtractedId() { return extractedId; }
        public void setExtractedId(long value) { extractedId = value; }

        public long getScanId() { return scanId; }
        public void setScanId(long value) { scanId = value; }

        public String getRequirementName() { return requirementName; }
        public void setRequirementName(String value) {
            requirementName = value;
        }

        public String getRequirementType() { return requirementType; }
        public void setRequirementType(String value) {
            requirementType = value;
        }

        public int getOccurrenceCount() { return occurrenceCount; }
        public void setOccurrenceCount(int value) {
            occurrenceCount = value;
        }

        public java.math.BigDecimal getFrequencyPercentage() {
            return frequencyPercentage;
        }

        public void setFrequencyPercentage(java.math.BigDecimal value) {
            frequencyPercentage = value;
        }

        public String getApprovalStatus() { return approvalStatus; }
        public void setApprovalStatus(String value) {
            approvalStatus = value;
        }

        public Long getReviewedBy() { return reviewedBy; }
        public void setReviewedBy(Long value) { reviewedBy = value; }

        public Timestamp getReviewedAt() { return reviewedAt; }
        public void setReviewedAt(Timestamp value) {
            reviewedAt = value;
        }
    }


    // =====================================================
    // INNER CLASS: JOB POSTING
    // =====================================================

    public static class JobPostingRecord {

        private long jobId;
        private long scanId;
        private String sourceName;
        private String jobTitle;
        private String companyName;
        private String jobDescription;
        private String sourceUrl;
        private Timestamp collectedDate;

        public long getJobId() { return jobId; }
        public void setJobId(long value) { jobId = value; }

        public long getScanId() { return scanId; }
        public void setScanId(long value) { scanId = value; }

        public String getSourceName() { return sourceName; }
        public void setSourceName(String value) { sourceName = value; }

        public String getJobTitle() { return jobTitle; }
        public void setJobTitle(String value) { jobTitle = value; }

        public String getCompanyName() { return companyName; }
        public void setCompanyName(String value) { companyName = value; }

        public String getJobDescription() { return jobDescription; }
        public void setJobDescription(String value) {
            jobDescription = value;
        }

        public String getSourceUrl() { return sourceUrl; }
        public void setSourceUrl(String value) { sourceUrl = value; }

        public Timestamp getCollectedDate() { return collectedDate; }
        public void setCollectedDate(Timestamp value) {
            collectedDate = value;
        }
    }
}
