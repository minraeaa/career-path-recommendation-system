package com.careerpath.scraper;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class CareerDiscoveryCache {
    private static final CareerDiscoveryCache INSTANCE = new CareerDiscoveryCache();
    private static final Duration DEFAULT_TTL = Duration.ofHours(24);
    private static final Duration MAX_LIFETIME = Duration.ofHours(48);
    private final Map<String, CacheEntry> entries = new ConcurrentHashMap<>();

    private CareerDiscoveryCache() {}
    public static CareerDiscoveryCache getInstance() { return INSTANCE; }

    public String store(long adminId, CareerDiscoveryBundle bundle) {
        if (adminId <= 0 || bundle == null) throw new IllegalArgumentException("Invalid discovery owner or result.");
        cleanupExpired();
        LocalDateTime now = LocalDateTime.now();
        entries.put(bundle.getDiscoveryId(), new CacheEntry(
                adminId, bundle, now, now.plus(DEFAULT_TTL), now.plus(MAX_LIFETIME)));
        return bundle.getDiscoveryId();
    }

    public Optional<CareerDiscoveryBundle> get(String id, long adminId) {
        CacheEntry e = validEntry(id, adminId);
        return e == null ? Optional.empty() : Optional.of(e.bundle);
    }

    public Optional<LocalDateTime> getExpiry(String id, long adminId) {
        CacheEntry e = validEntry(id, adminId);
        if (e == null) return Optional.empty();
        synchronized (e) { return Optional.of(e.expiresAt); }
    }

    public boolean extendAfterReviewActivity(String id, long adminId) {
        CacheEntry e = validEntry(id, adminId);
        if (e == null) return false;
        synchronized (e) {
            LocalDateTime proposed = LocalDateTime.now().plus(DEFAULT_TTL);
            e.expiresAt = proposed.isAfter(e.maximumExpiry) ? e.maximumExpiry : proposed;
            return true;
        }
    }

    /** Save an Admin decision in memory only. Key format: career:<index> or requirement:<careerIndex>:<requirementIndex>. */
    public boolean saveDecision(String id, long adminId, String key, String decision) {
        if (key == null || key.isBlank() || decision == null) return false;
        if (!("APPROVED".equals(decision) || "REJECTED".equals(decision))) return false;
        CacheEntry e = validEntry(id, adminId);
        if (e == null) return false;
        synchronized (e) {
            e.decisions.put(key, decision);
            LocalDateTime proposed = LocalDateTime.now().plus(DEFAULT_TTL);
            e.expiresAt = proposed.isAfter(e.maximumExpiry) ? e.maximumExpiry : proposed;
            return true;
        }
    }

    public String getDecision(String id, long adminId, String key) {
        CacheEntry e = validEntry(id, adminId);
        if (e == null) return null;
        synchronized (e) { return e.decisions.get(key); }
    }

    public Map<String, String> getDecisions(String id, long adminId) {
        CacheEntry e = validEntry(id, adminId);
        if (e == null) return java.util.Collections.emptyMap();
        synchronized (e) { return java.util.Collections.unmodifiableMap(new java.util.HashMap<>(e.decisions)); }
    }

    public boolean remove(String id, long adminId) {
        CacheEntry e = entries.get(id);
        return e != null && e.adminId == adminId && entries.remove(id, e);
    }

    public int cleanupExpired() {
        int removed = 0;
        LocalDateTime now = LocalDateTime.now();
        for (Map.Entry<String, CacheEntry> item : entries.entrySet()) {
            CacheEntry e = item.getValue();
            synchronized (e) {
                if (!now.isBefore(e.expiresAt) && entries.remove(item.getKey(), e)) removed++;
            }
        }
        return removed;
    }

    private CacheEntry validEntry(String id, long adminId) {
        if (id == null || id.isBlank() || adminId <= 0) return null;
        CacheEntry e = entries.get(id);
        if (e == null) return null;
        synchronized (e) {
            if (!LocalDateTime.now().isBefore(e.expiresAt)) {
                entries.remove(id, e);
                return null;
            }
            return e.adminId == adminId ? e : null;
        }
    }

    private static final class CacheEntry {
        final long adminId;
        final CareerDiscoveryBundle bundle;
        final LocalDateTime createdAt;
        final LocalDateTime maximumExpiry;
        final Map<String, String> decisions = new ConcurrentHashMap<>();
        LocalDateTime expiresAt;

        CacheEntry(long adminId, CareerDiscoveryBundle bundle, LocalDateTime createdAt,
                   LocalDateTime expiresAt, LocalDateTime maximumExpiry) {
            this.adminId = adminId;
            this.bundle = bundle;
            this.createdAt = createdAt;
            this.expiresAt = expiresAt;
            this.maximumExpiry = maximumExpiry;
        }
    }
}
