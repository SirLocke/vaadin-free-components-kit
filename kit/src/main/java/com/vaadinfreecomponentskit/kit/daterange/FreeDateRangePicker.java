package com.vaadinfreecomponentskit.kit.daterange;

import com.vaadin.flow.component.customfield.CustomField;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.select.Select;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * A composite DateRangePicker component integrating two DatePickers (Start and End)
 * and an optional Preset Select. Fully compatible with Vaadin's Binder.
 */
public class FreeDateRangePicker extends CustomField<DateRange> {

    private final DatePicker startDatePicker = new DatePicker();
    private final DatePicker endDatePicker = new DatePicker();
    private final Select<DateRangePreset> presetSelect = new Select<>();
    private final HorizontalLayout layout = new HorizontalLayout();

    private boolean isUpdatingInternally = false;
    private DateRangePreset customPreset = DefaultDateRangePreset.CUSTOM;
    private String customPresetLabel = "Custom";

    public FreeDateRangePicker() {
        this("");
    }

    public FreeDateRangePicker(String label) {
        setLabel(label);

        startDatePicker.setPlaceholder("Start date");
        endDatePicker.setPlaceholder("End date");

        presetSelect.setItems(DefaultDateRangePreset.values());
        presetSelect.setItemLabelGenerator(DateRangePreset::getLabel);
        presetSelect.setValue(DefaultDateRangePreset.CUSTOM);
        presetSelect.setVisible(false); // Hidden by default, enable via withPresets

        // Add class names for styling
        addClassName("free-date-range-picker");
        startDatePicker.addClassName("start-date-picker");
        endDatePicker.addClassName("end-date-picker");
        presetSelect.addClassName("preset-select");
        layout.addClassName("picker-layout");

        setupListeners();

        layout.add(presetSelect, startDatePicker, endDatePicker);
        layout.setAlignItems(FlexComponent.Alignment.BASELINE);
        layout.setSpacing(true);
        add(layout);
    }

    private void setupListeners() {
        startDatePicker.addValueChangeListener(e -> {
            if (isUpdatingInternally) return;
            LocalDate start = e.getValue();
            endDatePicker.setMin(start);
            switchToCustomPreset();
            updateValue();
        });

        endDatePicker.addValueChangeListener(e -> {
            if (isUpdatingInternally) return;
            LocalDate end = e.getValue();
            startDatePicker.setMax(end);
            switchToCustomPreset();
            updateValue();
        });

        presetSelect.addValueChangeListener(e -> {
            if (isUpdatingInternally || e.getValue() == null || e.getValue() == customPreset) {
                return;
            }

            DateRangePreset preset = e.getValue();
            DateRange range = preset.getRange();

            isUpdatingInternally = true;
            try {
                // Reset min/max to allow setting values
                startDatePicker.setMax(null);
                endDatePicker.setMin(null);

                startDatePicker.setValue(range.start());
                endDatePicker.setValue(range.end());

                // Set min/max after values are set
                if (range.start() != null) endDatePicker.setMin(range.start());
                if (range.end() != null) startDatePicker.setMax(range.end());
            } finally {
                isUpdatingInternally = false;
            }
            updateValue();
        });
    }

    private void switchToCustomPreset() {
        if (!presetSelect.isVisible()) return;

        if (presetSelect.getValue() != customPreset) {
            isUpdatingInternally = true;
            try {
                presetSelect.setValue(customPreset);
            } finally {
                isUpdatingInternally = false;
            }
        }
    }

    /**
     * Updates the custom field value based on the inner components.
     */
    protected void updateValue() {
        setModelValue(generateModelValue(), true);
    }

    @Override
    protected DateRange generateModelValue() {
        return new DateRange(startDatePicker.getValue(), endDatePicker.getValue());
    }

    @Override
    protected void setPresentationValue(DateRange newPresentationValue) {
        isUpdatingInternally = true;
        try {
            startDatePicker.setMax(null);
            endDatePicker.setMin(null);

            if (newPresentationValue != null) {
                startDatePicker.setValue(newPresentationValue.start());
                endDatePicker.setValue(newPresentationValue.end());
                if (newPresentationValue.start() != null) endDatePicker.setMin(newPresentationValue.start());
                if (newPresentationValue.end() != null) startDatePicker.setMax(newPresentationValue.end());
            } else {
                startDatePicker.clear();
                endDatePicker.clear();
            }

            switchToCustomPreset();
        } finally {
            isUpdatingInternally = false;
        }
    }

    // --- Fluent API ---

    /**
     * Enables presets and sets the available options.
     * @param presets The presets to show
     * @return this for chaining
     */
    public FreeDateRangePicker withPresets(DateRangePreset... presets) {
        return withPresets(Arrays.asList(presets));
    }

    /**
     * Enables presets and sets the available options.
     * @param presets The presets to show
     * @return this for chaining
     */
    public FreeDateRangePicker withPresets(Collection<DateRangePreset> presets) {
        presetSelect.setItems(presets);
        // Ensure CUSTOM is available if not in list
        boolean hasCustom = presets.stream().anyMatch(p -> p.getLabel().equals(customPresetLabel));
        if (!hasCustom) {
            customPreset = new DateRangePreset() {
                @Override
                public String getLabel() { return customPresetLabel; }
                @Override
                public DateRange getRange() { return new DateRange(null, null); }
            };
            List<DateRangePreset> updatedList = new java.util.ArrayList<>(presets);
            updatedList.add(customPreset);
            presetSelect.setItems(updatedList);
        } else {
             customPreset = presets.stream().filter(p -> p.getLabel().equals(customPresetLabel)).findFirst().orElse(DefaultDateRangePreset.CUSTOM);
        }

        presetSelect.setVisible(true);
        presetSelect.setValue(customPreset);
        return this;
    }

    /**
     * Disables the presets select.
     * @return this for chaining
     */
    /**
     * Sets the label for the "Custom" preset (i18n).
     * @param label The translated label.
     * @return this for chaining
     */
    public FreeDateRangePicker setCustomPresetLabel(String label) {
        this.customPresetLabel = label;
        return this;
    }

    /**
     * Disables the presets select.
     * @return this for chaining
     */
    public FreeDateRangePicker withoutPresets() {
        presetSelect.setVisible(false);
        return this;
    }

    public FreeDateRangePicker withPlaceholder(String startPlaceholder, String endPlaceholder) {
        startDatePicker.setPlaceholder(startPlaceholder);
        endDatePicker.setPlaceholder(endPlaceholder);
        return this;
    }

    public DatePicker getStartDatePicker() {
        return startDatePicker;
    }

    public DatePicker getEndDatePicker() {
        return endDatePicker;
    }

    public Select<DateRangePreset> getPresetSelect() {
        return presetSelect;
    }
}
