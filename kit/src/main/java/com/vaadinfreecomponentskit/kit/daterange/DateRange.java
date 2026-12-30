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

    public boolean isComplete() {
        return start != null && end != null;
    }

    public boolean isEmpty() {
        return start == null && end == null;
    }
}
