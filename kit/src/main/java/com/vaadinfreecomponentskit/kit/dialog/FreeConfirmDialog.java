package com.vaadinfreecomponentskit.kit.dialog;

import com.vaadin.flow.component.ComponentEvent;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.shared.Registration;

import java.util.Objects;

/**
 * Production-ready Free Drop-in Replacement for Vaadin Pro ConfirmDialog.
 * Features 3-button support (Confirm, Reject, Cancel), custom styling,
 * theme variants, and full event bus integration.
 */
public class FreeConfirmDialog extends Dialog {

    private final Paragraph messageParagraph = new Paragraph();
    private final Div contentDiv = new Div();
    private final Button confirmButton = new Button("Confirm");
    private final Button rejectButton = new Button("Reject");
    private final Button cancelButton = new Button("Cancel");

    public FreeConfirmDialog() {
        this("", "", "Confirm", (ComponentEventListener<ConfirmEvent>) null);
    }

    public FreeConfirmDialog(String header, String text, String confirmButtonText, Runnable onConfirm) {
        this(header, text, confirmButtonText, onConfirm != null ? event -> onConfirm.run() : null);
    }

    public FreeConfirmDialog(String header, String text, String confirmButtonText,
                             ComponentEventListener<ConfirmEvent> confirmListener) {
        addClassName("free-confirm-dialog");
        setCloseOnEsc(true);
        setCloseOnOutsideClick(false);

        setHeaderTitle(header);

        messageParagraph.setText(text);
        messageParagraph.addClassName("free-confirm-message");
        contentDiv.add(messageParagraph);
        add(contentDiv);

        confirmButton.setText(confirmButtonText);
        confirmButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        confirmButton.addClickListener(event -> {
            fireEvent(new ConfirmEvent(this, true));
            close();
        });

        rejectButton.setVisible(false);
        rejectButton.addThemeVariants(ButtonVariant.LUMO_ERROR);
        rejectButton.addClickListener(event -> {
            fireEvent(new RejectEvent(this, true));
            close();
        });

        cancelButton.addClickListener(event -> {
            fireEvent(new CancelEvent(this, true));
            close();
        });

        getFooter().add(cancelButton, rejectButton, confirmButton);

        if (confirmListener != null) {
            addConfirmListener(confirmListener);
        }
    }

    public void setText(String text) {
        this.messageParagraph.setText(text);
    }

    public void setConfirmText(String confirmText) {
        this.confirmButton.setText(confirmText);
    }

    public void setConfirmButtonTheme(ButtonVariant... variants) {
        this.confirmButton.addThemeVariants(variants);
    }

    public void setRejectable(boolean rejectable) {
        this.rejectButton.setVisible(rejectable);
    }

    public void setRejectText(String rejectText) {
        this.rejectButton.setText(rejectText);
        setRejectable(true);
    }

    public void setCancelText(String cancelText) {
        this.cancelButton.setText(cancelText);
    }

    public void setCancelable(boolean cancelable) {
        this.cancelButton.setVisible(cancelable);
    }

    public Button getConfirmButton() {
        return confirmButton;
    }

    public Button getRejectButton() {
        return rejectButton;
    }

    public Button getCancelButton() {
        return cancelButton;
    }

    public Registration addConfirmListener(ComponentEventListener<ConfirmEvent> listener) {
        return addListener(ConfirmEvent.class, listener);
    }

    public Registration addRejectListener(ComponentEventListener<RejectEvent> listener) {
        return addListener(RejectEvent.class, listener);
    }

    public Registration addCancelListener(ComponentEventListener<CancelEvent> listener) {
        return addListener(CancelEvent.class, listener);
    }

    // --- Events ---

    public static class ConfirmEvent extends ComponentEvent<FreeConfirmDialog> {
        public ConfirmEvent(FreeConfirmDialog source, boolean fromClient) {
            super(source, fromClient);
        }
    }

    public static class RejectEvent extends ComponentEvent<FreeConfirmDialog> {
        public RejectEvent(FreeConfirmDialog source, boolean fromClient) {
            super(source, fromClient);
        }
    }

    public static class CancelEvent extends ComponentEvent<FreeConfirmDialog> {
        public CancelEvent(FreeConfirmDialog source, boolean fromClient) {
            super(source, fromClient);
        }
    }
}
