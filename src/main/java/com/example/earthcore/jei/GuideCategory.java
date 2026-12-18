package com.example.earthcore.jei;

import com.example.earthcore.EarthCore;
import com.example.earthcore.ModItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

public class GuideCategory implements IRecipeCategory<GuidePage> {
    public static final RecipeType<GuidePage> TYPE = RecipeType.create(EarthCore.MODID, "guide", GuidePage.class);
    public static final int WIDTH = 170;
    public static final int HEIGHT = 128;
    public static final int TEXT_TOP = 24;
    public static final int LINE_HEIGHT = 10;
    public static final int LINES_PER_PAGE = (HEIGHT - TEXT_TOP) / LINE_HEIGHT;

    private final IDrawable icon;

    public GuideCategory(IGuiHelper gui) {
        this.icon = gui.createDrawableItemStack(new ItemStack(ModItems.CORE_SHARD.get()));
    }

    @Override
    public RecipeType<GuidePage> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.earthcore.guide");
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

    // O item aparece como saída (tecla R / clique) e entrada (tecla U); os relacionados levam à página por "usos".
    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, GuidePage page, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.OUTPUT, 1, 1)
                .setStandardSlotBackground()
                .addItemStack(page.stack());
        builder.addInvisibleIngredients(RecipeIngredientRole.INPUT).addItemStack(page.stack());
        if (!page.related().isEmpty()) {
            builder.addInvisibleIngredients(RecipeIngredientRole.INPUT).addItemStacks(page.related());
        }
    }

    @Override
    public void draw(GuidePage page, IRecipeSlotsView slots, GuiGraphics g, double mouseX, double mouseY) {
        Font font = Minecraft.getInstance().font;
        g.fill(0, 20, WIDTH, 21, 0xFF8B8B8B);
        Component name = page.stack().getHoverName().copy().withStyle(ChatFormatting.BOLD);
        g.drawString(font, font.plainSubstrByWidth(name.getString(), WIDTH - 50), 22, 2, 0xFF2B2B2B, false);
        g.drawString(font, Component.translatable("jei.earthcore.guide.short"), 22, 11, 0xFF8A5A2B, false);
        String counter = page.page() + "/" + page.pages();
        g.drawString(font, counter, WIDTH - font.width(counter), 2, 0xFF606060, false);
        int y = TEXT_TOP;
        for (FormattedCharSequence line : page.lines()) {
            g.drawString(font, line, 0, y, 0xFF404040, false);
            y += LINE_HEIGHT;
        }
    }
}
