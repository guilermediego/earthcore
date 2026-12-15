package com.example.earthcore;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EarthCore.MODID);

    public static final DeferredBlock<CoreGeneratorBlock> CORE_GENERATOR = BLOCKS.registerBlock(
            "core_generator",
            CoreGeneratorBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(5.0f, 6.0f)
                    .requiresCorrectToolForDrops()
                    .lightLevel(state -> 10));

    public static final DeferredBlock<OreSynthesizerBlock> ORE_SYNTHESIZER = BLOCKS.registerBlock(
            "ore_synthesizer",
            OreSynthesizerBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0f, 6.0f)
                    .requiresCorrectToolForDrops());
}
