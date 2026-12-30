package com.vaadinfreecomponentskit.kit.crud;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.ComponentEvent;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.splitlayout.SplitLayout;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.provider.DataProvider;
import com.vaadin.flow.data.provider.ListDataProvider;
import com.vaadin.flow.shared.Registration;
import com.vaadinfreecomponentskit.kit.dialog.FreeConfirmDialog;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Commercial-grade Generic Free Replacement for Vaadin Crud<T>.
 * Supports both Drawer (Side Panel) and Modal Dialog editor modes,
 * built-in Binder management, Delete Confirm dialog, toolbar actions,
 * and robust typed CRUD events (Save, Delete, Cancel).
 *
 * @param <T> Domain / Form Bean Type
 */
public class FreeCrud<T> extends VerticalLayout {

    public enum EditorPosition {
        DRAWER, MODAL
    }

    private final Class<T> beanType;
    private final Grid<T> grid;
    private final Binder<T> binder;
    private final Supplier<T> itemSupplier;
    private final Function<T, T> cloneFunction;

    private EditorPosition editorPosition = EditorPosition.DRAWER;
    private final SplitLayout splitLayout = new SplitLayout();
    private final VerticalLayout editorPanel = new VerticalLayout();
    private final Dialog modalDialog = new Dialog();
    private final FormLayout formLayout = new FormLayout();
    private final H3 formTitle = new H3("Edit Item");

    private final Button newItemButton = new Button("New Item", VaadinIcon.PLUS.create());
    private final Button saveButton = new Button("Save");
    private final Button deleteButton = new Button("Delete");
    private final Button cancelButton = new Button("Cancel");

    private T currentItem;

    public FreeCrud(Class<T> beanType, Supplier<T> itemSupplier, Function<T, T> cloneFunction) {
        this.beanType = Objects.requireNonNull(beanType, "beanType must not be null");
        this.itemSupplier = Objects.requireNonNull(itemSupplier, "itemSupplier must not be null");
        this.cloneFunction = Objects.requireNonNull(cloneFunction, "cloneFunction must not be null");

        this.grid = new Grid<>(beanType, false);
        this.binder = new Binder<>(beanType);

        addClassName("free-crud");
        setSizeFull();
        setPadding(false);
        setSpacing(false);

        configureToolbar();
        configureEditorLayout();
        configureGrid();
        configureSplitLayout();

        add(createToolbar(), splitLayout);
    }

    public Grid<T> getGrid() {
        return grid;
    }

    public Binder<T> getBinder() {
        return binder;
    }

    public FormLayout getFormLayout() {
        return formLayout;
    }

    public void setEditorPosition(EditorPosition position) {
        if (this.editorPosition == position) {
            return;
        }
        this.editorPosition = position;
        updateEditorComponentHierarchy();
    }

    private void updateEditorComponentHierarchy() {
        if (editorPosition == EditorPosition.MODAL) {
            if (editorPanel.getChildren().anyMatch(c -> c == formLayout)) {
                editorPanel.remove(formLayout);
            }
            if (modalDialog.getChildren().noneMatch(c -> c == formLayout)) {
                modalDialog.add(formLayout);
            }
            splitLayout.setSplitterPosition(100);
            editorPanel.setVisible(false);
        } else {
            if (modalDialog.getChildren().anyMatch(c -> c == formLayout)) {
                modalDialog.remove(formLayout);
            }
            if (editorPanel.getChildren().noneMatch(c -> c == formLayout)) {
                editorPanel.addComponentAtIndex(1, formLayout);
            }
        }
    }

    public void setItems(List<T> items) {
        grid.setItems(new ArrayList<>(Objects.requireNonNullElseGet(items, List::of)));
    }

    public void setDataProvider(DataProvider<T, ?> dataProvider) {
        grid.setDataProvider(dataProvider);
    }

    public void editItem(T item) {
        if (item == null) {
            closeEditor();
            return;
        }
        this.currentItem = cloneFunction.apply(item);
        binder.readBean(this.currentItem);
        formTitle.setText("Edit " + beanType.getSimpleName());
        modalDialog.setHeaderTitle("Edit " + beanType.getSimpleName());
        deleteButton.setVisible(true);
        openEditor();
    }

    public void newItem() {
        this.currentItem = itemSupplier.get();
        binder.readBean(this.currentItem);
        formTitle.setText("New " + beanType.getSimpleName());
        modalDialog.setHeaderTitle("New " + beanType.getSimpleName());
        deleteButton.setVisible(false);
        grid.asSingleSelect().clear();
        openEditor();
    }

    public void closeEditor() {
        this.currentItem = null;
        binder.readBean(null);
        if (editorPosition == EditorPosition.MODAL) {
            modalDialog.close();
        } else {
            editorPanel.setVisible(false);
            splitLayout.setSplitterPosition(100);
        }
    }

    private void openEditor() {
        updateEditorComponentHierarchy();
        if (editorPosition == EditorPosition.MODAL) {
            modalDialog.open();
        } else {
            editorPanel.setVisible(true);
            splitLayout.setSplitterPosition(65);
        }
    }

    private HorizontalLayout createToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout(newItemButton);
        toolbar.addClassName("free-crud-toolbar");
        toolbar.setWidthFull();
        toolbar.setPadding(true);
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        return toolbar;
    }

    private void configureToolbar() {
        newItemButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        newItemButton.addClickListener(e -> newItem());
    }

    private void configureGrid() {
        grid.setSizeFull();
        grid.asSingleSelect().addValueChangeListener(event -> {
            if (event.getValue() != null) {
                editItem(event.getValue());
            }
        });
    }

    private void configureSplitLayout() {
        splitLayout.setSizeFull();
        splitLayout.addToPrimary(grid);
        splitLayout.addToSecondary(editorPanel);
        splitLayout.setSplitterPosition(100);
        editorPanel.setVisible(false);
    }

    private void configureEditorLayout() {
        editorPanel.addClassName("free-crud-editor");
        editorPanel.setSizeFull();
        editorPanel.setPadding(true);

        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        saveButton.addClickListener(event -> saveCurrentItem());

        deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteButton.addClickListener(event -> confirmDelete());

        cancelButton.addClickListener(event -> {
            fireEvent(new CancelEvent<>(this, true));
            closeEditor();
        });

        HorizontalLayout actions = new HorizontalLayout(saveButton, deleteButton, cancelButton);
        actions.setSpacing(true);
        actions.addClassName("free-crud-actions");

        editorPanel.add(formTitle, formLayout, actions);

        // Modal Dialog fallback configuration
        modalDialog.setHeaderTitle("Edit");
        modalDialog.setWidth("550px");
        Button modalSave = new Button("Save", event -> saveCurrentItem());
        modalSave.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button modalCancel = new Button("Cancel", event -> {
            fireEvent(new CancelEvent<>(this, true));
            closeEditor();
        });
        modalDialog.getFooter().add(modalCancel, modalSave);
    }

    private void saveCurrentItem() {
        if (currentItem == null) return;

        if (binder.writeBeanIfValid(currentItem)) {
            T savedCopy = cloneFunction.apply(currentItem);
            fireEvent(new SaveEvent<>(this, true, savedCopy));
            // Editor stays open to avoid stale state on repository failure
            // Error notification will be shown if save fails
        } else {
            Notification notification = Notification.show("Please fix form errors before saving.", 3000, Notification.Position.BOTTOM_END);
            notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void confirmDelete() {
        if (currentItem == null) return;
        FreeConfirmDialog dialog = new FreeConfirmDialog(
                "Delete Confirmation",
                "Are you sure you want to delete this " + beanType.getSimpleName() + "?",
                "Delete",
                event -> {
                    fireEvent(new DeleteEvent<>(this, true, currentItem));
                    // Editor stays open to avoid stale state on repository failure
                    // Error notification will be shown if delete fails
                }
        );
        dialog.setConfirmButtonTheme(ButtonVariant.LUMO_ERROR);
        dialog.open();
    }

    // --- Events ---

    @SuppressWarnings({"unchecked", "rawtypes"})
    public Registration addSaveListener(ComponentEventListener<SaveEvent<T>> listener) {
        return addListener(SaveEvent.class, (ComponentEventListener) listener);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public Registration addDeleteListener(ComponentEventListener<DeleteEvent<T>> listener) {
        return addListener(DeleteEvent.class, (ComponentEventListener) listener);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public Registration addCancelListener(ComponentEventListener<CancelEvent<T>> listener) {
        return addListener(CancelEvent.class, (ComponentEventListener) listener);
    }

    public static class SaveEvent<T> extends ComponentEvent<FreeCrud<T>> {
        private final T item;
        public SaveEvent(FreeCrud<T> source, boolean fromClient, T item) {
            super(source, fromClient);
            this.item = item;
        }
        public T getItem() { return item; }
    }

    public static class DeleteEvent<T> extends ComponentEvent<FreeCrud<T>> {
        private final T item;
        public DeleteEvent(FreeCrud<T> source, boolean fromClient, T item) {
            super(source, fromClient);
            this.item = item;
        }
        public T getItem() { return item; }
    }

    public static class CancelEvent<T> extends ComponentEvent<FreeCrud<T>> {
        public CancelEvent(FreeCrud<T> source, boolean fromClient) {
            super(source, fromClient);
        }
    }
}
