package com.careerpath.model;

import java.time.LocalDateTime;

public class CareerRecommendation {

    private long recommendationId;
    private String recommendationBatchId;
    private int userId;
    private int careerId;
    private double suitabilityScore;
    private int ranking;
    private LocalDateTime recommendationDate;

    public long getRecommendationId() {
        return recommendationId;
    }

    public void setRecommendationId(long recommendationId) {
        this.recommendationId = recommendationId;
    }

    public String getRecommendationBatchId() {
        return recommendationBatchId;
    }

    public void setRecommendationBatchId(String recommendationBatchId) {
        this.recommendationBatchId = recommendationBatchId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getCareerId() {
        return careerId;
    }

    public void setCareerId(int careerId) {
        this.careerId = careerId;
    }

    public double getSuitabilityScore() {
        return suitabilityScore;
    }

    public void setSuitabilityScore(double suitabilityScore) {
        this.suitabilityScore = suitabilityScore;
    }

    public int getRanking() {
        return ranking;
    }

    public void setRanking(int ranking) {
        this.ranking = ranking;
    }

    public LocalDateTime getRecommendationDate() {
        return recommendationDate;
    }

    public void setRecommendationDate(LocalDateTime recommendationDate) {
        this.recommendationDate = recommendationDate;
    }
}
