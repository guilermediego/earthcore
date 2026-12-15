package com.example.earthcore;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EarthCore.MODID);

    public static final DeferredItem<BlockItem> CORE_GENERATOR_ITEM =
            ITEMS.registerSimpleBlockItem(ModBlocks.CORE_GENERATOR);

    public static final DeferredItem<BlockItem> ORE_SYNTHESIZER_ITEM =
            ITEMS.registerSimpleBlockItem(ModBlocks.ORE_SYNTHESIZER);

    public static final DeferredItem<Item> CORE_SHARD =
            ITEMS.registerSimpleItem("core_shard", new Item.Properties().fireResistant());

    public static final DeferredItem<Item> ABRASIVE =
            ITEMS.registerSimpleItem("abrasive");

    public static final DeferredItem<Item> SPEED_UPGRADE =
            ITEMS.registerSimpleItem("speed_upgrade");

    public static final DeferredItem<Item> PRODUCTION_UPGRADE =
            ITEMS.registerSimpleItem("production_upgrade");

    public static final DeferredItem<Item> MAGMA_HEART =
            ITEMS.registerSimpleItem("magma_heart", new Item.Properties().fireResistant());
}
