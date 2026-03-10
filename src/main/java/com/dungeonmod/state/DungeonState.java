package com.dungeonmod.state;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;
import net.minecraft.world.PersistentStateManager;
import net.minecraft.world.World;

public class DungeonState extends PersistentState {

    public boolean heartAlive = true;
    public int anchorX = 160; // Initial location ~10 chunks from origin
    public int anchorZ = 160;
    public boolean nightlyEffectTriggered = false;

    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        nbt.putBoolean("heartAlive", heartAlive);
        nbt.putInt("anchorX", anchorX);
        nbt.putInt("anchorZ", anchorZ);
        nbt.putBoolean("nightlyEffectTriggered", nightlyEffectTriggered);
        return nbt;
    }

    public static DungeonState createFromNbt(NbtCompound nbt) {
        DungeonState state = new DungeonState();
        state.heartAlive = nbt.getBoolean("heartAlive");
        state.anchorX = nbt.getInt("anchorX");
        state.anchorZ = nbt.getInt("anchorZ");
        state.nightlyEffectTriggered = nbt.getBoolean("nightlyEffectTriggered");
        return state;
    }

    public static DungeonState getServerState(MinecraftServer server) {
        PersistentStateManager persistentStateManager = server.getWorld(World.OVERWORLD).getPersistentStateManager();
        return persistentStateManager.getOrCreate(DungeonState::createFromNbt, DungeonState::new, "dungeon_state");
    }
}
