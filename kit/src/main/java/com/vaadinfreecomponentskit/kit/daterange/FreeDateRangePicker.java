package com.vaadinfreecomponentskit.kit.daterange;

import com.vaadin.flow.component.customfield.CustomField;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.select.Select;

import java.time.LocalDate;
import java.util.ArrayList;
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
    private List<DateRangePreset> configuredPresets = List.of(DefaultDateRangePreset.values());

    public FreeDateRangePicker() {
        this("");
    }

    public FreeDateRangePicker(String label) {
        setLabel(label);

        startDatePicker.setPlaceholder("Start date");
        endDatePicker.setPlaceholder("End date");

        presetSelect.setItems(configuredPresets);
        presetSelect.setItemLabelGenerator(preset -> preset == customPreset ? customPresetLabel : preset.getLabel());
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
            endDatePicker.setMin(e.getValue());
            switchToCustomPreset();
            updateValue();
        });

        endDatePicker.addValueChangeListener(e -> {
            if (isUpdatingInternally) return;
            startDatePicker.setMax(e.getValue());
            switchToCustomPreset();
            updateValue();
        });

        presetSelect.addValueChangeListener(e -> {
            if (isUpdatingInternally || e.getValue() == null || e.getValue() == customPreset) {
                return;
            }

            applyRangeToPickers(e.getValue().getRange());
            updateValue();
        });
    }

    private void applyRangeToPickers(DateRange range) {
        isUpdatingInternally = true;
        try {
            // Reset min/max before setting values so bounds from a previous range do not reject new ones
            startDatePicker.setMax(null);
            endDatePicker.setMin(null);

            if (range != null) {
                startDatePicker.setValue(range.start());
                endDatePicker.setValue(range.end());
                if (range.start() != null) {
                    endDatePicker.setMin(range.start());
                }
                if (range.end() != null) {
                    startDatePicker.setMax(range.end());
                }
            } else {
                startDatePicker.clear();
                endDatePicker.clear();
            }
        } finally {
            isUpdatingInternally = false;
        }
    }

    private void updatePresetSelection(DateRange range) {
        if (!presetSelect.isVisible()) {
            return;
        }

        DateRangePreset matched = customPreset;
        if (range != null) {
            for (DateRangePreset preset : configuredPresets) {
                if (preset != customPreset && Objects.equals(preset.getRange(), range)) {
                    matched = preset;
                    break;
                }
            }
        }

        if (presetSelect.getValue() != matched) {
            isUpdatingInternally = true;
            try {
                presetSelect.setValue(matched);
            } finally {
                isUpdatingInternally = false;
            }
        }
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
        LocalDate start = startDatePicker.getValue();
        LocalDate end = endDatePicker.getValue();
        if (start == null && end == null) {
            return null;
        }
        return new DateRange(start, end);
    }

    @Override
    protected void setPresentationValue(DateRange newPresentationValue) {
        applyRangeToPickers(newPresentationValue);
        updatePresetSelection(newPresentationValue);
    }

    @Override
    public void setReadOnly(boolean readOnly) {
        super.setReadOnly(readOnly);
        startDatePicker.setReadOnly(readOnly);
        endDatePicker.setReadOnly(readOnly);
        presetSelect.setReadOnly(readOnly);
    }

    // --- Fluent API ---

    /**
     * Enables presets and sets the available options.
     * @param presets The presets to show
     * @return this for chaining
     */
    public FreeDateRangePicker withPresets(DateRangePreset... presets) {
        Objects.requireNonNull(presets, "presets must not be null");
        return withPresets(Arrays.asList(presets));
    }

    /**
     * Enables presets and sets the available options.
     * @param presets The presets to show
     * @return this for chaining
     */
    public FreeDateRangePicker withPresets(Collection<DateRangePreset> presets) {
        Objects.requireNonNull(presets, "presets must not be null");
        List<DateRangePreset> updatedList = new ArrayList<>(presets.size() + 1);
        for (DateRangePreset preset : presets) {
            Objects.requireNonNull(preset, "presets must not contain null elements");
            updatedList.add(preset);
        }

        customPreset = updatedList.stream()
                .filter(p -> customPresetLabel.equals(p.getLabel()))
                .findFirst()
                .orElseGet(() -> {
                    DateRangePreset fallbackCustom = new DateRangePreset() {
                        @Override
                        public String getLabel() {
                            return customPresetLabel;
                        }

                        @Override
                        public DateRange getRange() {
                            return new DateRange(null, null);
                        }
                    };
                    updatedList.add(fallbackCustom);
                    return fallbackCustom;
                });

        configuredPresets = List.copyOf(updatedList);
        presetSelect.setItems(configuredPresets);
        presetSelect.setVisible(true);
        updatePresetSelection(getValue());
        return this;
    }

    /**
     * Sets the label for the "Custom" preset (i18n).
     * @param label The translated label.
     * @return this for chaining
     */
    public FreeDateRangePicker setCustomPresetLabel(String label) {
        Objects.requireNonNull(label, "label must not be null");
        if (label.isBlank()) {
            throw new IllegalArgumentException("label must not be blank");
        }
        this.customPresetLabel = label;
        presetSelect.getDataProvider().refreshAll();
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
