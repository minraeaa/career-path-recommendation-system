package com.careerpath.scraper;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Normalises job titles for comparison.
 *
 * Only removes common seniority/employment qualifiers. It deliberately does
 * not merge different specialisations such as Business Intelligence Analyst
 * and Data Analyst.
 */
public class CareerTitleNormalizer {

    private static final Pattern NON_ALPHANUMERIC =
            Pattern.compile("[^a-z0-9]+");

    private static final Pattern SENIORITY_PREFIX = Pattern.compile(
            "^(junior|jr|senior|sr|graduate|entry level|entry-level|"
          + "associate|assistant|lead|principal|intern|internship)\\s+");

    private static final Pattern SENIORITY_SUFFIX = Pattern.compile(
            "\\s+(junior|jr|senior|sr|graduate|entry level|entry-level|"
          + "associate|assistant|lead|principal|intern|internship)$");

    public String normalise(String title) {
        if (title == null) {
            return "";
        }

        String value = Normalizer.normalize(title, Normalizer.Form.NFKD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .trim();

        value = value.replace("&", " and ");
        value = value.replace("/", " ");
        value = NON_ALPHANUMERIC.matcher(value).replaceAll(" ").trim();

        String previous;
        do {
            previous = value;
            value = SENIORITY_PREFIX.matcher(value).replaceFirst("");
            value = SENIORITY_SUFFIX.matcher(value).replaceFirst("");
            value = value.trim();
        } while (!value.equals(previous));

        return value.replaceAll("\\s+", " ");
    }

    public String displayName(String title) {
        if (title == null) {
            return "";
        }
        return title.trim().replaceAll("\\s+", " ");
    }

    public String toKey(String title) {
        return normalise(title).replace(" ", "");
    }
}
