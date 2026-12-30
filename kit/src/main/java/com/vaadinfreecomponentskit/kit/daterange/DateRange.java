package com.vaadinfreecomponentskit.kit.daterange;

import java.time.LocalDate;

/**
 * Represents a date range with a start and end date.
 * Both start and end dates can be null to represent an open range.
 *
 * @param start the start date (inclusive), or null if unbounded
 * @param end the end date (inclusive), or null if unbounded
 */
public record DateRange(LocalDate start, LocalDate end) {

    /**
     * Validates that the start date is not after the end date when both bounds are present.
     *
     * @param start the start date (inclusive), or null if unbounded
     * @param end the end date (inclusive), or null if unbounded
     * @throws IllegalArgumentException if start is after end
     */
    public DateRange {
        if (start != null && end != null && start.isAfter(end)) {
            throw new IllegalArgumentException("Start date cannot be after end date.");
        }
    }

    public boolean isComplete() {
        return start != null && end != null;
    }

    public boolean isEmpty() {
        return start == null && end == null;
    }
}
