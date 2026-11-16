
package com.careerpath.dao;

import com.careerpath.model.CareerRequirement;
import com.careerpath.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CareerRequirementDAO {

    public List<CareerRequirement> getByCareerId(int careerId)
            throws SQLException {

        List<CareerRequirement> results = new ArrayList<>();

        String sql =
            "SELECT REQUIREMENT_ID, CAREER_ID, REQUIREMENT_TYPE, " +
            "REQUIREMENT_NAME, REQUIRED_VALUE, WEIGHT, DESCRIPTION " +
            "FROM CAREER_REQUIREMENT WHERE CAREER_ID = ? " +
            "ORDER BY REQUIREMENT_TYPE, REQUIREMENT_NAME";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, careerId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(map(rs));
                }
            }
        }

        return results;
    }

    public CareerRequirement getById(int id)
            throws SQLException {

        String sql =
            "SELECT REQUIREMENT_ID, CAREER_ID, REQUIREMENT_TYPE, " +
            "REQUIREMENT_NAME, REQUIRED_VALUE, WEIGHT, DESCRIPTION " +
            "FROM CAREER_REQUIREMENT WHERE REQUIREMENT_ID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public void insert(CareerRequirement r)
            throws SQLException {

        String sql =
            "INSERT INTO CAREER_REQUIREMENT " +
            "(CAREER_ID, REQUIREMENT_TYPE, REQUIREMENT_NAME, " +
            "REQUIRED_VALUE, WEIGHT, DESCRIPTION) " +
            "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, r.getCareerId());
            ps.setString(2, r.getRequirementType());
            ps.setString(3, r.getRequirementName());

            setNullableValue(ps, 4, r.getRequiredValue());

            ps.setDouble(5, r.getWeight());
            ps.setString(6, r.getDescription());

            ps.executeUpdate();
        }
    }

    public boolean update(CareerRequirement r)
            throws SQLException {

        String sql =
            "UPDATE CAREER_REQUIREMENT SET " +
            "REQUIREMENT_TYPE = ?, REQUIREMENT_NAME = ?, " +
            "REQUIRED_VALUE = ?, WEIGHT = ?, DESCRIPTION = ? " +
            "WHERE REQUIREMENT_ID = ? AND CAREER_ID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, r.getRequirementType());
            ps.setString(2, r.getRequirementName());

            setNullableValue(ps, 3, r.getRequiredValue());

            ps.setDouble(4, r.getWeight());
            ps.setString(5, r.getDescription());
            ps.setInt(6, r.getRequirementId());
            ps.setInt(7, r.getCareerId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int requirementId, int careerId)
            throws SQLException {

        String sql =
            "DELETE FROM CAREER_REQUIREMENT " +
            "WHERE REQUIREMENT_ID = ? AND CAREER_ID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, requirementId);
            ps.setInt(2, careerId);

            return ps.executeUpdate() > 0;
        }
    }

    private void setNullableValue(
            PreparedStatement ps, int index, Double value)
            throws SQLException {

        if (value == null) {
            ps.setNull(index, Types.NUMERIC);
        } else {
            ps.setDouble(index, value);
        }
    }

    private CareerRequirement map(ResultSet rs)
            throws SQLException {

        CareerRequirement r = new CareerRequirement();

        r.setRequirementId(rs.getInt("REQUIREMENT_ID"));
        r.setCareerId(rs.getInt("CAREER_ID"));
        r.setRequirementType(rs.getString("REQUIREMENT_TYPE"));
        r.setRequirementName(rs.getString("REQUIREMENT_NAME"));

        double value = rs.getDouble("REQUIRED_VALUE");
        r.setRequiredValue(rs.wasNull() ? null : value);

        r.setWeight(rs.getDouble("WEIGHT"));
        r.setDescription(rs.getString("DESCRIPTION"));

        return r;
    }
}
