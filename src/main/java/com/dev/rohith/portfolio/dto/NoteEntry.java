package com.dev.rohith.portfolio.dto;

/**
 * A single writing / notes entry.
 * {@code status} is PUBLISHED, DRAFT (titled but not yet written) or ARCHIVED.
 */
public record NoteEntry(
        String status,
        String title,
        String summary
) {
}
