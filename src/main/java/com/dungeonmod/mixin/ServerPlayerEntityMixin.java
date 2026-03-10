package com.dungeonmod.mixin;

import com.dungeonmod.util.IPlayerDungeonData;
import com.dungeonmod.util.IPlayerHeartData;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayerEntity.class)
public class ServerPlayerEntityMixin {

    @Inject(method = "copyFrom", at = @At("TAIL"))
    public void copyFrom(ServerPlayerEntity oldPlayer, boolean alive, CallbackInfo ci) {
        if (this instanceof IPlayerHeartData newData && oldPlayer instanceof IPlayerHeartData oldData) {
            if (alive) {
                // Dimension change
                newData.setPermanentHearts(oldData.getPermanentHearts());
                newData.setMaxPermanentHearts(oldData.getMaxPermanentHearts());
            } else {
                // Death - Reset to 2 permanent hearts (Standard Death penalty)
                newData.setPermanentHearts(2);
                newData.setMaxPermanentHearts(oldData.getMaxPermanentHearts());
            }
        }

        if (this instanceof IPlayerDungeonData newDungeon && oldPlayer instanceof IPlayerDungeonData oldDungeon) {
            // Persist floor progress across death
            newDungeon.setCurrentFloor(oldDungeon.getCurrentFloor());
        }
    }
}
