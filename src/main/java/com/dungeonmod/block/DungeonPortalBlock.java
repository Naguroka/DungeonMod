package com.dungeonmod.block;

import com.dungeonmod.util.DungeonTraversal;
import com.dungeonmod.world.ModDimensions;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class DungeonPortalBlock extends Block {

    public DungeonPortalBlock() {
        super(FabricBlockSettings.create().strength(-1.0f, 3600000.0f).dropsNothing());
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand,
            BlockHitResult hit) {
        if (!world.isClient && player instanceof ServerPlayerEntity serverPlayer) {
            handlePortal(serverPlayer, world);
            return ActionResult.CONSUME;
        }
        return ActionResult.SUCCESS;
    }

    private void handlePortal(ServerPlayerEntity player, World world) {
        Identifier dimId = world.getRegistryKey().getValue();
        int targetFloor = 1;

        if (dimId.getNamespace().equals("dungeonmod")) {
            // Check if we are in a floor
            String path = dimId.getPath();
            // Expected format: dungeon_floors_X_Y, dungeon_boss_X, dungeon_guardian
            // Parse current floor?
            // This is complex.
            // Simplified: Store floor in NBT or infer.
            // For now, assume linear progression:
            // Since dimensions are distinct, I need to know WHICH one I am in to know the
            // NEXT one.
            // I'll parse the string.

            // For this implementation, I'll just increment an integer stored in player
            // data?
            // Or parse dimension name.
            // Parsing "dungeon_boss_10" -> 10. Next -> 11.

            try {
                int current = parseFloor(path);
                if (current == -999) {
                    // Guardian?
                    targetFloor = -2; // Implement negative logic later
                } else {
                    targetFloor = current + 1;
                }
            } catch (Exception e) {
                targetFloor = 1;
            }
        }

        // Check if dungeon is conquered
        com.dungeonmod.state.DungeonState dungeonState = com.dungeonmod.state.DungeonState
                .getServerState(player.server);
        if (!dungeonState.heartAlive) {
            player.sendMessage(Text.literal("The dungeon has collapsed. The portals are inert."), true);
            return;
        }

        // Cap at 100 for now
        if (targetFloor > 100) {
            player.sendMessage(Text.literal("You have reached the top!"), true);
            return;
        }

        if (((com.dungeonmod.util.IPlayerDungeonData) player).getMaxUnlockedFloor() < targetFloor) {
            player.sendMessage(Text.literal("You must defeat the current boss to unlock this floor!"), true);
            return;
        }

        DungeonTraversal.teleportToFloor(player, targetFloor);
    }

    private int parseFloor(String path) {
        // examples: dungeon_floors_1_9, dungeon_boss_10
        if (path.startsWith("dungeon_boss_")) {
            return Integer.parseInt(path.substring("dungeon_boss_".length()));
        }
        if (path.startsWith("dungeon_floors_")) {
            // "1_9" -> take end? No, take MAX?
            // "floors_1_9" -> next is boss 10.
            // "floors_1_9".split("_")[2] (the "9")?
            // "1_9" parts: 1, 9.
            // logic: max of range.
            String[] parts = path.substring("dungeon_floors_".length()).split("_");
            if (parts.length >= 2) {
                return Integer.parseInt(parts[1]); // The end of the range (e.g. 9)
            }
        }
        return -999;
    }
}
