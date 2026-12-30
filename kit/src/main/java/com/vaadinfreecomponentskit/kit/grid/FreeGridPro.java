package com.vaadinfreecomponentskit.kit.grid;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.ComponentEvent;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.Focusable;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.editor.Editor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.BindingValidationStatus;
import com.vaadin.flow.data.provider.ListDataProvider;
import com.vaadin.flow.data.provider.Query;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.shared.Registration;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Function;

/**
 * Generic, commercial-grade replacement for Vaadin Grid Pro.
 * Provides buffered inline editing with Binder validation, custom column renderers/editors,
 * filter bar, item details, row actions, and robust lifecycle management.
 *
 * @param <T> Bean type
 */
public class FreeGridPro<T> extends VerticalLayout {

    private final Class<T> beanType;
    private final Grid<T> grid;
    private final Binder<T> binder;
    private final ListDataProvider<T> dataProvider;
    private final TextField filterField = new TextField();
    private final Span validationMessage = new Span();
    private final Div emptyState = new Div();
    private final Span emptyTitle = new Span();
    private final Paragraph emptyMessage = new Paragraph();
    private final Button clearFilterButton;
    private final Grid.Column<T> actionsColumn;
    private Function<T, T> cloneFunction = item -> item;

    public FreeGridPro(Class<T> beanType) {
        this(beanType, new ArrayList<>());
    }

    public FreeGridPro(Class<T> beanType, List<T> items) {
        this.beanType = Objects.requireNonNull(beanType, "beanType must not be null");
        this.grid = new Grid<>(beanType, false);
        this.binder = new Binder<>(beanType);
        this.dataProvider = new ListDataProvider<>(new ArrayList<>(Objects.requireNonNullElseGet(items, List::of)));

        addClassName("free-grid-pro");
        setSizeFull();
        setPadding(false);

        configureFilter();
        configureEditor();

        grid.setSizeFull();
        grid.setDataProvider(dataProvider);
        grid.setDetailsVisibleOnClick(false);

        // Edit/Actions Column
        actionsColumn = grid.addComponentColumn(this::createRowActions)
                .setHeader("Actions")
                .setWidth("110px")
                .setFlexGrow(0);

        configureEditorActions();

        validationMessage.addClassName("free-grid-validation-error");
        validationMessage.getElement().setAttribute("role", "alert");
        validationMessage.setVisible(false);

        clearFilterButton = new Button("Clear filter", event -> {
            filterField.clear();
            filterField.focus();
        });
        clearFilterButton.addClassName("empty-state-action");

        emptyState.addClassName("free-grid-empty-state");
        emptyState.getElement().setAttribute("role", "status");
        emptyTitle.addClassName("empty-title");
        emptyMessage.addClassName("empty-message");
        emptyState.add(emptyTitle, emptyMessage, clearFilterButton);

        add(filterField, validationMessage, grid, emptyState);
        updateEmptyState();
    }

    public void setCloneFunction(Function<T, T> cloneFunction) {
        this.cloneFunction = Objects.requireNonNull(cloneFunction, "cloneFunction must not be null");
    }

    public Grid<T> getGrid() {
        return grid;
    }

    public Binder<T> getBinder() {
        return binder;
    }

    public ListDataProvider<T> getDataProvider() {
        return dataProvider;
    }

    public void setItems(List<T> items) {
        closeEditor();
        dataProvider.getItems().clear();
        if (items != null) {
            dataProvider.getItems().addAll(items);
        }
        dataProvider.refreshAll();
        updateEmptyState();
    }

    public void closeEditor() {
        if (grid.getEditor().isOpen()) {
            grid.getEditor().cancel();
        }
    }

    // --- Column Setup Helpers ---

    public Grid.Column<T> addTextEditColumn(String header,
                                            com.vaadin.flow.function.ValueProvider<T, String> valueProvider,
                                            com.vaadin.flow.data.binder.Setter<T, String> setter) {
        Grid.Column<T> col = grid.addColumn(valueProvider).setHeader(header).setSortable(true);
        TextField field = new TextField();
        field.setWidthFull();
        binder.forField(field).bind(valueProvider::apply, setter);
        col.setEditorComponent(field);
        return col;
    }

    public <E extends Enum<E>> Grid.Column<T> addSelectEditColumn(String header,
                                                                 Class<E> enumClass,
                                                                 com.vaadin.flow.function.ValueProvider<T, E> valueProvider,
                                                                 com.vaadin.flow.data.binder.Setter<T, E> setter,
                                                                 com.vaadin.flow.component.ItemLabelGenerator<E> labelGenerator) {
        Grid.Column<T> col = grid.addColumn(item -> {
            E val = valueProvider.apply(item);
            return val != null ? labelGenerator.apply(val) : "";
        }).setHeader(header).setSortable(true);

        Select<E> select = new Select<>();
        select.setItems(enumClass.getEnumConstants());
        select.setItemLabelGenerator(labelGenerator);
        binder.forField(select).bind(valueProvider::apply, setter);
        col.setEditorComponent(select);
        return col;
    }

    private Function<T, String> searchableTextExtractor;

    // --- Private Setup ---

    private void configureFilter() {
        filterField.setAriaLabel("Filter rows");
        filterField.setPlaceholder("Filter rows...");
        filterField.setClearButtonVisible(true);
        filterField.setWidthFull();
        filterField.setValueChangeMode(ValueChangeMode.LAZY);
        filterField.addValueChangeListener(event -> applyFilter());
    }

    public void setFilterPredicate(Function<T, String> searchableTextExtractor) {
        this.searchableTextExtractor = searchableTextExtractor;
        applyFilter();
    }

    private void applyFilter() {
        closeEditor();
        String q = filterField.getValue() == null ? "" : filterField.getValue().trim().toLowerCase(Locale.ROOT);
        if (q.isBlank()) {
            dataProvider.setFilter(null);
            updateEmptyState();
            return;
        }

        dataProvider.setFilter(item -> {
            if (searchableTextExtractor != null) {
                String text = searchableTextExtractor.apply(item);
                return text != null && text.toLowerCase(Locale.ROOT).contains(q);
            }
            return item.toString().toLowerCase(Locale.ROOT).contains(q);
        });
        updateEmptyState();
    }

    private void updateEmptyState() {
        boolean hasItems = dataProvider.size(new Query<>()) > 0;
        grid.setVisible(hasItems);
        emptyState.setVisible(!hasItems);
        if (!hasItems) {
            boolean hasFilter = filterField.getValue() != null && !filterField.getValue().trim().isEmpty();
            if (dataProvider.getItems().isEmpty()) {
                emptyTitle.setText("No rows available");
                emptyMessage.setText("There are no items to display.");
            } else {
                emptyTitle.setText("No matching rows");
                emptyMessage.setText("No rows match the current filter.");
            }
            clearFilterButton.setVisible(hasFilter);
        }
    }

    private void configureEditor() {
        Editor<T> editor = grid.getEditor();
        editor.setBinder(binder);
        editor.setBuffered(true);

        editor.addSaveListener(event -> {
            validationMessage.setText("");
            validationMessage.setVisible(false);
            T cloned = cloneFunction.apply(event.getItem());
            fireEvent(new ItemSavedEvent<>(this, true, cloned));
        });

        editor.addCancelListener(event -> {
            validationMessage.setText("");
            validationMessage.setVisible(false);
        });
    }

    private void configureEditorActions() {
        Button saveBtn = new Button(VaadinIcon.CHECK.create(), event -> {
            if (!grid.getEditor().save()) {
                validationMessage.setText("Please correct the form errors.");
                validationMessage.setVisible(true);
                focusFirstInvalidField();
            }
        });
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS, ButtonVariant.LUMO_SMALL);
        saveBtn.setAriaLabel("Save row");

        Button cancelBtn = new Button(VaadinIcon.CLOSE.create(), event -> grid.getEditor().cancel());
        cancelBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
        cancelBtn.setAriaLabel("Cancel editing");

        HorizontalLayout editorActions = new HorizontalLayout(saveBtn, cancelBtn);
        editorActions.setPadding(false);
        editorActions.setSpacing(true);
        actionsColumn.setEditorComponent(editorActions);
    }

    private Component createRowActions(T item) {
        Button editBtn = new Button(VaadinIcon.EDIT.create(), event -> {
            closeEditor();
            grid.getEditor().editItem(item);
            focusFirstEditorField();
        });
        editBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
        editBtn.setAriaLabel("Edit");
        return editBtn;
    }

    private void focusFirstEditorField() {
        binder.getFields()
                .filter(Focusable.class::isInstance)
                .map(Focusable.class::cast)
                .findFirst()
                .ifPresent(Focusable::focus);
    }

    private void focusFirstInvalidField() {
        binder.validate().getFieldValidationErrors().stream()
                .map(BindingValidationStatus::getField)
                .filter(Focusable.class::isInstance)
                .map(Focusable.class::cast)
                .findFirst()
                .ifPresent(Focusable::focus);
    }

    // --- Events ---

    @SuppressWarnings({"unchecked", "rawtypes"})
    public Registration addItemSavedListener(ComponentEventListener<ItemSavedEvent<T>> listener) {
        return addListener(ItemSavedEvent.class, (ComponentEventListener) listener);
    }

    public static class ItemSavedEvent<T> extends ComponentEvent<FreeGridPro<T>> {
        private final T item;

        public ItemSavedEvent(FreeGridPro<T> source, boolean fromClient, T item) {
            super(source, fromClient);
            this.item = item;
        }

        public T getItem() {
            return item;
        }
    }
}
