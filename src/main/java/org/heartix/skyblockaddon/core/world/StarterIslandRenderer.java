package org.heartix.skyblockaddon.core.world;

import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.inventory.ItemStack;

public final class StarterIslandRenderer {

    private static final int MIN_PLATFORM_RADIUS = 3;

    private StarterIslandRenderer() {
    }

    public static void generateStarterIsland(
            final World world,
            final int baseX,
            final int y,
            final int baseZ,
            final ItemStack[] starterContents
    ) {
        fillFoundation(world, baseX, y, baseZ, 4);
        placeUtilities(world, baseX, y, baseZ, starterContents);
        placeTree(world, baseX, y, baseZ);
    }

    public static void expandIslandGround(
            final World world,
            final int baseX,
            final int y,
            final int baseZ,
            final int previousBorderRadius,
            final int newBorderRadius
    ) {
        final int newFoundationRadius = foundationRadius(newBorderRadius);
        for (int x = -newFoundationRadius; x <= newFoundationRadius; x++) {
            for (int z = -newFoundationRadius; z <= newFoundationRadius; z++) {
                if (Math.abs(x) < previousBorderRadius && Math.abs(z) < previousBorderRadius) {
                    continue;
                }
                placeGroundColumn(world, baseX + x, y, baseZ + z);
            }
        }
    }

    private static int foundationRadius(final int borderRadius) {
        return Math.max(MIN_PLATFORM_RADIUS, borderRadius - 1);
    }

    private static void fillFoundation(final World world, final int baseX, final int y, final int baseZ, final int radius) {
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                placeGroundColumn(world, baseX + x, y, baseZ + z);
            }
        }
    }

    private static void placeGroundColumn(final World world, final int x, final int y, final int z) {
        world.getBlockAt(x, y - 1, z).setType(Material.GRASS_BLOCK, false);
        world.getBlockAt(x, y - 2, z).setType(Material.DIRT, false);
        world.getBlockAt(x, y - 3, z).setType(Material.DIRT, false);
    }

    private static void placeUtilities(
            final World world,
            final int baseX,
            final int y,
            final int baseZ,
            final ItemStack[] starterContents
    ) {
        world.getBlockAt(baseX, y, baseZ).setType(Material.TORCH, false);
        world.getBlockAt(baseX + 2, y, baseZ).setType(Material.CHEST, false);
        world.getBlockAt(baseX - 2, y, baseZ).setType(Material.CRAFTING_TABLE, false);
        if (world.getBlockAt(baseX + 2, y, baseZ).getState() instanceof Chest chest) {
            chest.getInventory().setContents(starterContents);
            chest.update(true, false);
        }
    }

    private static void placeTree(final World world, final int baseX, final int y, final int baseZ) {
        final int trunkX = baseX + 2;
        final int trunkZ = baseZ - 1;
        for (int level = 0; level < 5; level++) {
            world.getBlockAt(trunkX, y + level, trunkZ).setType(Material.OAK_LOG, false);
        }

        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                if (Math.abs(x) == 3 && Math.abs(z) == 3) {
                    continue;
                }
                setLeaf(world.getBlockAt(trunkX + x, y + 4, trunkZ + z));
                if (Math.abs(x) <= 2 && Math.abs(z) <= 2) {
                    setLeaf(world.getBlockAt(trunkX + x, y + 5, trunkZ + z));
                }
            }
        }
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                setLeaf(world.getBlockAt(trunkX + x, y + 6, trunkZ + z));
            }
        }
        setLeaf(world.getBlockAt(trunkX, y + 7, trunkZ));
    }

    private static void setLeaf(final Block block) {
        if (block.getType().isAir()) {
            block.setType(Material.OAK_LEAVES, false);
        }
    }
}
