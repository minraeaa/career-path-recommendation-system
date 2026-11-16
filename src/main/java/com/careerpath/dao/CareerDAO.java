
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

    // GET ALL CAREERS
    public List<Career> getAllCareers() throws SQLException {

        List<Career> careers = new ArrayList<>();

        String sql =
            "SELECT c.CAREER_ID, c.CAREER_NAME, " +
            "c.CAREER_DOMAIN, c.DESCRIPTION, " +
            "COUNT(cr.REQUIREMENT_ID) AS REQUIREMENT_COUNT " +
            "FROM CAREER c " +
            "LEFT JOIN CAREER_REQUIREMENT cr " +
            "ON c.CAREER_ID = cr.CAREER_ID " +
            "GROUP BY c.CAREER_ID, c.CAREER_NAME, " +
            "c.CAREER_DOMAIN, c.DESCRIPTION " +
            "ORDER BY c.CAREER_ID";

        try (
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql);
            ResultSet rs = statement.executeQuery()
        ) {

            while (rs.next()) {

                Career career = new Career();

                career.setCareerId(
                    rs.getInt("CAREER_ID")
                );

                career.setCareerName(
                    rs.getString("CAREER_NAME")
                );

                career.setCareerDomain(
                    rs.getString("CAREER_DOMAIN")
                );

                career.setDescription(
                    rs.getString("DESCRIPTION")
                );

                career.setRequirementCount(
                    rs.getInt("REQUIREMENT_COUNT")
                );

                careers.add(career);
            }
        }

        return careers;
    }

    // CHECK WHETHER A CAREER EXISTS
    public boolean exists(int careerId) throws SQLException {

        String sql =
            "SELECT 1 FROM CAREER WHERE CAREER_ID = ?";

        try (
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            statement.setInt(1, careerId);

            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        }
    }
}
