package com.careerpath.scraper;

import com.careerpath.model.Career;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Temporary in-memory result for one discovered career-title group.
 * No database writes are performed by this class.
 */
public class DiscoveredCareer {

    public enum MatchType {
        EXISTING,
        POSSIBLE_DUPLICATE,
        NEW
    }

    private final String normalisedTitle;
    private String suggestedCareerName;
    private int occurrenceCount;
    private MatchType matchType = MatchType.NEW;
    private Career matchedCareer;
    private double matchSimilarity;
    private final List<String> observedTitles = new ArrayList<>();
    private final List<JobPosting> evidencePostings = new ArrayList<>();

    public DiscoveredCareer(String normalisedTitle) {
        this.normalisedTitle = normalisedTitle;
        this.suggestedCareerName = normalisedTitle;
    }

    public String getNormalisedTitle() {
        return normalisedTitle;
    }

    public String getSuggestedCareerName() {
        return suggestedCareerName;
    }

    public void setSuggestedCareerName(String suggestedCareerName) {
        this.suggestedCareerName = suggestedCareerName;
    }

    public int getOccurrenceCount() {
        return occurrenceCount;
    }

    public void incrementOccurrenceCount() {
        occurrenceCount++;
    }

    public MatchType getMatchType() {
        return matchType;
    }

    public void setMatchType(MatchType matchType) {
        this.matchType = matchType;
    }

    public Career getMatchedCareer() {
        return matchedCareer;
    }

    public void setMatchedCareer(Career matchedCareer) {
        this.matchedCareer = matchedCareer;
    }

    public double getMatchSimilarity() {
        return matchSimilarity;
    }

    public void setMatchSimilarity(double matchSimilarity) {
        this.matchSimilarity = matchSimilarity;
    }

    public void addObservedTitle(String title) {
        if (title != null && !title.isBlank()
                && !observedTitles.contains(title.trim())) {
            observedTitles.add(title.trim());
        }
    }

    public List<String> getObservedTitles() {
        return Collections.unmodifiableList(observedTitles);
    }

    public void addEvidencePosting(JobPosting posting) {
        if (posting != null) {
            evidencePostings.add(posting);
        }
    }

    public List<JobPosting> getEvidencePostings() {
        return Collections.unmodifiableList(evidencePostings);
    }
}
