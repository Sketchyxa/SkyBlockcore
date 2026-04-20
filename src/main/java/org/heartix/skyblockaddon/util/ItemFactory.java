package org.heartix.skyblockaddon.util;

import java.util.List;
import java.util.Map;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.heartix.skyblockaddon.config.model.MenuItemSpec;
import org.heartix.skyblockaddon.message.MessageService;

public final class ItemFactory {

    private ItemFactory() {
    }

    public static ItemStack fromSpec(
            final MenuItemSpec spec,
            final MessageService messages,
            final Map<String, String> placeholders
    ) {
        return create(spec.material(), spec.amount(), spec.name(), spec.lore(), spec.glow(), messages, placeholders);
    }

    public static ItemStack create(
            final Material material,
            final int amount,
            final String name,
            final List<String> lore,
            final boolean glow,
            final MessageService messages,
            final Map<String, String> placeholders
    ) {
        final ItemStack itemStack = new ItemStack(material, Math.max(1, amount));
        final ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.displayName(messages.deserializeTemplate(name, placeholders));
        if (!lore.isEmpty()) {
            final List<Component> renderedLore = lore.stream()
                    .map(line -> messages.deserializeTemplate(line, placeholders))
                    .toList();
            itemMeta.lore(renderedLore);
        }
        itemMeta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS);
        if (glow) {
            itemMeta.addEnchant(Enchantment.UNBREAKING, 1, true);
        }
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
}
