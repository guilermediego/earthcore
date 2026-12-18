package com.example.earthcore;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class OreSynthesizerScreen extends AbstractContainerScreen<OreSynthesizerMenu> {
    private static final int BAR_Y = 18;
    private static final int BAR_ENERGY_X = 8;
    private static final int BAR_WATER_X = 22;
    private static final int GRID_X = 8;
    private static final int GRID_Y = 98;
    private static final int COLS = 9;
    private static final int ROWS = 2;
    private static final int PER_PAGE = COLS * ROWS;

    private int page;

    public OreSynthesizerScreen(OreSynthesizerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 222;
        this.inventoryLabelY = 129;
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(Button.builder(Component.literal("<"), b -> turn(-1))
                .bounds(leftPos + 140, topPos + 85, 14, 11).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> turn(1))
                .bounds(leftPos + 156, topPos + 85, 14, 11).build());
    }

    private int pages() {
        return Math.max(1, (menu.getCompartments().size() + PER_PAGE - 1) / PER_PAGE);
    }

    private void turn(int delta) {
        page = Math.floorMod(page + delta, pages());
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;

        GuiUtil.panel(g, x, y, imageWidth, imageHeight);
        GuiUtil.slots(g, x, y, menu);
        GuiUtil.verticalBar(g, x + BAR_ENERGY_X, y + BAR_Y, menu.getData(2), OreSynthesizerBlockEntity.ENERGY_CAPACITY, 0xFFE03A2F);
        GuiUtil.verticalBar(g, x + BAR_WATER_X, y + BAR_Y, menu.getData(3), OreSynthesizerBlockEntity.TANK_CAPACITY, 0xFF3A6FE0);
        GuiUtil.progressBar(g, x + 40, y + 62, 62, menu.getData(0), menu.getData(1));
        g.drawString(font, Component.translatable("gui.earthcore.synth.parallel", menu.getData(5), menu.getData(6)),
                x + 106, y + 22, 0xFF404040, false);

        int status = menu.getData(4);
        Component statusText = Component.translatable("gui.earthcore.status." + status);
        int full = menu.getData(7) - 1;
        if (status == OreSynthesizerBlockEntity.STATUS_STORAGE_FULL && full >= 0 && full < menu.getCompartments().size()) {
            statusText = Component.translatable("gui.earthcore.synth.full",
                    new ItemStack(menu.getCompartments().get(full).item()).getHoverName());
        }
        int color = status == OreSynthesizerBlockEntity.STATUS_WORKING ? 0xFF1B7F2A
                : status == OreSynthesizerBlockEntity.STATUS_IDLE ? 0xFF404040 : 0xFFB02020;
        g.drawString(font, font.plainSubstrByWidth(statusText.getString(), 160), x + 8, y + 76, color, false);

        g.drawString(font, Component.translatable("gui.earthcore.synth.compartments", page + 1, pages()),
                x + 8, y + 87, 0xFF404040, false);
        List<OreSynthesizerMenu.Compartment> list = menu.getCompartments();
        for (int i = 0; i < PER_PAGE; i++) {
            int cx = x + GRID_X + (i % COLS) * 18;
            int cy = y + GRID_Y + (i / COLS) * 18;
            int index = page * PER_PAGE + i;
            boolean isFull = index < list.size() && menu.countAt(index) >= OreSynthesizerBlockEntity.COMPARTMENT_CAPACITY;
            g.fill(cx - 1, cy - 1, cx + 17, cy + 17, isFull ? 0xFFB02020 : 0xFF373737);
            g.fill(cx, cy, cx + 16, cy + 16, 0xFF8B8B8B);
            if (index >= list.size()) {
                continue;
            }
            int count = menu.countAt(index);
            ItemStack stack = new ItemStack(list.get(index).item());
            g.renderItem(stack, cx, cy);
            g.pose().pushPose();
            g.pose().translate(0, 0, 200);
            g.pose().scale(0.5f, 0.5f, 1);
            String text = String.valueOf(count);
            g.drawString(font, text, (cx + 17) * 2 - font.width(text) - 1, (cy + 12) * 2, isFull ? 0xFFFF5555 : 0xFFFFFFFF, true);
            g.pose().popPose();
        }
    }

    private int cellAt(double mouseX, double mouseY) {
        int col = (int) Math.floor((mouseX - leftPos - GRID_X + 1) / 18);
        int row = (int) Math.floor((mouseY - topPos - GRID_Y + 1) / 18);
        if (col < 0 || col >= COLS || row < 0 || row >= ROWS) {
            return -1;
        }
        int index = page * PER_PAGE + row * COLS + col;
        return index < menu.getCompartments().size() ? index : -1;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int index = cellAt(mouseX, mouseY);
        if (index >= 0 && button == 0 && minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, index * 2 + (Screen.hasShiftDown() ? 1 : 0));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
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
        int index = cellAt(mouseX, mouseY);
        if (index >= 0) {
            OreSynthesizerMenu.Compartment c = menu.getCompartments().get(index);
            String modId = OreCatalog.modId(c.item());
            List<Component> lines = new ArrayList<>();
            lines.add(new ItemStack(c.item()).getHoverName());
            lines.add(Component.translatable("gui.earthcore.synth.count", menu.countAt(index),
                    OreSynthesizerBlockEntity.COMPARTMENT_CAPACITY).withStyle(ChatFormatting.GRAY));
            lines.add(Component.translatable("gui.earthcore.synth.mod", OreCatalog.modName(modId), modId)
                    .withStyle(ChatFormatting.BLUE));
            List<String> dims = new ArrayList<>();
            for (ResourceLocation dim : c.dimensions()) {
                dims.add(dim.toString());
            }
            lines.add(Component.translatable("gui.earthcore.synth.dimensions",
                    dims.isEmpty() ? "-" : String.join(", ", dims)).withStyle(ChatFormatting.DARK_GREEN));
            lines.add(Component.translatable("gui.earthcore.synth.take").withStyle(ChatFormatting.DARK_GRAY));
            g.renderComponentTooltip(font, lines, mouseX, mouseY);
        } else if (over(mouseX, mouseY, BAR_ENERGY_X)) {
            g.renderTooltip(font, Component.translatable("gui.earthcore.energy",
                    menu.getData(2), OreSynthesizerBlockEntity.ENERGY_CAPACITY), mouseX, mouseY);
        } else if (over(mouseX, mouseY, BAR_WATER_X)) {
            g.renderTooltip(font, Component.translatable("gui.earthcore.water",
                    menu.getData(3), OreSynthesizerBlockEntity.TANK_CAPACITY), mouseX, mouseY);
        }
    }
}
