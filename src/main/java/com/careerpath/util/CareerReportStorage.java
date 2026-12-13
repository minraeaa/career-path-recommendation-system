package com.careerpath.util;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Resolves the same private report directory used by CareerRecommendationController.
 * Configure CPRS_REPORT_DIR to an absolute directory outside the deployed web root.
 */
public final class CareerReportStorage {
    private CareerReportStorage() {}

    public static Path getDirectory() {
        String configured = System.getenv("CPRS_REPORT_DIR");
        if (configured != null && !configured.isBlank()) {
            return Paths.get(configured).toAbsolutePath().normalize();
        }

        String base = System.getProperty("catalina.base");
        if (base == null || base.isBlank()) {
            base = System.getProperty("user.home");
        }
        return Paths.get(base, "cprs-reports").toAbsolutePath().normalize();
    }

    public static Path resolveExistingReport(String storedPath) throws Exception {
        if (storedPath == null || storedPath.isBlank()) {
            throw new IllegalArgumentException("Report path is empty.");
        }
        Path root = getDirectory();
        Path file = Paths.get(storedPath).toAbsolutePath().normalize();
        if (!file.startsWith(root) || !java.nio.file.Files.isRegularFile(file)) {
            throw new java.io.IOException("Report file is unavailable.");
        }
        return file;
    }
}
