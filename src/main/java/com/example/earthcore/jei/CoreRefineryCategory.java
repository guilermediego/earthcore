package com.example.earthcore.jei;

import com.example.earthcore.CoreRefineryBlockEntity;
import com.example.earthcore.CoreRefineryRecipe;
import com.example.earthcore.EarthCore;
import com.example.earthcore.ModFluids;
import com.example.earthcore.ModItems;
import java.util.ArrayList;
import java.util.List;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.material.Fluids;

// Receitas reais da Refinaria do Núcleo (lidas do JSON), com fluidos, energia e tempo.
public class CoreRefineryCategory implements IRecipeCategory<RecipeHolder<CoreRefineryRecipe>> {
    public static final RecipeType<RecipeHolder<CoreRefineryRecipe>> TYPE =
            RecipeType.createRecipeHolderType(ResourceLocation.fromNamespaceAndPath(EarthCore.MODID, "core_refinery"));
    private static final int WIDTH = 160;
    private static final int HEIGHT = 74;

    private final IDrawable icon;
    private final IDrawableStatic arrow;

    public CoreRefineryCategory(IGuiHelper gui) {
        this.icon = gui.createDrawableItemStack(new ItemStack(ModItems.CORE_REFINERY_ITEM.get()));
        this.arrow = gui.getRecipeArrow();
    }

    @Override
    public RecipeType<RecipeHolder<CoreRefineryRecipe>> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("block." + EarthCore.MODID + ".core_refinery");
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<CoreRefineryRecipe> holder, IFocusGroup focuses) {
        CoreRefineryRecipe recipe = holder.value();
        builder.addSlot(RecipeIngredientRole.INPUT, 1, 1)
                .setFluidRenderer(CoreRefineryBlockEntity.TANK_CAPACITY, false, 12, 48)
                .addFluidStack(ModFluids.IRON_NICKEL_ALLOY.get(), recipe.alloy());
        builder.addSlot(RecipeIngredientRole.INPUT, 17, 1)
                .setFluidRenderer(CoreRefineryBlockEntity.TANK_CAPACITY, false, 12, 48)
                .addFluidStack(Fluids.WATER, recipe.water());
        List<ItemStack> inputs = new ArrayList<>();
        for (ItemStack stack : recipe.ingredient().getItems()) {
            inputs.add(stack.copyWithCount(recipe.ingredientCount()));
        }
        builder.addSlot(RecipeIngredientRole.INPUT, 38, 17)
                .setStandardSlotBackground()
                .addItemStacks(inputs);
        int x = 100;
        for (ItemStack result : recipe.results()) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, x, 17)
                    .setOutputSlotBackground()
                    .addItemStack(result);
            x += 26;
        }
    }

    @Override
    public void draw(RecipeHolder<CoreRefineryRecipe> holder, IRecipeSlotsView slots, GuiGraphics g, double mouseX, double mouseY) {
        CoreRefineryRecipe recipe = holder.value();
        Font font = Minecraft.getInstance().font;
        g.fill(0, 0, 14, 50, 0xFF373737);
        g.fill(16, 0, 30, 50, 0xFF373737);
        arrow.draw(g, 64, 17);
        Component mode = Component.translatable("gui.earthcore.refinery.mode",
                Component.translatable("gui.earthcore.refinery.mode." + recipe.mode().getSerializedName()));
        g.drawString(font, mode, 38, 0, 0xFF404040, false);
        g.drawString(font, Component.translatable("jei.earthcore.refinery.energy", recipe.energyPerTick(),
                recipe.energyPerTick() * recipe.time()), 0, 54, 0xFF404040, false);
        g.drawString(font, Component.translatable("jei.earthcore.refinery.time", recipe.time() / 20.0f),
                0, 64, 0xFF404040, false);
    }
}
