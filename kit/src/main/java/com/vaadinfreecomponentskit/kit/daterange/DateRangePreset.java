package com.vaadinfreecomponentskit.kit.daterange;

/**
 * Defines a named preset for a DateRange calculation.
 */
public interface DateRangePreset {

    /**
     * @return The label shown in the UI.
     */
    String getLabel();

    /**
     * Calculates the date range based on the current date/time.
     *
     * @return The calculated DateRange.
     */
    DateRange getRange();
}
