package com.careerpath.scraper;

import com.careerpath.model.CareerRequirement;

/**
 * Temporary requirement suggestion produced during discovery.
 * It is not persisted until an Admin approves the proposed change.
 */
public class DiscoveredRequirement {

    public enum Status {
        NEW,
        EXISTING_ACTIVE,
        REACTIVATE,
        MISSING_RULE
    }

    private final String requirementName;
    private final String requirementType;
    private final int occurrenceCount;
    private final double frequencyPercentage;
    private Status status;
    private CareerRequirement existingRequirement;
    private boolean hasActiveRule;

    public DiscoveredRequirement(
            RequirementFrequency frequency,
            Status status,
            CareerRequirement existingRequirement,
            boolean hasActiveRule) {

        this.requirementName = frequency.getRequirementName();
        this.requirementType = frequency.getRequirementType();
        this.occurrenceCount = frequency.getOccurrenceCount();
        this.frequencyPercentage = frequency.getFrequencyPercentage();
        this.status = status;
        this.existingRequirement = existingRequirement;
        this.hasActiveRule = hasActiveRule;
    }

    public String getRequirementName() {
        return requirementName;
    }

    public String getRequirementType() {
        return requirementType;
    }

    public int getOccurrenceCount() {
        return occurrenceCount;
    }

    public double getFrequencyPercentage() {
        return frequencyPercentage;
    }

    public Status getStatus() {
        return status;
    }

    public CareerRequirement getExistingRequirement() {
        return existingRequirement;
    }

    public boolean hasActiveRule() {
        return hasActiveRule;
    }
}
