package com.dungeonmod;

import net.fabricmc.api.ModInitializer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DungeonMod implements ModInitializer {
	public static final String MOD_ID = "dungeonmod";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Initializing Dungeon of Oppression...");
		com.dungeonmod.item.ModItems.registerModItems();
		com.dungeonmod.block.ModBlocks.registerModBlocks();
		com.dungeonmod.world.structure.ModStructures.registerStructureFeatures();
		com.dungeonmod.world.ModBiomes.registerBiomes();
		com.dungeonmod.event.OppressionHandler.register();
		com.dungeonmod.event.BossKillHandler.register();
	}
}