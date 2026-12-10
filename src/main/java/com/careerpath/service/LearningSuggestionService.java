package com.careerpath.service;

import com.careerpath.dao.LearningSuggestionDAO;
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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Generates Learning Suggestions from the same career scoring report and persists their resource links. */
public final class LearningSuggestionService {
    private static final Logger LOG = Logger.getLogger(LearningSuggestionService.class.getName());
    private static final int MAX_RESOURCES_PER_SKILL = 3;
    private final LearningSuggestionDAO suggestionDAO = new LearningSuggestionDAO();

    public LearningPlan build(ScoreReport report) {
        if (report == null) throw new IllegalArgumentException("A career scoring report is required.");
        if (!report.isComplete()) {
            return new LearningPlan(report.getCareerId(), report.getCareerName(),
                    report.getSuitabilityPercent(), Collections.emptyList(), true);
        }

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
                report.getSuitabilityPercent(), Collections.unmodifiableList(suggestions),
                resourceCatalogAvailable);
    }

    /** Builds the existing recommendation result, then persists its LearningSuggestion and resource links. */
    public LearningPlan buildAndSave(ScoreReport report, long analysisId) throws SQLException {
        LearningPlan plan = build(report);
        if (report == null || !report.isComplete() || !plan.isResourceCatalogAvailable()) return plan;

        Set<Long> resourceIds = new LinkedHashSet<>();
        for (SkillSuggestion suggestion : plan.getSuggestions()) {
            for (Resource resource : suggestion.getResources()) resourceIds.add(resource.getId());
        }
        suggestionDAO.saveOrReplaceResources(analysisId, new ArrayList<>(resourceIds));
        return plan;
    }

    private Map<String, List<Resource>> loadResources(Connection con) throws SQLException {
        String sql = "SELECT resourcesId, resourcesName, resourcesType, skillName, "
                + "resourcesDesc, resourcesUrl FROM learning_resource "
                + "WHERE is_active=1 ORDER BY resourcesId";
        Map<String, List<Resource>> bySkill = new HashMap<>();
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String skillName = rs.getString("skillName");
                String title = rs.getString("resourcesName");
                if (skillName == null || skillName.isBlank() || title == null || title.isBlank()) continue;
                String url = safeHttpUrl(rs.getString("resourcesUrl"));
                Resource resource = new Resource(rs.getLong("resourcesId"), title,
                        rs.getString("resourcesType"), rs.getString("resourcesDesc"), url);
                bySkill.computeIfAbsent(canonicalSkill(skillName), k -> new ArrayList<>()).add(resource);
            }
        }
        return bySkill;
    }

    private static String safeHttpUrl(String raw) {
        if (raw == null || raw.isBlank()) return null;
        try {
            URI uri = new URI(raw.trim());
            String scheme = uri.getScheme();
            if (scheme == null || uri.getHost() == null
                    || !("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))) return null;
            return uri.toASCIIString();
        } catch (URISyntaxException ex) {
            return null;
        }
    }

    private static String canonicalSkill(String raw) {
        String normalized = raw.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9+#]", "");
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
            this.careerId = careerId; this.careerName = careerName;
            this.suitabilityPercent = suitabilityPercent; this.suggestions = suggestions;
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
            this.skillName = skillName; this.requirementType = requirementType; this.resources = resources;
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
            this.id = id; this.title = title; this.type = type; this.description = description; this.url = url;
        }
        public long getId() { return id; }
        public String getTitle() { return title; }
        public String getType() { return type; }
        public String getDescription() { return description; }
        public String getUrl() { return url; }
    }
}
