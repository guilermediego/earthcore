package com.example.earthcore;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class OreSynthesizerScreen extends AbstractContainerScreen<OreSynthesizerMenu> {
    private static final int BAR_Y = 18;
    private static final int BAR_ENERGY_X = 8;
    private static final int BAR_WATER_X = 22;

    public OreSynthesizerScreen(OreSynthesizerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 184;
        this.inventoryLabelY = 91;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;

        g.fill(x, y, x + imageWidth, y + imageHeight, 0xFF373737);
        g.fill(x + 2, y + 2, x + imageWidth - 2, y + imageHeight - 2, 0xFFC6C6C6);

        for (Slot slot : menu.slots) {
            g.fill(x + slot.x - 1, y + slot.y - 1, x + slot.x + 17, y + slot.y + 17, 0xFF373737);
            g.fill(x + slot.x, y + slot.y, x + slot.x + 16, y + slot.y + 16, 0xFF8B8B8B);
        }

        drawBar(g, x + BAR_ENERGY_X, y + BAR_Y, menu.getData(2), OreSynthesizerBlockEntity.ENERGY_CAPACITY, 0xFFE03A2F);
        drawBar(g, x + BAR_WATER_X, y + BAR_Y, menu.getData(3), OreSynthesizerBlockEntity.TANK_CAPACITY, 0xFF3A6FE0);

        int max = Math.max(1, menu.getData(1));
        int w = 22 * Math.min(menu.getData(0), max) / max;
        g.fill(x + 69, y + 36, x + 95, y + 44, 0xFF373737);
        g.fill(x + 70, y + 37, x + 94, y + 43, 0xFF8B8B8B);
        g.fill(x + 70, y + 37, x + 70 + w, y + 43, 0xFF3FB950);

        int status = menu.getData(4);
        Component statusText = Component.translatable("gui.earthcore.status." + status);
        int color = status == OreSynthesizerBlockEntity.STATUS_WORKING ? 0xFF1B7F2A
                : status == OreSynthesizerBlockEntity.STATUS_IDLE ? 0xFF404040 : 0xFFB02020;
        g.drawString(font, statusText, x + 8, y + 76, color, false);

        Component upgrades = Component.translatable("gui.earthcore.upgrades_short", menu.getData(5), menu.getData(6));
        g.drawString(font, upgrades, x + imageWidth - 8 - font.width(upgrades), y + 76, 0xFF404040, false);
    }

    private void drawBar(GuiGraphics g, int bx, int by, int value, int capacity, int color) {
        g.fill(bx, by, bx + 10, by + 52, 0xFF373737);
        g.fill(bx + 1, by + 1, bx + 9, by + 51, 0xFF1E1E1E);
        int h = 50 * Math.min(value, capacity) / capacity;
        g.fill(bx + 1, by + 51 - h, bx + 9, by + 51, color);
    }

    private boolean over(int mouseX, int mouseY, int bx) {
        int x = leftPos + bx;
        int y = topPos + BAR_Y;
        return mouseX >= x && mouseX < x + 10 && mouseY >= y && mouseY < y + 52;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
        if (over(mouseX, mouseY, BAR_ENERGY_X)) {
            g.renderTooltip(font, Component.translatable("gui.earthcore.energy",
                    menu.getData(2), OreSynthesizerBlockEntity.ENERGY_CAPACITY), mouseX, mouseY);
        } else if (over(mouseX, mouseY, BAR_WATER_X)) {
            g.renderTooltip(font, Component.translatable("gui.earthcore.water",
                    menu.getData(3), OreSynthesizerBlockEntity.TANK_CAPACITY), mouseX, mouseY);
        }
    }
}
