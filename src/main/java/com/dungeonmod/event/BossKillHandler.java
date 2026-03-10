package com.dungeonmod.event;

import com.dungeonmod.util.IPlayerDungeonData;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

public class BossKillHandler {

    public static void register() {
        ServerLivingEntityEvents.AFTER_DEATH.register(BossKillHandler::onBossDeath);
    }

    private static void onBossDeath(LivingEntity entity, DamageSource damageSource) {
        if (entity.getType() == EntityType.ZOMBIE) {
            String dimPath = entity.getWorld().getRegistryKey().getValue().getPath();
            if (dimPath.startsWith("dungeon_boss_")) {
                try {
                    int bossFloor = Integer.parseInt(dimPath.substring("dungeon_boss_".length()));

                    if (damageSource.getAttacker() instanceof ServerPlayerEntity killer) {
                        unlockNext(killer, bossFloor);
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
    }

    private static void unlockNext(ServerPlayerEntity player, int currentBossFloor) {
        IPlayerDungeonData data = (IPlayerDungeonData) player;
        int nextFloor = currentBossFloor + 1;
        if (data.getMaxUnlockedFloor() < nextFloor) {
            data.setMaxUnlockedFloor(nextFloor);
            player.sendMessage(Text.literal("Floor " + nextFloor + " unlocked!")
                    .formatted(Formatting.GREEN, Formatting.BOLD), false);
        }
    }
}
