package com.example.earthcore;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class CoreRefineryScreen extends AbstractContainerScreen<CoreRefineryMenu> {
    private static final int BAR_Y = 18;
    private static final int BAR_ALLOY_X = 8;
    private static final int BAR_WATER_X = 22;
    private static final int BAR_ENERGY_X = 36;
    private static final int PROGRESS_X = 78;
    private static final int PROGRESS_Y = 22;
    private static final int PROGRESS_W = 46;

    private Button modeButton;

    public CoreRefineryScreen(CoreRefineryMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 194;
        this.inventoryLabelY = 101;
    }

    @Override
    protected void init() {
        super.init();
        modeButton = addRenderableWidget(Button.builder(modeLabel(), button -> {
            if (minecraft != null && minecraft.gameMode != null) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, CoreRefineryMenu.BUTTON_MODE);
            }
        }).bounds(leftPos + 50, topPos + 74, 118, 14).build());
    }

    private Component modeLabel() {
        return Component.translatable("gui.earthcore.refinery.mode",
                Component.translatable("gui.earthcore.refinery.mode." + menu.getMode().getSerializedName()));
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        modeButton.setMessage(modeLabel());
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;

        GuiUtil.panel(g, x, y, imageWidth, imageHeight);
        GuiUtil.slots(g, x, y, menu);
        GuiUtil.verticalBar(g, x + BAR_ALLOY_X, y + BAR_Y, menu.getData(3), CoreRefineryBlockEntity.TANK_CAPACITY, 0xFFD9822B);
        GuiUtil.verticalBar(g, x + BAR_WATER_X, y + BAR_Y, menu.getData(4), CoreRefineryBlockEntity.TANK_CAPACITY, 0xFF3A6FE0);
        GuiUtil.verticalBar(g, x + BAR_ENERGY_X, y + BAR_Y, menu.getData(2), CoreRefineryBlockEntity.ENERGY_CAPACITY, 0xFFE03A2F);
        GuiUtil.progressBar(g, x + PROGRESS_X, y + PROGRESS_Y, PROGRESS_W, menu.getData(0), menu.getData(1));

        // Produtos do modo escolhido, embaixo da barra de progresso.
        boolean nife = menu.getMode() == CoreRefineryRecipe.Mode.NIFE;
        g.fill(x + PROGRESS_X - 1, y + 37, x + PROGRESS_X + PROGRESS_W + 1, y + 57, nife ? 0xFF5E6B4E : 0xFF8A5A2B);
        if (nife) {
            g.renderItem(new ItemStack(ModItems.NIFE_INGOT.get()), x + PROGRESS_X + 15, y + 39);
        } else {
            g.renderItem(new ItemStack(ModItems.REFINED_CORE_IRON.get()), x + PROGRESS_X + 4, y + 39);
            g.renderItem(new ItemStack(ModItems.REFINED_CORE_NICKEL.get()), x + PROGRESS_X + 26, y + 39);
        }

        int status = menu.getData(6);
        int color = status == CoreRefineryBlockEntity.STATUS_WORKING ? 0xFF1B7F2A : 0xFFB02020;
        g.drawString(font, Component.translatable("gui.earthcore.refinery.status." + status), x + 8, y + 91, color, false);
    }

    private boolean overBar(int mouseX, int mouseY, int bx) {
        int x = leftPos + bx;
        int y = topPos + BAR_Y;
        return mouseX >= x && mouseX < x + 10 && mouseY >= y && mouseY < y + 52;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
        if (overBar(mouseX, mouseY, BAR_ALLOY_X)) {
            g.renderTooltip(font, Component.translatable("gui.earthcore.alloy",
                    menu.getData(3), CoreRefineryBlockEntity.TANK_CAPACITY), mouseX, mouseY);
        } else if (overBar(mouseX, mouseY, BAR_WATER_X)) {
            g.renderTooltip(font, Component.translatable("gui.earthcore.water",
                    menu.getData(4), CoreRefineryBlockEntity.TANK_CAPACITY), mouseX, mouseY);
        } else if (overBar(mouseX, mouseY, BAR_ENERGY_X)) {
            g.renderTooltip(font, Component.translatable("gui.earthcore.energy",
                    menu.getData(2), CoreRefineryBlockEntity.ENERGY_CAPACITY), mouseX, mouseY);
        } else if (mouseX >= leftPos + PROGRESS_X && mouseX < leftPos + PROGRESS_X + PROGRESS_W
                && mouseY >= topPos + PROGRESS_Y && mouseY < topPos + PROGRESS_Y + 10) {
            g.renderTooltip(font, Component.translatable("gui.earthcore.refinery.progress",
                    menu.getData(0), menu.getData(1), menu.getData(7)), mouseX, mouseY);
        }
    }
}
