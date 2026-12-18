package com.example.earthcore.jei;

import com.example.earthcore.EarthCore;
import com.example.earthcore.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

// Conteúdo do Guia do Earth Core. Textos em lang/*.json: guide.earthcore.<id>.<seção>.
final class GuideEntries {
    private static final List<String> ITEM_SECTIONS =
            List.of("description", "function", "obtain", "usage", "machines", "recipes", "notes");
    private static final List<String> MACHINE_SECTIONS =
            List.of("description", "function", "energy", "inputs", "outputs", "upgrades", "notes");
    private static final List<String> REFINERY_SECTIONS =
            List.of("description", "function", "modes", "energy", "inputs", "outputs", "upgrades", "notes");

    private record Entry(ItemLike item, List<String> sections, List<ItemLike> related) {}

    private GuideEntries() {}

    private static List<Entry> entries() {
        return List.of(
                // Itens
                new Entry(ModItems.CORE_SHARD.get(), ITEM_SECTIONS,
                        List.of(ModItems.CORE_GENERATOR_ITEM.get(), ModItems.ORE_SYNTHESIZER_ITEM.get())),
                new Entry(ModItems.MAGMA_HEART.get(), ITEM_SECTIONS, List.of(Items.MAGMA_BLOCK, Items.BLAZE_ROD, Items.ENDER_PEARL)),
                new Entry(ModItems.ABRASIVE.get(), ITEM_SECTIONS,
                        List.of(ModItems.ORE_SYNTHESIZER_ITEM.get(), ModItems.GEOTHERMAL_GENERATOR_ITEM.get())),
                new Entry(ModItems.SPEED_UPGRADE.get(), ITEM_SECTIONS, List.of()),
                new Entry(ModItems.PRODUCTION_UPGRADE.get(), ITEM_SECTIONS, List.of()),
                new Entry(ModItems.PARALLEL_UPGRADE.get(), ITEM_SECTIONS, List.of(ModItems.ORE_SYNTHESIZER_ITEM.get())),
                new Entry(ModItems.REFINED_CORE_IRON.get(), ITEM_SECTIONS, List.of(ModItems.CORE_REFINERY_ITEM.get())),
                new Entry(ModItems.REFINED_CORE_NICKEL.get(), ITEM_SECTIONS, List.of(ModItems.CORE_REFINERY_ITEM.get())),
                new Entry(ModItems.NIFE_INGOT.get(), ITEM_SECTIONS, List.of(ModItems.CORE_REFINERY_ITEM.get())),
                new Entry(ModItems.IRON_NICKEL_ALLOY_BUCKET.get(), ITEM_SECTIONS,
                        List.of(ModItems.CORE_REFINERY_ITEM.get(), ModItems.CORE_GATE_ITEM.get())),
                new Entry(ModItems.CORE_GATE_ITEM.get(), ITEM_SECTIONS, List.of(ModItems.MAGMA_HEART.get())),
                // Máquinas
                new Entry(ModItems.CORE_GENERATOR_ITEM.get(), MACHINE_SECTIONS, List.of(ModItems.CORE_SHARD.get())),
                new Entry(ModItems.ORE_SYNTHESIZER_ITEM.get(), MACHINE_SECTIONS,
                        List.of(ModItems.CORE_SHARD.get(), ModItems.ABRASIVE.get(), ModItems.PARALLEL_UPGRADE.get())),
                new Entry(ModItems.GEOTHERMAL_GENERATOR_ITEM.get(), MACHINE_SECTIONS, List.of(ModItems.ABRASIVE.get())),
                new Entry(ModItems.LOOT_EXTRACTOR_ITEM.get(), MACHINE_SECTIONS, List.of()),
                new Entry(ModItems.CORE_REFINERY_ITEM.get(), REFINERY_SECTIONS,
                        List.of(Items.NETHERITE_INGOT, ModItems.IRON_NICKEL_ALLOY_BUCKET.get(),
                                ModItems.REFINED_CORE_IRON.get(), ModItems.REFINED_CORE_NICKEL.get(), ModItems.NIFE_INGOT.get()))
        );
    }

    static List<GuidePage> buildPages(Font font) {
        List<GuidePage> pages = new ArrayList<>();
        for (Entry entry : entries()) {
            String id = BuiltInRegistries.ITEM.getKey(entry.item().asItem()).getPath();
            List<FormattedCharSequence> lines = new ArrayList<>();
            for (String section : entry.sections()) {
                if (!lines.isEmpty()) {
                    lines.add(FormattedCharSequence.EMPTY);
                }
                lines.add(Component.translatable("guide." + EarthCore.MODID + ".heading." + section)
                        .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD).getVisualOrderText());
                lines.addAll(font.split(Component.translatable("guide." + EarthCore.MODID + "." + id + "." + section),
                        GuideCategory.WIDTH));
            }
            List<List<FormattedCharSequence>> chunks = new ArrayList<>();
            List<FormattedCharSequence> current = new ArrayList<>();
            for (FormattedCharSequence line : lines) {
                if (current.isEmpty() && line == FormattedCharSequence.EMPTY) {
                    continue;
                }
                current.add(line);
                if (current.size() == GuideCategory.LINES_PER_PAGE) {
                    chunks.add(current);
                    current = new ArrayList<>();
                }
            }
            if (!current.isEmpty()) {
                chunks.add(current);
            }
            List<ItemStack> related = entry.related().stream().map(ItemStack::new).toList();
            ItemStack stack = new ItemStack(entry.item());
            for (int i = 0; i < chunks.size(); i++) {
                pages.add(new GuidePage(stack, related, i + 1, chunks.size(), chunks.get(i)));
            }
        }
        return pages;
    }
}
