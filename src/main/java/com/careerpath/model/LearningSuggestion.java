package com.careerpath.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class LearningSuggestion {
    private long suggestionId;
    private long analysisId;
    private Timestamp suggestionDate;
    private List<Long> resourceIds = new ArrayList<>();

    public long getSuggestionId() { return suggestionId; }
    public void setSuggestionId(long suggestionId) { this.suggestionId = suggestionId; }
    public long getAnalysisId() { return analysisId; }
    public void setAnalysisId(long analysisId) { this.analysisId = analysisId; }
    public Timestamp getSuggestionDate() { return suggestionDate; }
    public void setSuggestionDate(Timestamp suggestionDate) { this.suggestionDate = suggestionDate; }
    public List<Long> getResourceIds() { return resourceIds; }
    public void setResourceIds(List<Long> resourceIds) {
        this.resourceIds = resourceIds == null ? new ArrayList<>() : new ArrayList<>(resourceIds);
    }
}
