package com.careerpath.dao;

import com.careerpath.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Read-only database data for the admin landing page. */
public class AdminDashboardDAO {

    public static class CareerOverview {
        private final long id;
        private final String name;
        private final String domain;
        private final int totalRequirements;
        private final int prototypeRules;
        private final double prototypeWeight;

        public CareerOverview(long id, String name, String domain,
                              int totalRequirements, int prototypeRules,
                              double prototypeWeight) {
            this.id = id;
            this.name = name;
            this.domain = domain;
            this.totalRequirements = totalRequirements;
            this.prototypeRules = prototypeRules;
            this.prototypeWeight = prototypeWeight;
        }

        public long getId() { return id; }
        public String getName() { return name; }
        public String getDomain() { return domain; }
        public int getTotalRequirements() { return totalRequirements; }
        public int getPrototypeRules() { return prototypeRules; }
        public double getPrototypeWeight() { return prototypeWeight; }

        // This is only a weight/count sanity check, NOT expert validation.
        public boolean isPrototypeReady() {
            return prototypeRules > 0 && Math.abs(prototypeWeight - 100.0) < 0.015;
        }
        public String getStatus() {
            if (isPrototypeReady()) return "Prototype ready";
            return prototypeRules == 0 ? "Rules pending" : "Review weights";
        }
    }

    public static class RequirementOverview {
        private final String type;
        private final String name;
        private final double weight;

        public RequirementOverview(String type, String name, double weight) {
            this.type = type;
            this.name = name;
            this.weight = weight;
        }
        public String getType() { return type; }
        public String getName() { return name; }
        public double getWeight() { return weight; }
    }

    public static class Snapshot {
        private int studentCount;
        private int graduateCount;
        private int completedAssessmentUsers;
        private Integer activeResourceCount;
        private String resourceNote;
        private final List<CareerOverview> careers = new ArrayList<>();
        private final List<RequirementOverview> selectedRequirements = new ArrayList<>();
        private CareerOverview selectedCareer;

        public int getStudentCount() { return studentCount; }
        public int getGraduateCount() { return graduateCount; }
        public int getCompletedAssessmentUsers() { return completedAssessmentUsers; }
        public Integer getActiveResourceCount() { return activeResourceCount; }
        public String getResourceNote() { return resourceNote; }
        public List<CareerOverview> getCareers() { return careers; }
        public List<RequirementOverview> getSelectedRequirements() { return selectedRequirements; }
        public CareerOverview getSelectedCareer() { return selectedCareer; }
        public int getCareerCount() { return careers.size(); }
        public int getPrototypeCareerCount() {
            int count = 0;
            for (CareerOverview career : careers) {
                if (career.isPrototypeReady()) count++;
            }
            return count;
        }
        public int getPrototypeRuleCount() {
            int count = 0;
            for (CareerOverview career : careers) count += career.getPrototypeRules();
            return count;
        }
    }

    public Snapshot load(Long selectedCareerId) throws SQLException {
        Snapshot result = new Snapshot();
        try (Connection con = DBConnection.getConnection()) {
            result.studentCount = count(con, "SELECT COUNT(*) FROM STUDENT");
            result.graduateCount = count(con, "SELECT COUNT(*) FROM GRADUATE");
            result.completedAssessmentUsers = count(con,
                    "SELECT COUNT(DISTINCT USER_ID) FROM SKILLS_ASSESSMENT " +
                    "WHERE ASSESSMENT_STATUS = 'COMPLETED'");

            // The learning resource module may not have been populated yet.
            // Missing table is shown as unavailable, never as a fabricated zero.
            try {
                result.activeResourceCount = count(con,
                        "SELECT COUNT(*) FROM LEARNING_RESOURCE WHERE IS_ACTIVE = 1");
            } catch (SQLException ex) {
                if (ex.getErrorCode() == 1146 || "42S02".equals(ex.getSQLState())) {
                    result.resourceNote = "LEARNING_RESOURCE table has not been created.";
                } else {
                    throw ex;
                }
            }

            String careersSql =
                "SELECT c.CAREER_ID, c.CAREER_NAME, c.CAREER_DOMAIN, " +
                " COUNT(cr.REQUIREMENT_ID) AS TOTAL_REQ, " +
                " COALESCE(SUM(CASE WHEN cr.DESCRIPTION LIKE 'SAMPLE_AHP_V1|RULE=%' " +
                " THEN 1 ELSE 0 END), 0) AS PROTO_RULES, " +
                " COALESCE(SUM(CASE WHEN cr.DESCRIPTION LIKE 'SAMPLE_AHP_V1|RULE=%' " +
                " THEN cr.WEIGHT ELSE 0 END), 0) AS PROTO_WEIGHT " +
                "FROM CAREER c " +
                "LEFT JOIN CAREER_REQUIREMENT cr ON cr.CAREER_ID = c.CAREER_ID " +
                "GROUP BY c.CAREER_ID, c.CAREER_NAME, c.CAREER_DOMAIN " +
                "ORDER BY PROTO_RULES DESC, c.CAREER_NAME";

            try (PreparedStatement ps = con.prepareStatement(careersSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CareerOverview career = new CareerOverview(
                            rs.getLong("CAREER_ID"),
                            rs.getString("CAREER_NAME"),
                            rs.getString("CAREER_DOMAIN"),
                            rs.getInt("TOTAL_REQ"),
                            rs.getInt("PROTO_RULES"),
                            rs.getDouble("PROTO_WEIGHT"));
                    result.careers.add(career);
                    if (selectedCareerId != null && career.getId() == selectedCareerId) {
                        result.selectedCareer = career;
                    }
                }
            }

            // Never trust a request careerId alone; only drill into a known career.
            if (result.selectedCareer != null) {
                String rulesSql =
                    "SELECT REQUIREMENT_TYPE, REQUIREMENT_NAME, WEIGHT " +
                    "FROM CAREER_REQUIREMENT " +
                    "WHERE CAREER_ID = ? AND DESCRIPTION LIKE 'SAMPLE_AHP_V1|RULE=%' " +
                    "ORDER BY WEIGHT DESC, REQUIREMENT_NAME";
                try (PreparedStatement ps = con.prepareStatement(rulesSql)) {
                    ps.setLong(1, result.selectedCareer.getId());
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            result.selectedRequirements.add(new RequirementOverview(
                                rs.getString("REQUIREMENT_TYPE"),
                                rs.getString("REQUIREMENT_NAME"),
                                rs.getDouble("WEIGHT")));
                        }
                    }
                }
            }
        }
        return result;
    }

    private static int count(Connection con, String sql) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
