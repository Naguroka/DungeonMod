package com.dungeonmod.block;

import com.dungeonmod.DungeonMod;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModBlocks {

    public static Block registerBlock(String name, Block block) {
        registerBlockItem(name, block);
        return Registry.register(Registries.BLOCK, new Identifier(DungeonMod.MOD_ID, name), block);
    }

    private static void registerBlockItem(String name, Block block) {
        Registry.register(Registries.ITEM, new Identifier(DungeonMod.MOD_ID, name),
                new BlockItem(block, new FabricItemSettings()));
    }

    public static final Block DUNGEON_PORTAL = registerBlock("dungeon_portal", new DungeonPortalBlock());
    public static final Block DUNGEON_HEART = registerBlock("dungeon_heart", new DungeonHeartBlock());

    public static void registerModBlocks() {
        DungeonMod.LOGGER.info("Registering Mod Blocks for " + DungeonMod.MOD_ID);
    }
}
