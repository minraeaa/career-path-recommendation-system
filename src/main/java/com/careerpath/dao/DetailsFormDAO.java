
package com.careerpath.dao;

import com.careerpath.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DetailsFormDAO {

    private static boolean isAllowedSkillType(String skillType) {
        return "TECHNICAL".equals(skillType) || "TOOL".equals(skillType);
    }

    private static boolean isAllowedAchievementType(String achievementType) {
        return "CERTIFICATION".equals(achievementType)
                || "EXPERIENCE".equals(achievementType);
    }

    // =========================================
    // 1. ADD TECHNICAL SKILL OR TOOL
    // =========================================

    public boolean addSkill(
            int userId,
            String skillName,
            String skillType) throws SQLException {

        if (!isAllowedSkillType(skillType)) {
            throw new IllegalArgumentException("Invalid skill type.");
        }

        String sql =
            "INSERT INTO USER_SKILL " +
            "(USER_ID, SKILL_NAME, SKILL_TYPE) " +
            "VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, skillName);
            ps.setString(3, skillType);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateSkill(
            int userId,
            int skillId,
            String skillName,
            String skillType) throws SQLException {

        if (!isAllowedSkillType(skillType)) {
            throw new IllegalArgumentException("Invalid skill type.");
        }

        String sql =
            "UPDATE USER_SKILL SET SKILL_NAME = ? " +
            "WHERE USER_ID = ? AND SKILL_ID = ? AND SKILL_TYPE = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, skillName);
            ps.setInt(2, userId);
            ps.setInt(3, skillId);
            ps.setString(4, skillType);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteSkill(
            int userId,
            int skillId,
            String skillType) throws SQLException {

        if (!isAllowedSkillType(skillType)) {
            throw new IllegalArgumentException("Invalid skill type.");
        }

        String sql =
            "DELETE FROM USER_SKILL " +
            "WHERE USER_ID = ? AND SKILL_ID = ? AND SKILL_TYPE = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, skillId);
            ps.setString(3, skillType);

            return ps.executeUpdate() > 0;
        }
    }

    // =========================================
    // 2. VIEW TECHNICAL SKILLS OR TOOLS
    // =========================================

    public List<Map<String, Object>> getSkills(
            int userId, String skillType) throws SQLException {

        List<Map<String, Object>> skills = new ArrayList<>();

        String sql =
            "SELECT SKILL_ID, SKILL_NAME, SKILL_TYPE " +
            "FROM USER_SKILL " +
            "WHERE USER_ID = ? AND SKILL_TYPE = ? " +
            "ORDER BY SKILL_NAME";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, skillType);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> skill = new LinkedHashMap<>();

                    skill.put("skillId", rs.getInt("SKILL_ID"));
                    skill.put("skillName", rs.getString("SKILL_NAME"));
                    skill.put("skillType", rs.getString("SKILL_TYPE"));

                    skills.add(skill);
                }
            }
        }

        return skills;
    }

    public List<String> getCareerRuleSkillSuggestions(
            String requirementType) throws SQLException {

        if (!"TECHNICAL_SKILL".equals(requirementType)
                && !"TOOL".equals(requirementType)) {
            throw new IllegalArgumentException("Invalid career requirement type.");
        }

        List<String> suggestions = new ArrayList<>();
        String sql =
            "SELECT DISTINCT REQUIREMENT_NAME FROM CAREER_REQUIREMENT " +
            "WHERE REQUIREMENT_TYPE = ? " +
            "AND LEFT(DESCRIPTION, 19) = ? " +
            "ORDER BY REQUIREMENT_NAME";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, requirementType);
            ps.setString(2, "SAMPLE_AHP_V1|RULE=");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String name = rs.getString("REQUIREMENT_NAME");
                    if (name != null && !name.isBlank()) {
                        suggestions.add(name);
                    }
                }
            }
        }

        return suggestions;
    }

    // =========================================
    // 3. ADD PROJECT
    // =========================================

    public boolean addProject(
            int userId,
            String projectName,
            String description,
            String role,
            String technologies,
            String projectUrl) throws SQLException {

        String sql =
            "INSERT INTO USER_PROJECT " +
            "(USER_ID, PROJECT_NAME, DESCRIPTION, ROLE, " +
            "TECHNOLOGIES, PROJECT_URL) " +
            "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, projectName);
            ps.setString(3, description);
            ps.setString(4, role);
            ps.setString(5, technologies);
            ps.setString(6, projectUrl);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateProject(
            int userId,
            int projectId,
            String projectName,
            String description,
            String role,
            String technologies,
            String projectUrl) throws SQLException {

        String sql =
            "UPDATE USER_PROJECT SET PROJECT_NAME = ?, DESCRIPTION = ?, " +
            "ROLE = ?, TECHNOLOGIES = ?, PROJECT_URL = ? " +
            "WHERE USER_ID = ? AND PROJECT_ID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, projectName);
            ps.setString(2, description);
            ps.setString(3, role);
            ps.setString(4, technologies);
            ps.setString(5, projectUrl);
            ps.setInt(6, userId);
            ps.setInt(7, projectId);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteProject(int userId, int projectId) throws SQLException {
        String sql =
            "DELETE FROM USER_PROJECT WHERE USER_ID = ? AND PROJECT_ID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, projectId);

            return ps.executeUpdate() > 0;
        }
    }

    // =========================================
    // 4. VIEW PROJECTS
    // =========================================

    public List<Map<String, Object>> getProjects(
            int userId) throws SQLException {

        List<Map<String, Object>> projects = new ArrayList<>();

        String sql =
            "SELECT PROJECT_ID, PROJECT_NAME, DESCRIPTION, " +
            "ROLE, TECHNOLOGIES, PROJECT_URL " +
            "FROM USER_PROJECT WHERE USER_ID = ? " +
            "ORDER BY PROJECT_ID DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> project = new LinkedHashMap<>();

                    project.put("projectId", rs.getInt("PROJECT_ID"));
                    project.put("projectName", rs.getString("PROJECT_NAME"));
                    project.put("description", rs.getString("DESCRIPTION"));
                    project.put("role", rs.getString("ROLE"));
                    project.put("technologies", rs.getString("TECHNOLOGIES"));
                    project.put("projectUrl", rs.getString("PROJECT_URL"));

                    projects.add(project);
                }
            }
        }

        return projects;
    }

    // =========================================
    // 5. ADD CERTIFICATION OR EXPERIENCE
    // =========================================

    public boolean addAchievement(
            int userId,
            String achievementType,
            String title,
            String organization,
            String description,
            Date startDate,
            Date endDate) throws SQLException {

        if (!isAllowedAchievementType(achievementType)) {
            throw new IllegalArgumentException("Invalid achievement type.");
        }

        String sql =
            "INSERT INTO USER_ACHIEVEMENT " +
            "(USER_ID, ACHIEVEMENT_TYPE, TITLE, " +
            "ORGANIZATION, DESCRIPTION, START_DATE, END_DATE) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, achievementType);
            ps.setString(3, title);
            ps.setString(4, organization);
            ps.setString(5, description);
            ps.setDate(6, startDate);
            ps.setDate(7, endDate);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateAchievement(
            int userId,
            int achievementId,
            String achievementType,
            String title,
            String organization,
            String description,
            Date startDate,
            Date endDate) throws SQLException {

        if (!isAllowedAchievementType(achievementType)) {
            throw new IllegalArgumentException("Invalid achievement type.");
        }

        String sql =
            "UPDATE USER_ACHIEVEMENT SET TITLE = ?, ORGANIZATION = ?, " +
            "DESCRIPTION = ?, START_DATE = ?, END_DATE = ? " +
            "WHERE USER_ID = ? AND ACHIEVEMENT_ID = ? AND ACHIEVEMENT_TYPE = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, title);
            ps.setString(2, organization);
            ps.setString(3, description);
            ps.setDate(4, startDate);
            ps.setDate(5, endDate);
            ps.setInt(6, userId);
            ps.setInt(7, achievementId);
            ps.setString(8, achievementType);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteAchievement(
            int userId,
            int achievementId,
            String achievementType) throws SQLException {

        if (!isAllowedAchievementType(achievementType)) {
            throw new IllegalArgumentException("Invalid achievement type.");
        }

        String sql =
            "DELETE FROM USER_ACHIEVEMENT " +
            "WHERE USER_ID = ? AND ACHIEVEMENT_ID = ? AND ACHIEVEMENT_TYPE = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, achievementId);
            ps.setString(3, achievementType);

            return ps.executeUpdate() > 0;
        }
    }

    // =========================================
    // 6. VIEW CERTIFICATIONS OR EXPERIENCE
    // =========================================

    public List<Map<String, Object>> getAchievements(
            int userId, String achievementType) throws SQLException {

        List<Map<String, Object>> achievements = new ArrayList<>();

        String sql =
            "SELECT ACHIEVEMENT_ID, ACHIEVEMENT_TYPE, " +
            "TITLE, ORGANIZATION, DESCRIPTION, " +
            "START_DATE, END_DATE " +
            "FROM USER_ACHIEVEMENT " +
            "WHERE USER_ID = ? AND ACHIEVEMENT_TYPE = ? " +
            "ORDER BY ACHIEVEMENT_ID DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, achievementType);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> achievement =
                        new LinkedHashMap<>();

                    achievement.put(
                        "achievementId",
                        rs.getInt("ACHIEVEMENT_ID")
                    );
                    achievement.put(
                        "title",
                        rs.getString("TITLE")
                    );
                    achievement.put(
                        "organization",
                        rs.getString("ORGANIZATION")
                    );
                    achievement.put(
                        "description",
                        rs.getString("DESCRIPTION")
                    );
                    achievement.put(
                        "startDate",
                        rs.getDate("START_DATE")
                    );
                    achievement.put(
                        "endDate",
                        rs.getDate("END_DATE")
                    );

                    achievements.add(achievement);
                }
            }
        }

        return achievements;
    }
}
