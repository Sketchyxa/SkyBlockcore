package org.heartix.skyblockaddon.config.model;

import java.util.List;
import java.util.Map;

public record MenuSpec(
        String title,
        int size,
        MenuItemSpec filler,
        Map<String, MenuItemSpec> buttons,
        List<Integer> contentSlots,
        int backSlot,
        MenuItemSpec backItem
) {
}
