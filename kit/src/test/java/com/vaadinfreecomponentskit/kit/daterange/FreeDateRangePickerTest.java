package com.vaadinfreecomponentskit.kit.daterange;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

class FreeDateRangePickerTest {

    @Test
    void shouldInitializeEmpty() {
        FreeDateRangePicker picker = new FreeDateRangePicker();

        assertThat(picker.getValue()).isNull();
        assertThat(picker.getStartDatePicker().getValue()).isNull();
        assertThat(picker.getEndDatePicker().getValue()).isNull();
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
    void shouldHandleNullPresentationValue() {
        FreeDateRangePicker picker = new FreeDateRangePicker();
        picker.getStartDatePicker().setValue(LocalDate.now());

        picker.setValue(null);

        assertThat(picker.getStartDatePicker().getValue()).isNull();
        assertThat(picker.getEndDatePicker().getValue()).isNull();
        assertThat(picker.getValue()).isNull();
    }
}
