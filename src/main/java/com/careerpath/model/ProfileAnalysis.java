package com.careerpath.model;

import java.sql.Timestamp;

public class ProfileAnalysis {
    private long analysisId;
    private long userId;
    private String strength;
    private String weakness;
    private Timestamp analysisDate;
    private Long careerId;
    private Long assessmentId;

    public long getAnalysisId() { return analysisId; }
    public void setAnalysisId(long analysisId) { this.analysisId = analysisId; }
    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
    public String getStrength() { return strength; }
    public void setStrength(String strength) { this.strength = strength; }
    public String getWeakness() { return weakness; }
    public void setWeakness(String weakness) { this.weakness = weakness; }
    public Timestamp getAnalysisDate() { return analysisDate; }
    public void setAnalysisDate(Timestamp analysisDate) { this.analysisDate = analysisDate; }
    public Long getCareerId() { return careerId; }
    public void setCareerId(Long careerId) { this.careerId = careerId; }
    public Long getAssessmentId() { return assessmentId; }
    public void setAssessmentId(Long assessmentId) { this.assessmentId = assessmentId; }
}
