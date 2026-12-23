
package com.careerpath.scraper;

public class RequirementFrequency {

    private String requirementName;
    private String requirementType;
    private int occurrenceCount;
    private double frequencyPercentage;

    public RequirementFrequency(String requirementName,
                                String requirementType) {
        this.requirementName = requirementName;
        this.requirementType = requirementType;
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

    public void incrementOccurrence() {
        occurrenceCount++;
    }

    public void calculatePercentage(int totalPostings) {
        if (totalPostings > 0) {
            frequencyPercentage =
                (occurrenceCount * 100.0) / totalPostings;
        }
    }
}
