
package com.careerpath.scraper;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public final class SupportedPersonalSkillFilter {

    private static final Set<String> SUPPORTED_SKILLS = Set.of(
        "teamwork",
        "goal setting",
        "time management",
        "emotional skills",
        "interpersonal communication",
        "social skills",
        "leadership",
        "problem solving"
    );

    private SupportedPersonalSkillFilter() {
    }

public static boolean isSupported(RequirementFrequency frequency) {

    if (frequency == null) {
        return false;
    }

    String type = frequency.getRequirementType();

    if ("PERSONAL_SKILL".equalsIgnoreCase(type)
            || "PERSONAL".equalsIgnoreCase(type)) {

        return SUPPORTED_SKILLS.contains(
            normalize(frequency.getRequirementName())
        );
    }

    return true;
}

    public static List<RequirementFrequency> filter(
            List<RequirementFrequency> requirements) {

        if (requirements == null) {
            return List.of();
        }

        return requirements.stream()
            .filter(SupportedPersonalSkillFilter::isSupported)
            .collect(Collectors.toList());
    }

    private static String normalize(String value) {

        if (value == null) {
            return "";
        }

        return value.trim()
            .toLowerCase(Locale.ROOT)
            .replaceAll("[^a-z0-9]+", " ")
            .trim()
            .replaceAll("\\s+", " ");
    }
}
