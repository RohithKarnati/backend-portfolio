package com.dev.rohith.portfolio.dto;

import java.util.List;

/**
 * A single portfolio project entry.
 * {@code category} groups related entries in the UI (e.g. "Featured" vs "Practice / Fundamentals").
 * When {@code placeholder} is true, the project is a work in progress (no public repo yet);
 * {@code githubUrl} may be null. Fill it in in {@link com.dev.rohith.portfolio.service.ProfileService}.
 */
public record ProjectEntry(
        String name,
        String category,
        String description,
        String problem,
        String approach,
        List<String> techStack,
        String githubUrl,
        boolean placeholder
) {
}
