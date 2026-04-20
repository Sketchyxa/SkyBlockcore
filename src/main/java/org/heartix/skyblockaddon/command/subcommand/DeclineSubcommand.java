package org.heartix.skyblockaddon.command.subcommand;

import java.util.List;
import java.util.Map;
import org.bukkit.entity.Player;
import org.heartix.skyblockaddon.message.MessageService;
import org.heartix.skyblockaddon.service.IslandMemberService;

public final class DeclineSubcommand implements IslandSubcommand {

    private final IslandMemberService memberService;
    private final MessageService messageService;

    public DeclineSubcommand(final IslandMemberService memberService, final MessageService messageService) {
        this.memberService = memberService;
        this.messageService = messageService;
    }

    @Override
    public String name() {
        return "decline";
    }

    @Override
    public boolean execute(final Player player, final String[] args) {
        if (args.length < 2) {
            this.messageService.send(player, "usage.decline", Map.of());
            return true;
        }
        this.memberService.decline(player, args[1]);
        return true;
    }

    @Override
    public List<String> tabComplete(final Player player, final String[] args) {
        return args.length == 2 ? this.memberService.pendingInviteNames(player) : List.of();
    }
}
