package com.dungeonmod.mixin;

import com.dungeonmod.DungeonMod;
import com.dungeonmod.util.IPlayerDungeonData;
import com.dungeonmod.util.IPlayerHeartData;
import com.dungeonmod.world.ModDimensions;
import com.dungeonmod.util.DungeonTraversal;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin extends LivingEntity implements IPlayerHeartData, IPlayerDungeonData {

    private int permanentHearts = 20; // Default 10 hearts
    private int maxPermanentHearts = 20;
    private int currentFloor = 0; // 0 = Overworld
    private int maxUnlockedFloor = 1; // Initially 1 (can enter Floor 1)

    protected PlayerEntityMixin(EntityType<? extends LivingEntity> entityType, World world) {
        super(entityType, world);
    }

    // IPlayerHeartData Implementation
    @Override
    public int getPermanentHearts() {
        return permanentHearts;
    }

    @Override
    public void setPermanentHearts(int amount) {
        int oldHearts = this.permanentHearts;
        this.permanentHearts = Math.max(0, Math.min(amount, maxPermanentHearts));
        updateMaxHealth();

        if (this.permanentHearts <= 0 && oldHearts > 0) {
            triggerPurgatory();
        } else if (this.permanentHearts > 0 && oldHearts <= 0) {
            escapePurgatory();
        }
    }

    @Override
    public void addPermanentHearts(int amount) {
        setPermanentHearts(this.permanentHearts + amount);
    }

    @Override
    public int getMaxPermanentHearts() {
        return maxPermanentHearts;
    }

    @Override
    public void setMaxPermanentHearts(int amount) {
        this.maxPermanentHearts = amount;
        updateMaxHealth();
    }

    // IPlayerDungeonData Implementation
    @Override
    public int getCurrentFloor() {
        return currentFloor;
    }

    @Override
    public void setCurrentFloor(int floor) {
        this.currentFloor = floor;
    }

    @Override
    public int getMaxUnlockedFloor() {
        return maxUnlockedFloor;
    }

    @Override
    public void setMaxUnlockedFloor(int floor) {
        this.maxUnlockedFloor = floor;
    }

    private void updateMaxHealth() {
        EntityAttributeInstance maxHealthAttr = this.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
        if (maxHealthAttr != null) {
            maxHealthAttr.setBaseValue(this.permanentHearts);
        }
    }

    private void triggerPurgatory() {
        if (!this.getWorld().isClient && (Object) this instanceof ServerPlayerEntity serverPlayer) {
            DungeonMod.LOGGER.info("Player " + this.getName().getString() + " was cast into Purgatory.");
            DungeonTraversal.sendToPurgatory(serverPlayer);
        }
    }

    private void escapePurgatory() {
        if (!this.getWorld().isClient && (Object) this instanceof ServerPlayerEntity serverPlayer) {
            DungeonMod.LOGGER.info("Player " + this.getName().getString() + " escaped Purgatory.");
            DungeonTraversal.escapeToOverworld(serverPlayer);
        }
    }

    @Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
    public void writeCustomDataToNbt(NbtCompound nbt, CallbackInfo ci) {
        nbt.putInt("PermanentHearts", permanentHearts);
        nbt.putInt("MaxPermanentHearts", maxPermanentHearts);
        nbt.putInt("CurrentFloor", currentFloor);
        nbt.putInt("MaxUnlockedFloor", maxUnlockedFloor);
    }

    @Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
    public void readCustomDataFromNbt(NbtCompound nbt, CallbackInfo ci) {
        if (nbt.contains("PermanentHearts")) {
            this.permanentHearts = nbt.getInt("PermanentHearts");
        }
        if (nbt.contains("MaxPermanentHearts")) {
            this.maxPermanentHearts = nbt.getInt("MaxPermanentHearts");
        }
        if (nbt.contains("CurrentFloor")) {
            this.currentFloor = nbt.getInt("CurrentFloor");
        }
        if (nbt.contains("MaxUnlockedFloor")) {
            this.maxUnlockedFloor = nbt.getInt("MaxUnlockedFloor");
        }
        updateMaxHealth();
    }
}
