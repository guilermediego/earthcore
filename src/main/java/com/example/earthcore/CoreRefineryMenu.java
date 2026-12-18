package com.example.earthcore;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.SlotItemHandler;

public class CoreRefineryMenu extends AbstractContainerMenu {
    public static final int BUTTON_MODE = 0;

    private static final int SLOT_INPUT = 0;
    private static final int SLOT_SPEED = 1;
    private static final int SLOT_PRODUCTION = 2;
    private static final int PLAYER_START = 3 + CoreRefineryBlockEntity.OUTPUT_SLOTS;
    private static final int HOTBAR_START = PLAYER_START + 27;
    private static final int HOTBAR_END = HOTBAR_START + 9;

    private final ContainerLevelAccess access;
    private final ContainerData data;
    private final CoreRefineryBlockEntity be;

    // Cliente
    public CoreRefineryMenu(int id, Inventory inventory, FriendlyByteBuf buf) {
        this(id, inventory,
                (CoreRefineryBlockEntity) inventory.player.level().getBlockEntity(buf.readBlockPos()),
                new SimpleContainerData(CoreRefineryBlockEntity.DATA_COUNT));
    }

    // Servidor
    public CoreRefineryMenu(int id, Inventory inventory, CoreRefineryBlockEntity be) {
        this(id, inventory, be, be.getDataAccess());
    }

    private CoreRefineryMenu(int id, Inventory inventory, CoreRefineryBlockEntity be, ContainerData data) {
        super(ModMenus.CORE_REFINERY.get(), id);
        this.be = be;
        this.data = data;
        this.access = ContainerLevelAccess.create(be.getLevel(), be.getBlockPos());

        addSlot(new SlotItemHandler(be.getInput(), 0, 56, 18));
        addSlot(new UpgradeSlot(be.getUpgrades().getSlots(), 0, 56, 52, 0));
        addSlot(new UpgradeSlot(be.getUpgrades().getSlots(), 1, 74, 52, 1));
        for (int i = 0; i < CoreRefineryBlockEntity.OUTPUT_SLOTS; i++) {
            addSlot(new OutputSlot(be.getOutput(), i, 130 + (i % 2) * 18, 18 + (i / 2) * 18));
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 112 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 8 + col * 18, 170));
        }
        addDataSlots(data);
    }

    public int getData(int index) {
        return data.get(index);
    }

    public CoreRefineryRecipe.Mode getMode() {
        CoreRefineryRecipe.Mode[] modes = CoreRefineryRecipe.Mode.values();
        return modes[Math.floorMod(data.get(5), modes.length)];
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id == BUTTON_MODE) {
            be.toggleMode();
            return true;
        }
        return false;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (slot == null || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();

        if (index < PLAYER_START) {
            if (!moveItemStackTo(stack, PLAYER_START, HOTBAR_END, true)) {
                return ItemStack.EMPTY;
            }
        } else if (stack.is(ModItems.SPEED_UPGRADE.get())) {
            if (!moveItemStackTo(stack, SLOT_SPEED, SLOT_SPEED + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (stack.is(ModItems.PRODUCTION_UPGRADE.get())) {
            if (!moveItemStackTo(stack, SLOT_PRODUCTION, SLOT_PRODUCTION + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (be.getInput().isItemValid(0, stack)) {
            if (!moveItemStackTo(stack, SLOT_INPUT, SLOT_INPUT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (index < HOTBAR_START) {
            if (!moveItemStackTo(stack, HOTBAR_START, HOTBAR_END, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stack, PLAYER_START, HOTBAR_START, false)) {
            return ItemStack.EMPTY;
        }

        be.setChanged();
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == copy.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.CORE_REFINERY.get());
    }
}
