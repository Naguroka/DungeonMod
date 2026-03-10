package com.dungeonmod.util;

import com.dungeonmod.world.ModDimensions;
import net.minecraft.block.Blocks;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class DungeonTraversal {

    public static final int OVERWORLD_FLOOR = 0;
    public static final int PURGATORY_FLOOR = -999;

    public static void teleportToFloor(ServerPlayerEntity player, int floor) {
        if (player.getWorld().isClient)
            return;

        ServerWorld targetWorld;
        double x, y, z;

        if (floor == OVERWORLD_FLOOR) {
            targetWorld = player.getServer().getWorld(World.OVERWORLD);
            BlockPos spawn = targetWorld.getSpawnPos();
            x = spawn.getX() + 0.5;
            y = spawn.getY();
            z = spawn.getZ() + 0.5;
        } else if (floor == PURGATORY_FLOOR) {
            targetWorld = player.getServer().getWorld(ModDimensions.PURGATORY_LEVEL_KEY);
            x = 0.5;
            y = 64;
            z = 0.5;
        } else {
            // Dynamic Dungeon Dimensions
            Identifier dimId = ModDimensions.getDungeonDimId(floor);
            RegistryKey<World> dimKey = RegistryKey.of(RegistryKeys.WORLD, dimId);
            targetWorld = player.getServer().getWorld(dimKey);

            x = 0.5;
            y = 64;
            z = 0.5;
        }

        if (targetWorld == null)
            return;

        // Safety Platform for Dungeon/Purgatory
        if (floor != OVERWORLD_FLOOR) {
            BlockPos center = new BlockPos((int) x, (int) y - 1, (int) z);
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    targetWorld.setBlockState(center.add(dx, 0, dz), Blocks.OBSIDIAN.getDefaultState());
                }
            }
        }

        // Teleport
        player.teleport(targetWorld, x, y, z, player.getYaw(), player.getPitch());

        // Update Data
        if (player instanceof IPlayerDungeonData dungeonData) {
            dungeonData.setCurrentFloor(floor);
        }
    }

    public static void sendToPurgatory(ServerPlayerEntity player) {
        teleportToFloor(player, PURGATORY_FLOOR);
    }

    public static void escapeToOverworld(ServerPlayerEntity player) {
        teleportToFloor(player, OVERWORLD_FLOOR);
    }
}
