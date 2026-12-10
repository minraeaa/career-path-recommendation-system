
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

        public CareerOverview(long id, String name, String domain, int totalRequirements) {
            this.id = id;
            this.name = name;
            this.domain = domain;
            this.totalRequirements = totalRequirements;
        }

        public long getId() { return id; }
        public String getName() { return name; }
        public String getDomain() { return domain; }
        public int getTotalRequirements() { return totalRequirements; }
        public boolean isConfigured() { return totalRequirements > 0; }

        public String getStatus() {
            return isConfigured() ? "Requirements configured" : "Requirements pending";
        }
    }

    public static class RequirementOverview {
        private final String type;
        private final String name;
        private final String description;

        public RequirementOverview(String type, String name, String description) {
            this.type = type;
            this.name = name;
            this.description = description;
        }

        public String getType() { return type; }
        public String getName() { return name; }
        public String getDescription() { return description; }
    }

    public static class Snapshot {
        private int studentCount;
        private int graduateCount;
        private int completedAssessmentUsers;
        private int assessmentQuestionCount;
        private Integer activeResourceCount;
        private String resourceNote;

        private final List<CareerOverview> careers = new ArrayList<>();
        private final List<RequirementOverview> selectedRequirements = new ArrayList<>();

        private CareerOverview selectedCareer;

        public int getStudentCount() { return studentCount; }
        public int getGraduateCount() { return graduateCount; }
        public int getCompletedAssessmentUsers() { return completedAssessmentUsers; }
        public int getAssessmentQuestionCount() { return assessmentQuestionCount; }

        public Integer getActiveResourceCount() {
            return activeResourceCount;
        }

        public String getResourceNote() { return resourceNote; }

        public List<CareerOverview> getCareers() { return careers; }

        public List<RequirementOverview> getSelectedRequirements() {
            return selectedRequirements;
        }

        public CareerOverview getSelectedCareer() { return selectedCareer; }

        public int getCareerCount() {
            return careers.size();
        }

        public int getConfiguredCareerCount() {
            int count = 0;
            for (CareerOverview career : careers) {
                if (career.isConfigured()) count++;
            }
            return count;
        }

        public int getRequirementCount() {
            int count = 0;
            for (CareerOverview career : careers) {
                count += career.getTotalRequirements();
            }
            return count;
        }
    }

    public Snapshot load(Long selectedCareerId) throws SQLException {

        Snapshot result = new Snapshot();

        try (Connection con = DBConnection.getConnection()) {

            result.studentCount = count(
                    con, "SELECT COUNT(*) FROM ACTIVE_STUDENT");

            result.graduateCount = count(
                    con, "SELECT COUNT(*) FROM GRADUATE");

            result.completedAssessmentUsers = count(
                    con,
                    "SELECT COUNT(DISTINCT USER_ID) FROM SKILLS_ASSESSMENT "
                    + "WHERE ASSESSMENT_STATUS = 'COMPLETED'");

            // Total assessment questions
            result.assessmentQuestionCount = count(
                    con, "SELECT COUNT(*) FROM ASSESSMENT_QUESTION");

            // Active learning resources
            try {
                result.activeResourceCount = count(
                        con,
                        "SELECT COUNT(*) FROM LEARNING_RESOURCE WHERE IS_ACTIVE = 1"
                );

            } catch (SQLException ex) {

                if (ex.getErrorCode() == 1146
                        || "42S02".equals(ex.getSQLState())) {

                    result.resourceNote =
                            "LEARNING_RESOURCE table has not been created.";

                } else {
                    throw ex;
                }
            }

            // Supported IT careers and their requirements
            String careersSql =
                    "SELECT c.CAREER_ID, c.CAREER_NAME, c.CAREER_DOMAIN, "
                    + "COUNT(cr.REQUIREMENT_ID) AS TOTAL_REQ "
                    + "FROM CAREER c "
                    + "LEFT JOIN CAREER_REQUIREMENT cr "
                    + "ON cr.CAREER_ID = c.CAREER_ID "
                    + "WHERE c.CAREER_NAME IN "
                    + "('Software Developer', 'Full Stack Developer', "
                    + "'Backend Developer', 'Frontend Developer', "
                    + "'Mobile Application Developer') "
                    + "GROUP BY c.CAREER_ID, c.CAREER_NAME, c.CAREER_DOMAIN "
                    + "ORDER BY c.CAREER_ID";

            try (PreparedStatement ps = con.prepareStatement(careersSql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    CareerOverview career = new CareerOverview(
                            rs.getLong("CAREER_ID"),
                            rs.getString("CAREER_NAME"),
                            rs.getString("CAREER_DOMAIN"),
                            rs.getInt("TOTAL_REQ")
                    );

                    result.careers.add(career);

                    if (selectedCareerId != null
                            && career.getId() == selectedCareerId) {

                        result.selectedCareer = career;
                    }
                }
            }

            // Selected career requirement details
            if (result.selectedCareer != null) {

                String sql =
                        "SELECT REQUIREMENT_TYPE, REQUIREMENT_NAME, DESCRIPTION "
                        + "FROM CAREER_REQUIREMENT "
                        + "WHERE CAREER_ID = ? "
                        + "ORDER BY REQUIREMENT_TYPE, REQUIREMENT_NAME";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setLong(1, result.selectedCareer.getId());

                    try (ResultSet rs = ps.executeQuery()) {

                        while (rs.next()) {

                            result.selectedRequirements.add(
                                    new RequirementOverview(
                                            rs.getString("REQUIREMENT_TYPE"),
                                            rs.getString("REQUIREMENT_NAME"),
                                            rs.getString("DESCRIPTION")
                                    )
                            );
                        }
                    }
                }
            }
        }

        return result;
    }

    private static int count(Connection con, String sql)
            throws SQLException {

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            rs.next();
            return rs.getInt(1);
        }
    }
}
