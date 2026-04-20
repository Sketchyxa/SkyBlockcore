package org.heartix.skyblockaddon.core.model;

import java.time.Instant;
import java.util.UUID;
import org.heartix.skyblockapi.api.player.IslandInvite;
import org.jetbrains.annotations.NotNull;

public record RuntimeIslandInvite(
        @NotNull UUID islandUniqueId,
        @NotNull UUID inviterPlayerUniqueId,
        @NotNull UUID targetPlayerUniqueId,
        @NotNull Instant createdAt
) implements IslandInvite {
}
