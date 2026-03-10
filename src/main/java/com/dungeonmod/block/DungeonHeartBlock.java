package com.dungeonmod.block;

import com.dungeonmod.state.DungeonState;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class DungeonHeartBlock extends Block {

    public DungeonHeartBlock() {
        super(FabricBlockSettings.copyOf(Blocks.BEDROCK).strength(50.0f, 1200.0f).luminance(15));
    }

    @Override
    public void onPlaced(World world, BlockPos pos, BlockState state, @Nullable LivingEntity placer,
            ItemStack itemStack) {
        super.onPlaced(world, pos, state, placer, itemStack);
    }

    @Override
    public void onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player) {
        if (!world.isClient && world instanceof ServerWorld serverWorld) {
            DungeonState dungeonState = DungeonState.getServerState(serverWorld.getServer());
            if (dungeonState.heartAlive) {
                dungeonState.heartAlive = false;
                dungeonState.markDirty();

                Text message = Text.literal("The Dungeon Heart has been destroyed! The oppression has ended.")
                        .setStyle(Style.EMPTY.withColor(Formatting.GOLD).withBold(true));
                serverWorld.getServer().getPlayerManager().broadcast(message, false);
            }
        }
        super.onBreak(world, pos, state, player);
    }
}
