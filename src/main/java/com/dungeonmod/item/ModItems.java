package com.dungeonmod.item;

import com.dungeonmod.DungeonMod;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModItems {

    public static Item registerItem(String name, Item item) {
        return Registry.register(Registries.ITEM, new Identifier(DungeonMod.MOD_ID, name), item);
    }

    public static final Item RECALL_POTION = registerItem("recall_potion",
            new RecallPotionItem(new FabricItemSettings().maxCount(1)));

    public static void registerModItems() {
        DungeonMod.LOGGER.info("Registering Mod Items for " + DungeonMod.MOD_ID);
    }
}
