
package com.careerpath.dao;

import com.careerpath.model.CareerRecommendation;
import com.careerpath.util.DBConnection;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class CareerRecommendationDAO {

    public long saveSnapshot(
            int accountId,
            List<CareerRecommendation> recommendations)
            throws SQLException {

        validateRecommendations(accountId, recommendations);

        String findLatestRunSql =
            "SELECT RUN_ID FROM recommendation_run " +
            "WHERE USER_ID = ? ORDER BY RUN_ID DESC LIMIT 1";

        String insertRunSql =
            "INSERT INTO recommendation_run (USER_ID) VALUES (?)";

        String insertRecommendationSql =
            "INSERT INTO CAREER_RECOMMENDATION " +
            "(USER_ID, CAREER_ID, SUITABILITY_SCORE, RANKING, " +
            "RECOMMENDATION_DATE, RUN_ID) " +
            "VALUES (?, ?, ?, ?, NOW(), ?)";

        try (Connection connection = DBConnection.getConnection()) {

            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);

            try {
                Long latestRunId = null;

                // Find the student's latest recommendation run.
                try (PreparedStatement ps =
                        connection.prepareStatement(findLatestRunSql)) {

                    ps.setInt(1, accountId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            latestRunId = rs.getLong("RUN_ID");
                        }
                    }
                }

                // Avoid duplicate history when the page is refreshed
                // and the recommendation results have not changed.
                if (latestRunId != null &&
                    matchesSnapshot(
                        connection,
                        accountId,
                        latestRunId,
                        recommendations
                    )) {

                    for (CareerRecommendation item : recommendations) {
                        item.setRunId(latestRunId);
                    }
                    connection.commit();
                    return latestRunId;
                }

                // Create a new recommendation run.
                long runId;

                try (PreparedStatement ps =
                        connection.prepareStatement(
                            insertRunSql,
                            Statement.RETURN_GENERATED_KEYS
                        )) {

                    ps.setInt(1, accountId);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                            "Unable to create recommendation run."
                        );
                    }

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException(
                                "Recommendation RUN_ID was not generated."
                            );
                        }

                        runId = keys.getLong(1);
                    }
                }

                // Save all career recommendations using the same RUN_ID.
                try (PreparedStatement ps =
                        connection.prepareStatement(
                            insertRecommendationSql
                        )) {

                    for (CareerRecommendation item : recommendations) {

                        item.setRunId(runId);
                        ps.setInt(1, accountId);
                        ps.setLong(2, item.getCareerId());

                        ps.setBigDecimal(
                            3,
                            BigDecimal.valueOf(
                                item.getSuitabilityScore()
                            ).setScale(2, RoundingMode.HALF_UP)
                        );

                        ps.setInt(4, item.getRanking());
                        ps.setLong(5, runId);

                        ps.addBatch();
                    }

                    ps.executeBatch();
                }

                connection.commit();
                return runId;

            } catch (SQLException | RuntimeException ex) {

                connection.rollback();
                throw ex;

            } finally {

                connection.setAutoCommit(originalAutoCommit);
            }
        }
    }

    private boolean matchesSnapshot(
        Connection connection,
        int accountId,
        long runId,
        List<CareerRecommendation> currentRecommendations)
        throws SQLException {

    String sql =
        "SELECT CAREER_ID, SUITABILITY_SCORE, RANKING " +
        "FROM CAREER_RECOMMENDATION " +
        "WHERE USER_ID = ? AND RUN_ID = ? " +
        "ORDER BY RANKING, CAREER_ID";

    Map<Integer, CareerRecommendation> saved = new TreeMap<>();

    try (PreparedStatement statement =
            connection.prepareStatement(sql)) {

        statement.setInt(1, accountId);
        statement.setLong(2, runId);

        try (ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {

                int careerId = rs.getInt("CAREER_ID");

                CareerRecommendation item =
                    new CareerRecommendation();

                item.setCareerId(careerId);
                item.setRunId(runId);

                item.setSuitabilityScore(
                    rs.getBigDecimal("SUITABILITY_SCORE").doubleValue()
                );

                item.setRanking(rs.getInt("RANKING"));

                saved.put(careerId, item);
            }
        }
    }

    if (saved.size() != currentRecommendations.size()) {
        return false;
    }

    for (CareerRecommendation current : currentRecommendations) {

        CareerRecommendation previous =
            saved.get(current.getCareerId());

        if (previous == null ||
            previous.getRanking() != current.getRanking()) {
            return false;
        }

        BigDecimal previousScore =
            BigDecimal.valueOf(previous.getSuitabilityScore())
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal currentScore =
            BigDecimal.valueOf(current.getSuitabilityScore())
                .setScale(2, RoundingMode.HALF_UP);

        if (previousScore.compareTo(currentScore) != 0) {
            return false;
        }
    }

    return true;
}

    private void validateRecommendations(
            int accountId,
            List<CareerRecommendation> recommendations) {

        if (accountId <= 0 ||
            recommendations == null ||
            recommendations.size() != 5) {

            throw new IllegalArgumentException(
                "A valid account and five career recommendations are required."
            );
        }

        Set<Integer> careerIds = new HashSet<>();
        Set<Integer> ranks = new HashSet<>();
        for (CareerRecommendation item : recommendations) {

            if (item == null ||
                item.getCareerId() <= 0 ||
                item.getRanking() < 1 ||
                item.getRanking() > 5 ||
                !careerIds.add(item.getCareerId()) ||
                !ranks.add(item.getRanking()) ||
                !Double.isFinite(item.getSuitabilityScore()) ||
                item.getSuitabilityScore() < 0 ||
                item.getSuitabilityScore() > 100) {

                throw new IllegalArgumentException(
                    "Recommendation data is invalid."
                );
            }
        }
    }

public Map<String, Object> getLatestTargetCareerSummary(
        int accountId, int careerId) throws SQLException {

    String sql =
        "SELECT c.CAREER_NAME, " +
        "(SELECT cr.SUITABILITY_SCORE " +
        " FROM CAREER_RECOMMENDATION cr " +
        " WHERE cr.USER_ID = ? " +
        " AND cr.CAREER_ID = c.CAREER_ID " +
        " ORDER BY cr.RUN_ID DESC, cr.RECOMMENDATION_DATE DESC " +
        " LIMIT 1) AS SUITABILITY_SCORE " +
        "FROM CAREER c " +
        "WHERE c.CAREER_ID = ?";

    try (Connection connection = DBConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setInt(1, accountId);
        statement.setInt(2, careerId);

        try (ResultSet rs = statement.executeQuery()) {

            if (!rs.next()) {
                return null;
            }

            Map<String, Object> result = new TreeMap<>();

            result.put("careerName", rs.getString("CAREER_NAME"));
            result.put("suitabilityScore",
                    rs.getBigDecimal("SUITABILITY_SCORE"));

            return result;
        }
    }
}

}
