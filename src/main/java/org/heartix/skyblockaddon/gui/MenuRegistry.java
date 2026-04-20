package org.heartix.skyblockaddon.gui;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import org.bukkit.entity.Player;

public final class MenuRegistry {

    private final Map<String, Consumer<Player>> openers = new LinkedHashMap<>();

    public void register(final String id, final Consumer<Player> opener) {
        this.openers.put(id, opener);
    }

    public boolean open(final String id, final Player player) {
        final Consumer<Player> opener = this.openers.get(id);
        if (opener == null) {
            return false;
        }
        opener.accept(player);
        return true;
    }

    public Set<String> ids() {
        return this.openers.keySet();
    }
}
