package com.careerpath.scraper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Complete temporary discovery result for one career-title group.
 */
public class CareerRoleDiscoveryResult {

    private final DiscoveredCareer career;
    private final List<DiscoveredRequirement> requirements;

    public CareerRoleDiscoveryResult(
            DiscoveredCareer career,
            List<DiscoveredRequirement> requirements) {
        this.career = career;
        this.requirements = requirements == null
                ? new ArrayList<>()
                : new ArrayList<>(requirements);
    }

    public DiscoveredCareer getCareer() {
        return career;
    }

    public List<DiscoveredRequirement> getRequirements() {
        return Collections.unmodifiableList(requirements);
    }

    public long getNewRequirementCount() {
        return requirements.stream()
                .filter(r -> r.getStatus()
                        == DiscoveredRequirement.Status.NEW)
                .count();
    }

    public long getReactivationCount() {
        return requirements.stream()
                .filter(r -> r.getStatus()
                        == DiscoveredRequirement.Status.REACTIVATE)
                .count();
    }

    public long getMissingRuleCount() {
        return requirements.stream()
                .filter(r -> r.getStatus()
                        == DiscoveredRequirement.Status.MISSING_RULE)
                .count();
    }
}
