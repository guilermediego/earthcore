package com.example.earthcore;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.fml.ModList;

// Descobre, por dimensão, quais minérios o Sintetizador pode produzir.
// Lê a tabela de loot da dimensão (entradas de item e de tag, inclusive aninhadas), resolve as tags
// nos registros de itens já carregados (vanilla + qualquer mod instalado) e confirma que cada item é
// minério pelas tags c:ores (item ou bloco). Nada de listas fixas de mods ou nomes de itens.
public final class OreCatalog {
    // Tabelas: machines/ore_synth/<namespace>/<dimensão> tem prioridade; senão as tabelas padrão.
    private static final ResourceKey<LootTable> TABLE_OVERWORLD = tableKey("ore_synth");
    private static final ResourceKey<LootTable> TABLE_NETHER = tableKey("ore_synth_nether");
    private static final ResourceKey<LootTable> TABLE_END = tableKey("ore_synth_end");

    private static final TagKey<Item> ORES = TagKey.create(Registries.ITEM, ResourceLocation.parse("c:ores"));
    private static final TagKey<Block> ORE_BLOCKS = TagKey.create(Registries.BLOCK, ResourceLocation.parse("c:ores"));
    // Evita variantes duplicadas: nunca sai minério de ardósia, e minério do Nether só sai no Nether.
    private static final TagKey<Item> DEEPSLATE_ORES =
            TagKey.create(Registries.ITEM, ResourceLocation.parse("c:ores_in_ground/deepslate"));
    private static final TagKey<Item> NETHERRACK_ORES =
            TagKey.create(Registries.ITEM, ResourceLocation.parse("c:ores_in_ground/netherrack"));

    private static final Map<ResourceKey<Level>, List<Item>> CACHE = new HashMap<>();
    private static final Map<Item, List<ResourceLocation>> DIMENSIONS = new HashMap<>();
    private static Object cacheOwner;

    private OreCatalog() {}

    private static ResourceKey<LootTable> tableKey(String name) {
        return ResourceKey.create(Registries.LOOT_TABLE,
                ResourceLocation.fromNamespaceAndPath(EarthCore.MODID, "machines/" + name));
    }

    public static ResourceKey<LootTable> tableFor(MinecraftServer server, ResourceKey<Level> dimension) {
        ResourceLocation id = dimension.location();
        ResourceKey<LootTable> custom = tableKey("ore_synth/" + id.getNamespace() + "/" + id.getPath());
        if (server.reloadableRegistries().getLootTable(custom) != LootTable.EMPTY) {
            return custom;
        }
        return dimension == Level.NETHER ? TABLE_NETHER : dimension == Level.END ? TABLE_END : TABLE_OVERWORLD;
    }

    // Minérios produzíveis na dimensão, em ordem estável (ordem da tabela de loot).
    public static synchronized List<Item> oresFor(MinecraftServer server, ResourceKey<Level> dimension) {
        refreshIfReloaded(server);
        return CACHE.computeIfAbsent(dimension, dim -> scan(server, dim));
    }

    // Dimensões carregadas no servidor em que o item pode ser produzido.
    public static synchronized List<ResourceLocation> dimensionsOf(MinecraftServer server, Item item) {
        refreshIfReloaded(server);
        if (DIMENSIONS.isEmpty()) {
            for (ResourceKey<Level> dim : server.levelKeys()) {
                for (Item ore : oresFor(server, dim)) {
                    DIMENSIONS.computeIfAbsent(ore, k -> new ArrayList<>()).add(dim.location());
                }
            }
        }
        return DIMENSIONS.getOrDefault(item, List.of());
    }

    public static boolean isAllowed(ItemStack stack, ResourceKey<Level> dimension) {
        if (stack.is(DEEPSLATE_ORES)) {
            return false;
        }
        boolean netherOre = stack.is(NETHERRACK_ORES);
        return dimension == Level.NETHER ? netherOre : !netherOre;
    }

    public static boolean isOre(Item item) {
        if (item.builtInRegistryHolder().is(ORES)) {
            return true;
        }
        return item instanceof BlockItem blockItem && blockItem.getBlock().builtInRegistryHolder().is(ORE_BLOCKS);
    }

    public static String modId(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).getNamespace();
    }

    public static String modName(String modId) {
        return ModList.get().getModContainerById(modId)
                .map(container -> container.getModInfo().getDisplayName())
                .orElse(modId);
    }

    // Uma recarga de datapacks (/reload) troca o objeto de registros recarregáveis: refaz o catálogo.
    private static void refreshIfReloaded(MinecraftServer server) {
        Object owner = server.reloadableRegistries();
        if (owner != cacheOwner) {
            cacheOwner = owner;
            CACHE.clear();
            DIMENSIONS.clear();
        }
    }

    private static List<Item> scan(MinecraftServer server, ResourceKey<Level> dimension) {
        LootTable table = server.reloadableRegistries().getLootTable(tableFor(server, dimension));
        Set<Item> found = new LinkedHashSet<>();
        LootTable.DIRECT_CODEC.encodeStart(server.registryAccess().createSerializationContext(JsonOps.INSTANCE), table)
                .result()
                .ifPresent(json -> collect(json, found, dimension));
        return List.copyOf(found);
    }

    private static void collect(JsonElement json, Set<Item> found, ResourceKey<Level> dimension) {
        if (json instanceof JsonArray array) {
            array.forEach(element -> collect(element, found, dimension));
            return;
        }
        if (!(json instanceof JsonObject object)) {
            return;
        }
        String type = object.has("type") && object.get("type").isJsonPrimitive() ? object.get("type").getAsString() : "";
        String name = object.has("name") && object.get("name").isJsonPrimitive() ? object.get("name").getAsString() : null;
        if (name != null && type.equals("minecraft:item")) {
            // Item listado direto na tabela: escolha explícita do autor do pack.
            ResourceLocation id = ResourceLocation.tryParse(name);
            if (id != null) {
                BuiltInRegistries.ITEM.getOptional(id).ifPresent(item -> add(item, found, dimension, true));
            }
        } else if (name != null && type.equals("minecraft:tag")) {
            ResourceLocation id = ResourceLocation.tryParse(name);
            if (id != null) {
                TagKey<Item> tag = TagKey.create(Registries.ITEM, id);
                for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(tag)) {
                    add(holder.value(), found, dimension, false);
                }
            }
        }
        for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
            JsonElement value = entry.getValue();
            if (value.isJsonArray() || value.isJsonObject()) {
                collect(value, found, dimension);
            }
        }
    }

    private static void add(Item item, Set<Item> found, ResourceKey<Level> dimension, boolean explicit) {
        if (item == null || item == net.minecraft.world.item.Items.AIR) {
            return;
        }
        if ((explicit || isOre(item)) && isAllowed(new ItemStack(item), dimension)) {
            found.add(item);
        }
    }
}
