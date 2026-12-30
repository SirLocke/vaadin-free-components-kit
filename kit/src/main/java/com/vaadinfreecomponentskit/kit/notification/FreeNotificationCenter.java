package com.vaadinfreecomponentskit.kit.notification;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.contextmenu.ContextMenu;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class FreeNotificationCenter extends Div {

    private final Button bellButton;
    private final Span badge;
    private final ContextMenu contextMenu;
    private final List<NotificationItem> items = new ArrayList<>();
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, HH:mm");
    private Consumer<NotificationItem> onMarkAsRead;

    private static final int MAX_ITEMS = 100;

    public FreeNotificationCenter() {
        getStyle().set("position", "relative");
        getStyle().set("display", "inline-block");

        bellButton = new Button(new Icon(VaadinIcon.BELL));
        bellButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        bellButton.setAriaLabel("Notifications");

        badge = new Span();
        badge.getElement().getThemeList().add("badge");
        badge.getElement().getThemeList().add("error");
        badge.getElement().getThemeList().add("primary");
        badge.getElement().getThemeList().add("small");
        badge.getStyle().set("position", "absolute");
        badge.getStyle().set("top", "0");
        badge.getStyle().set("right", "0");
        badge.getStyle().set("transform", "translate(50%, -50%)");
        badge.getStyle().set("border-radius", "50%");
        badge.getStyle().set("padding", "0.2em 0.5em");
        badge.setVisible(false);

        add(bellButton, badge);

        contextMenu = new ContextMenu();
        contextMenu.setTarget(bellButton);
        contextMenu.setOpenOnClick(true);
    }

    public void setItems(List<NotificationItem> notifications) {
        this.items.clear();
        this.items.addAll(notifications);
        while (this.items.size() > MAX_ITEMS) {
            this.items.remove(0);
        }
        refresh();
    }

    public void setOnMarkAsRead(Consumer<NotificationItem> onMarkAsRead) {
        this.onMarkAsRead = onMarkAsRead;
    }

    private void refresh() {
        long unreadCount = items.stream().filter(item -> !item.isRead()).count();
        if (unreadCount > 0) {
            badge.setText(String.valueOf(unreadCount));
            badge.setVisible(true);
        } else {
            badge.setVisible(false);
        }

        contextMenu.removeAll();

        if (items.isEmpty()) {
            Span emptyState = new Span("No notifications");
            emptyState.getStyle().set("padding", "var(--lumo-space-m)");
            emptyState.getStyle().set("color", "var(--lumo-secondary-text-color)");
            contextMenu.addItem(emptyState);
            return;
        }

        VerticalLayout list = new VerticalLayout();
        list.setPadding(false);
        list.setSpacing(false);
        list.setWidth("300px");

        for (NotificationItem item : items) {
            HorizontalLayout row = new HorizontalLayout();
            row.setWidthFull();
            row.setPadding(true);
            row.setAlignItems(FlexComponent.Alignment.CENTER);
            row.getStyle().set("border-bottom", "1px solid var(--lumo-contrast-10pct)");

            if (!item.isRead()) {
                row.getStyle().set("background-color", "var(--lumo-primary-color-10pct)");
            }

            VerticalLayout textLayout = new VerticalLayout();
            textLayout.setPadding(false);
            textLayout.setSpacing(false);

            Span text = new Span(item.getText());
            text.getStyle().set("font-size", "var(--lumo-font-size-s)");

            Span time = new Span(item.getTimestamp().format(formatter));
            time.getStyle().set("font-size", "var(--lumo-font-size-xs)");
            time.getStyle().set("color", "var(--lumo-secondary-text-color)");

            textLayout.add(text, time);

            row.add(textLayout);
            row.expand(textLayout);

            if (!item.isRead()) {
                Button markReadBtn = new Button(new Icon(VaadinIcon.CHECK));
                markReadBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
                markReadBtn.setTooltipText("Mark as read");
                markReadBtn.addClickListener(e -> {
                    item.setRead(true);
                    if (onMarkAsRead != null) {
                        onMarkAsRead.accept(item);
                    }
                    refresh();
                });
                row.add(markReadBtn);
            }

            list.add(row);
        }

        contextMenu.addItem(list);
    }
}
