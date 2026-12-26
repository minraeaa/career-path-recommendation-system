package com.careerpath.dao;

import com.careerpath.model.Career;
import com.careerpath.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CareerDAO {

    public List<Career> getAllCareers() throws SQLException {
        List<Career> careers = new ArrayList<>();
       String sql = "SELECT c.CAREER_ID, c.CAREER_NAME, c.CAREER_DOMAIN, c.DESCRIPTION, "
        + "COUNT(cr.REQUIREMENT_ID) AS REQUIREMENT_COUNT "
        + "FROM CAREER c LEFT JOIN CAREER_REQUIREMENT cr "
        + "ON c.CAREER_ID = cr.CAREER_ID AND cr.IS_ACTIVE = 1 "
        + "GROUP BY c.CAREER_ID, c.CAREER_NAME, c.CAREER_DOMAIN, c.DESCRIPTION "
        + "ORDER BY c.CAREER_NAME";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Career career = new Career();
                career.setCareerId(rs.getLong("CAREER_ID"));
                career.setCareerName(rs.getString("CAREER_NAME"));
                career.setCareerDomain(rs.getString("CAREER_DOMAIN"));
                career.setDescription(rs.getString("DESCRIPTION"));
                career.setRequirementCount(rs.getInt("REQUIREMENT_COUNT"));
                careers.add(career);
            }
        }
        return careers;
    }

    public boolean exists(long careerId) throws SQLException {
    String sql = "SELECT 1 FROM CAREER WHERE CAREER_ID = ?";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setLong(1, careerId);

        try (ResultSet rs = ps.executeQuery()) {
            return rs.next();
        }
    }
}
}
