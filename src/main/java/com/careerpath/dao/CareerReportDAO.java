
package com.careerpath.dao;

import com.careerpath.model.CareerReport;
import com.careerpath.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CareerReportDAO {

    // Save a generated report
    public boolean saveReport(CareerReport report) {

        String sql = "INSERT INTO career_report " +
                "(USER_ID, RUN_ID, REPORT_TYPE, CAREER_ID, FILE_PATH, ORIGINAL_FILE_NAME) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, report.getUserId());
            ps.setLong(2, report.getRunId());
            ps.setString(3, report.getReportType());

            if (report.getCareerId() != null) {
                ps.setLong(4, report.getCareerId());
            } else {
                ps.setNull(4, Types.BIGINT);
            }

            ps.setString(5, report.getFilePath());
            ps.setString(6, report.getOriginalFileName());

            int affected = ps.executeUpdate();

            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        report.setReportId(rs.getLong(1));
                    }
                }
                return true;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Get reports belonging to a particular student
public List<CareerReport> getReportsByStudent(long userId) {

    List<CareerReport> reports = new ArrayList<>();

    String sql = "SELECT cr.*, c.CAREER_NAME AS CAREER_NAME " +
                 "FROM career_report cr " +
                 "LEFT JOIN career c ON cr.CAREER_ID = c.CAREER_ID " +
                 "WHERE cr.USER_ID = ? " +
                 "ORDER BY cr.GENERATED_AT DESC";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setLong(1, userId);

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                reports.add(mapReport(rs));
            }
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return reports;
}

    // Get all reports for admin
    public List<CareerReport> getAllReports() {

        List<CareerReport> reports = new ArrayList<>();

        String sql = "SELECT cr.*, " +
        "s.FULL_NAME AS OWNER_NAME, " +
        "s.MATRIC_NO AS OWNER_MATRIC_NO, " +
        "CASE WHEN g.USER_ID IS NOT NULL THEN 'GRADUATE' ELSE 'STUDENT' END AS ACCOUNT_TYPE, " +
        "g.GRADUATE_YEAR AS OWNER_GRADUATE_YEAR, " +
        "c.CAREER_NAME AS CAREER_NAME " +
        "FROM career_report cr " +
        "INNER JOIN student s ON s.USER_ID = cr.USER_ID " +
        "LEFT JOIN graduate g ON g.USER_ID = s.USER_ID " +
        "LEFT JOIN career c ON c.CAREER_ID = cr.CAREER_ID " +
        "ORDER BY cr.GENERATED_AT DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                reports.add(mapReport(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return reports;
    }

    // Get one report by ID
public CareerReport getReportById(long reportId) {

    String sql = "SELECT cr.*, c.CAREER_NAME AS CAREER_NAME " +
                 "FROM career_report cr " +
                 "LEFT JOIN career c ON cr.CAREER_ID = c.CAREER_ID " +
                 "WHERE cr.REPORT_ID = ?";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setLong(1, reportId);

        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return mapReport(rs);
            }
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return null;
}

    // Map database record to Java object
    // Map database record to Java object
private CareerReport mapReport(ResultSet rs) throws SQLException {

    CareerReport report = new CareerReport();

    report.setReportId(rs.getLong("REPORT_ID"));
    report.setUserId(rs.getLong("USER_ID"));
    report.setRunId(rs.getLong("RUN_ID"));
    report.setReportType(rs.getString("REPORT_TYPE"));
    report.setOriginalFileName(rs.getString("ORIGINAL_FILE_NAME"));
    report.setFilePath(rs.getString("FILE_PATH"));
    report.setGeneratedAt(rs.getTimestamp("GENERATED_AT"));

    long careerId = rs.getLong("CAREER_ID");
    report.setCareerId(rs.wasNull() ? null : careerId);

    try {
        report.setCareerName(rs.getString("CAREER_NAME"));
    } catch (SQLException ignored) {}

    try {
        report.setOwnerName(rs.getString("OWNER_NAME"));
    } catch (SQLException ignored) {}

    try {
        report.setMatricNo(rs.getString("OWNER_MATRIC_NO"));
    } catch (SQLException ignored) {}

    try {
        report.setAccountType(rs.getString("ACCOUNT_TYPE"));
    } catch (SQLException ignored) {}

    try {
        int year = rs.getInt("OWNER_GRADUATE_YEAR");
        report.setGraduateYear(rs.wasNull() ? null : year);
    } catch (SQLException ignored) {}

    return report;
}
}
