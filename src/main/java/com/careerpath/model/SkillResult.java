package com.careerpath.model;

public class SkillResult {

    private int skillId;
    private String skillName;
    private double averageScore;
    private double percentageScore;
    private String skillLevel;

    public SkillResult() {
    }

    public SkillResult(
            int skillId,
            String skillName,
            double averageScore,
            double percentageScore,
            String skillLevel) {

        this.skillId = skillId;
        this.skillName = skillName;
        this.averageScore = averageScore;
        this.percentageScore = percentageScore;
        this.skillLevel = skillLevel;
    }

    public int getSkillId() {
        return skillId;
    }

    public void setSkillId(int skillId) {
        this.skillId = skillId;
    }

    public String getSkillName() {
        return skillName;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }

    public double getAverageScore() {
        return averageScore;
    }

    public void setAverageScore(double averageScore) {
        this.averageScore = averageScore;
    }

    public double getPercentageScore() {
        return percentageScore;
    }

    public void setPercentageScore(double percentageScore) {
        this.percentageScore = percentageScore;
    }

    public String getSkillLevel() {
        return skillLevel;
    }

    public void setSkillLevel(String skillLevel) {
        this.skillLevel = skillLevel;
    }
}