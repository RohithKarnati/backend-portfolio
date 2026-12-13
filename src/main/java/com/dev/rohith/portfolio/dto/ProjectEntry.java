package com.dev.rohith.portfolio.dto;

import java.util.List;

/**
 * A single portfolio project entry.
 * {@code category} groups related entries in the UI (e.g. "Featured", "LLD Practice", "In Progress").
 * {@code links} holds one or more repository links; a grouped card (several small repos) has one per repo.
 * When {@code placeholder} is true, the project is a work in progress (no public repo yet) and
 * {@code links} is empty. Fill entries in in {@link com.dev.rohith.portfolio.service.ProfileService}.
 */
public record ProjectEntry(
        String name,
        String category,
        String description,
        String problem,
        String approach,
        List<String> techStack,
        List<Link> links,
        boolean placeholder
) {

    /** A labelled repository link, e.g. ("View on GitHub", "https://github.com/..."). */
    public record Link(String label, String url) {
    }
}
