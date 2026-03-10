package com.dungeonmod.world.structure;

import com.dungeonmod.DungeonMod;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.world.gen.structure.StructureType;

public class ModStructures {

    public static StructureType<DungeonTowerStructure> DUNGEON_TOWER;
    public static StructureType<ChurchStructure> CHURCH;

    public static void registerStructureFeatures() {
        DUNGEON_TOWER = Registry.register(Registries.STRUCTURE_TYPE, new Identifier(DungeonMod.MOD_ID, "dungeon_tower"),
                () -> DungeonTowerStructure.CODEC);
        CHURCH = Registry.register(Registries.STRUCTURE_TYPE, new Identifier(DungeonMod.MOD_ID, "church"),
                () -> ChurchStructure.CODEC);
        DungeonMod.LOGGER.info("Registering Mod Structures for " + DungeonMod.MOD_ID);
    }
}
