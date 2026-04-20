package org.heartix.skyblockaddon.core.world;

import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;
import org.jetbrains.annotations.NotNull;

public final class EmptySkyblockChunkGenerator extends ChunkGenerator {

    @Override
    public boolean shouldGenerateNoise(final @NotNull WorldInfo worldInfo, final @NotNull java.util.Random random, final int chunkX, final int chunkZ) {
        return false;
    }

    @Override
    public boolean shouldGenerateSurface(final @NotNull WorldInfo worldInfo, final @NotNull java.util.Random random, final int chunkX, final int chunkZ) {
        return false;
    }

    @Override
    public boolean shouldGenerateBedrock() {
        return false;
    }

    @Override
    public boolean shouldGenerateCaves(final @NotNull WorldInfo worldInfo, final @NotNull java.util.Random random, final int chunkX, final int chunkZ) {
        return false;
    }

    @Override
    public boolean shouldGenerateDecorations(final @NotNull WorldInfo worldInfo, final @NotNull java.util.Random random, final int chunkX, final int chunkZ) {
        return false;
    }

    @Override
    public boolean shouldGenerateMobs(final @NotNull WorldInfo worldInfo, final @NotNull java.util.Random random, final int chunkX, final int chunkZ) {
        return false;
    }

    @Override
    public boolean shouldGenerateStructures(final @NotNull WorldInfo worldInfo, final @NotNull java.util.Random random, final int chunkX, final int chunkZ) {
        return false;
    }
}
