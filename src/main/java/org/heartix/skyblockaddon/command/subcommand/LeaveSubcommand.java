package org.heartix.skyblockaddon.command.subcommand;

import java.util.List;
import org.bukkit.entity.Player;
import org.heartix.skyblockaddon.service.IslandMemberService;

public final class LeaveSubcommand implements IslandSubcommand {

    private final IslandMemberService memberService;

    public LeaveSubcommand(final IslandMemberService memberService) {
        this.memberService = memberService;
    }

    @Override
    public String name() {
        return "leave";
    }

    @Override
    public boolean execute(final Player player, final String[] args) {
        this.memberService.leave(player);
        return true;
    }

    @Override
    public List<String> tabComplete(final Player player, final String[] args) {
        return List.of();
    }
}
