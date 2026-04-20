package org.heartix.skyblockaddon.command.subcommand;

import java.util.List;
import java.util.Map;
import org.bukkit.entity.Player;
import org.heartix.skyblockaddon.message.MessageService;
import org.heartix.skyblockaddon.service.IslandMemberService;

public final class RoleSubcommand implements IslandSubcommand {

    private final IslandMemberService memberService;
    private final MessageService messageService;

    public RoleSubcommand(final IslandMemberService memberService, final MessageService messageService) {
        this.memberService = memberService;
        this.messageService = messageService;
    }

    @Override
    public String name() {
        return "role";
    }

    @Override
    public boolean execute(final Player player, final String[] args) {
        if (args.length < 3) {
            this.messageService.send(player, "usage.role", Map.of());
            return true;
        }
        this.memberService.setRole(player, args[1], args[2]);
        return true;
    }

    @Override
    public List<String> tabComplete(final Player player, final String[] args) {
        if (args.length == 3) {
            return List.of("visitor", "member", "admin");
        }
        return List.of();
    }
}
