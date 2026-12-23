
package com.careerpath.dao;

import com.careerpath.scraper.JobPosting;
import com.careerpath.scraper.RequirementFrequency;
import com.careerpath.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.List;

public class CareerScanDAO {

    public long saveScan(
            long careerId,
            long adminId,
            List<JobPosting> postings,
            List<RequirementFrequency> requirements)
            throws SQLException {

        String scanSql =
            "INSERT INTO career_scan "
            + "(CAREER_ID, ADMIN_ID, TOTAL_JOBS_SCANNED, SCAN_STATUS) "
            + "VALUES (?, ?, ?, 'PENDING')";

        String jobSql =
            "INSERT INTO job_posting "
            + "(SCAN_ID, SOURCE_NAME, JOB_TITLE, COMPANY_NAME, "
            + "JOB_DESCRIPTION, SOURCE_URL) "
            + "VALUES (?, ?, ?, ?, ?, ?)";

        String requirementSql =
            "INSERT INTO extracted_requirement "
            + "(SCAN_ID, REQUIREMENT_NAME, REQUIREMENT_TYPE, "
            + "OCCURRENCE_COUNT, FREQUENCY_PERCENTAGE, APPROVAL_STATUS) "
            + "VALUES (?, ?, ?, ?, ?, 'PENDING')";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                long scanId;

                // 1. Create career scan record.
                try (PreparedStatement ps = con.prepareStatement(
                        scanSql, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setLong(1, careerId);
                    ps.setLong(2, adminId);
                    ps.setInt(3, postings.size());

                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException(
                                "Failed to generate scan ID."
                            );
                        }

                        scanId = keys.getLong(1);
                    }
                }

                // 2. Save collected job postings.
                try (PreparedStatement ps =
                        con.prepareStatement(jobSql)) {

                    for (JobPosting posting : postings) {

                        ps.setLong(1, scanId);
                        ps.setString(2, posting.getSourceName());
                        ps.setString(3, posting.getJobTitle());
                        ps.setString(4, posting.getCompanyName());
                        ps.setString(5, posting.getJobDescription());
                        ps.setString(6, posting.getSourceUrl());

                        ps.addBatch();
                    }

                    ps.executeBatch();
                }

                // 3. Save extracted requirements.
                try (PreparedStatement ps =
                        con.prepareStatement(requirementSql)) {

                    for (RequirementFrequency requirement : requirements) {

                        ps.setLong(1, scanId);
                        ps.setString(
                            2, requirement.getRequirementName()
                        );
                        ps.setString(
                            3, requirement.getRequirementType()
                        );
                        ps.setInt(
                            4, requirement.getOccurrenceCount()
                        );
                        ps.setBigDecimal(
                            5,
                            java.math.BigDecimal.valueOf(
                                requirement.getFrequencyPercentage()
                            ).setScale(2, java.math.RoundingMode.HALF_UP)
                        );

                        ps.addBatch();
                    }

                    ps.executeBatch();
                }

                con.commit();

                return scanId;

            } catch (SQLException | RuntimeException e) {

                con.rollback();
                throw e;

            } finally {

                con.setAutoCommit(true);
            }
        }
    }
}
