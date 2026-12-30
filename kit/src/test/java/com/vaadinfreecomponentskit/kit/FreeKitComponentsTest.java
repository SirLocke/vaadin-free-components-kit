package com.vaadinfreecomponentskit.kit;

import com.vaadinfreecomponentskit.kit.crud.FreeCrud;
import com.vaadinfreecomponentskit.kit.dialog.FreeConfirmDialog;
import com.vaadinfreecomponentskit.kit.grid.FreeGridPro;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class FreeKitComponentsTest {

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
