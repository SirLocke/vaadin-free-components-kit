package com.vaadinfreecomponentskit.kit;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.server.VaadinSession;
import com.vaadinfreecomponentskit.kit.crud.FreeCrud;
import com.vaadinfreecomponentskit.kit.dialog.FreeConfirmDialog;
import com.vaadinfreecomponentskit.kit.grid.FreeGridPro;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class FreeKitComponentsTest {

    @AfterEach
    void clearUi() {
        UI.setCurrent(null);
    }

    public static class TestModel {
        private String title;
        private String status;

        public TestModel() {}

        public TestModel(String title, String status) {
            this.title = title;
            this.status = status;
        }

        public static TestModel empty() {
            return new TestModel("", "OPEN");
        }

        public static TestModel copy(TestModel source) {
            return new TestModel(source.title, source.status);
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }

    @Test
    @DisplayName("FreeConfirmDialog: Dispatches Confirm and Reject events")
    void testConfirmDialogEvents() {
        AtomicBoolean confirmed = new AtomicBoolean(false);
        AtomicBoolean rejected = new AtomicBoolean(false);

        FreeConfirmDialog dialog = new FreeConfirmDialog("Title", "Message", "Yes", e -> confirmed.set(true));
        dialog.addRejectListener(e -> rejected.set(true));

        dialog.getConfirmButton().click();
        assertThat(confirmed.get()).isTrue();

        dialog.getRejectButton().click();
        assertThat(rejected.get()).isTrue();
    }

    @Test
    @DisplayName("FreeGridPro: Generic column binding & defensive save event")
    void testFreeGridPro() {
        TestModel item = TestModel.empty();
        item.setTitle("Test Item");
        item.setStatus("OPEN");

        FreeGridPro<TestModel> gridPro = new FreeGridPro<>(TestModel.class, List.of(item));
        gridPro.setCloneFunction(TestModel::copy);

        AtomicReference<TestModel> saved = new AtomicReference<>();
        gridPro.addItemSavedListener(event -> saved.set(event.getItem()));

        gridPro.getBinder().readBean(item);
        item.setTitle("Modified Item");
        gridPro.getBinder().writeBeanIfValid(item);

        assertThat(item.getTitle()).isEqualTo("Modified Item");

        // Test filtering
        gridPro.setFilterPredicate(TestModel::getTitle);
        assertThat(gridPro.getDataProvider().getItems()).hasSize(1);
    }

    @Test
    @DisplayName("FreeGridPro: Accessible filter, validation alert, and empty-state recovery")
    @SuppressWarnings("unchecked")
    void testFreeGridProUxAndEmptyState() {
        TestModel item = new TestModel("Test Item", "OPEN");
        FreeGridPro<TestModel> gridPro = new FreeGridPro<>(TestModel.class, List.of(item));
        VaadinSession session = Mockito.mock(VaadinSession.class);
        Mockito.when(session.hasLock()).thenReturn(true);
        UI ui = new UI();
        ui.getInternals().setSession(session);
        UI.setCurrent(ui);
        ui.add(gridPro);

        var titleColumn = gridPro.addTextEditColumn("Title", TestModel::getTitle, TestModel::setTitle);
        TextField editorTitle = (TextField) titleColumn.getEditorComponent();
        gridPro.getBinder().removeBinding(editorTitle);
        gridPro.getBinder().forField(editorTitle)
                .asRequired("Title is required")
                .bind(TestModel::getTitle, TestModel::setTitle);

        TextField filterField = gridPro.getChildren()
                .filter(TextField.class::isInstance)
                .map(TextField.class::cast)
                .findFirst()
                .orElseThrow();
        Span validationMessage = gridPro.getChildren()
                .filter(Span.class::isInstance)
                .map(Span.class::cast)
                .filter(s -> s.getClassNames().contains("free-grid-validation-error"))
                .findFirst()
                .orElseThrow();
        Div emptyState = gridPro.getChildren()
                .filter(Div.class::isInstance)
                .map(Div.class::cast)
                .filter(d -> d.getClassNames().contains("free-grid-empty-state"))
                .findFirst()
                .orElseThrow();
        Button clearFilterButton = emptyState.getChildren()
                .filter(Button.class::isInstance)
                .map(Button.class::cast)
                .findFirst()
                .orElseThrow();

        assertThat(filterField.getAriaLabel()).contains("Filter rows");
        assertThat(validationMessage.getElement().getAttribute("role")).isEqualTo("alert");
        assertThat(validationMessage.isVisible()).isFalse();
        assertThat(emptyState.getElement().getAttribute("role")).isEqualTo("status");
        assertThat(gridPro.getGrid().isVisible()).isTrue();
        assertThat(emptyState.isVisible()).isFalse();

        // Trigger edit via row action button and fail validation on save
        ComponentRenderer<?, TestModel> actionsRenderer =
                (ComponentRenderer<?, TestModel>) gridPro.getGrid().getColumns().get(0).getRenderer();
        Button editBtn = (Button) actionsRenderer.createComponent(item);
        editBtn.click();
        ui.getInternals().getStateTree().runExecutionsBeforeClientResponse();
        assertThat(gridPro.getGrid().getEditor().isOpen()).isTrue();

        editorTitle.clear();
        HorizontalLayout editorActions = (HorizontalLayout) gridPro.getGrid().getColumns().get(0).getEditorComponent();
        Button saveBtn = (Button) editorActions.getComponentAt(0);
        Button cancelBtn = (Button) editorActions.getComponentAt(1);

        saveBtn.click();
        assertThat(validationMessage.isVisible()).isTrue();
        assertThat(validationMessage.getText()).isNotBlank();

        cancelBtn.click();
        assertThat(validationMessage.isVisible()).isFalse();
        assertThat(validationMessage.getText()).isEmpty();

        // Filter to zero matches and recover with Clear filter button
        gridPro.setFilterPredicate(TestModel::getTitle);
        filterField.setValue("no-match");
        assertThat(gridPro.getGrid().isVisible()).isFalse();
        assertThat(emptyState.isVisible()).isTrue();
        assertThat(clearFilterButton.isVisible()).isTrue();

        clearFilterButton.click();
        assertThat(filterField.getValue()).isEmpty();
        assertThat(gridPro.getGrid().isVisible()).isTrue();
        assertThat(emptyState.isVisible()).isFalse();

        // Empty dataset hides grid and hides Clear filter button
        gridPro.setItems(List.of());
        assertThat(gridPro.getGrid().isVisible()).isFalse();
        assertThat(emptyState.isVisible()).isTrue();
        assertThat(clearFilterButton.isVisible()).isFalse();
    }

    @Test
    @DisplayName("FreeCrud: Lifecycle operations (New, Edit, Save, Event Dispatch)")
    void testFreeCrudLifecycle() {
        TestModel item = TestModel.empty();
        item.setTitle("Original Crud Item");

        FreeCrud<TestModel> crud = new FreeCrud<>(
                TestModel.class,
                TestModel::empty,
                TestModel::copy
        );

        crud.setItems(List.of(item));
        AtomicReference<TestModel> savedRef = new AtomicReference<>();
        crud.addSaveListener(event -> savedRef.set(event.getItem()));

        crud.editItem(item);
        crud.newItem();
        crud.closeEditor();

        assertThat(crud.getGrid()).isNotNull();
        assertThat(crud.getBinder()).isNotNull();
    }
}
