package com.example.earthcore;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

// Receita da Refinaria do Núcleo (data/<ns>/recipe/*.json, "type": "earthcore:core_refinery").
// Fluidos em mB, energia em FE/tick e tempo em ticks ficam no JSON.
public record CoreRefineryRecipe(Mode mode, Ingredient ingredient, int ingredientCount, int alloy, int water,
                                 int energyPerTick, int time, List<ItemStack> results)
        implements Recipe<SingleRecipeInput> {

    public enum Mode implements StringRepresentable {
        IRON_NICKEL("iron_nickel"),
        NIFE("nife");

        public static final Codec<Mode> CODEC = StringRepresentable.fromEnum(Mode::values);
        public static final StreamCodec<RegistryFriendlyByteBuf, Mode> STREAM_CODEC =
                ByteBufCodecs.VAR_INT.map(i -> values()[Math.floorMod(i, values().length)], Mode::ordinal).cast();

        private final String name;

        Mode(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }

        public Mode next() {
            return values()[(ordinal() + 1) % values().length];
        }

        public static Mode byName(String name) {
            for (Mode mode : values()) {
                if (mode.name.equals(name)) {
                    return mode;
                }
            }
            return IRON_NICKEL;
        }
    }

    public static final MapCodec<CoreRefineryRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Mode.CODEC.fieldOf("mode").forGetter(CoreRefineryRecipe::mode),
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(CoreRefineryRecipe::ingredient),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("ingredient_count", 1).forGetter(CoreRefineryRecipe::ingredientCount),
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("alloy").forGetter(CoreRefineryRecipe::alloy),
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("water").forGetter(CoreRefineryRecipe::water),
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("energy_per_tick").forGetter(CoreRefineryRecipe::energyPerTick),
            ExtraCodecs.POSITIVE_INT.fieldOf("time").forGetter(CoreRefineryRecipe::time),
            ExtraCodecs.nonEmptyList(ItemStack.STRICT_CODEC.listOf()).fieldOf("results").forGetter(CoreRefineryRecipe::results)
    ).apply(i, CoreRefineryRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, CoreRefineryRecipe> STREAM_CODEC = StreamCodec.of(
            (buf, recipe) -> {
                Mode.STREAM_CODEC.encode(buf, recipe.mode);
                Ingredient.CONTENTS_STREAM_CODEC.encode(buf, recipe.ingredient);
                buf.writeVarInt(recipe.ingredientCount);
                buf.writeVarInt(recipe.alloy);
                buf.writeVarInt(recipe.water);
                buf.writeVarInt(recipe.energyPerTick);
                buf.writeVarInt(recipe.time);
                ItemStack.LIST_STREAM_CODEC.encode(buf, recipe.results);
            },
            buf -> new CoreRefineryRecipe(
                    Mode.STREAM_CODEC.decode(buf),
                    Ingredient.CONTENTS_STREAM_CODEC.decode(buf),
                    buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                    ItemStack.LIST_STREAM_CODEC.decode(buf)));

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        ItemStack stack = input.item();
        return ingredient.test(stack) && stack.getCount() >= ingredientCount;
    }

    @Override
    public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) {
        return results.get(0).copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return results.get(0);
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, ingredient);
    }

    // Fora do livro de receitas vanilla (evita avisos de categoria desconhecida).
    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.CORE_REFINERY_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.CORE_REFINERY_TYPE.get();
    }

    public static class Serializer implements RecipeSerializer<CoreRefineryRecipe> {
        @Override
        public MapCodec<CoreRefineryRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, CoreRefineryRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
