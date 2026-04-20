package org.heartix.skyblockaddon.command.subcommand;

import java.util.List;
import java.util.Map;
import org.bukkit.entity.Player;
import org.heartix.skyblockaddon.message.MessageService;
import org.heartix.skyblockaddon.service.IslandPermissionService;

public final class PermissionSubcommand implements IslandSubcommand {

    private final MessageService messageService;
    private final IslandPermissionService permissionService;

    public PermissionSubcommand(
            final MessageService messageService,
            final IslandPermissionService permissionService
    ) {
        this.messageService = messageService;
        this.permissionService = permissionService;
    }

    @Override
    public String name() {
        return "perm";
    }

    @Override
    public boolean execute(final Player player, final String[] args) {
        if (args.length < 4) {
            this.messageService.send(player, "usage.perm", Map.of());
            return true;
        }
        this.permissionService.updateRolePermission(player, args[1], args[2], args[3]);
        return true;
    }

    @Override
    public List<String> tabComplete(final Player player, final String[] args) {
        if (args.length == 2) {
            return List.of("build", "interact", "container");
        }
        if (args.length == 3) {
            return List.of("visitor", "member", "admin");
        }
        if (args.length == 4) {
            return List.of("allow", "deny", "default");
        }
        return List.of();
    }
}
