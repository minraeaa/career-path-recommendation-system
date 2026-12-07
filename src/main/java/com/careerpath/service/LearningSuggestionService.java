package com.careerpath.service;

import com.careerpath.service.CareerRuleScoringService.RuleOutcome;
import com.careerpath.service.CareerRuleScoringService.ScoreReport;
import com.careerpath.util.DBConnection;

import java.net.URI;
import java.net.URISyntaxException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Read-only Learning Suggestion service.
 *
 * Recommendations are derived from the SAME scored career requirements used by
 * Profile Analysis. Resource titles/links are fetched ONLY from active records
 * in LEARNING_RESOURCE. Nothing is fabricated or written to the database.
 */
public final class LearningSuggestionService {
    private static final Logger LOG = Logger.getLogger(LearningSuggestionService.class.getName());
    private static final int MAX_RESOURCES_PER_SKILL = 3;

    public LearningPlan build(ScoreReport report) {
        if (report == null) {
            throw new IllegalArgumentException("A career scoring report is required.");
        }
        if (!report.isComplete()) {
            return new LearningPlan(report.getCareerId(), report.getCareerName(),
                    report.getSuitabilityPercent(), Collections.emptyList(), true);
        }

        // Same definition of 'area to develop' as Profile Analysis:
        // technical skills / tools not currently listed by the student.
        List<RuleOutcome> gaps = new ArrayList<>();
        for (RuleOutcome outcome : report.getRuleOutcomes()) {
            if ("NOT_LISTED".equals(outcome.getStatus())
                    && ("TECHNICAL_SKILL".equals(outcome.getRequirementType())
                        || "TOOL".equals(outcome.getRequirementType()))) {
                gaps.add(outcome);
            }
        }
        gaps.sort(Comparator.comparingDouble(RuleOutcome::getContributionPercent).reversed()
                .thenComparing(RuleOutcome::getRequirementName));

        Map<String, List<Resource>> resourcesBySkill = Collections.emptyMap();
        boolean resourceCatalogAvailable = true;
        try (Connection con = DBConnection.getConnection()) {
            resourcesBySkill = loadResources(con);
        } catch (SQLException ex) {
            // A missing/unfinished resource catalog should not hide actual skill gaps.
            LOG.log(Level.WARNING, "Learning resources could not be loaded", ex);
            resourceCatalogAvailable = false;
        }

        List<SkillSuggestion> suggestions = new ArrayList<>();
        for (RuleOutcome gap : gaps) {
            List<Resource> matched = resourcesBySkill.getOrDefault(
                    canonicalSkill(gap.getRequirementName()), Collections.emptyList());
            int limit = Math.min(MAX_RESOURCES_PER_SKILL, matched.size());
            suggestions.add(new SkillSuggestion(gap.getRequirementName(),
                    gap.getRequirementType(),
                    Collections.unmodifiableList(new ArrayList<>(matched.subList(0, limit)))));
        }
        return new LearningPlan(report.getCareerId(), report.getCareerName(),
                report.getSuitabilityPercent(),
                Collections.unmodifiableList(suggestions), resourceCatalogAvailable);
    }

    private Map<String, List<Resource>> loadResources(Connection con) throws SQLException {
        String sql = "SELECT RESOURCE_ID, TITLE, RESOURCE_TYPE, SKILL_NAME, "
                + "DESCRIPTION, RESOURCE_URL FROM LEARNING_RESOURCE "
                + "WHERE IS_ACTIVE=1 ORDER BY RESOURCE_ID";
        Map<String, List<Resource>> bySkill = new HashMap<>();
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String skillName = rs.getString("SKILL_NAME");
                String title = rs.getString("TITLE");
                if (skillName == null || skillName.isBlank()
                        || title == null || title.isBlank()) {
                    continue;
                }
                String url = safeHttpUrl(rs.getString("RESOURCE_URL"));
                Resource resource = new Resource(rs.getLong("RESOURCE_ID"),
                        title, rs.getString("RESOURCE_TYPE"),
                        rs.getString("DESCRIPTION"), url);
                bySkill.computeIfAbsent(canonicalSkill(skillName), k -> new ArrayList<>())
                        .add(resource);
            }
        }
        return bySkill;
    }

    /** Reject javascript:, data:, malformed and hostless URLs from admin-entered data. */
    private static String safeHttpUrl(String raw) {
        if (raw == null || raw.isBlank()) return null;
        try {
            URI uri = new URI(raw.trim());
            String scheme = uri.getScheme();
            if (scheme == null || uri.getHost() == null
                    || !("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))) {
                return null;
            }
            return uri.toASCIIString();
        } catch (URISyntaxException ex) {
            return null;
        }
    }

    private static String canonicalSkill(String raw) {
        String normalized = raw.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9+#]", "");
        // Narrow equivalences used by the existing career matching prototype.
        switch (normalized) {
            case "javadevelopment": return "java";
            case "restfulapiintegration": return "restapiintegration";
            case "html5": return "html";
            case "css3": return "css";
            case "reactjs": return "react";
            default: return normalized;
        }
    }

    public static final class LearningPlan {
        private final long careerId;
        private final String careerName;
        private final Double suitabilityPercent;
        private final List<SkillSuggestion> suggestions;
        private final boolean resourceCatalogAvailable;

        LearningPlan(long careerId, String careerName, Double suitabilityPercent,
                     List<SkillSuggestion> suggestions, boolean resourceCatalogAvailable) {
            this.careerId = careerId;
            this.careerName = careerName;
            this.suitabilityPercent = suitabilityPercent;
            this.suggestions = suggestions;
            this.resourceCatalogAvailable = resourceCatalogAvailable;
        }
        public long getCareerId() { return careerId; }
        public String getCareerName() { return careerName; }
        public Double getSuitabilityPercent() { return suitabilityPercent; }
        public List<SkillSuggestion> getSuggestions() { return suggestions; }
        public boolean isResourceCatalogAvailable() { return resourceCatalogAvailable; }
        public int getAreaCount() { return suggestions.size(); }
        public int getCuratedResourceCount() {
            int count = 0;
            for (SkillSuggestion s : suggestions) count += s.getResources().size();
            return count;
        }
    }

    public static final class SkillSuggestion {
        private final String skillName;
        private final String requirementType;
        private final List<Resource> resources;

        SkillSuggestion(String skillName, String requirementType, List<Resource> resources) {
            this.skillName = skillName;
            this.requirementType = requirementType;
            this.resources = resources;
        }
        public String getSkillName() { return skillName; }
        public String getRequirementType() { return requirementType; }
        public List<Resource> getResources() { return resources; }
        public String getTypeLabel() {
            return "TOOL".equals(requirementType) ? "Tool / Technology" : "Technical Skill";
        }
    }

    public static final class Resource {
        private final long id;
        private final String title;
        private final String type;
        private final String description;
        private final String url;

        Resource(long id, String title, String type, String description, String url) {
            this.id = id; this.title = title; this.type = type;
            this.description = description; this.url = url;
        }
        public long getId() { return id; }
        public String getTitle() { return title; }
        public String getType() { return type; }
        public String getDescription() { return description; }
        public String getUrl() { return url; }
    }
}
