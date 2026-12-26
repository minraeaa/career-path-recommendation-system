package com.careerpath.scraper;

import com.careerpath.model.Career;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Orchestrates career-title discovery and requirement comparison for each
 * discovered title group. It performs no permanent database writes.
 */
public class CompleteCareerDiscoveryService {

    private final CareerDiscoveryService careerDiscoveryService;
    private final CareerRequirementDiscoveryService requirementDiscoveryService;

    public CompleteCareerDiscoveryService() {
        this(new CareerDiscoveryService(),
             new CareerRequirementDiscoveryService());
    }

    public CompleteCareerDiscoveryService(
            CareerDiscoveryService careerDiscoveryService,
            CareerRequirementDiscoveryService requirementDiscoveryService) {
        this.careerDiscoveryService = careerDiscoveryService;
        this.requirementDiscoveryService = requirementDiscoveryService;
    }

    public CareerDiscoveryBundle discover(List<JobPosting> postings)
            throws SQLException {

        if (postings == null || postings.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one job posting is required for career discovery.");
        }

        List<DiscoveredCareer> discoveredCareers =
                careerDiscoveryService.discover(postings);

        List<CareerRoleDiscoveryResult> roleResults = new ArrayList<>();

        for (DiscoveredCareer discoveredCareer : discoveredCareers) {

            List<DiscoveredRequirement> requirements;

            if (discoveredCareer.getMatchType()
                    == DiscoveredCareer.MatchType.EXISTING) {

                Career existingCareer = discoveredCareer.getMatchedCareer();

                requirements = requirementDiscoveryService.discover(
                        discoveredCareer.getEvidencePostings(),
                        existingCareer);

            } else {
                // New roles are compared as having no existing requirements.
                // Possible duplicates remain unlinked until Admin resolves
                // whether they are genuinely separate careers.
                requirements = requirementDiscoveryService.discover(
                        discoveredCareer.getEvidencePostings(),
                        null);
            }

            roleResults.add(new CareerRoleDiscoveryResult(
                    discoveredCareer, requirements));
        }

        return new CareerDiscoveryBundle(postings.size(), roleResults);
    }
}
