package com.careerpath.scraper;

import com.careerpath.dao.CareerRequirementDAO;
import com.careerpath.dao.CareerRequirementRuleDAO;
import com.careerpath.model.Career;
import com.careerpath.model.CareerRequirement;
import com.careerpath.model.CareerRequirementRule;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Analyses requirements for one discovered career and compares them with
 * the current database configuration.
 *
 * Pass null as existingCareer when analysing a genuinely new career.
 * This service is read-only: it never inserts, updates or reactivates records.
 */
public class CareerRequirementDiscoveryService {

    private final RequirementFrequencyAnalyzer frequencyAnalyzer;
    private final CareerRequirementDAO requirementDAO;
    private final CareerRequirementRuleDAO ruleDAO;

    public CareerRequirementDiscoveryService() {
        this(new RequirementFrequencyAnalyzer(),
             new CareerRequirementDAO(),
             new CareerRequirementRuleDAO());
    }

    public CareerRequirementDiscoveryService(
            RequirementFrequencyAnalyzer frequencyAnalyzer,
            CareerRequirementDAO requirementDAO,
            CareerRequirementRuleDAO ruleDAO) {

        this.frequencyAnalyzer = frequencyAnalyzer;
        this.requirementDAO = requirementDAO;
        this.ruleDAO = ruleDAO;
    }

    public List<DiscoveredRequirement> discover(
            List<JobPosting> postings,
            Career existingCareer) throws SQLException {

        List<RequirementFrequency> frequencies =
        SupportedPersonalSkillFilter.filter(
                frequencyAnalyzer.analyze(postings)
        );

        List<DiscoveredRequirement> results = new ArrayList<>();

        if (existingCareer == null) {
            for (RequirementFrequency frequency : frequencies) {
                results.add(new DiscoveredRequirement(
                        frequency,
                        DiscoveredRequirement.Status.NEW,
                        null,
                        false));
            }
            return results;
        }

        long careerId = existingCareer.getCareerId();

        List<CareerRequirement> existingRequirements =
                requirementDAO.getByCareerId(careerId);

        List<CareerRequirementRule> existingRules =
                ruleDAO.getByCareerId(careerId);

        for (RequirementFrequency frequency : frequencies) {

            CareerRequirement matched = findRequirement(
                    frequency, existingRequirements);

            if (matched == null) {
                results.add(new DiscoveredRequirement(
                        frequency,
                        DiscoveredRequirement.Status.NEW,
                        null,
                        false));
                continue;
            }

            boolean hasActiveRule = hasActiveRule(
                    matched.getRequirementId(), existingRules);

            if (!matched.isActive()) {
                results.add(new DiscoveredRequirement(
                        frequency,
                        DiscoveredRequirement.Status.REACTIVATE,
                        matched,
                        hasActiveRule));
            } else if (!hasActiveRule) {
                results.add(new DiscoveredRequirement(
                        frequency,
                        DiscoveredRequirement.Status.MISSING_RULE,
                        matched,
                        false));
            } else {
                results.add(new DiscoveredRequirement(
                        frequency,
                        DiscoveredRequirement.Status.EXISTING_ACTIVE,
                        matched,
                        true));
            }
        }

        return results;
    }

    private CareerRequirement findRequirement(
            RequirementFrequency frequency,
            List<CareerRequirement> existingRequirements) {

        for (CareerRequirement existing : existingRequirements) {
            if (existing == null) {
                continue;
            }

            boolean sameName = normalise(existing.getRequirementName())
                    .equals(normalise(frequency.getRequirementName()));

            boolean sameType = normalise(existing.getRequirementType())
                    .equals(normalise(frequency.getRequirementType()));

            if (sameName && sameType) {
                return existing;
            }
        }

        return null;
    }

    private boolean hasActiveRule(
            long requirementId,
            List<CareerRequirementRule> rules) {

        for (CareerRequirementRule rule : rules) {
            if (rule != null
                    && rule.getRequirementId() == requirementId
                    && rule.isActive()) {
                return true;
            }
        }
        return false;
    }

    private String normalise(String value) {
        return value == null
                ? ""
                : value.trim().replaceAll("\\s+", " ")
                        .toLowerCase(java.util.Locale.ROOT);
    }
}
