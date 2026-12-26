package com.careerpath.scraper;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * In-memory result of one complete career discovery run.
 *
 * This object is temporary and is not persisted by this class.
 * A controller/cache layer should assign an expiry and bind it to the
 * authenticated Admin who initiated the discovery.
 */
public class CareerDiscoveryBundle {

    private final String discoveryId;
    private final LocalDateTime createdAt;
    private final LocalDateTime expiresAt;
    private final int totalPostings;
    private final List<CareerRoleDiscoveryResult> careerResults;

    public CareerDiscoveryBundle(
            int totalPostings,
            List<CareerRoleDiscoveryResult> careerResults) {

        this.discoveryId = UUID.randomUUID().toString();
        this.createdAt = LocalDateTime.now();
        this.expiresAt = createdAt.plusHours(24);
        this.totalPostings = totalPostings;
        this.careerResults = careerResults == null
                ? new ArrayList<>()
                : new ArrayList<>(careerResults);
    }

    public String getDiscoveryId() {
        return discoveryId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public int getTotalPostings() {
        return totalPostings;
    }

    public List<CareerRoleDiscoveryResult> getCareerResults() {
        return Collections.unmodifiableList(careerResults);
    }

    public long getNewCareerCount() {
        return careerResults.stream()
                .filter(r -> r.getCareer().getMatchType()
                        == DiscoveredCareer.MatchType.NEW)
                .count();
    }

    public long getExistingCareerCount() {
        return careerResults.stream()
                .filter(r -> r.getCareer().getMatchType()
                        == DiscoveredCareer.MatchType.EXISTING)
                .count();
    }

    public long getPossibleDuplicateCount() {
        return careerResults.stream()
                .filter(r -> r.getCareer().getMatchType()
                        == DiscoveredCareer.MatchType.POSSIBLE_DUPLICATE)
                .count();
    }
}
