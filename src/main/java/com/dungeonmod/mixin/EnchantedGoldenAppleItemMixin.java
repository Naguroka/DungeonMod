package com.dungeonmod.mixin;

import com.dungeonmod.util.IPlayerHeartData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.EnchantedGoldenAppleItem;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class EnchantedGoldenAppleItemMixin {
    @Inject(method = "eatFood", at = @At("HEAD"))
    public void eatFood(World world, ItemStack stack, CallbackInfoReturnable<ItemStack> cir) {
        if (!world.isClient && (Object) this instanceof PlayerEntity player
                && stack.getItem() instanceof EnchantedGoldenAppleItem) {
            IPlayerHeartData data = (IPlayerHeartData) player;
            if (data.getPermanentHearts() < data.getMaxPermanentHearts()) {
                data.addPermanentHearts(2); // Restore 1 heart (2 health points)
            }
        }
    }
}
