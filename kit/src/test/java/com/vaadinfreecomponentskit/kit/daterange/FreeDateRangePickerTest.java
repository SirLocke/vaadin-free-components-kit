package com.vaadinfreecomponentskit.kit.daterange;

import com.vaadin.flow.data.binder.Binder;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collection;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FreeDateRangePickerTest {

    @Test
    void shouldInitializeEmpty() {
        FreeDateRangePicker picker = new FreeDateRangePicker();

        assertThat(picker.getValue()).isNull();
        assertThat(picker.isEmpty()).isTrue();
        assertThat(picker.getStartDatePicker().getValue()).isNull();
        assertThat(picker.getEndDatePicker().getValue()).isNull();
    }

    @Test
    void shouldRejectInvertedDateRange() {
        LocalDate start = LocalDate.of(2023, 1, 10);
        LocalDate end = LocalDate.of(2023, 1, 1);

        assertThatThrownBy(() -> new DateRange(start, end))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Start date cannot be after end date.");
    }

    @Test
    void shouldAllowOpenAndSingleDayDateRanges() {
        LocalDate day = LocalDate.of(2023, 5, 10);

        assertThat(new DateRange(null, null).isEmpty()).isTrue();
        assertThat(DefaultDateRangePreset.CUSTOM.getRange()).isEqualTo(new DateRange(null, null));
        assertThat(new DateRange(day, null).isComplete()).isFalse();
        assertThat(new DateRange(null, day).isComplete()).isFalse();
        assertThat(new DateRange(day, day).isComplete()).isTrue();
    }

    @Test
    void shouldUpdateValueWhenStartDateChanges() {
        FreeDateRangePicker picker = new FreeDateRangePicker();
        LocalDate start = LocalDate.now();

        picker.getStartDatePicker().setValue(start);

        DateRange value = picker.getValue();
        assertThat(value).isNotNull();
        assertThat(value.start()).isEqualTo(start);
        assertThat(value.end()).isNull();

        // Ensure end date min is updated
        assertThat(picker.getEndDatePicker().getMin()).isEqualTo(start);
    }

    @Test
    void shouldUpdateValueWhenEndDateChanges() {
        FreeDateRangePicker picker = new FreeDateRangePicker();
        LocalDate end = LocalDate.now();

        picker.getEndDatePicker().setValue(end);

        DateRange value = picker.getValue();
        assertThat(value).isNotNull();
        assertThat(value.start()).isNull();
        assertThat(value.end()).isEqualTo(end);

        // Ensure start date max is updated
        assertThat(picker.getStartDatePicker().getMax()).isEqualTo(end);
    }

    @Test
    void shouldReturnNullWhenBothPickersAreCleared() {
        FreeDateRangePicker picker = new FreeDateRangePicker();
        LocalDate start = LocalDate.of(2024, 3, 1);
        LocalDate end = LocalDate.of(2024, 3, 10);

        picker.getStartDatePicker().setValue(start);
        picker.getEndDatePicker().setValue(end);
        assertThat(picker.getValue()).isEqualTo(new DateRange(start, end));

        picker.getStartDatePicker().setValue(null);
        picker.getEndDatePicker().setValue(null);

        assertThat(picker.getValue()).isNull();
        assertThat(picker.isEmpty()).isTrue();
    }

    @Test
    void shouldWorkWithBinderAsRequired() {
        FreeDateRangePicker picker = new FreeDateRangePicker();
        Binder<DateRangeHolder> binder = new Binder<>(DateRangeHolder.class);
        binder.forField(picker)
                .asRequired("Range required")
                .bind(DateRangeHolder::getRange, DateRangeHolder::setRange);

        DateRangeHolder holder = new DateRangeHolder();
        assertThat(binder.writeBeanIfValid(holder)).isFalse();

        LocalDate start = LocalDate.of(2024, 6, 1);
        LocalDate end = LocalDate.of(2024, 6, 7);
        picker.getStartDatePicker().setValue(start);
        picker.getEndDatePicker().setValue(end);
        assertThat(binder.writeBeanIfValid(holder)).isTrue();
        assertThat(holder.getRange()).isEqualTo(new DateRange(start, end));

        picker.getStartDatePicker().setValue(null);
        picker.getEndDatePicker().setValue(null);
        assertThat(binder.writeBeanIfValid(holder)).isFalse();
    }

    @Test
    void shouldSwitchToCustomPresetOnManualChange() {
        FreeDateRangePicker picker = new FreeDateRangePicker()
                .withPresets(DefaultDateRangePreset.TODAY, DefaultDateRangePreset.CUSTOM);

        picker.getPresetSelect().setValue(DefaultDateRangePreset.TODAY);
        assertThat(picker.getPresetSelect().getValue()).isEqualTo(DefaultDateRangePreset.TODAY);

        // Change date manually
        picker.getStartDatePicker().setValue(LocalDate.now().minusDays(1));

        // Should switch to CUSTOM
        assertThat(picker.getPresetSelect().getValue().getLabel()).isEqualTo("Custom");
    }

    @Test
    void shouldUpdateDatesOnPresetSelection() {
        FreeDateRangePicker picker = new FreeDateRangePicker()
                .withPresets(DefaultDateRangePreset.TODAY);

        picker.getPresetSelect().setValue(DefaultDateRangePreset.TODAY);

        LocalDate today = LocalDate.now();
        assertThat(picker.getStartDatePicker().getValue()).isEqualTo(today);
        assertThat(picker.getEndDatePicker().getValue()).isEqualTo(today);
        assertThat(picker.getValue().start()).isEqualTo(today);
        assertThat(picker.getValue().end()).isEqualTo(today);
    }

    @Test
    void shouldMatchPresetAndFallbackToCustomOnSetValue() {
        FreeDateRangePicker picker = new FreeDateRangePicker()
                .withPresets(DefaultDateRangePreset.TODAY, DefaultDateRangePreset.LAST_7_DAYS);

        DateRange todayRange = DefaultDateRangePreset.TODAY.getRange();
        picker.setValue(todayRange);
        assertThat(picker.getPresetSelect().getValue()).isEqualTo(DefaultDateRangePreset.TODAY);
        assertThat(picker.getStartDatePicker().getValue()).isEqualTo(todayRange.start());
        assertThat(picker.getEndDatePicker().getValue()).isEqualTo(todayRange.end());

        DateRange customRange = new DateRange(LocalDate.of(2023, 5, 1), LocalDate.of(2023, 5, 5));
        picker.setValue(customRange);
        assertThat(picker.getPresetSelect().getValue().getLabel()).isEqualTo("Custom");
        assertThat(picker.getStartDatePicker().getValue()).isEqualTo(customRange.start());
        assertThat(picker.getEndDatePicker().getValue()).isEqualTo(customRange.end());

        picker.setValue(null);
        assertThat(picker.getPresetSelect().getValue().getLabel()).isEqualTo("Custom");
        assertThat(picker.getStartDatePicker().getValue()).isNull();
        assertThat(picker.getEndDatePicker().getValue()).isNull();
    }

    @Test
    void shouldHandleNullPresentationValue() {
        FreeDateRangePicker picker = new FreeDateRangePicker();
        picker.getStartDatePicker().setValue(LocalDate.now());

        picker.setValue(null);

        assertThat(picker.getStartDatePicker().getValue()).isNull();
        assertThat(picker.getEndDatePicker().getValue()).isNull();
        assertThat(picker.getValue()).isNull();
    }

    @Test
    void shouldPropagateReadOnlyToChildComponents() {
        FreeDateRangePicker picker = new FreeDateRangePicker()
                .withPresets(DefaultDateRangePreset.TODAY);

        picker.setReadOnly(true);
        assertThat(picker.isReadOnly()).isTrue();
        assertThat(picker.getStartDatePicker().isReadOnly()).isTrue();
        assertThat(picker.getEndDatePicker().isReadOnly()).isTrue();
        assertThat(picker.getPresetSelect().isReadOnly()).isTrue();

        picker.setReadOnly(false);
        assertThat(picker.isReadOnly()).isFalse();
        assertThat(picker.getStartDatePicker().isReadOnly()).isFalse();
        assertThat(picker.getEndDatePicker().isReadOnly()).isFalse();
        assertThat(picker.getPresetSelect().isReadOnly()).isFalse();
    }

    @Test
    void shouldRejectNullPresetsAndBlankCustomLabel() {
        FreeDateRangePicker picker = new FreeDateRangePicker();

        assertThatThrownBy(() -> picker.withPresets((Collection<DateRangePreset>) null))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> picker.withPresets((DateRangePreset[]) null))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> picker.withPresets(Arrays.asList(DefaultDateRangePreset.TODAY, null)))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> picker.setCustomPresetLabel(null))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> picker.setCustomPresetLabel("   "))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldHandlePresetReturningNullRangeSafely() {
        DateRangePreset nullRangePreset = new DateRangePreset() {
            @Override
            public String getLabel() {
                return "Clear";
            }

            @Override
            public DateRange getRange() {
                return null;
            }
        };

        FreeDateRangePicker picker = new FreeDateRangePicker()
                .withPresets(DefaultDateRangePreset.TODAY, nullRangePreset);

        picker.getPresetSelect().setValue(DefaultDateRangePreset.TODAY);
        assertThat(picker.getValue()).isNotNull();

        picker.getPresetSelect().setValue(nullRangePreset);
        assertThat(picker.getValue()).isNull();
        assertThat(picker.getStartDatePicker().getValue()).isNull();
        assertThat(picker.getEndDatePicker().getValue()).isNull();
    }

    private static class DateRangeHolder {
        private DateRange range;

        public DateRange getRange() {
            return range;
        }

        public void setRange(DateRange range) {
            this.range = range;
        }
    }
}
