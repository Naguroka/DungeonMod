package com.dungeonmod.world;

import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import net.minecraft.world.dimension.DimensionType;

import com.dungeonmod.DungeonMod;

public class ModDimensions {
        public static final RegistryKey<World> PURGATORY_LEVEL_KEY = RegistryKey.of(RegistryKeys.WORLD,
                        new Identifier(DungeonMod.MOD_ID, "purgatory"));
        public static final RegistryKey<DimensionType> PURGATORY_DIM_TYPE = RegistryKey.of(RegistryKeys.DIMENSION_TYPE,
                        new Identifier(DungeonMod.MOD_ID, "purgatory"));

        public static final RegistryKey<World> DUNGEON_LEVEL_KEY = RegistryKey.of(RegistryKeys.WORLD,
                        new Identifier(DungeonMod.MOD_ID, "dungeon"));
        public static final RegistryKey<DimensionType> DUNGEON_DIM_TYPE = RegistryKey.of(RegistryKeys.DIMENSION_TYPE,
                        new Identifier(DungeonMod.MOD_ID, "dungeon"));

        public static void register() {
                DungeonMod.LOGGER.info("Registering Mod Dimensions for " + DungeonMod.MOD_ID);
        }

        public static Identifier getDungeonDimId(int floor) {
                if (floor == -1)
                        return new Identifier(DungeonMod.MOD_ID, "dungeon_guardian");

                // Positive Floors 1-100
                if (floor > 0 && floor <= 100) {
                        if (floor % 10 == 0) {
                                return new Identifier(DungeonMod.MOD_ID, "dungeon_boss_" + floor);
                        } else {
                                int start = ((floor - 1) / 10) * 10 + 1;
                                int end = start + 8;
                                return new Identifier(DungeonMod.MOD_ID, "dungeon_floors_" + start + "_" + end);
                        }
                }

                return new Identifier(DungeonMod.MOD_ID, "dungeon_floor_" + floor);
        }
}
