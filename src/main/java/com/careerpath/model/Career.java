
package com.careerpath.model;

public class Career {

    private long careerId;
    private String careerName;
    private String careerDomain;
    private String description;
    private int requirementCount;

    public long getCareerId() {
        return careerId;
    }

    public void setCareerId(long careerId) {
        this.careerId = careerId;
    }

    public String getCareerName() {
        return careerName;
    }

    public void setCareerName(String careerName) {
        this.careerName = careerName;
    }

    public String getCareerDomain() {
        return careerDomain;
    }

    public void setCareerDomain(String careerDomain) {
        this.careerDomain = careerDomain;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getRequirementCount() {
        return requirementCount;
    }

    public void setRequirementCount(int requirementCount) {
        this.requirementCount = requirementCount;
    }
}
