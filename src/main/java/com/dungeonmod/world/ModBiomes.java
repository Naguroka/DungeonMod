package com.dungeonmod.world;

import com.dungeonmod.DungeonMod;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.biome.Biome;

public class ModBiomes {
    public static final RegistryKey<Biome> DUNGEON_BIOME = RegistryKey.of(RegistryKeys.BIOME,
            new Identifier(DungeonMod.MOD_ID, "dungeon_biome"));

    public static void registerBiomes() {
        // Initialization
    }
}
