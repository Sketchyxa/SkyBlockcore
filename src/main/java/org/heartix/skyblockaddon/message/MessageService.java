package org.heartix.skyblockaddon.message;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.heartix.skyblockaddon.config.ConfigManager;
import org.heartix.skyblockaddon.integration.skyblock.SkyblockMessageFacade;

public final class MessageService {

    private final ConfigManager configManager;
    private final SkyblockMessageFacade messageFacade;
    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    public MessageService(final ConfigManager configManager, final SkyblockMessageFacade messageFacade) {
        this.configManager = configManager;
        this.messageFacade = messageFacade;
    }

    public Component deserializeTemplate(final String template, final Map<String, String> placeholders) {
        return this.miniMessage.deserialize(this.applyPlaceholders(template, placeholders));
    }

    public Component render(final String path, final Map<String, String> placeholders) {
        final String rawMessage = this.configManager.messages().getString(path, path);
        return this.deserializeTemplate(rawMessage, placeholders);
    }

    public List<Component> renderList(final String path, final Map<String, String> placeholders) {
        return this.configManager.messages().getStringList(path).stream()
                .map(line -> this.deserializeTemplate(line, placeholders))
                .toList();
    }

    public void send(final Player player, final String path, final Map<String, String> placeholders) {
        this.messageFacade.sendPlayerMessage(player.getUniqueId(), this.render(path, placeholders));
    }

    public void sendActionBar(final Player player, final String path, final Map<String, String> placeholders) {
        this.messageFacade.sendPlayerActionBar(player.getUniqueId(), this.render(path, placeholders));
    }

    public void sendTitle(
            final Player player,
            final String titlePath,
            final String subtitlePath,
            final Map<String, String> placeholders
    ) {
        this.messageFacade.sendPlayerTitle(
                player.getUniqueId(),
                this.render(titlePath, placeholders),
                this.render(subtitlePath, placeholders)
        );
    }

    public void sendIsland(final UUID islandUniqueId, final String path, final Map<String, String> placeholders) {
        this.messageFacade.sendIslandMessage(islandUniqueId, this.render(path, placeholders));
    }

    public void sendToCommandSender(final CommandSender sender, final String path, final Map<String, String> placeholders) {
        sender.sendMessage(this.render(path, placeholders));
    }

    public String applyPlaceholders(final String rawText, final Map<String, String> placeholders) {
        String result = rawText.replace("%prefix%", this.configManager.messages().getString("general.prefix", ""));
        for (final Map.Entry<String, String> entry : placeholders.entrySet()) {
            result = result.replace("%" + entry.getKey() + "%", entry.getValue());
        }
        return result;
    }
}
