package com.vaadinfreecomponentskit.kit.daterange;

import java.time.LocalDate;

/**
 * Standard default presets for the DateRangePicker.
 */
public enum DefaultDateRangePreset implements DateRangePreset {

    CUSTOM("Custom") {
        @Override
        public DateRange getRange() {
            return new DateRange(null, null);
        }
    },
    TODAY("Today") {
        @Override
        public DateRange getRange() {
            LocalDate today = LocalDate.now();
            return new DateRange(today, today);
        }
    },
    YESTERDAY("Yesterday") {
        @Override
        public DateRange getRange() {
            LocalDate yesterday = LocalDate.now().minusDays(1);
            return new DateRange(yesterday, yesterday);
        }
    },
    LAST_7_DAYS("Last 7 Days") {
        @Override
        public DateRange getRange() {
            LocalDate today = LocalDate.now();
            return new DateRange(today.minusDays(6), today);
        }
    },
    LAST_30_DAYS("Last 30 Days") {
        @Override
        public DateRange getRange() {
            LocalDate today = LocalDate.now();
            return new DateRange(today.minusDays(29), today);
        }
    },
    THIS_MONTH("This Month") {
        @Override
        public DateRange getRange() {
            LocalDate today = LocalDate.now();
            return new DateRange(today.withDayOfMonth(1), today.withDayOfMonth(today.lengthOfMonth()));
        }
    },
    LAST_MONTH("Last Month") {
        @Override
        public DateRange getRange() {
            LocalDate firstOfLastMonth = LocalDate.now().minusMonths(1).withDayOfMonth(1);
            LocalDate endOfLastMonth = firstOfLastMonth.withDayOfMonth(firstOfLastMonth.lengthOfMonth());
            return new DateRange(firstOfLastMonth, endOfLastMonth);
        }
    },
    THIS_YEAR("This Year") {
        @Override
        public DateRange getRange() {
            LocalDate today = LocalDate.now();
            return new DateRange(today.withDayOfYear(1), today.withDayOfYear(today.lengthOfYear()));
        }
    };

    private final String label;

    DefaultDateRangePreset(String label) {
        this.label = label;
    }

    @Override
    public String getLabel() {
        return label;
    }
}
