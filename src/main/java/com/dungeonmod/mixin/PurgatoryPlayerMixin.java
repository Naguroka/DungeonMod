package com.dungeonmod.mixin;

import com.dungeonmod.util.IPlayerHeartData;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public class PurgatoryPlayerMixin {
    @Inject(method = "isInvulnerableTo", at = @At("HEAD"), cancellable = true)
    public void isInvulnerableTo(DamageSource damageSource, CallbackInfoReturnable<Boolean> cir) {
        if (((IPlayerHeartData) this).getPermanentHearts() <= 0 && !damageSource.isOf(DamageTypes.OUT_OF_WORLD)) {
            cir.setReturnValue(true);
        }
    }
}
