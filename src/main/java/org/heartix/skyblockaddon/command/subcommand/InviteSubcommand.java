package org.heartix.skyblockaddon.command.subcommand;

import java.util.List;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.heartix.skyblockaddon.message.MessageService;
import org.heartix.skyblockaddon.service.IslandMemberService;

public final class InviteSubcommand implements IslandSubcommand {

    private final IslandMemberService memberService;
    private final MessageService messageService;

    public InviteSubcommand(final IslandMemberService memberService, final MessageService messageService) {
        this.memberService = memberService;
        this.messageService = messageService;
    }

    @Override
    public String name() {
        return "invite";
    }

    @Override
    public boolean execute(final Player player, final String[] args) {
        if (args.length < 2) {
            this.messageService.send(player, "usage.invite", Map.of());
            return true;
        }
        this.memberService.invite(player, args[1]);
        return true;
    }

    @Override
    public List<String> tabComplete(final Player player, final String[] args) {
        return args.length == 2 ? Bukkit.getOnlinePlayers().stream().map(Player::getName).toList() : List.of();
    }
}
