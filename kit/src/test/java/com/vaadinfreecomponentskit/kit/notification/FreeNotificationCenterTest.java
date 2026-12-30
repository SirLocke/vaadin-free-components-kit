package com.vaadinfreecomponentskit.kit.notification;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FreeNotificationCenterTest {

    private static final int MAX_ITEMS = 100;

    @Test
    void setItemsEvictsOldestItemsBeyondCap() throws Exception {
        FreeNotificationCenter center = new FreeNotificationCenter();

        List<NotificationItem> items = new ArrayList<>();
        for (int i = 0; i < 150; i++) {
            items.add(new NotificationItem("id-" + i, "message " + i, LocalDateTime.now(), false));
        }

        center.setItems(items);

        Field itemsField = FreeNotificationCenter.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        List<?> stored = (List<?>) itemsField.get(center);

        assertEquals(MAX_ITEMS, stored.size());
    }

    @Test
    void setItemsUnderCapKeepsAllItems() throws Exception {
        FreeNotificationCenter center = new FreeNotificationCenter();

        List<NotificationItem> items = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            items.add(new NotificationItem("id-" + i, "message " + i, LocalDateTime.now(), false));
        }

        center.setItems(items);

        Field itemsField = FreeNotificationCenter.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        List<?> stored = (List<?>) itemsField.get(center);

        assertEquals(50, stored.size());
    }
}
